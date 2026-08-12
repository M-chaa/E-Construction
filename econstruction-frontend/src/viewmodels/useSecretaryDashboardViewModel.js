import { useEffect, useMemo, useState } from 'react'
import SecretaryService from '../services/SecretaryService.js'

export function useSecretaryDashboardViewModel() {
  const [applications, setApplications] = useState([])
  const [loading, setLoading] = useState(true)
  const [serverError, setServerError] = useState('')

  useEffect(() => {
    let active = true
    SecretaryService.listApplications({ size: 100 })
      .then((data) => {
        if (active) setApplications(data.content)
      })
      .catch(() => {
        if (active) setServerError('Impossible de charger le dashboard secretary.')
      })
      .finally(() => {
        if (active) setLoading(false)
      })

    return () => {
      active = false
    }
  }, [])

  const stats = useMemo(() => {
    const total = applications.length
    const ready = applications.filter((application) => application.status === 'VALIDATED').length
    const approved = applications.filter((application) => application.status === 'APPROVED').length
    const completed = applications.filter((application) => application.status === 'COMPLETED').length
    return { total, ready, approved, completed }
  }, [applications])

  return { applications: applications.slice(0, 5), loading, serverError, stats }
}
