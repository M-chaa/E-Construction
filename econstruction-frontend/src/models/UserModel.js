export default class UserModel {
  constructor(data = {}) {
    this.id = data.id ?? null
    this.firstName = data.firstName ?? ''
    this.lastName = data.lastName ?? ''
    this.email = data.email ?? ''
    this.phone = data.phone ?? ''
    this.role = data.role ?? ''
    this.municipality = data.municipality ?? ''
    this.preferredLanguage = data.preferredLanguage ?? 'FRENCH'
    this.languageCode = data.languageCode ?? 'fr'
  }

  static fromJson(data) {
    return data ? new UserModel(data) : null
  }

  static fromJsonList(list) {
    return (list ?? []).map((item) => new UserModel(item))
  }
}
