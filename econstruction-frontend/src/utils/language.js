export const LANGUAGE_STORAGE_KEY = 'econstruction.language'

export function normalizeLanguage(language) {
  const value = String(language || '').trim().toLowerCase()
  return value === 'ar' || value === 'arabic' || value.startsWith('ar-') ? 'ar' : 'fr'
}

export function preferredLanguageToCode(preferredLanguage) {
  return normalizeLanguage(preferredLanguage)
}

export function languageCodeToPreferredLanguage(language) {
  return normalizeLanguage(language) === 'ar' ? 'ARABIC' : 'FRENCH'
}

export function resolveUserLanguage(user, fallback = 'fr') {
  if (user?.languageCode) {
    return normalizeLanguage(user.languageCode)
  }
  if (user?.preferredLanguage) {
    return preferredLanguageToCode(user.preferredLanguage)
  }
  return normalizeLanguage(fallback)
}

export function applyDocumentLanguage(language) {
  const normalizedLanguage = normalizeLanguage(language)
  document.documentElement.lang = normalizedLanguage
  document.documentElement.dir = normalizedLanguage === 'ar' ? 'rtl' : 'ltr'
  return normalizedLanguage
}
