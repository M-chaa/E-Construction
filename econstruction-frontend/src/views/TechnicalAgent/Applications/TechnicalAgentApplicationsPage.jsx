import { Link } from 'react-router-dom'
import { useTranslation } from 'react-i18next'
import { useTechnicalApplicationsViewModel } from '../../../viewmodels/useTechnicalApplicationsViewModel.js'
import './TechnicalAgentApplicationsPage.css'

function TechnicalAgentApplicationsPage() {
  const vm = useTechnicalApplicationsViewModel()
  const { t, i18n } = useTranslation()
  const language = i18n.resolvedLanguage || i18n.language

  return (
    <section className="technicalApplications">
      <div className="technicalApplications__header">
        <div>
          <span>{t('technicalAgent.applications.section')}</span>
          <h2>{t('technicalAgent.applications.title')}</h2>
          <p>{t('technicalAgent.applications.subtitle')}</p>
        </div>
      </div>

      <form className="technicalApplications__filters">
        <input
          value={vm.filters.reference}
          onChange={(event) => vm.updateFilter('reference', event.target.value)}
          placeholder={t('filters.reference')}
          className="ltr-content"
        />
        <input
          value={vm.filters.citizen}
          onChange={(event) => vm.updateFilter('citizen', event.target.value)}
          placeholder={t('filters.citizen')}
        />
        <input
          type="date"
          value={vm.filters.submissionDate}
          onChange={(event) => vm.updateFilter('submissionDate', event.target.value)}
        />
        <select value={vm.filters.status} onChange={(event) => vm.updateFilter('status', event.target.value)}>
          <option value="">{t('filters.allStatuses')}</option>
          <option value="SUBMITTED">{t('status.submitted')}</option>
          <option value="INCOMPLETE">{t('status.incomplete')}</option>
          <option value="VALIDATED">{t('status.technicallyApproved')}</option>
          <option value="APPROVED">{t('status.approved')}</option>
          <option value="COMPLETED">{t('status.completed')}</option>
        </select>
        <button type="button" onClick={vm.resetFilters}>
          {t('filters.reset')}
        </button>
      </form>

      {vm.serverError && <p className="technicalApplications__error">{vm.serverError}</p>}

      <div className="technicalApplications__card">
        {vm.loading ? (
          <p className="technicalApplications__state">{t('messages.loadingApplications')}</p>
        ) : vm.applications.length === 0 ? (
          <p className="technicalApplications__state">{t('technicalAgent.applications.empty')}</p>
        ) : (
          <div className="technicalApplications__tableWrap">
            <table>
              <thead>
                <tr>
                  <th>{t('table.reference')}</th>
                  <th>{t('table.citizen')}</th>
                  <th>{t('table.submissionDate')}</th>
                  <th>{t('table.status')}</th>
                  <th>{t('table.landAddress')}</th>
                  <th>{t('table.actions')}</th>
                </tr>
              </thead>
              <tbody>
                {vm.applications.map((application) => (
                  <tr key={application.id}>
                    <td><span className="ltr-content">{application.reference || `#${application.id}`}</span></td>
                    <td>{application.fullNameCitizen}</td>
                    <td>{vm.formatDate(application.createdAt, language)}</td>
                    <td>
                      <span className={vm.statusClasses[application.status] || 'mesApplicationsPage__badge--gris'}>
                        {t(vm.getStatusTranslationKey(application.status))}
                      </span>
                    </td>
                    <td>{application.landAddress}</td>
                    <td>
                      <Link to={`/technical-agent/applications/${application.id}`}>{t('table.viewDetails')}</Link>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      <div className="technicalApplications__pagination">
        <button type="button" disabled={!vm.hasPrevious} onClick={vm.previousPage}>
          {t('pagination.previous')}
        </button>
        <span>{t('pagination.page')} {vm.page + 1}{vm.totalPages ? ` / ${vm.totalPages}` : ''}</span>
        <button type="button" disabled={!vm.hasNext} onClick={vm.nextPage}>
          {t('pagination.next')}
        </button>
      </div>
    </section>
  )
}

export default TechnicalAgentApplicationsPage
