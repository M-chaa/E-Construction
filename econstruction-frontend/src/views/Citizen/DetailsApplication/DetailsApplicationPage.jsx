import { Link } from 'react-router-dom'
import { useTranslation } from 'react-i18next'
import { useDetailsApplicationViewModel } from '../../../viewmodels/useDetailsApplicationViewModel.js'
import './DetailsApplicationPage.css'

function DetailsApplicationPage() {
  const vm = useDetailsApplicationViewModel()
  const { t, i18n } = useTranslation()
  const language = i18n.resolvedLanguage || i18n.language

  if (vm.loading) {
    return <p className="detailsApplicationPage__state">{t('citizenApplicationDetails.loading')}</p>
  }

  if (vm.serverError) {
    return <p className="detailsApplicationPage__error">{vm.serverError}</p>
  }

  return (
    <section className="detailsApplicationPage">
      <div className="detailsApplicationPage__header">
        <div>
          <span>{t(vm.getStatusTranslationKey(vm.application.status))}</span>
          <h2><span className="ltr-content">{vm.application.reference || `#${vm.application.id}`}</span></h2>
          <p>{vm.application.projectDescription}</p>
        </div>
        <Link to="/citizen/applications">{t('citizenApplicationDetails.back')}</Link>
      </div>

      <div className="detailsApplicationPage__grid">
        <article>
          <span>{t('citizenApplicationDetails.landAddress')}</span>
          <strong>{vm.application.landAddress}</strong>
        </article>
        <article>
          <span>{t('citizenApplicationDetails.landArea')}</span>
          <strong><span className="ltr-content">{vm.formatLocalizedArea(vm.application.landArea, language)}</span></strong>
        </article>
        <article>
          <span>{t('citizenApplicationDetails.workType')}</span>
          <strong>{vm.application.workType}</strong>
        </article>
        <article>
          <span>{t('citizenApplicationDetails.createdAt')}</span>
          <strong>{vm.formatDate(vm.application.createdAt, language)}</strong>
        </article>
        <article>
          <span>{t('citizenApplicationDetails.lastUpdated')}</span>
          <strong>{vm.formatDate(vm.application.updatedAt, language)}</strong>
        </article>
      </div>

      {vm.canDownloadReport && (
        <div className="detailsApplicationPage__report">
          <div>
            <h3>{t('citizenApplicationDetails.reportTitle')}</h3>
            <p>{t('citizenApplicationDetails.reportDescription')}</p>
          </div>
          <div className="detailsApplicationPage__reportActions">
            <button
              type="button"
              className="detailsApplicationPage__reportButton--secondary"
              disabled={vm.viewLoading || vm.downloadLoading}
              onClick={vm.viewReport}
            >
              {vm.viewLoading ? t('citizenApplicationDetails.viewingReport') : t('citizenApplicationDetails.viewReport')}
            </button>
            <button type="button" disabled={vm.downloadLoading || vm.viewLoading} onClick={vm.downloadReport}>
              {vm.downloadLoading ? t('citizenApplicationDetails.downloadingReport') : t('citizenApplicationDetails.downloadReport')}
            </button>
          </div>
        </div>
      )}

      <div className="detailsApplicationPage__documents">
        <h3>{t('citizenApplicationDetails.associatedDocuments')}</h3>
        {vm.documents.length === 0 ? (
          <p>{t('citizenApplicationDetails.noDocuments')}</p>
        ) : (
          vm.documents.map((document) => (
            <article key={document.id || document.fileName}>
              <strong className="ltr-content">{document.fileName}</strong>
              <span>{t(vm.getDocumentTypeTranslationKey(document.type))}</span>
            </article>
          ))
        )}
      </div>
    </section>
  )
}

export default DetailsApplicationPage
