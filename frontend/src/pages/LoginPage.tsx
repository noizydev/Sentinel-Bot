import { authService } from '../services/authService'

export function LoginPage() {
  return (
    <div className="min-h-screen bg-[#07090F] grid-bg flex items-center justify-center relative overflow-hidden">
      {/* Background decorative rings */}
      <div className="absolute inset-0 flex items-center justify-center pointer-events-none">
        <div className="w-[600px] h-[600px] rounded-full border border-sky-500/5 absolute" />
        <div className="w-[400px] h-[400px] rounded-full border border-sky-500/8 absolute" />
        <div className="w-[200px] h-[200px] rounded-full border border-sky-500/10 absolute" />
        <div className="w-[800px] h-[800px] rounded-full border border-white/3 absolute animate-[spin_60s_linear_infinite]"
          style={{ borderTopColor: 'rgba(56,189,248,0.1)' }} />
      </div>

      {/* Corner decorations */}
      <div className="absolute top-0 left-0 w-32 h-32 border-r border-b border-sky-500/10 rounded-br-3xl" />
      <div className="absolute bottom-0 right-0 w-32 h-32 border-l border-t border-sky-500/10 rounded-tl-3xl" />

      {/* Top status bar */}
      <div className="absolute top-6 right-6 flex items-center gap-2">
        <div className="relative w-1.5 h-1.5">
          <span className="absolute inset-0 rounded-full bg-sky-400/40 animate-ping" />
          <span className="relative block w-1.5 h-1.5 rounded-full bg-sky-400" />
        </div>
        <span className="font-mono text-xs text-sky-500/60 uppercase tracking-widest">SYSTEM ONLINE</span>
      </div>

      {/* Main card */}
      <div className="relative z-10 w-full max-w-sm animate-fade-up">
        <div className="s-card p-8 text-center">
          {/* Glow top border accent */}
          <div className="absolute top-0 left-1/2 -translate-x-1/2 w-24 h-px bg-gradient-to-r from-transparent via-sky-500 to-transparent" />

          {/* Shield icon */}
          <div className="mx-auto mb-6 relative w-16 h-16">
            <div className="absolute inset-0 rounded-2xl bg-sky-500/10 animate-pulse-slow" />
            <div className="relative w-16 h-16 rounded-2xl bg-sky-500/8 border border-sky-500/20 flex items-center justify-center">
              <svg viewBox="0 0 32 32" fill="none" className="w-8 h-8">
                <path d="M16 3L5 8v7c0 6.5 5.5 12 11 13.5 5.5-1.5 11-7 11-13.5V8L16 3z"
                  fill="rgba(56,189,248,0.15)" stroke="#38BDF8" strokeWidth="1.5" strokeLinejoin="round"/>
                <path d="M11 16l3.5 3.5L21 13"
                  stroke="#38BDF8" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"/>
              </svg>
            </div>
          </div>

          <h1 className="font-display font-bold text-2xl text-white tracking-wide mb-1">
            SENTINEL
          </h1>
          <p className="font-mono text-xs text-sky-500/50 uppercase tracking-[0.2em] mb-2">
            Discord Security Platform
          </p>
          <p className="text-sm text-slate-500 mb-8 leading-relaxed">
            Advanced threat detection and automated moderation for your Discord community.
          </p>

          {/* Login button */}
          <button
            onClick={authService.login}
            className="w-full glow-btn bg-sky-500 hover:bg-sky-400 text-white font-display font-semibold text-sm py-3 rounded-lg transition-all duration-200 tracking-wide flex items-center justify-center gap-3"
          >
            <svg viewBox="0 0 24 24" fill="currentColor" className="w-4 h-4">
              <path d="M20.317 4.37a19.791 19.791 0 0 0-4.885-1.515.074.074 0 0 0-.079.037c-.21.375-.444.864-.608 1.25a18.27 18.27 0 0 0-5.487 0 12.64 12.64 0 0 0-.617-1.25.077.077 0 0 0-.079-.037A19.736 19.736 0 0 0 3.677 4.37a.07.07 0 0 0-.032.027C.533 9.046-.32 13.58.099 18.057c.002.022.015.042.028.056a19.9 19.9 0 0 0 5.993 3.03.077.077 0 0 0 .084-.028c.462-.63.874-1.295 1.226-1.994a.076.076 0 0 0-.041-.106 13.107 13.107 0 0 1-1.872-.892.077.077 0 0 1-.008-.128 10.2 10.2 0 0 0 .372-.292.074.074 0 0 1 .077-.01c3.928 1.793 8.18 1.793 12.062 0a.074.074 0 0 1 .078.01c.12.098.246.198.373.292a.077.077 0 0 1-.006.127 12.299 12.299 0 0 1-1.873.892.077.077 0 0 0-.041.107c.36.698.772 1.362 1.225 1.993a.076.076 0 0 0 .084.028 19.839 19.839 0 0 0 6.002-3.03.077.077 0 0 0 .032-.054c.5-5.177-.838-9.674-3.549-13.66a.061.061 0 0 0-.031-.03z"/>
            </svg>
            Continue with Discord
          </button>

          <p className="mt-4 font-mono text-xs text-slate-700">
            Secure OAuth2 · No password required
          </p>
        </div>

        {/* Bottom label */}
        <p className="text-center font-mono text-xs text-slate-700 mt-4 uppercase tracking-widest">
          SENTINEL BOT v1.0 · GOBOT.ID
        </p>
      </div>
    </div>
  )
}
