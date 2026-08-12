import { NavLink } from 'react-router-dom'
import { useTranslation } from 'react-i18next'
import './Sidebar.css'

const menus = {
  citizen: [
    { to: '/citizen/dashboard', labelKey: 'navigation.dashboard' },
    { to: '/citizen/applications/new', labelKey: 'navigation.newApplication' },
    { to: '/citizen/applications', labelKey: 'navigation.myApplications' },
    { labelKey: 'common.documents' },
    { labelKey: 'common.reports' },
    { labelKey: 'common.profile' },
  ],
  technicalAgent: [
    { to: '/technical-agent/dashboard', labelKey: 'navigation.dashboard' },
    { to: '/technical-agent/applications', labelKey: 'navigation.applications' },
    { labelKey: 'common.documents' },
    { labelKey: 'common.reports' },
    { labelKey: 'common.profile' },
  ],
  secretary: [
    { to: '/secretary/dashboard', labelKey: 'navigation.dashboard' },
    { to: '/secretary/applications', labelKey: 'navigation.applications' },
    { to: '/secretary/reports', labelKey: 'common.reports' },
    { labelKey: 'common.profile' },
  ],
}

function Sidebar({ variant = 'citizen' }) {
  const { t } = useTranslation()
  const links = menus[variant] || menus.citizen

  return (
    <aside className="sidebar">
      <div className="sidebar__brand">
        <span>EC</span>
        <div>
          <strong>{t('common.applicationName')}</strong>
          <small>{t('layout.buildingPermit')}</small>
        </div>
      </div>

      <nav className="sidebar__nav">
        {links.map((item) =>
          item.to ? (
            <NavLink key={item.labelKey} to={item.to}>
              {t(item.labelKey)}
            </NavLink>
          ) : (
            <span key={item.labelKey}>{t(item.labelKey)}</span>
          ),
        )}
      </nav>
    </aside>
  )
}

export default Sidebar
