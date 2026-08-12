import { Outlet } from 'react-router-dom'
import Header from '../../components/Header/Header.jsx'
import Sidebar from '../../components/Sidebar/Sidebar.jsx'
import { useAuth } from '../../context/AuthContext.jsx'
import '../Citizen/CitizenLayout.css'

function TechnicalAgentLayout() {
  const { user, logout } = useAuth()

  return (
    <div className="citizenLayout">
      <Sidebar variant="technicalAgent" />
      <div className="citizenLayout__content">
        <Header user={user} onLogout={logout} titleKey="layout.technicalAgentConsole" />
        <main className="citizenLayout__main">
          <Outlet />
        </main>
      </div>
    </div>
  )
}

export default TechnicalAgentLayout
