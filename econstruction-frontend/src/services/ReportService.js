import ApiService from './ApiService.js'

const ReportService = {
  async telechargerRapport(applicationId, language) {
    const { data } = await ApiService.get(`/applications/${applicationId}/report`, {
      params: { lang: language },
      responseType: 'blob',
    })
    return data
  },
}

export default ReportService
