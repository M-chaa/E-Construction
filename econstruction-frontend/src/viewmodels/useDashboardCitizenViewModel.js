import { useEffect, useMemo, useState } from 'react'
import { useAuth } from '../context/AuthContext.jsx'
import ApplicationService from '../services/ApplicationService.js'

export function useDashboardCitizenViewModel() {
  const { user, logout } = useAuth()
  const [applications, setApplications] = useState([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    let active = true
    ApplicationService.listMyApplications()
      .then((data) => {
        if (active) setApplications(data)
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
    const soumises = applications.filter((application) => application.status === 'SUBMITTED').length
    const approuvees = applications.filter((application) => application.status === 'APPROVED').length
    return { total, soumises, approuvees }
  }, [applications])

  return { user, logout, loading, stats, applicationsRecentes: applications.slice(0, 4) }
}
