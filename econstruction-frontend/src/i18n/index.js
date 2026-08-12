import i18n from 'i18next'
import { initReactI18next } from 'react-i18next'
import arTranslation from './locales/ar/translation.json'
import frTranslation from './locales/fr/translation.json'
import { getStoredAuth } from '../utils/authStorage.js'
import {
  applyDocumentLanguage,
  LANGUAGE_STORAGE_KEY,
  normalizeLanguage,
  resolveUserLanguage,
} from '../utils/language.js'

const storedAuth = getStoredAuth()
const storedLanguage = localStorage.getItem(LANGUAGE_STORAGE_KEY)
const initialLanguage = resolveUserLanguage(
  storedAuth,
  storedLanguage || navigator.language,
)

i18n
  .use(initReactI18next)
  .init({
    resources: {
      fr: { translation: frTranslation },
      ar: { translation: arTranslation },
    },
    fallbackLng: 'fr',
    supportedLngs: ['fr', 'ar'],
    load: 'languageOnly',
    lng: initialLanguage,
    interpolation: {
      escapeValue: false,
    },
  })
  .then(() => applyDocumentLanguage(i18n.resolvedLanguage || i18n.language))

i18n.on('languageChanged', (language) => {
  const normalizedLanguage = applyDocumentLanguage(language)
  localStorage.setItem(LANGUAGE_STORAGE_KEY, normalizedLanguage)
})

export async function changeFrontendLanguage(language) {
  const normalizedLanguage = normalizeLanguage(language)
  if (normalizeLanguage(i18n.resolvedLanguage || i18n.language) !== normalizedLanguage) {
    await i18n.changeLanguage(normalizedLanguage)
  } else {
    applyDocumentLanguage(normalizedLanguage)
    localStorage.setItem(LANGUAGE_STORAGE_KEY, normalizedLanguage)
  }
  return normalizedLanguage
}

export default i18n
