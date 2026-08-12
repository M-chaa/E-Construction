import { useState } from 'react'
import { useTranslation } from 'react-i18next'
import { useAuth } from '../../context/AuthContext.jsx'
import { normalizeLanguage } from '../../utils/language.js'
import './LanguageSwitcher.css'

const languages = [
  { code: 'fr', shortLabel: 'FR', title: 'Français' },
  { code: 'ar', shortLabel: 'عر', title: 'العربية' },
]

function LanguageSwitcher() {
  const { i18n, t } = useTranslation()
  const { changeLanguage } = useAuth()
  const [syncing, setSyncing] = useState(false)
  const activeLanguage = normalizeLanguage(i18n.resolvedLanguage || i18n.language)

  const handleLanguageChange = async (language) => {
    if (language === activeLanguage || syncing) return

    setSyncing(true)
    try {
      await changeLanguage(language)
    } catch (error) {
      console.error(t('language.syncError'), error)
    } finally {
      setSyncing(false)
    }
  }

  return (
    <div className="languageSwitcher" aria-label={t('language.label')} aria-busy={syncing}>
      {languages.map((language) => (
        <button
          key={language.code}
          type="button"
          className={activeLanguage === language.code ? 'languageSwitcher__button is-active' : 'languageSwitcher__button'}
          aria-pressed={activeLanguage === language.code}
          aria-label={language.title}
          title={language.title}
          disabled={syncing}
          onClick={() => handleLanguageChange(language.code)}
        >
          {language.shortLabel}
        </button>
      ))}
    </div>
  )
}

export default LanguageSwitcher
