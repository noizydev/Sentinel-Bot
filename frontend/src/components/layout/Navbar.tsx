import { useAuth } from '../../hooks/useAuth'
import { authService } from '../../services/authService'
import { StatusDot } from '../ui/StatusDot'

export function Navbar() {
  const { user } = useAuth()

  return (
    <nav className="sticky top-0 z-50 bg-[#07090F]/90 backdrop-blur-md border-b border-white/5">
      <div className="max-w-6xl mx-auto px-6 py-3 flex items-center justify-between">
        {/* Logo */}
        <div className="flex items-center gap-3">
          <div className="relative w-8 h-8">
            <div className="absolute inset-0 rounded-lg bg-sky-500/20 animate-pulse-slow" />
            <div className="relative w-8 h-8 rounded-lg bg-sky-500/10 border border-sky-500/30 flex items-center justify-center">
              <svg viewBox="0 0 20 20" fill="none" className="w-4 h-4 text-sky-400">
                <path d="M10 2L3 6v4c0 4 3.5 7.5 7 8 3.5-.5 7-4 7-8V6L10 2z" fill="currentColor" fillOpacity="0.3" stroke="currentColor" strokeWidth="1.5" strokeLinejoin="round"/>
                <path d="M7 10l2 2 4-4" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round"/>
              </svg>
            </div>
          </div>
          <div>
            <span className="font-display font-bold text-white text-sm tracking-widest uppercase">Sentinel</span>
            <span className="ml-1 font-mono text-xs text-sky-400/60">v1.0</span>
          </div>
        </div>

        {/* Right */}
        {user && (
          <div className="flex items-center gap-5">
            <StatusDot active label="PROTECTED" />
            <div className="h-4 w-px bg-white/10" />
            <div className="flex items-center gap-3">
              <div className="w-7 h-7 rounded-full bg-sky-500/20 border border-sky-500/20 overflow-hidden flex items-center justify-center">
                {user.user.avatar ? (
                  <img
                    src={`https://cdn.discordapp.com/avatars/${user.user.id}/${user.user.avatar}.png?size=32`}
                    alt={user.user.username}
                    className="w-full h-full object-cover"
                  />
                ) : (
                  <span className="text-sky-400 text-xs font-mono font-bold">
                    {user.user.username[0].toUpperCase()}
                  </span>
                )}
              </div>
              <span className="text-xs text-slate-400 font-mono">{user.user.username}</span>
            </div>
            <button
              onClick={authService.logout}
              className="text-xs text-slate-500 hover:text-slate-300 transition-colors font-mono uppercase tracking-wider"
            >
              logout
            </button>
          </div>
        )}
      </div>
    </nav>
  )
}
