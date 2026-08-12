import { useEffect, useState } from 'react'
import { useTranslation } from 'react-i18next'
import {
  APPLICATION_STATUS_CLASSES,
  APPLICATION_STATUS_LABELS,
} from '../models/ApplicationModel.js'
import ApplicationService from '../services/ApplicationService.js'
import { formatLocalizedDateTime, getStatusTranslationKey } from '../utils/i18nFormatters.js'

export const formatDate = formatLocalizedDateTime

export const statusLabels = APPLICATION_STATUS_LABELS
export const statusClasses = APPLICATION_STATUS_CLASSES
export { getStatusTranslationKey }

export function useMesApplicationsViewModel() {
  const { t } = useTranslation()
  const [applications, setApplications] = useState([])
  const [loading, setLoading] = useState(true)
  const [serverError, setServerError] = useState('')

  useEffect(() => {
    let active = true
    ApplicationService.listMyApplications()
      .then((data) => {
        if (active) setApplications(data)
      })
      .catch((error) => {
        if (active) {
          setServerError(
            error.response?.status === 500
              ? t('messages.serverRetry')
              : t('citizenApplications.loadError'),
          )
        }
      })
      .finally(() => {
        if (active) setLoading(false)
      })

    return () => {
      active = false
    }
  }, [t])

  return { applications, loading, serverError, formatDate, getStatusTranslationKey, statusLabels, statusClasses }
}
