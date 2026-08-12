import { useEffect, useMemo, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { useParams } from 'react-router-dom'
import ApplicationService from '../services/ApplicationService.js'
import { formatDate, getStatusTranslationKey, statusClasses, statusLabels } from './useMesApplicationsViewModel.js'

export function useTechnicalApplicationDetailsViewModel() {
  const { t } = useTranslation()
  const { id } = useParams()
  const [details, setDetails] = useState(null)
  const [comment, setComment] = useState('')
  const [additionalDocuments, setAdditionalDocuments] = useState('')
  const [reason, setReason] = useState('')
  const [additionalComment, setAdditionalComment] = useState('')
  const [loading, setLoading] = useState(true)
  const [actionLoading, setActionLoading] = useState(false)
  const [serverError, setServerError] = useState('')
  const [successMessage, setSuccessMessage] = useState('')

  const load = async () => {
    setLoading(true)
    setServerError('')
    try {
      const data = await ApplicationService.findTechnicalApplication(id)
      setDetails(data)
    } catch {
      setServerError(t('messages.loadTechnicalFileFailed'))
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    load()
  }, [id])

  const application = details?.application || {}
  const documents = Array.isArray(application?.documents) ? application.documents : []
  const history = Array.isArray(details?.history) ? details.history : []
  const comments = Array.isArray(details?.comments) ? details.comments : []

  const canAct = useMemo(
    () => !['APPROVED', 'COMPLETED'].includes(application?.status),
    [application?.status],
  )

  const runAction = async (action, success) => {
    setActionLoading(true)
    setServerError('')
    setSuccessMessage('')
    try {
      await action()
      setSuccessMessage(success)
      await load()
    } catch (error) {
      setServerError(error.response?.data?.message || t('messages.technicalActionFailed'))
    } finally {
      setActionLoading(false)
    }
  }

  const submitComment = (event) => {
    event.preventDefault()
    if (!comment.trim()) {
      setServerError(t('messages.commentRequired'))
      return
    }
    runAction(
      () => ApplicationService.addTechnicalComment(id, comment.trim()),
      t('messages.technicalCommentSuccess'),
    ).then(() => setComment(''))
  }

  const requestDocuments = (event) => {
    event.preventDefault()
    const documentsRequested = additionalDocuments
      .split('\n')
      .map((item) => item.trim())
      .filter(Boolean)

    if (!documentsRequested.length || !reason.trim()) {
      setServerError(t('messages.additionalDocumentsRequired'))
      return
    }

    runAction(
      () =>
        ApplicationService.requestAdditionalDocuments(id, {
          documents: documentsRequested,
          reason: reason.trim(),
          comment: additionalComment.trim(),
        }),
      t('messages.additionalDocumentsSuccess'),
    ).then(() => {
      setAdditionalDocuments('')
      setReason('')
      setAdditionalComment('')
    })
  }

  const validateDocuments = () => {
    runAction(
      () => ApplicationService.validateTechnicalDocuments(id),
      t('messages.documentsValidatedSuccess'),
    )
  }

  const downloadDocument = async (document) => {
    setServerError('')
    try {
      const blob = await ApplicationService.downloadTechnicalDocument(document.id)
      const url = URL.createObjectURL(blob)
      const link = window.document.createElement('a')
      link.href = url
      link.download = document.fileName || `document-${document.id}`
      link.click()
      URL.revokeObjectURL(url)
    } catch {
      setServerError(t('messages.downloadDocumentFailed'))
    }
  }

  const previewDocument = async (document) => {
    setServerError('')
    try {
      const blob = await ApplicationService.downloadTechnicalDocument(document.id)
      const url = URL.createObjectURL(blob)
      window.open(url, '_blank', 'noopener,noreferrer')
      setTimeout(() => URL.revokeObjectURL(url), 30000)
    } catch {
      setServerError(t('messages.previewDocumentFailed'))
    }
  }

  return {
    application,
    documents,
    history,
    comments,
    comment,
    additionalDocuments,
    reason,
    additionalComment,
    loading,
    actionLoading,
    serverError,
    successMessage,
    canAct,
    setComment,
    setAdditionalDocuments,
    setReason,
    setAdditionalComment,
    submitComment,
    requestDocuments,
    validateDocuments,
    downloadDocument,
    previewDocument,
    formatDate,
    getStatusTranslationKey,
    statusLabels,
    statusClasses,
  }
}
