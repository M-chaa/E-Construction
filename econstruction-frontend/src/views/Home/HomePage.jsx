import { Link } from 'react-router-dom'
import { useTranslation } from 'react-i18next'
import LanguageSwitcher from '../../components/LanguageSwitcher/LanguageSwitcher.jsx'
import './HomePage.css'

function HomePage() {
  const { t } = useTranslation()

  return (
    <main className="homePage">
      <div className="homePage__language">
        <LanguageSwitcher />
      </div>
      <section className="homePage__hero">
        <div className="homePage__content">
          <span>{t('home.eyebrow')}</span>
          <h1>{t('common.applicationName')}</h1>
          <p>
            {t('home.description')}
          </p>
          <div className="homePage__actions">
            <Link to="/login">{t('home.login')}</Link>
            <Link to="/register">{t('home.register')}</Link>
          </div>
        </div>
      </section>
    </main>
  )
}

export default HomePage
