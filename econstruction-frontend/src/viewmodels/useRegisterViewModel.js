import { useState } from 'react'
import { useTranslation } from 'react-i18next'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext.jsx'
import { MUNICIPALITY_OPTIONS } from '../models/RegisterModel.js'
import AuthService from '../services/AuthService.js'

const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

export function useRegisterViewModel() {
  const { t } = useTranslation()
  const { isAuthenticated } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({
    firstName: '',
    lastName: '',
    email: '',
    password: '',
    phone: '',
    cin: '',
    address: '',
    birthDate: '',
    municipality: '',
  })
  const [errors, setErrors] = useState({})
  const [serverError, setServerError] = useState('')
  const [successMessage, setSuccessMessage] = useState('')
  const [loading, setLoading] = useState(false)

  const updateField = (field, value) => {
    setForm((current) => ({ ...current, [field]: value }))
    setErrors((current) => ({ ...current, [field]: '' }))
  }

  const validate = () => {
    const nextErrors = {}
    if (!form.firstName.trim()) nextErrors.firstName = t('messages.firstNameRequired')
    if (!form.lastName.trim()) nextErrors.lastName = t('messages.lastNameRequired')
    if (!form.phone.trim()) nextErrors.phone = t('messages.phoneRequired')
    if (!form.cin.trim()) nextErrors.cin = t('messages.cinRequired')
    if (!form.address.trim()) nextErrors.address = t('messages.addressRequired')
    if (!form.birthDate) nextErrors.birthDate = t('messages.birthDateRequired')
    if (!form.municipality) nextErrors.municipality = t('messages.municipalityRequired')
    if (!form.email.trim()) nextErrors.email = t('messages.emailRequired')
    else if (!emailPattern.test(form.email)) nextErrors.email = t('messages.invalidEmail')
    if (!form.password) nextErrors.password = t('messages.passwordRequired')
    else if (form.password.length < 6) nextErrors.password = t('messages.passwordMin')
    setErrors(nextErrors)
    return Object.keys(nextErrors).length === 0
  }

  const submit = async (event) => {
    event.preventDefault()
    setServerError('')
    setSuccessMessage('')
    if (!validate()) return

    setLoading(true)
    try {
      await AuthService.register({
        firstName: form.firstName.trim(),
        lastName: form.lastName.trim(),
        email: form.email.trim(),
        password: form.password,
        phone: form.phone.trim(),
        cin: form.cin.trim(),
        address: form.address.trim(),
        birthDate: form.birthDate,
        municipality: form.municipality,
        role: 'CITIZEN',
      })
      setSuccessMessage(t('messages.registerSuccess'))
      window.setTimeout(() => navigate('/login'), 900)
    } catch (error) {
      const status = error.response?.status
      setServerError(
        status === 400
          ? error.response?.data?.message || t('messages.checkInformation')
          : status === 500
            ? t('messages.serverRetry')
            : t('messages.registerFailed'),
      )
    } finally {
      setLoading(false)
    }
  }

  return {
    form,
    errors,
    serverError,
    successMessage,
    loading,
    isAuthenticated,
    updateField,
    submit,
    municipalities: MUNICIPALITY_OPTIONS,
  }
}
