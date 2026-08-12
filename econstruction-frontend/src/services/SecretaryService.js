import ApiService from './ApiService.js'
import ApplicationModel from '../models/ApplicationModel.js'

function normalizePage(data) {
  return {
    content: ApplicationModel.fromJsonList(data?.content),
    totalPages: Number(data?.totalPages || 0),
    totalElements: Number(data?.totalElements || 0),
  }
}

const SecretaryService = {
  async listApplications(params = {}) {
    const { data } = await ApiService.get('/secretary/applications', { params })
    return normalizePage(data)
  },

  async findApplication(id) {
    const { data } = await ApiService.get(`/secretary/applications/${id}`)
    return {
      ...data,
      application: ApplicationModel.fromJson(data?.application),
    }
  },

  async approve(id) {
    const { data } = await ApiService.post(`/secretary/applications/${id}/approve`)
    return ApplicationModel.fromJson(data)
  },

  async reject(id, reason) {
    const { data } = await ApiService.post(`/secretary/applications/${id}/reject`, { reason })
    return ApplicationModel.fromJson(data)
  },

  async generateReport(id) {
    const { data } = await ApiService.post(`/secretary/applications/${id}/generate-report`)
    return data
  },

  async downloadReport(id, language = 'fr') {
    const { data } = await ApiService.get(`/secretary/applications/${id}/report/download`, {
      params: { lang: language },
      responseType: 'blob',
    })
    return data
  },

  async listHistory(id) {
    const { data } = await ApiService.get(`/secretary/applications/${id}/history`)
    return Array.isArray(data) ? data : []
  },
}

export default SecretaryService
