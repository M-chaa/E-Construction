export default class CitizenModel {
  constructor(data = {}) {
    this.id = data.id ?? null
    this.firstName = data.firstName ?? ''
    this.lastName = data.lastName ?? ''
    this.email = data.email ?? ''
    this.phone = data.phone ?? ''
    this.cin = data.cin ?? ''
    this.address = data.address ?? ''
    this.birthDate = data.birthDate ?? null
    this.municipality = data.municipality ?? ''
    this.role = data.role ?? ''
  }

  static fromJson(data) {
    return data ? new CitizenModel(data) : null
  }

  static fromJsonList(list) {
    return (list ?? []).map((item) => new CitizenModel(item))
  }
}
