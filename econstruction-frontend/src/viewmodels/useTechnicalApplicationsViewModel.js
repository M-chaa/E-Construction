import { useEffect, useMemo, useState } from 'react'
import { useTranslation } from 'react-i18next'
import ApplicationService from '../services/ApplicationService.js'
import { formatDate, getStatusTranslationKey, statusClasses, statusLabels } from './useMesApplicationsViewModel.js'

const initialFilters = {
  reference: '',
  citizen: '',
  submissionDate: '',
  status: '',
}

export function useTechnicalApplicationsViewModel() {
  const { t } = useTranslation()
  const [filters, setFilters] = useState(initialFilters)
  const [page, setPage] = useState(0)
  const [applications, setApplications] = useState([])
  const [totalPages, setTotalPages] = useState(0)
  const [loading, setLoading] = useState(true)
  const [serverError, setServerError] = useState('')

  const query = useMemo(() => ({ ...filters, page, size: 10 }), [filters, page])

  useEffect(() => {
    let active = true
    setLoading(true)
    setServerError('')
    ApplicationService.listTechnicalApplications(query)
      .then((data) => {
        if (!active) return
        setApplications(data.content)
        setTotalPages(data.totalPages)
      })
      .catch(() => {
        if (active) setServerError(t('messages.loadTechnicalApplicationsFailed'))
      })
      .finally(() => {
        if (active) setLoading(false)
      })

    return () => {
      active = false
    }
  }, [query])

  const updateFilter = (field, value) => {
    setFilters((current) => ({ ...current, [field]: value }))
    setPage(0)
  }

  const resetFilters = () => {
    setFilters(initialFilters)
    setPage(0)
  }

  return {
    filters,
    applications,
    loading,
    serverError,
    page,
    totalPages,
    hasPrevious: page > 0,
    hasNext: totalPages > 0 && page < totalPages - 1,
    updateFilter,
    resetFilters,
    nextPage: () => setPage((current) => current + 1),
    previousPage: () => setPage((current) => Math.max(0, current - 1)),
    formatDate,
    getStatusTranslationKey,
    statusLabels,
    statusClasses,
  }
}
