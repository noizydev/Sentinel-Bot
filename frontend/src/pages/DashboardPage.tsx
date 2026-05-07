import { useParams, Link, useNavigate } from 'react-router-dom'
import { Navbar } from '../components/layout/Navbar'
import { Card } from '../components/ui/Card'
import { StatusDot } from '../components/ui/StatusDot'

interface NavTile {
  to: string
  icon: React.ReactNode
  label: string
  description: string
  accent: string
}

export function DashboardPage() {
  const { serverId } = useParams<{ serverId: string }>()
  const navigate = useNavigate()

  const tiles: NavTile[] = [
    {
      to: `/dashboard/${serverId}/violations`,
      label: 'Violations',
      description: 'View and manage member violation history',
      accent: 'text-red-400 group-hover:text-red-300',
      icon: (
        <svg viewBox="0 0 24 24" fill="none" className="w-6 h-6">
          <path d="M12 9v4m0 4h.01M10.29 3.86L1.82 18a2 2 0 001.71 3h16.94a2 2 0 001.71-3L13.71 3.86a2 2 0 00-3.42 0z"
            stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round"/>
        </svg>
      ),
    },
    {
      to: `/dashboard/${serverId}/settings`,
      label: 'Filter Settings',
      description: 'Configure badwords and whitelist rules',
      accent: 'text-sky-400 group-hover:text-sky-300',
      icon: (
        <svg viewBox="0 0 24 24" fill="none" className="w-6 h-6">
          <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 3c1.66 0 3 1.34 3 3s-1.34 3-3 3-3-1.34-3-3 1.34-3 3-3zm0 14.2c-2.5 0-4.71-1.28-6-3.22.03-1.99 4-3.08 6-3.08 1.99 0 5.97 1.09 6 3.08-1.29 1.94-3.5 3.22-6 3.22z"
            fill="currentColor" fillOpacity="0.6"/>
          <circle cx="12" cy="8" r="2.5" fill="currentColor" fillOpacity="0.4"/>
        </svg>
      ),
    },
  ]

  return (
    <div className="min-h-screen bg-[#07090F] grid-bg">
      <Navbar />

      <div className="max-w-4xl mx-auto px-6 py-10">
        {/* Breadcrumb */}
        <div className="flex items-center gap-2 mb-8 animate-fade-up">
          <button onClick={() => navigate('/servers')}
            className="font-mono text-xs text-slate-600 hover:text-sky-400 transition-colors uppercase tracking-wider">
            Servers
          </button>
          <span className="text-slate-700">/</span>
          <span className="font-mono text-xs text-slate-400 uppercase tracking-wider">{serverId}</span>
        </div>

        {/* Server status header */}
        <div className="s-card p-6 mb-6 animate-fade-up-delay-1 relative overflow-hidden">
          <div className="absolute top-0 left-0 right-0 h-px bg-gradient-to-r from-transparent via-sky-500/40 to-transparent" />
          <div className="flex items-center justify-between">
            <div>
              <h1 className="font-display font-bold text-2xl text-white mb-1">Server Dashboard</h1>
              <p className="font-mono text-xs text-slate-600">{serverId}</p>
            </div>
            <div className="flex flex-col items-end gap-2">
              <StatusDot active label="PROTECTION ACTIVE" />
              <span className="font-mono text-xs text-slate-700">Subscription active</span>
            </div>
          </div>

          {/* Threat level indicator — the unforgettable element */}
          <div className="mt-6 flex items-center gap-4">
            <div className="relative w-16 h-16">
              <svg viewBox="0 0 56 56" className="w-16 h-16 -rotate-90">
                <circle cx="28" cy="28" r="24" fill="none" stroke="rgba(255,255,255,0.05)" strokeWidth="4"/>
                <circle cx="28" cy="28" r="24" fill="none" stroke="#34D399" strokeWidth="4"
                  strokeDasharray="150.8" strokeDashoffset="37.7"
                  strokeLinecap="round"
                  style={{ transition: 'stroke-dashoffset 1s ease', filter: 'drop-shadow(0 0 6px rgba(52,211,153,0.5))' }}
                />
              </svg>
              <div className="absolute inset-0 flex items-center justify-center">
                <span className="font-display font-bold text-xs text-emerald-400">75%</span>
              </div>
            </div>
            <div>
              <p className="font-display font-semibold text-sm text-slate-200">Threat Level: LOW</p>
              <p className="text-xs text-slate-600 mt-0.5">Your server is well protected</p>
            </div>
          </div>
        </div>

        {/* Navigation tiles */}
        <div className="grid grid-cols-2 gap-4 animate-fade-up-delay-2">
          {tiles.map(tile => (
            <Link key={tile.to} to={tile.to}>
              <div className="s-card p-6 group cursor-pointer h-full flex flex-col gap-3 hover:border-sky-500/20 transition-all duration-200">
                <div className={`transition-colors duration-200 ${tile.accent}`}>
                  {tile.icon}
                </div>
                <div>
                  <h3 className="font-display font-semibold text-slate-100 text-sm mb-1">{tile.label}</h3>
                  <p className="text-xs text-slate-600 leading-relaxed">{tile.description}</p>
                </div>
                <div className="mt-auto pt-2 flex items-center gap-1">
                  <span className="font-mono text-xs text-slate-700 group-hover:text-sky-500 transition-colors">
                    Open →
                  </span>
                </div>
              </div>
            </Link>
          ))}
        </div>
      </div>
    </div>
  )
}
