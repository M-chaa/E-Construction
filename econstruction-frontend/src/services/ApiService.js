import axios from 'axios'
import i18n from '../i18n'
import { clearStoredAuth, getStoredAuth } from '../utils/authStorage.js'
import { normalizeLanguage } from '../utils/language.js'

const ApiService = axios.create({
  baseURL: '/api',
  timeout: 15000,
})

ApiService.interceptors.request.use((config) => {
  const auth = getStoredAuth()
  const language = normalizeLanguage(i18n.resolvedLanguage || i18n.language)

  config.headers['Accept-Language'] = language

  if (auth?.token) {
    config.headers.Authorization = `Bearer ${auth.token}`
  }

  return config
})

ApiService.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      clearStoredAuth()
      window.dispatchEvent(new Event('auth:unauthorized'))
    }

    return Promise.reject(error)
  },
)

export default ApiService
