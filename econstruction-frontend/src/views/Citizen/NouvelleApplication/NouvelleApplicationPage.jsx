import { useTranslation } from 'react-i18next'
import { useNouvelleApplicationViewModel } from '../../../viewmodels/useNouvelleApplicationViewModel.js'
import './NouvelleApplicationPage.css'

function NouvelleApplicationPage() {
  const vm = useNouvelleApplicationViewModel()
  const { t } = useTranslation()

  return (
    <section className="applicationFormPage">
      <div className="applicationFormPage__header">
        <span>{t('citizenApplication.new.section')}</span>
        <h2>{t('citizenApplication.new.title')}</h2>
        <p>{t('citizenApplication.new.subtitle')}</p>
      </div>

      <form className="applicationFormPage__form" onSubmit={vm.submit} noValidate>
        <label className="applicationFormPage__full">
          <span>{t('citizenApplication.form.projectDescription')}</span>
          <textarea
            value={vm.form.projectDescription}
            placeholder={t('citizenApplication.form.projectDescriptionPlaceholder')}
            aria-invalid={Boolean(vm.errors.projectDescription)}
            onChange={(event) => vm.updateField('projectDescription', event.target.value)}
          />
          {vm.errors.projectDescription && <small>{vm.errors.projectDescription}</small>}
        </label>
        <label className="applicationFormPage__full">
          <span>{t('citizenApplication.form.landAddress')}</span>
          <input
            value={vm.form.landAddress}
            placeholder={t('citizenApplication.form.landAddressPlaceholder')}
            aria-invalid={Boolean(vm.errors.landAddress)}
            onChange={(event) => vm.updateField('landAddress', event.target.value)}
          />
          {vm.errors.landAddress && <small>{vm.errors.landAddress}</small>}
        </label>
        <label>
          <span>{t('citizenApplication.form.landArea')}</span>
          <input
            type="number"
            step="0.01"
            value={vm.form.landArea}
            placeholder={t('citizenApplication.form.landAreaPlaceholder')}
            aria-invalid={Boolean(vm.errors.landArea)}
            onChange={(event) => vm.updateField('landArea', event.target.value)}
          />
          {vm.errors.landArea && <small>{vm.errors.landArea}</small>}
        </label>
        <label>
          <span>{t('citizenApplication.form.workType')}</span>
          <input
            value={vm.form.workType}
            placeholder={t('citizenApplication.form.workTypePlaceholder')}
            aria-invalid={Boolean(vm.errors.workType)}
            onChange={(event) => vm.updateField('workType', event.target.value)}
          />
          {vm.errors.workType && <small>{vm.errors.workType}</small>}
        </label>

        <section className="applicationFormPage__documents">
          <div className="applicationFormPage__documentsHeader">
            <div>
              <span>{t('citizenApplication.documents.requiredTitle')}</span>
              <p>{t('citizenApplication.documents.help')}</p>
            </div>
            <button type="button" onClick={vm.addDocument}>
              {t('citizenApplication.documents.upload')}
            </button>
          </div>

          <div className="applicationFormPage__documentRows">
            {vm.documents.map((document) => (
              <div className="applicationFormPage__documentRow" key={document.id}>
                <label>
                  <span>{t('citizenApplication.documents.type')}</span>
                  <select
                    value={document.type}
                    onChange={(event) => vm.updateDocument(document.id, 'type', event.target.value)}
                  >
                    <option value="">{t('citizenApplication.documents.selectType')}</option>
                    {vm.documentTypes.map((type) => (
                      <option key={type.value} value={type.value}>
                        {t(`documents.types.${type.value}`, { defaultValue: type.label })}
                      </option>
                    ))}
                  </select>
                </label>

                <label>
                  <span>{t('citizenApplication.documents.file')}</span>
                  <input
                    type="file"
                    accept=".pdf,.jpg,.jpeg,.png,application/pdf,image/jpeg,image/png"
                    onChange={(event) =>
                      vm.updateDocument(document.id, 'file', event.target.files?.[0] || null)
                    }
                  />
                </label>

                <div className="applicationFormPage__documentMeta">
                  <strong className="ltr-content">{document.file?.name || t('citizenApplication.documents.noFile')}</strong>
                  <span>{t(document.statusKey || 'citizenApplication.documents.pending')}</span>
                </div>

                <button type="button" onClick={() => vm.removeDocument(document.id)}>
                  {t('citizenApplication.documents.remove')}
                </button>
              </div>
            ))}
          </div>

          {vm.errors.documents && <small>{vm.errors.documents}</small>}
        </section>

        {vm.serverError && <p className="applicationFormPage__error">{vm.serverError}</p>}
        {vm.successMessage && <p className="applicationFormPage__success">{vm.successMessage}</p>}
        <div className="applicationFormPage__actions">
          <button type="button" onClick={vm.cancel}>
            {t('citizenApplication.form.cancel')}
          </button>
          <button type="submit" disabled={vm.loading}>
            {vm.loading ? t('citizenApplication.form.creating') : t('citizenApplication.form.submit')}
          </button>
        </div>
      </form>
    </section>
  )
}

export default NouvelleApplicationPage
