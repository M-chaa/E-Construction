import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { changeFrontendLanguage } from '../i18n/index.js'
import AuthService from '../services/AuthService.js'
import UserService from '../services/UserService.js'
import { clearStoredAuth, getStoredAuth, storeAuth } from '../utils/authStorage.js'
import {
  LANGUAGE_STORAGE_KEY,
  languageCodeToPreferredLanguage,
  resolveUserLanguage,
} from '../utils/language.js'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [auth, setAuth] = useState(() => getStoredAuth())

  const login = useCallback(async ({ email, password }) => {
    const data = await AuthService.login({ email, password })
    const languageCode = resolveUserLanguage(
      data,
      localStorage.getItem(LANGUAGE_STORAGE_KEY) || 'fr',
    )
    const nextAuth = {
      token: data.token,
      userId: data.userId,
      email: data.email,
      role: data.role,
      municipality: data.municipality,
      preferredLanguage:
        data.preferredLanguage || languageCodeToPreferredLanguage(languageCode),
      languageCode,
    }

    await changeFrontendLanguage(languageCode)
    storeAuth(nextAuth)
    setAuth(nextAuth)
    return nextAuth
  }, [])

  const changeLanguage = useCallback(async (language) => {
    const languageCode = await changeFrontendLanguage(language)
    if (!auth?.token) {
      return {
        preferredLanguage: languageCodeToPreferredLanguage(languageCode),
        languageCode,
      }
    }

    const data = await UserService.updatePreferredLanguage(languageCode)
    setAuth((current) => {
      if (!current) return current
      const nextAuth = {
        ...current,
        preferredLanguage:
          data.preferredLanguage || languageCodeToPreferredLanguage(languageCode),
        languageCode: resolveUserLanguage(data, languageCode),
      }
      storeAuth(nextAuth)
      return nextAuth
    })
    return data
  }, [auth?.token])

  const logout = useCallback(() => {
    clearStoredAuth()
    setAuth(null)
  }, [])

  useEffect(() => {
    window.addEventListener('auth:unauthorized', logout)
    return () => window.removeEventListener('auth:unauthorized', logout)
  }, [logout])

  useEffect(() => {
    if (!auth?.token) return
    void changeFrontendLanguage(resolveUserLanguage(auth, 'fr'))
  }, [auth?.token, auth?.languageCode, auth?.preferredLanguage])

  const value = useMemo(
    () => ({
      auth,
      user: auth,
      token: auth?.token,
      role: auth?.role,
      isAuthenticated: Boolean(auth?.token),
      login,
      logout,
      changeLanguage,
      updatePreferredLanguage: changeLanguage,
    }),
    [auth, changeLanguage, login, logout],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const context = useContext(AuthContext)

  if (!context) {
    throw new Error('useAuth must be used inside AuthProvider')
  }

  return context
}
