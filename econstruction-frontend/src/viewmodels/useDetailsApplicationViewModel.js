import { useEffect, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { useParams } from 'react-router-dom'
import ApplicationModel from '../models/ApplicationModel.js'
import ApplicationService from '../services/ApplicationService.js'
import { formatDate, getStatusTranslationKey, statusLabels } from './useMesApplicationsViewModel.js'
import { formatLocalizedArea, getDocumentTypeTranslationKey } from '../utils/i18nFormatters.js'
import { normalizeLanguage } from '../utils/language.js'

export function useDetailsApplicationViewModel() {
  const { t, i18n } = useTranslation()
  const { id } = useParams()
  const [application, setApplication] = useState(() => ApplicationModel.empty())
  const [loading, setLoading] = useState(true)
  const [downloadLoading, setDownloadLoading] = useState(false)
  const [viewLoading, setViewLoading] = useState(false)
  const [serverError, setServerError] = useState('')

  useEffect(() => {
    let active = true
    ApplicationService.findApplication(id)
      .then((data) => {
        if (active) setApplication(data || ApplicationModel.empty())
      })
      .catch((error) => {
        if (active) {
          setServerError(
            error.response?.status === 500
              ? t('messages.serverRetry')
              : t('citizenApplicationDetails.loadError'),
          )
        }
      })
      .finally(() => {
        if (active) setLoading(false)
      })

    return () => {
      active = false
    }
  }, [id, t])

  const reportLanguage = normalizeLanguage(i18n.resolvedLanguage || i18n.language)

  const loadReportBlob = () => ApplicationService.getReport(id, reportLanguage)

  const viewReport = async () => {
    setServerError('')
    setViewLoading(true)
    try {
      const blob = await loadReportBlob()
      const url = URL.createObjectURL(blob)
      window.open(url, '_blank', 'noopener,noreferrer')
      window.setTimeout(() => URL.revokeObjectURL(url), 60000)
    } catch {
      setServerError(t('citizenApplicationDetails.viewReportError'))
    } finally {
      setViewLoading(false)
    }
  }

  const downloadReport = async () => {
    setServerError('')
    setDownloadLoading(true)
    try {
      const blob = await loadReportBlob()
      const url = URL.createObjectURL(blob)
      const link = window.document.createElement('a')
      link.href = url
      link.download = `${application.reference || `application-${id}`}-report-${reportLanguage.toUpperCase()}.pdf`
      link.click()
      URL.revokeObjectURL(url)
    } catch {
      setServerError(t('citizenApplicationDetails.downloadReportError'))
    } finally {
      setDownloadLoading(false)
    }
  }

  return {
    application,
    documents: Array.isArray(application?.documents) ? application.documents : [],
    loading,
    downloadLoading,
    viewLoading,
    serverError,
    canDownloadReport:
      application?.status === 'COMPLETED'
      && (Boolean(application?.report) || application?.reports?.length > 0),
    reportLanguage,
    viewReport,
    downloadReport,
    formatDate,
    formatLocalizedArea,
    getDocumentTypeTranslationKey,
    getStatusTranslationKey,
    statusLabels,
  }
}
