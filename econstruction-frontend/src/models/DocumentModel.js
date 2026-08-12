export const MAX_DOCUMENT_FILE_SIZE = 5 * 1024 * 1024

export const ALLOWED_DOCUMENT_FILE_TYPES = ['application/pdf', 'image/jpeg', 'image/png']

export const DOCUMENT_TYPES = [
  { value: 'SIGNED_APPLICATION', label: 'Application signee' },
  { value: 'PROPERTY_CERTIFICATE', label: 'Certificat de propriete' },
  { value: 'CONSTRUCTION_PROJECT', label: 'Projet de construction' },
  { value: 'TAX_DECLARATION_RECEIPT', label: "Recepisse de declaration d'impot" },
  { value: 'TAX_PAYMENT_RECEIPT', label: 'Recu de paiement des taxes' },
  { value: 'TECHNICAL_STUDY', label: 'Etude technique' },
  { value: 'PRESENTATION_NOTE', label: 'Note de presentation' },
  { value: 'NATIONAL_ID_COPY', label: "Copie de la carte d'identite nationale" },
  { value: 'OTHER', label: 'Autre document' },
]

export default class DocumentModel {
  constructor(data = {}) {
    this.id = data.id ?? null
    this.fileName = data.fileName ?? ''
    this.type = data.type ?? ''
    this.filePath = data.filePath ?? ''
    this.contentType = data.contentType ?? ''
    this.uploadedAt = data.uploadedAt ?? null
    this.fileSize = data.fileSize ?? 0
    this.valid = Boolean(data.valid)
    this.comment = data.comment ?? ''
  }

  static fromJson(data) {
    return data ? new DocumentModel(data) : null
  }

  static fromJsonList(list) {
    return (list ?? []).map((item) => new DocumentModel(item))
  }

  static createUploadRow() {
    return {
      id: crypto.randomUUID(),
      type: '',
      file: null,
      status: 'En attente',
      statusKey: 'citizenApplication.documents.pending',
    }
  }
}
