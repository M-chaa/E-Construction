import { Link, Navigate } from 'react-router-dom'
import { useTranslation } from 'react-i18next'
import LanguageSwitcher from '../../components/LanguageSwitcher/LanguageSwitcher.jsx'
import { useLoginViewModel } from '../../viewmodels/useLoginViewModel.js'
import './LoginPage.css'

function LoginPage() {
  const vm = useLoginViewModel()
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
          <span>{t('auth.secureLogin')}</span>
          <h1>{t('common.applicationName')}</h1>
          <p>{t('auth.loginDescription')}</p>
        </div>
      </section>
      <section className="authPage__panel">
        <form className="authPage__card" onSubmit={vm.submit} noValidate>
          <div className="authPage__header">
            <span>{t('auth.citizenArea')}</span>
            <h2>{t('auth.login')}</h2>
          </div>
          <label>
            <span>{t('auth.email')}</span>
            <input
              type="email"
              value={vm.form.email}
              aria-invalid={Boolean(vm.errors.email)}
              onChange={(event) => vm.updateField('email', event.target.value)}
            />
            {vm.errors.email && <small>{vm.errors.email}</small>}
          </label>
          <label>
            <span>{t('auth.password')}</span>
            <input
              type="password"
              value={vm.form.password}
              aria-invalid={Boolean(vm.errors.password)}
              onChange={(event) => vm.updateField('password', event.target.value)}
            />
            {vm.errors.password && <small>{vm.errors.password}</small>}
          </label>
          {vm.serverError && <p className="authPage__error">{vm.serverError}</p>}
          <button type="submit" disabled={vm.loading}>
            {vm.loading ? t('auth.loginLoading') : t('auth.loginSubmit')}
          </button>
          <p>
            {t('auth.noAccount')} <Link to="/register">{t('auth.registerLink')}</Link>
          </p>
        </form>
      </section>
    </main>
  )
}

export default LoginPage
