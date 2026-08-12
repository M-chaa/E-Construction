import { useState } from 'react'
import { useTranslation } from 'react-i18next'
import { useNavigate } from 'react-router-dom'
import DocumentModel, {
  ALLOWED_DOCUMENT_FILE_TYPES,
  DOCUMENT_TYPES,
  MAX_DOCUMENT_FILE_SIZE,
} from '../models/DocumentModel.js'
import ApplicationService from '../services/ApplicationService.js'

function createDocumentRow() {
  return DocumentModel.createUploadRow()
}

export function useNouvelleApplicationViewModel() {
  const { t } = useTranslation()
  const navigate = useNavigate()
  const [form, setForm] = useState({
    projectDescription: '',
    landAddress: '',
    landArea: '',
    workType: '',
  })
  const [errors, setErrors] = useState({})
  const [serverError, setServerError] = useState('')
  const [successMessage, setSuccessMessage] = useState('')
  const [loading, setLoading] = useState(false)
  const [documents, setDocuments] = useState([createDocumentRow()])

  const updateField = (field, value) => {
    setForm((current) => ({ ...current, [field]: value }))
    setErrors((current) => ({ ...current, [field]: '' }))
  }

  const addDocument = () => {
    setDocuments((current) => [...current, createDocumentRow()])
    setErrors((current) => ({ ...current, documents: '' }))
  }

  const removeDocument = (id) => {
    setDocuments((current) => {
      const nextDocuments = current.filter((document) => document.id !== id)
      return nextDocuments.length > 0 ? nextDocuments : [createDocumentRow()]
    })
    setErrors((current) => ({ ...current, documents: '' }))
  }

  const updateDocument = (id, field, value) => {
    setDocuments((current) =>
      current.map((document) =>
        document.id === id
          ? {
              ...document,
              [field]: value,
              status: field === 'file' && value ? 'Pret pour upload' : document.status,
              statusKey: field === 'file' && value ? 'citizenApplication.documents.ready' : document.statusKey,
            }
          : document,
      ),
    )
    setErrors((current) => ({ ...current, documents: '' }))
  }

  const validate = () => {
    const nextErrors = {}
    const superficie = Number(form.landArea)
    if (!form.projectDescription.trim()) nextErrors.projectDescription = t('validation.projectDescriptionRequired')
    if (!form.landAddress.trim()) nextErrors.landAddress = t('validation.landAddressRequired')
    if (!form.landArea) nextErrors.landArea = t('validation.landAreaRequired')
    else if (!Number.isFinite(superficie) || superficie < 1) {
      nextErrors.landArea = t('validation.landAreaMinimum')
    }
    if (!form.workType.trim()) nextErrors.workType = t('validation.workTypeRequired')
    const documentsComplets = documents.filter((document) => document.type || document.file)
    if (documentsComplets.length === 0) {
      nextErrors.documents = t('validation.documentsRequired')
    }
    for (const document of documentsComplets) {
      if (!document.type) {
        nextErrors.documents = t('validation.documentTypeRequired')
        break
      }
      if (!document.file) {
        nextErrors.documents = t('validation.documentFileRequired')
        break
      }
      if (!ALLOWED_DOCUMENT_FILE_TYPES.includes(document.file.type)) {
        nextErrors.documents = t('validation.documentFormat')
        break
      }
      if (document.file.size > MAX_DOCUMENT_FILE_SIZE) {
        nextErrors.documents = t('validation.documentMaxSize')
        break
      }
    }
    setErrors(nextErrors)
    return Object.keys(nextErrors).length === 0
  }

  const submit = async (event) => {
    event.preventDefault()
    setServerError('')
    setSuccessMessage('')
    if (!validate()) return

    setLoading(true)
    try {
      const payload = {
        projectDescription: form.projectDescription.trim(),
        landAddress: form.landAddress.trim(),
        landArea: Number(form.landArea),
        workType: form.workType.trim(),
      }
      console.log('Application payload:', payload)
      const documentsToSend = documents.filter((document) => document.type && document.file)
      const application = await ApplicationService.createApplicationWithDocuments(payload, documentsToSend)
      setSuccessMessage(t('messages.applicationCreatedSuccess', { reference: application.reference || application.id }))
      window.setTimeout(() => navigate('/citizen/applications'), 900)
    } catch (error) {
      const status = error.response?.status
      setServerError(
        status === 400
          ? error.response?.data?.message || t('messages.checkFields')
          : status === 500
            ? t('messages.serverRetry')
            : t('messages.createApplicationFailed'),
      )
    } finally {
      setLoading(false)
    }
  }

  return {
    form,
    errors,
    serverError,
    successMessage,
    loading,
    documents,
    documentTypes: DOCUMENT_TYPES,
    updateField,
    updateDocument,
    addDocument,
    removeDocument,
    submit,
    cancel: () => navigate('/citizen/applications'),
  }
}
