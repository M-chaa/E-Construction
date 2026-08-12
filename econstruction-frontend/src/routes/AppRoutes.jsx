import { Navigate, Route, Routes } from 'react-router-dom'
import ProtectedRoute from '../components/ProtectedRoute/ProtectedRoute.jsx'
import { useAuth } from '../context/AuthContext.jsx'
import CitizenLayout from '../views/Citizen/CitizenLayout.jsx'
import DashboardCitizenPage from '../views/Citizen/Dashboard/DashboardCitizenPage.jsx'
import DetailsApplicationPage from '../views/Citizen/DetailsApplication/DetailsApplicationPage.jsx'
import MesApplicationsPage from '../views/Citizen/MesApplications/MesApplicationsPage.jsx'
import NouvelleApplicationPage from '../views/Citizen/NouvelleApplication/NouvelleApplicationPage.jsx'
import HomePage from '../views/Home/HomePage.jsx'
import LoginPage from '../views/Login/LoginPage.jsx'
import RegisterPage from '../views/Register/RegisterPage.jsx'
import SecretaryApplicationsPage from '../views/Secretary/Applications/SecretaryApplicationsPage.jsx'
import SecretaryDashboardPage from '../views/Secretary/Dashboard/SecretaryDashboardPage.jsx'
import SecretaryDetailsPage from '../views/Secretary/Details/SecretaryDetailsPage.jsx'
import SecretaryLayout from '../views/Secretary/SecretaryLayout.jsx'
import TechnicalAgentLayout from '../views/TechnicalAgent/TechnicalAgentLayout.jsx'
import TechnicalAgentApplicationsPage from '../views/TechnicalAgent/Applications/TechnicalAgentApplicationsPage.jsx'
import TechnicalAgentDashboardPage from '../views/TechnicalAgent/Dashboard/TechnicalAgentDashboardPage.jsx'
import TechnicalAgentDetailsPage from '../views/TechnicalAgent/Details/TechnicalAgentDetailsPage.jsx'

function homePath(role) {
  if (role === 'TECHNICAL_AGENT') return '/technical-agent/dashboard'
  if (role === 'SECRETARY') return '/secretary/dashboard'
  return '/citizen/dashboard'
}

function AppRoutes() {
  const { isAuthenticated, role } = useAuth()

  return (
    <Routes>
      <Route path="/" element={isAuthenticated ? <Navigate to={homePath(role)} replace /> : <HomePage />} />
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />
      <Route element={<ProtectedRoute allowedRoles={['CITIZEN']} />}>
        <Route element={<CitizenLayout />}>
          <Route path="/citizen/dashboard" element={<DashboardCitizenPage />} />
          <Route path="/citizen/applications/new" element={<NouvelleApplicationPage />} />
          <Route path="/citizen/applications" element={<MesApplicationsPage />} />
          <Route path="/citizen/applications/:id" element={<DetailsApplicationPage />} />
        </Route>
      </Route>
      <Route element={<ProtectedRoute allowedRoles={['TECHNICAL_AGENT']} />}>
        <Route element={<TechnicalAgentLayout />}>
          <Route path="/technical-agent/dashboard" element={<TechnicalAgentDashboardPage />} />
          <Route path="/technical-agent/applications" element={<TechnicalAgentApplicationsPage />} />
          <Route path="/technical-agent/applications/:id" element={<TechnicalAgentDetailsPage />} />
        </Route>
      </Route>
      <Route element={<ProtectedRoute allowedRoles={['SECRETARY']} />}>
        <Route element={<SecretaryLayout />}>
          <Route path="/secretary/dashboard" element={<SecretaryDashboardPage />} />
          <Route path="/secretary/applications" element={<SecretaryApplicationsPage />} />
          <Route path="/secretary/applications/:id" element={<SecretaryDetailsPage />} />
        </Route>
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}

export default AppRoutes
