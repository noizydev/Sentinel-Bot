import api from './api'
import type { ServerResponse, SubscriptionResponse } from '../types/server'

export const serverService = {
  getServers: (signal?: AbortSignal) =>
    api.get<{ data: ServerResponse[] }>('/servers/list', { signal }).then(r => {
      const data = r.data.data
      return Array.isArray(data) ? data : []
    }),
  subscribe: (serverId: string) =>
    api.post<{ data: SubscriptionResponse }>(`/servers/${serverId}/subscribe`).then(r => r.data.data),
  getSubscription: (serverId: string) =>
    api.get<{ data: SubscriptionResponse }>(`/servers/${serverId}/subscription`).then(r => r.data.data),
  getBadwords: (serverId: string) =>
    api.get<{ data: { badwords: string } }>(`/servers/${serverId}/badwords`).then(r => r.data.data),
  updateBadwords: (serverId: string, badwords: string[]) =>
    api.put(`/servers/${serverId}/badwords`, { badwords }),
  getWhitelist: (serverId: string) =>
    api.get(`/servers/${serverId}/whitelist`).then(r => (r.data as { data: unknown }).data),
  updateWhitelist: (serverId: string, roleIds: string[], userIds: string[]) =>
    api.put(`/servers/${serverId}/whitelist`, { roleIds, userIds }),
}
