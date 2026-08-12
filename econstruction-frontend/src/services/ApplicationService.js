import ApiService from './ApiService.js'
import ApplicationModel from '../models/ApplicationModel.js'

function normalizeApplicationList(data) {
  if (Array.isArray(data)) {
    return ApplicationModel.fromJsonList(data)
  }

  if (Array.isArray(data?.content)) {
    return ApplicationModel.fromJsonList(data.content)
  }

  return []
}

const ApplicationService = {
  async createApplication(application) {
    const { data } = await ApiService.post('/applications', application)
    return ApplicationModel.fromJson(data)
  },

  async createApplicationWithDocuments(application, documents) {
    const formData = new FormData()
    formData.append(
      'application',
      new Blob([JSON.stringify(application)], {
        type: 'application/json',
      }),
      'application.json',
    )

    documents.forEach((document) => {
      formData.append('files', document.file)
      formData.append('documentTypes', document.type)
    })

    const { data } = await ApiService.post('/applications/with-documents', formData)
    return ApplicationModel.fromJson(data)
  },

  async listMyApplications() {
    const { data } = await ApiService.get('/applications/my-applications')
    return normalizeApplicationList(data)
  },

  async findApplication(id) {
    const { data } = await ApiService.get(`/applications/${id}`)
    return ApplicationModel.fromJson(data)
  },

  async getReport(id, language) {
    const { data } = await ApiService.get(`/applications/${id}/report`, {
      params: { lang: language },
      responseType: 'blob',
    })
    return data
  },

  async downloadMyReport(id, language) {
    return this.getReport(id, language)
  },

  async listTechnicalApplications(filters = {}) {
    const params = Object.fromEntries(
      Object.entries(filters).filter(([, value]) => value !== undefined && value !== null && value !== ''),
    )
    const { data } = await ApiService.get('/technical-agent/applications', { params })
    return ApplicationModel.fromPage(data)
  },

  async findTechnicalApplication(id) {
    const { data } = await ApiService.get(`/technical-agent/applications/${id}`)
    return {
      ...data,
      application: ApplicationModel.fromJson(data?.application),
    }
  },

  async addTechnicalComment(id, comment) {
    const { data } = await ApiService.post(`/technical-agent/applications/${id}/comments`, { comment })
    return data
  },

  async requestAdditionalDocuments(id, payload) {
    const { data } = await ApiService.post(`/technical-agent/applications/${id}/request-additional-documents`, payload)
    return ApplicationModel.fromJson(data)
  },

  async validateTechnicalDocuments(id) {
    const { data } = await ApiService.post(`/technical-agent/applications/${id}/validate-documents`)
    return ApplicationModel.fromJson(data)
  },

  async listTechnicalHistory(id) {
    const { data } = await ApiService.get(`/technical-agent/applications/${id}/history`)
    return Array.isArray(data) ? data : []
  },

  async downloadTechnicalDocument(documentId) {
    const { data } = await ApiService.get(`/technical-agent/documents/${documentId}/download`, {
      responseType: 'blob',
    })
    return data
  },
}

export default ApplicationService
