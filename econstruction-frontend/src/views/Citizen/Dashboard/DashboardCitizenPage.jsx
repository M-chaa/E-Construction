import { Link } from 'react-router-dom'
import { useTranslation } from 'react-i18next'
import StatCard from '../../../components/StatCard/StatCard.jsx'
import { useDashboardCitizenViewModel } from '../../../viewmodels/useDashboardCitizenViewModel.js'
import './DashboardCitizenPage.css'

function DashboardCitizenPage() {
  const vm = useDashboardCitizenViewModel()
  const { t } = useTranslation()

  return (
    <section className="dashboardCitizen">
      <div className="dashboardCitizen__hero">
        <div>
          <span>{t('dashboard.citizen.eyebrow')}</span>
          <h2>{t('dashboard.citizen.title')}</h2>
          <p>{t('dashboard.citizen.description')}</p>
        </div>
        <Link to="/citizen/applications/new">{t('dashboard.citizen.newApplication')}</Link>
      </div>

      <div className="dashboardCitizen__stats">
        <StatCard label={t('dashboard.citizen.total')} value={vm.loading ? '...' : vm.stats.total} hint={t('dashboard.citizen.totalHint')} />
        <StatCard label={t('dashboard.citizen.submitted')} value={vm.loading ? '...' : vm.stats.soumises} hint={t('dashboard.citizen.submittedHint')} />
        <StatCard label={t('dashboard.citizen.approved')} value={vm.loading ? '...' : vm.stats.approuvees} hint={t('dashboard.citizen.approvedHint')} />
      </div>
    </section>
  )
}

export default DashboardCitizenPage
