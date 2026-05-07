import api from './api'
import type { AuthUser } from '../types/auth'

export const authService = {
  login: () => {
    window.location.href = '/api/auth/login'
  },
  logout: async () => {
    try { await api.post('/auth/logout') } catch (_) { /* ignore */ }
    localStorage.removeItem('sentinel_jwt')
    window.location.href = '/login'
  },
  getMe: () =>
    api.get<{ data: AuthUser }>('/auth/me').then(r => r.data.data),
}
