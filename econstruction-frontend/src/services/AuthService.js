import ApiService from './ApiService.js'
import UserModel from '../models/UserModel.js'

const AuthService = {
  async login(credentials) {
    const { data } = await ApiService.post('/auth/login', credentials)
    return { ...data, user: UserModel.fromJson(data) }
  },

  async register(citizen) {
    const { data } = await ApiService.post('/auth/register', citizen)
    return { ...data, user: UserModel.fromJson(data) }
  },
}

export default AuthService
