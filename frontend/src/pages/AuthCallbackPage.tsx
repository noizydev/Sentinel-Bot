import { useEffect } from 'react'
import { useNavigate, useSearchParams } from 'react-router-dom'

export function AuthCallbackPage() {
  const [params] = useSearchParams()
  const navigate = useNavigate()

  useEffect(() => {
    const token = params.get('token')
    if (token) {
      localStorage.setItem('sentinel_jwt', token)
      navigate('/servers')
    } else {
      navigate('/login')
    }
  }, [params, navigate])

  return (
    <div className="min-h-screen bg-[#07090F] flex items-center justify-center">
      <div className="text-center">
        <div className="w-10 h-10 border-2 border-sky-500/30 border-t-sky-500 rounded-full animate-spin mx-auto mb-4" />
        <p className="font-mono text-xs text-slate-500 uppercase tracking-widest">Authenticating...</p>
      </div>
    </div>
  )
}
