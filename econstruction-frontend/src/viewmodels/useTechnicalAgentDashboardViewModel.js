import { useEffect, useMemo, useState } from 'react'
import ApplicationService from '../services/ApplicationService.js'

export function useTechnicalAgentDashboardViewModel() {
  const [applications, setApplications] = useState([])
  const [loading, setLoading] = useState(true)
  const [serverError, setServerError] = useState('')

  useEffect(() => {
    let active = true
    ApplicationService.listTechnicalApplications({ size: 100 })
      .then((data) => {
        if (active) setApplications(data.content)
      })
      .catch(() => {
        if (active) setServerError('Impossible de charger le tableau de bord technique.')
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
    const submitted = applications.filter((application) => application.status === 'SUBMITTED').length
    const incomplete = applications.filter((application) => application.status === 'INCOMPLETE').length
    const validated = applications.filter((application) => application.status === 'VALIDATED').length
    return { total, submitted, incomplete, validated }
  }, [applications])

  return { applications: applications.slice(0, 5), loading, serverError, stats }
}
