import { Link } from 'react-router-dom'
import { useTranslation } from 'react-i18next'
import StatCard from '../../../components/StatCard/StatCard.jsx'
import { useTechnicalAgentDashboardViewModel } from '../../../viewmodels/useTechnicalAgentDashboardViewModel.js'
import './TechnicalAgentDashboardPage.css'

function TechnicalAgentDashboardPage() {
  const vm = useTechnicalAgentDashboardViewModel()
  const { t } = useTranslation()

  return (
    <section className="technicalDashboard">
      <div className="technicalDashboard__hero">
        <div>
          <span>{t('dashboard.technicalAgent.eyebrow')}</span>
          <h2>{t('dashboard.technicalAgent.title')}</h2>
          <p>{t('dashboard.technicalAgent.description')}</p>
        </div>
        <Link to="/technical-agent/applications">{t('dashboard.technicalAgent.viewApplications')}</Link>
      </div>

      {vm.serverError && <p className="technicalDashboard__error">{vm.serverError}</p>}

      <div className="technicalDashboard__stats">
        <StatCard label={t('dashboard.technicalAgent.total')} value={vm.loading ? '...' : vm.stats.total} hint={t('dashboard.technicalAgent.totalHint')} />
        <StatCard label={t('dashboard.technicalAgent.submitted')} value={vm.loading ? '...' : vm.stats.submitted} hint={t('dashboard.technicalAgent.submittedHint')} />
        <StatCard label={t('dashboard.technicalAgent.incomplete')} value={vm.loading ? '...' : vm.stats.incomplete} hint={t('dashboard.technicalAgent.incompleteHint')} />
        <StatCard label={t('dashboard.technicalAgent.validated')} value={vm.loading ? '...' : vm.stats.validated} hint={t('dashboard.technicalAgent.validatedHint')} />
      </div>
    </section>
  )
}

export default TechnicalAgentDashboardPage
