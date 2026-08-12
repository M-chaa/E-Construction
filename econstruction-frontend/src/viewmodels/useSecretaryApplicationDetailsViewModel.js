import { useEffect, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { useParams } from 'react-router-dom'
import SecretaryService from '../services/SecretaryService.js'
import { formatDate, getStatusTranslationKey, statusClasses, statusLabels } from './useMesApplicationsViewModel.js'
import { normalizeLanguage } from '../utils/language.js'

export function useSecretaryApplicationDetailsViewModel() {
  const { t, i18n } = useTranslation()
  const { id } = useParams()
  const [details, setDetails] = useState(null)
  const [rejectReason, setRejectReason] = useState('')
  const [showRejectModal, setShowRejectModal] = useState(false)
  const [confirmAction, setConfirmAction] = useState(null)
  const [loading, setLoading] = useState(true)
  const [actionLoading, setActionLoading] = useState(false)
  const [serverError, setServerError] = useState('')
  const [successMessage, setSuccessMessage] = useState('')

  const load = async () => {
    setLoading(true)
    setServerError('')
    try {
      setDetails(await SecretaryService.findApplication(id))
    } catch {
      setServerError(t('messages.loadApplicationFailed'))
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    load()
  }, [id])

  const application = details?.application || {}
  const documents = Array.isArray(application?.documents) ? application.documents : []
  const technicalComments = Array.isArray(details?.technicalComments) ? details.technicalComments : []
  const history = Array.isArray(details?.history) ? details.history : []
  const canApprove = application.status === 'VALIDATED'
  const reportAlreadyGenerated = Boolean(application.report) || application.reports?.length >= 2
  const canGenerateReport = application.status === 'APPROVED' && !reportAlreadyGenerated && !actionLoading
  const canDownloadReport = Boolean(application.report) || application.reports?.length > 0
  const canReject = !['REJECTED', 'COMPLETED'].includes(application.status)

  const runAction = async (action, success) => {
    setActionLoading(true)
    setServerError('')
    setSuccessMessage('')
    try {
      await action()
      setSuccessMessage(success)
      setConfirmAction(null)
      setShowRejectModal(false)
      await load()
    } catch (error) {
      setServerError(error.response?.data?.message || t('messages.secretaryActionFailed'))
    } finally {
      setActionLoading(false)
    }
  }

  const approve = () => {
    runAction(() => SecretaryService.approve(id), t('messages.applicationApprovedSuccess'))
  }

  const reject = (event) => {
    event.preventDefault()
    if (!rejectReason.trim()) {
      setServerError(t('messages.rejectReasonRequired'))
      return
    }
    runAction(() => SecretaryService.reject(id, rejectReason.trim()), t('messages.applicationRejectedSuccess')).then(() =>
      setRejectReason(''),
    )
  }

  const generateReport = () => {
    if (actionLoading || reportAlreadyGenerated) return
    runAction(() => SecretaryService.generateReport(id), t('messages.reportGeneratedSuccess'))
  }

  const downloadReport = async () => {
    setServerError('')
    try {
      const language = normalizeLanguage(i18n.resolvedLanguage || i18n.language)
      const blob = await SecretaryService.downloadReport(id, language)
      const url = URL.createObjectURL(blob)
      const link = window.document.createElement('a')
      link.href = url
      link.download = `${application.reference || `application-${id}`}-report-${language.toUpperCase()}.pdf`
      link.click()
      URL.revokeObjectURL(url)
    } catch {
      setServerError(t('messages.downloadReportFailed'))
    }
  }

  return {
    application,
    documents,
    technicalComments,
    history,
    rejectReason,
    showRejectModal,
    confirmAction,
    loading,
    actionLoading,
    serverError,
    successMessage,
    canApprove,
    canGenerateReport,
    canDownloadReport,
    canReject,
    reportAlreadyGenerated,
    setRejectReason,
    setShowRejectModal,
    setConfirmAction,
    approve,
    reject,
    generateReport,
    downloadReport,
    formatDate,
    getStatusTranslationKey,
    statusLabels,
    statusClasses,
  }
}
