export const statusTranslationKeys = {
  DRAFT: 'status.draft',
  SUBMITTED: 'status.submitted',
  UNDER_TECHNICAL_REVIEW: 'status.underTechnicalReview',
  INCOMPLETE: 'status.incomplete',
  VALIDATED: 'status.technicallyApproved',
  TECHNICALLY_VALIDATED: 'status.technicallyApproved',
  TECHNICALLY_APPROVED: 'status.technicallyApproved',
  VALIDEE: 'status.technicallyApproved',
  APPROVED: 'status.approved',
  REJECTED: 'status.rejected',
  REJETEE: 'status.rejected',
  COMPLETED: 'status.completed',
  PERMIS_GENERE: 'status.completed',
  PENDING: 'status.pending',
  EN_COURS: 'status.underTechnicalReview',
}

export const documentTypeTranslationKeys = {
  SIGNED_APPLICATION: 'documents.types.SIGNED_APPLICATION',
  PROPERTY_CERTIFICATE: 'documents.types.PROPERTY_CERTIFICATE',
  CONSTRUCTION_PROJECT: 'documents.types.CONSTRUCTION_PROJECT',
  CONSTRUCTION_PLAN: 'documentTypes.constructionPlan',
  SITE_PLAN: 'documentTypes.sitePlan',
  ARCHITECTURAL_PLAN: 'documentTypes.architecturalPlan',
  OWNERSHIP_DOCUMENT: 'documentTypes.ownershipDocument',
  LAND_TITLE: 'documentTypes.ownershipDocument',
  IDENTITY_DOCUMENT: 'documentTypes.identityDocument',
  ID_CARD: 'documentTypes.identityDocument',
  NATIONAL_ID_COPY: 'documents.types.NATIONAL_ID_COPY',
  TECHNICAL_DOCUMENT: 'documentTypes.technicalDocument',
  TECHNICAL_STUDY: 'documents.types.TECHNICAL_STUDY',
  TAX_DECLARATION_RECEIPT: 'documents.types.TAX_DECLARATION_RECEIPT',
  TAX_PAYMENT_RECEIPT: 'documents.types.TAX_PAYMENT_RECEIPT',
  PRESENTATION_NOTE: 'documents.types.PRESENTATION_NOTE',
  AUTHORIZATION: 'documentTypes.technicalDocument',
  OTHER: 'documentTypes.other',
}

export function getStatusTranslationKey(status) {
  return statusTranslationKeys[status] || 'status.unknown'
}

export function getDocumentTypeTranslationKey(type) {
  return documentTypeTranslationKeys[type] || 'documentTypes.unknown'
}

export function formatLocalizedDateTime(dateValue, language) {
  if (!dateValue) return '-'

  const date = new Date(dateValue)
  if (Number.isNaN(date.getTime())) return '-'

  const locale = language?.startsWith('ar') ? 'ar-TN' : 'fr-FR'

  return new Intl.DateTimeFormat(locale, {
    day: '2-digit',
    month: 'long',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  }).format(date)
}

export function formatLocalizedArea(value, language) {
  if (value === null || value === undefined || value === '') return '-'

  const numberValue = Number(value)
  if (Number.isNaN(numberValue)) return '-'

  const locale = language?.startsWith('ar') ? 'ar-TN' : 'fr-FR'
  const unit = language?.startsWith('ar') ? 'م²' : 'm²'
  const formattedValue = new Intl.NumberFormat(locale, {
    maximumFractionDigits: 2,
  }).format(numberValue)

  return `${formattedValue} ${unit}`
}
