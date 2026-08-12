export default class ReportModel {
  constructor(data = {}) {
    this.id = data.id ?? null
    this.reference = data.reference ?? ''
    this.fileName = data.fileName ?? ''
    this.filePath = data.filePath ?? ''
    this.generatedAt = data.generatedAt ?? null
    this.pdfPath = data.pdfPath ?? ''
    this.language = data.language ?? ''
    this.languageCode = data.languageCode ?? ''
  }

  static fromJson(data) {
    return data ? new ReportModel(data) : null
  }

  static fromJsonList(list) {
    return (list ?? []).map((item) => new ReportModel(item))
  }
}
