import { Link } from 'react-router-dom'
import { useTranslation } from 'react-i18next'
import { useSecretaryApplicationsViewModel } from '../../../viewmodels/useSecretaryApplicationsViewModel.js'
import './SecretaryApplicationsPage.css'

function SecretaryApplicationsPage() {
  const vm = useSecretaryApplicationsViewModel()
  const { t, i18n } = useTranslation()
  const language = i18n.resolvedLanguage || i18n.language

  return (
    <section className="secretaryApplications">
      <div className="secretaryApplications__header">
        <div>
          <span>{t('secretary.applications.section')}</span>
          <h2>{t('secretary.applications.title')}</h2>
          <p>{t('secretary.applications.subtitle')}</p>
        </div>
      </div>

      {vm.serverError && <p className="secretaryApplications__error">{vm.serverError}</p>}

      <div className="secretaryApplications__card">
        {vm.loading ? (
          <p className="secretaryApplications__state">{t('messages.loadingApplications')}</p>
        ) : vm.applications.length === 0 ? (
          <p className="secretaryApplications__state">{t('secretary.applications.empty')}</p>
        ) : (
          <div className="secretaryApplications__tableWrap">
            <table>
              <thead>
                <tr>
                  <th>{t('table.reference')}</th>
                  <th>{t('table.citizen')}</th>
                  <th>{t('table.submissionDate')}</th>
                  <th>{t('table.status')}</th>
                  <th>{t('table.landAddress')}</th>
                  <th>{t('table.action')}</th>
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
                      <Link to={`/secretary/applications/${application.id}`}>{t('table.viewDetails')}</Link>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      <div className="secretaryApplications__pagination">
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

export default SecretaryApplicationsPage
