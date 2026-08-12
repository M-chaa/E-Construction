import { Link, Navigate } from 'react-router-dom'
import { useTranslation } from 'react-i18next'
import LanguageSwitcher from '../../components/LanguageSwitcher/LanguageSwitcher.jsx'
import { REGISTER_FIELDS } from '../../models/RegisterModel.js'
import { useRegisterViewModel } from '../../viewmodels/useRegisterViewModel.js'
import '../Login/LoginPage.css'
import './RegisterPage.css'

function RegisterPage() {
  const vm = useRegisterViewModel()
  const { t } = useTranslation()

  if (vm.isAuthenticated) {
    return <Navigate to="/citizen/dashboard" replace />
  }

  return (
    <main className="authPage">
      <div className="authPage__language">
        <LanguageSwitcher />
      </div>
      <section className="authPage__hero" aria-label="Chantier de construction">
        <div>
          <span>{t('auth.registerEyebrow')}</span>
          <h1>{t('auth.registerTitle')}</h1>
          <p>{t('auth.registerDescription')}</p>
        </div>
      </section>
      <section className="authPage__panel">
        <form className="authPage__card registerForm" onSubmit={vm.submit} noValidate>
          <div className="authPage__header">
            <span>{t('common.applicationName')}</span>
            <h2>{t('auth.register')}</h2>
          </div>
          {REGISTER_FIELDS.map((field) => (
            <label key={field.name}>
              <span>{t(`register.fields.${field.name}`, { defaultValue: field.label })}</span>
              <input
                type={field.type}
                required={field.required}
                value={vm.form[field.name]}
                aria-invalid={Boolean(vm.errors[field.name])}
                onChange={(event) => vm.updateField(field.name, event.target.value)}
              />
              {vm.errors[field.name] && <small>{vm.errors[field.name]}</small>}
            </label>
          ))}
          <label>
            <span>{t('auth.municipality')}</span>
            <select
              value={vm.form.municipality}
              aria-invalid={Boolean(vm.errors.municipality)}
              onChange={(event) => vm.updateField('municipality', event.target.value)}
            >
              <option value="">{t('auth.chooseMunicipality')}</option>
              {vm.municipalities.map((municipality) => (
                <option key={municipality.value} value={municipality.value}>
                  {t(`municipality.${municipality.value}`, { defaultValue: municipality.label })}
                </option>
              ))}
            </select>
            {vm.errors.municipality && <small>{vm.errors.municipality}</small>}
          </label>
          {vm.serverError && <p className="authPage__error">{vm.serverError}</p>}
          {vm.successMessage && <p className="registerForm__success">{vm.successMessage}</p>}
          <button type="submit" disabled={vm.loading}>
            {vm.loading ? t('auth.registerLoading') : t('auth.registerSubmit')}
          </button>
          <p>
            {t('auth.hasAccount')} <Link to="/login">{t('auth.loginLink')}</Link>
          </p>
        </form>
      </section>
    </main>
  )
}

export default RegisterPage
