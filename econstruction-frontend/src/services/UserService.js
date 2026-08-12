import ApiService from './ApiService.js'

const UserService = {
  async updatePreferredLanguage(language) {
    const { data } = await ApiService.patch('/users/me/preferred-language', { language })
    return data
  },
}

export default UserService
