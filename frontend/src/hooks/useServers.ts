import { useState, useEffect } from 'react'
import { serverService } from '../services/serverService'
import type { ServerResponse } from '../types/server'

export function useServers() {
  const [servers, setServers] = useState<ServerResponse[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    serverService.getServers()
      .then(data => setServers(Array.isArray(data) ? data : []))
      .catch(e => setError(e.message))
      .finally(() => setLoading(false))
  }, [])

  const subscribe = async (serverId: string) => {
    await serverService.subscribe(serverId)
    setServers(prev => prev.map(s =>
      s.id === serverId ? { ...s, subscribed: true } : s
    ))
  }

  return { servers, loading, error, subscribe }
}
