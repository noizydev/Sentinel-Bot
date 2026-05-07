import api from './api'
import type { Violation } from '../types/violation'

export const violationService = {
  getAll: (guildId: string) =>
    api.get<{ data: Violation[] }>(`/violations/${guildId}`).then(r => r.data.data),
  remove: (guildId: string, id: string) =>
    api.delete(`/violations/${guildId}/${id}`),
}
