import { useState, useEffect } from 'react'
import { authService } from '../services/authService'
import type { AuthUser } from '../types/auth'

export function useAuth() {
  const [user, setUser] = useState<AuthUser | null>(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const token = localStorage.getItem('sentinel_jwt')
    if (!token) { setLoading(false); return }
    authService.getMe()
      .then(setUser)
      .catch(() => localStorage.removeItem('sentinel_jwt'))
      .finally(() => setLoading(false))
  }, [])

  return { user, loading, isAuthenticated: !!user }
}
