import { Link } from 'react-router-dom'
import { useTranslation } from 'react-i18next'
import { useMesApplicationsViewModel } from '../../../viewmodels/useMesApplicationsViewModel.js'
import './MesApplicationsPage.css'

function MesApplicationsPage() {
  const vm = useMesApplicationsViewModel()
  const { t, i18n } = useTranslation()
  const language = i18n.resolvedLanguage || i18n.language

  return (
    <section className="mesApplicationsPage">
      <div className="mesApplicationsPage__header">
        <div>
          <span>{t('citizenApplications.section')}</span>
          <h2>{t('citizenApplications.title')}</h2>
          <p>{t('citizenApplications.subtitle')}</p>
        </div>
        <Link to="/citizen/applications/new">{t('citizenApplications.newApplication')}</Link>
      </div>

      {vm.serverError && <p className="mesApplicationsPage__error">{vm.serverError}</p>}

      <div className="mesApplicationsPage__card">
        {vm.loading ? (
          <p className="mesApplicationsPage__state">{t('citizenApplications.loading')}</p>
        ) : vm.applications.length === 0 ? (
          <p className="mesApplicationsPage__state">{t('citizenApplications.empty')}</p>
        ) : (
          <div className="mesApplicationsPage__tableWrap">
            <table>
              <thead>
                <tr>
                  <th>{t('table.reference')}</th>
                  <th>{t('table.applicationType')}</th>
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
                    <td>{application.workType}</td>
                    <td>{vm.formatDate(application.createdAt, language)}</td>
                    <td>
                      <span className={vm.statusClasses[application.status] || 'mesApplicationsPage__badge--gris'}>
                        {t(vm.getStatusTranslationKey(application.status))}
                      </span>
                    </td>
                    <td>{application.landAddress}</td>
                    <td>
                      <Link to={`/citizen/applications/${application.id}`}>{t('table.viewDetails')}</Link>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </section>
  )
}

export default MesApplicationsPage
