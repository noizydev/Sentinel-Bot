import { useNavigate } from 'react-router-dom'
import { useServers } from '../hooks/useServers'
import { Navbar } from '../components/layout/Navbar'
import { ServerCard } from '../components/server/ServerCard'

export function ServerListPage() {
  const { servers, loading, subscribe } = useServers()
  const navigate = useNavigate()

  const subscribed = servers.filter(s => s.subscribed)
  const unsubscribed = servers.filter(s => !s.subscribed)

  if (loading) {
    return (
      <div className="min-h-screen bg-[#07090F]">
        <Navbar />
        <div className="flex items-center justify-center h-64">
          <div className="w-8 h-8 border-2 border-sky-500/30 border-t-sky-500 rounded-full animate-spin" />
        </div>
      </div>
    )
  }

  return (
    <div className="min-h-screen bg-[#07090F] grid-bg">
      <Navbar />

      <div className="max-w-3xl mx-auto px-6 py-10">
        {/* Header */}
        <div className="mb-8 animate-fade-up">
          <div className="flex items-center gap-3 mb-2">
            <div className="h-px flex-1 bg-gradient-to-r from-transparent to-sky-500/20" />
            <span className="font-mono text-xs text-sky-500/40 uppercase tracking-widest">Command Hub</span>
            <div className="h-px flex-1 bg-gradient-to-l from-transparent to-sky-500/20" />
          </div>
          <h1 className="font-display font-bold text-3xl text-white mt-4">Server Management</h1>
          <p className="text-slate-500 text-sm mt-1">
            {subscribed.length} server{subscribed.length !== 1 ? 's' : ''} under Sentinel protection
          </p>
        </div>

        {/* Stats bar */}
        <div className="grid grid-cols-3 gap-3 mb-8 animate-fade-up-delay-1">
          {[
            { label: 'Total Servers', value: servers.length },
            { label: 'Protected', value: subscribed.length },
            { label: 'Unprotected', value: unsubscribed.length },
          ].map(stat => (
            <div key={stat.label} className="s-card p-4 text-center">
              <p className="font-display font-bold text-2xl text-white">{stat.value}</p>
              <p className="font-mono text-xs text-slate-600 uppercase tracking-wider mt-1">{stat.label}</p>
            </div>
          ))}
        </div>

        {/* Server list */}
        {subscribed.length > 0 && (
          <div className="mb-6">
            <p className="font-mono text-xs text-emerald-500/60 uppercase tracking-widest mb-3">
              ● Protected
            </p>
            <div className="flex flex-col gap-2">
              {subscribed.map((s, i) => (
                <ServerCard
                  key={s.id}
                  server={s}
                  onManage={id => navigate(`/dashboard/${id}`)}
                  style={{ animationDelay: `${i * 0.06}s`, animationFillMode: 'both' }}
                />
              ))}
            </div>
          </div>
        )}

        {unsubscribed.length > 0 && (
          <div>
            <p className="font-mono text-xs text-amber-500/60 uppercase tracking-widest mb-3">
              ○ Unprotected
            </p>
            <div className="flex flex-col gap-2">
              {unsubscribed.map((s, i) => (
                <ServerCard
                  key={s.id}
                  server={s}
                  onSubscribe={subscribe}
                  style={{ animationDelay: `${(subscribed.length + i) * 0.06}s`, animationFillMode: 'both' }}
                />
              ))}
            </div>
          </div>
        )}

        {servers.length === 0 && (
          <div className="s-card p-12 text-center">
            <p className="font-mono text-xs text-slate-600 uppercase tracking-widest">No servers found</p>
          </div>
        )}
      </div>
    </div>
  )
}
