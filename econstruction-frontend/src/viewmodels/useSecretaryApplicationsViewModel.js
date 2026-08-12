import { useEffect, useMemo, useState } from 'react'
import { useTranslation } from 'react-i18next'
import SecretaryService from '../services/SecretaryService.js'
import { formatDate, getStatusTranslationKey, statusClasses, statusLabels } from './useMesApplicationsViewModel.js'

export function useSecretaryApplicationsViewModel() {
  const { t } = useTranslation()
  const [page, setPage] = useState(0)
  const [applications, setApplications] = useState([])
  const [totalPages, setTotalPages] = useState(0)
  const [loading, setLoading] = useState(true)
  const [serverError, setServerError] = useState('')

  const query = useMemo(() => ({ page, size: 10 }), [page])

  useEffect(() => {
    let active = true
    setLoading(true)
    setServerError('')
    SecretaryService.listApplications(query)
      .then((data) => {
        if (!active) return
        setApplications(data.content)
        setTotalPages(data.totalPages)
      })
      .catch(() => {
        if (active) setServerError(t('messages.loadSecretaryApplicationsFailed'))
      })
      .finally(() => {
        if (active) setLoading(false)
      })

    return () => {
      active = false
    }
  }, [query])

  return {
    applications,
    loading,
    serverError,
    page,
    totalPages,
    hasPrevious: page > 0,
    hasNext: totalPages > 0 && page < totalPages - 1,
    nextPage: () => setPage((current) => current + 1),
    previousPage: () => setPage((current) => Math.max(0, current - 1)),
    formatDate,
    getStatusTranslationKey,
    statusLabels,
    statusClasses,
  }
}
