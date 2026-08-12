import { Outlet } from 'react-router-dom'
import Header from '../../components/Header/Header.jsx'
import Sidebar from '../../components/Sidebar/Sidebar.jsx'
import { useAuth } from '../../context/AuthContext.jsx'
import './CitizenLayout.css'

function CitizenLayout() {
  const { user, logout } = useAuth()

  return (
    <div className="citizenLayout">
      <Sidebar />
      <div className="citizenLayout__content">
        <Header user={user} onLogout={logout} titleKey="layout.citizenConsole" />
        <main className="citizenLayout__main">
          <Outlet />
        </main>
      </div>
    </div>
  )
}

export default CitizenLayout
