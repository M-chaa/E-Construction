import { useState } from 'react'
import { useTranslation } from 'react-i18next'
import { useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext.jsx'

const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

function redirectPath(role) {
  if (role === 'TECHNICAL_AGENT') return '/technical-agent/dashboard'
  if (role === 'SECRETARY') return '/secretary/dashboard'
  return '/citizen/dashboard'
}

export function useLoginViewModel() {
  const { t } = useTranslation()
  const { isAuthenticated, login } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const [form, setForm] = useState({ email: '', password: '' })
  const [errors, setErrors] = useState({})
  const [serverError, setServerError] = useState('')
  const [loading, setLoading] = useState(false)

  const updateField = (field, value) => {
    setForm((current) => ({ ...current, [field]: value }))
    setErrors((current) => ({ ...current, [field]: '' }))
  }

  const validate = () => {
    const nextErrors = {}
    if (!form.email.trim()) nextErrors.email = t('messages.emailRequired')
    else if (!emailPattern.test(form.email)) nextErrors.email = t('messages.invalidEmail')
    if (!form.password) nextErrors.password = t('messages.passwordRequired')
    setErrors(nextErrors)
    return Object.keys(nextErrors).length === 0
  }

  const submit = async (event) => {
    event.preventDefault()
    setServerError('')
    if (!validate()) return

    setLoading(true)
    try {
      const auth = await login({ email: form.email.trim(), password: form.password })
      const redirectTo =
        location.state?.from?.pathname ||
        redirectPath(auth.role)
      navigate(redirectTo, { replace: true })
    } catch (error) {
      const status = error.response?.status
      setServerError(
        status === 401
          ? t('messages.loginUnauthorized')
          : status === 500
            ? t('messages.serverRetry')
            : error.response?.data?.message || t('messages.loginFailed'),
      )
    } finally {
      setLoading(false)
    }
  }

  return { form, errors, serverError, loading, isAuthenticated, updateField, submit }
}
