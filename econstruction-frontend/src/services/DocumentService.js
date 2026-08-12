import ApiService from './ApiService.js'
import DocumentModel from '../models/DocumentModel.js'

const DocumentService = {
  async listerDocuments(applicationId) {
    const { data } = await ApiService.get(`/applications/${applicationId}/documents`)
    return DocumentModel.fromJsonList(data)
  },

  async deposerDocument(applicationId, formData) {
    const { data } = await ApiService.post(`/applications/${applicationId}/documents`, formData)
    return DocumentModel.fromJson(data)
  },
}

export default DocumentService
