import { useState, useEffect } from 'react'
import { serverService } from '../services/serverService'
import type { ServerResponse } from '../types/server'

export function useServers() {
  const [servers, setServers] = useState<ServerResponse[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    const controller = new AbortController()
    serverService.getServers(controller.signal)
      .then(data => {
        if (!controller.signal.aborted)
          setServers(Array.isArray(data) ? data : [])
      })
      .catch(e => {
        if (!controller.signal.aborted) setError(e.message)
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false)
      })
    return () => controller.abort()
  }, [])

  const subscribe = async (serverId: string) => {
    await serverService.subscribe(serverId)
    setServers(prev => prev.map(s =>
      s.id === serverId ? { ...s, subscribed: true } : s
    ))
  }

  return { servers, loading, error, subscribe }
}
