import DocumentModel from './DocumentModel.js'
import ReportModel from './ReportModel.js'

export const APPLICATION_STATUS_LABELS = {
  DRAFT: 'Brouillon',
  SUBMITTED: 'Soumise',
  INCOMPLETE: 'Incomplete',
  VALIDATED: 'Validee',
  EN_COURS: 'En cours',
  TECHNICALLY_VALIDATED: 'Validee techniquement',
  VALIDEE: 'Validee',
  APPROVED: 'Approuvee',
  REJECTED: 'Rejetee',
  REJETEE: 'Rejetee',
  COMPLETED: 'Terminee',
  PERMIS_GENERE: 'Permis genere',
}

export const APPLICATION_STATUS_CLASSES = {
  DRAFT: 'mesApplicationsPage__badge--gris',
  SUBMITTED: 'mesApplicationsPage__badge--bleu',
  INCOMPLETE: 'mesApplicationsPage__badge--orange',
  VALIDATED: 'mesApplicationsPage__badge--vert',
  EN_COURS: 'mesApplicationsPage__badge--orange',
  TECHNICALLY_VALIDATED: 'mesApplicationsPage__badge--vert',
  VALIDEE: 'mesApplicationsPage__badge--vert',
  APPROVED: 'mesApplicationsPage__badge--vert',
  REJECTED: 'mesApplicationsPage__badge--rouge',
  REJETEE: 'mesApplicationsPage__badge--rouge',
  COMPLETED: 'mesApplicationsPage__badge--violet',
  PERMIS_GENERE: 'mesApplicationsPage__badge--violet',
}

export default class ApplicationModel {
  constructor(data = {}) {
    this.id = data.id ?? null
    this.reference = data.reference ?? ''
    this.createdAt = data.createdAt ?? null
    this.updatedAt = data.updatedAt ?? null
    this.status = data.status ?? ''
    this.projectDescription = data.projectDescription ?? ''
    this.landAddress = data.landAddress ?? ''
    this.landArea = data.landArea ?? null
    this.workType = data.workType ?? ''
    this.citizenId = data.citizenId ?? null
    this.fullNameCitizen = data.fullNameCitizen ?? ''
    this.documents = DocumentModel.fromJsonList(data.documents)
    this.report = ReportModel.fromJson(data.report)
    this.reports = ReportModel.fromJsonList(data.reports)
  }

  static empty() {
    return new ApplicationModel()
  }

  static fromJson(data) {
    return data ? new ApplicationModel(data) : null
  }

  static fromJsonList(list) {
    return (list ?? []).map((item) => new ApplicationModel(item))
  }

  static fromPage(data) {
    return {
      content: ApplicationModel.fromJsonList(data?.content),
      totalPages: Number(data?.totalPages ?? 0),
      totalElements: Number(data?.totalElements ?? 0),
    }
  }
}
