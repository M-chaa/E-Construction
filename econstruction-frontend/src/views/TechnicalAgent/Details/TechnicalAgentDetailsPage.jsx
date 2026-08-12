import { Link } from 'react-router-dom'
import { useTranslation } from 'react-i18next'
import { useTechnicalApplicationDetailsViewModel } from '../../../viewmodels/useTechnicalApplicationDetailsViewModel.js'
import './TechnicalAgentDetailsPage.css'

function TechnicalAgentDetailsPage() {
  const vm = useTechnicalApplicationDetailsViewModel()
  const { t, i18n } = useTranslation()
  const language = i18n.resolvedLanguage || i18n.language

  if (vm.loading) {
    return <p className="technicalDetails__state">{t('messages.loadingTechnicalFile')}</p>
  }

  if (!vm.application?.id && vm.serverError) {
    return <p className="technicalDetails__error">{vm.serverError}</p>
  }

  return (
    <section className="technicalDetails">
      <div className="technicalDetails__header">
        <div>
          <span className={vm.statusClasses[vm.application.status] || 'mesApplicationsPage__badge--gris'}>
            {t(vm.getStatusTranslationKey(vm.application.status))}
          </span>
          <h2><span className="ltr-content">{vm.application.reference || `#${vm.application.id}`}</span></h2>
          <p>{vm.application.projectDescription}</p>
        </div>
        <Link to="/technical-agent/applications">{t('common.back')}</Link>
      </div>

      {vm.serverError && <p className="technicalDetails__error">{vm.serverError}</p>}
      {vm.successMessage && <p className="technicalDetails__success">{vm.successMessage}</p>}

      <div className="technicalDetails__grid">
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

      <div className="technicalDetails__columns">
        <section className="technicalDetails__panel">
          <h3>{t('technicalAgent.details.documentsTitle')}</h3>
          {vm.documents.length === 0 ? (
            <p>{t('technicalAgent.details.noDocuments')}</p>
          ) : (
            vm.documents.map((document) => (
              <article className="technicalDetails__document" key={document.id}>
                <div>
                  <strong className="ltr-content">{document.fileName}</strong>
                  <span>{t(`documents.types.${document.type}`, { defaultValue: document.type })}</span>
                </div>
                <div>
                  <button type="button" onClick={() => vm.previewDocument(document)}>
                    {t('technicalAgent.details.preview')}
                  </button>
                  <button type="button" onClick={() => vm.downloadDocument(document)}>
                    {t('common.download')}
                  </button>
                </div>
              </article>
            ))
          )}
        </section>

        <section className="technicalDetails__panel">
          <h3>{t('technicalAgent.details.actionsTitle')}</h3>
          <button type="button" disabled={!vm.canAct || vm.actionLoading} onClick={vm.validateDocuments}>
            {t('technicalAgent.details.validateDocuments')}
          </button>

          <form onSubmit={vm.requestDocuments}>
            <label>
              {t('technicalAgent.details.requestedDocuments')}
              <textarea
                value={vm.additionalDocuments}
                onChange={(event) => vm.setAdditionalDocuments(event.target.value)}
                placeholder={t('technicalAgent.details.requestedDocumentsPlaceholder')}
              />
            </label>
            <label>
              {t('technicalAgent.details.reason')}
              <input value={vm.reason} onChange={(event) => vm.setReason(event.target.value)} />
            </label>
            <label>
              {t('technicalAgent.details.comment')}
              <textarea value={vm.additionalComment} onChange={(event) => vm.setAdditionalComment(event.target.value)} />
            </label>
            <button type="submit" disabled={!vm.canAct || vm.actionLoading}>
              {t('technicalAgent.details.requestAdditionalDocuments')}
            </button>
          </form>
        </section>
      </div>

      <div className="technicalDetails__columns">
        <section className="technicalDetails__panel">
          <h3>{t('technicalAgent.details.commentsTitle')}</h3>
          <form onSubmit={vm.submitComment}>
            <textarea value={vm.comment} onChange={(event) => vm.setComment(event.target.value)} />
            <button type="submit" disabled={!vm.canAct || vm.actionLoading}>
              {t('technicalAgent.details.addComment')}
            </button>
          </form>
          {vm.comments.length === 0 ? (
            <p>{t('technicalAgent.details.noComments')}</p>
          ) : (
            vm.comments.map((comment) => (
              <article className="technicalDetails__note" key={comment.id}>
                <strong>{comment.authorName}</strong>
                <span>{vm.formatDate(comment.createdAt, language)}</span>
                <p>{comment.comment}</p>
                {comment.reason && <small>{t('technicalAgent.details.reason')}: {comment.reason}</small>}
              </article>
            ))
          )}
        </section>

        <section className="technicalDetails__panel">
          <h3>{t('technicalAgent.details.historyTitle')}</h3>
          {vm.history.length === 0 ? (
            <p>{t('technicalAgent.details.noHistory')}</p>
          ) : (
            vm.history.map((item) => (
              <article className="technicalDetails__note" key={item.id}>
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
      </div>
    </section>
  )
}

export default TechnicalAgentDetailsPage
