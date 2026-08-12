import { useTranslation } from 'react-i18next'
import LanguageSwitcher from '../LanguageSwitcher/LanguageSwitcher.jsx'
import './Header.css'

function Header({ user, onLogout, title, titleKey = 'layout.citizenConsole' }) {
  const { t } = useTranslation()

  return (
    <header className="appHeader">
      <div>
        <span>{t('layout.backendConnected')}</span>
        <h1>{title || t(titleKey)}</h1>
      </div>
      <div className="appHeader__profile">
        <div>
          <strong className="ltr-content">{user?.email}</strong>
          <small>{user?.role}</small>
        </div>
        <LanguageSwitcher />
        <button type="button" onClick={onLogout}>
          {t('common.logout')}
        </button>
      </div>
    </header>
  )
}

export default Header
