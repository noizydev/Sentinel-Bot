import { useState, useEffect } from 'react'
import { Client } from '@stomp/stompjs'
import SockJS from 'sockjs-client'
import { violationService } from '../services/violationService'
import type { Violation } from '../types/violation'

export function useViolations(guildId: string) {
  const [violations, setViolations] = useState<Violation[]>([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    violationService.getAll(guildId)
      .then(setViolations)
      .catch(() => setViolations([]))
      .finally(() => setLoading(false))

    const client = new Client({
      webSocketFactory: () => new SockJS('/api/ws'),
      reconnectDelay: 5000,
      onConnect: () => {
        client.subscribe('/topic/violations', (msg) => {
          try {
            const data = JSON.parse(msg.body)
            if (Array.isArray(data)) setViolations(data)
            else setViolations(prev => [data, ...prev])
          } catch (_) { /* ignore parse errors */ }
        })
      },
    })
    client.activate()
    return () => { client.deactivate() }
  }, [guildId])

  const remove = async (id: string) => {
    await violationService.remove(guildId, id)
    setViolations(prev => prev.filter(v => v.id !== id))
  }

  return { violations, loading, remove }
}
