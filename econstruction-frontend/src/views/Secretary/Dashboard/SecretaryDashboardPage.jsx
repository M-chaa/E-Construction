import { Link } from 'react-router-dom'
import { useTranslation } from 'react-i18next'
import StatCard from '../../../components/StatCard/StatCard.jsx'
import { useSecretaryDashboardViewModel } from '../../../viewmodels/useSecretaryDashboardViewModel.js'
import './SecretaryDashboardPage.css'

function SecretaryDashboardPage() {
  const vm = useSecretaryDashboardViewModel()
  const { t } = useTranslation()

  return (
    <section className="secretaryDashboard">
      <div className="secretaryDashboard__hero">
        <div>
          <span>{t('dashboard.secretary.eyebrow')}</span>
          <h2>{t('dashboard.secretary.title')}</h2>
          <p>{t('dashboard.secretary.description')}</p>
        </div>
        <Link to="/secretary/applications">{t('dashboard.secretary.applications')}</Link>
      </div>

      {vm.serverError && <p className="secretaryDashboard__error">{vm.serverError}</p>}

      <div className="secretaryDashboard__stats">
        <StatCard label={t('dashboard.secretary.ready')} value={vm.loading ? '...' : vm.stats.ready} hint={t('dashboard.secretary.readyHint')} />
        <StatCard label={t('dashboard.secretary.total')} value={vm.loading ? '...' : vm.stats.total} hint={t('dashboard.secretary.totalHint')} />
        <StatCard label={t('dashboard.secretary.approved')} value={vm.loading ? '...' : vm.stats.approved} hint={t('dashboard.secretary.approvedHint')} />
        <StatCard label={t('dashboard.secretary.completed')} value={vm.loading ? '...' : vm.stats.completed} hint={t('dashboard.secretary.completedHint')} />
      </div>
    </section>
  )
}

export default SecretaryDashboardPage
