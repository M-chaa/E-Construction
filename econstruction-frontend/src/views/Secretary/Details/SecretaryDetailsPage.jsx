import { Link } from 'react-router-dom'
import { useTranslation } from 'react-i18next'
import { useSecretaryApplicationDetailsViewModel } from '../../../viewmodels/useSecretaryApplicationDetailsViewModel.js'
import './SecretaryDetailsPage.css'

function SecretaryDetailsPage() {
  const vm = useSecretaryApplicationDetailsViewModel()
  const { t, i18n } = useTranslation()
  const language = i18n.resolvedLanguage || i18n.language

  if (vm.loading) {
    return <p className="secretaryDetails__state">{t('messages.loadingApplication')}</p>
  }

  if (!vm.application?.id && vm.serverError) {
    return <p className="secretaryDetails__error">{vm.serverError}</p>
  }

  return (
    <section className="secretaryDetails">
      <div className="secretaryDetails__header">
        <div>
          <span className={vm.statusClasses[vm.application.status] || 'mesApplicationsPage__badge--gris'}>
            {t(vm.getStatusTranslationKey(vm.application.status))}
          </span>
          <h2><span className="ltr-content">{vm.application.reference || `#${vm.application.id}`}</span></h2>
          <p>{vm.application.projectDescription}</p>
        </div>
        <Link to="/secretary/applications">{t('common.back')}</Link>
      </div>

      {vm.serverError && <p className="secretaryDetails__error">{vm.serverError}</p>}
      {vm.successMessage && <p className="secretaryDetails__success">{vm.successMessage}</p>}
      {vm.reportAlreadyGenerated && <p className="secretaryDetails__success">{t('messages.reportAlreadyGenerated')}</p>}

      <div className="secretaryDetails__grid">
        <article>
          <span>{t('table.citizen')}</span>
          <strong>{vm.application.fullNameCitizen}</strong>
        </article>
        <article>
          <span>{t('table.landAddress')}</span>
          <strong>{vm.application.landAddress}</strong>
        </article>
        <article>
          <span>{t('citizenApplication.form.landArea')}</span>
          <strong><span className="ltr-content">{vm.application.landArea} m²</span></strong>
        </article>
        <article>
          <span>{t('citizenApplication.form.workType')}</span>
          <strong>{vm.application.workType}</strong>
        </article>
        <article>
          <span>{t('table.submissionDate')}</span>
          <strong>{vm.formatDate(vm.application.createdAt, language)}</strong>
        </article>
      </div>

      <section className="secretaryDetails__actions">
        <button type="button" disabled={!vm.canApprove || vm.actionLoading} onClick={() => vm.setConfirmAction('approve')}>
          {t('secretary.details.approve')}
        </button>
        <button type="button" disabled={!vm.canReject || vm.actionLoading} onClick={() => vm.setShowRejectModal(true)}>
          {t('secretary.details.reject')}
        </button>
        <button type="button" disabled={!vm.canGenerateReport || vm.actionLoading} onClick={() => vm.setConfirmAction('generate')}>
          {vm.reportAlreadyGenerated ? t('messages.reportAlreadyGenerated') : t('secretary.details.generateReport')}
        </button>
        <button type="button" disabled={!vm.canDownloadReport || vm.actionLoading} onClick={vm.downloadReport}>
          {t('secretary.details.downloadReport')}
        </button>
      </section>

      <div className="secretaryDetails__columns">
        <section className="secretaryDetails__panel">
          <h3>{t('secretary.details.documentsTitle')}</h3>
          {vm.documents.length === 0 ? (
            <p>{t('secretary.details.noDocuments')}</p>
          ) : (
            vm.documents.map((document) => (
              <article className="secretaryDetails__note" key={document.id}>
                <strong className="ltr-content">{document.fileName}</strong>
                <span>{t(`documents.types.${document.type}`, { defaultValue: document.type })}</span>
              </article>
            ))
          )}
        </section>

        <section className="secretaryDetails__panel">
          <h3>{t('secretary.details.technicalCommentsTitle')}</h3>
          {vm.technicalComments.length === 0 ? (
            <p>{t('secretary.details.noTechnicalComments')}</p>
          ) : (
            vm.technicalComments.map((comment) => (
              <article className="secretaryDetails__note" key={comment.id}>
                <strong>{comment.authorName}</strong>
                <span>{vm.formatDate(comment.createdAt, language)}</span>
                <p>{comment.comment}</p>
                {comment.reason && <small>{t('secretary.details.reason')}: {comment.reason}</small>}
              </article>
            ))
          )}
        </section>
      </div>

      <section className="secretaryDetails__panel">
        <h3>{t('secretary.details.historyTitle')}</h3>
        {vm.history.length === 0 ? (
          <p>{t('secretary.details.noHistory')}</p>
        ) : (
          vm.history.map((item) => (
            <article className="secretaryDetails__note" key={item.id}>
              <strong>{item.action}</strong>
              <span>{vm.formatDate(item.createdAt, language)}</span>
              <p>
                {item.previousStatus ? t(vm.getStatusTranslationKey(item.previousStatus)) : '-'} → {t(vm.getStatusTranslationKey(item.newStatus))}
              </p>
              {item.comment && <small>{item.comment}</small>}
            </article>
          ))
        )}
      </section>

      {vm.confirmAction && (
        <div className="secretaryDetails__modal">
          <div>
            <h3>{t('secretary.details.confirmation')}</h3>
            <p>
              {vm.confirmAction === 'approve'
                ? t('secretary.details.confirmApprove')
                : t('secretary.details.confirmGenerate')}
            </p>
            <div>
              <button type="button" onClick={() => vm.setConfirmAction(null)}>
                {t('common.cancel')}
              </button>
              <button type="button" disabled={vm.actionLoading} onClick={vm.confirmAction === 'approve' ? vm.approve : vm.generateReport}>
                {vm.actionLoading ? t('common.processing') : t('common.confirm')}
              </button>
            </div>
          </div>
        </div>
      )}

      {vm.showRejectModal && (
        <div className="secretaryDetails__modal">
          <form onSubmit={vm.reject}>
            <h3>{t('secretary.details.rejectTitle')}</h3>
            <label>
              {t('secretary.details.reason')}
              <textarea value={vm.rejectReason} onChange={(event) => vm.setRejectReason(event.target.value)} />
            </label>
            <div>
              <button type="button" onClick={() => vm.setShowRejectModal(false)}>
                {t('common.cancel')}
              </button>
              <button type="submit">{t('secretary.details.reject')}</button>
            </div>
          </form>
        </div>
      )}
    </section>
  )
}

export default SecretaryDetailsPage
