import { Navigate, Outlet, useLocation } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext.jsx'

function defaultPath(role) {
  if (role === 'TECHNICAL_AGENT') return '/technical-agent/dashboard'
  if (role === 'SECRETARY') return '/secretary/dashboard'
  return '/citizen/dashboard'
}

function ProtectedRoute({ allowedRoles }) {
  const { isAuthenticated, role } = useAuth()
  const location = useLocation()

  if (!isAuthenticated) {
    return <Navigate to="/login" replace state={{ from: location }} />
  }

  if (allowedRoles?.length && !allowedRoles.includes(role)) {
    return <Navigate to={defaultPath(role)} replace />
  }

  return <Outlet />
}

export default ProtectedRoute
