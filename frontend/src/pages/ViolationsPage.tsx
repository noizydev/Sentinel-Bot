import { useParams, useNavigate } from 'react-router-dom'
import { useViolations } from '../hooks/useViolations'
import { Navbar } from '../components/layout/Navbar'
import { Card, CardHeader, CardTitle } from '../components/ui/Card'
import { ViolationRow } from '../components/server/ViolationRow'
import { StatusDot } from '../components/ui/StatusDot'

export function ViolationsPage() {
  const { serverId } = useParams<{ serverId: string }>()
  const { violations, loading, remove } = useViolations(serverId!)
  const navigate = useNavigate()

  const minorCount = violations.filter(v => v.type === 'MINOR').length
  const mediumCount = violations.filter(v => v.type === 'MEDIUM').length
  const majorCount = violations.filter(v => v.type === 'MAJOR').length

  return (
    <div className="min-h-screen bg-[#07090F] grid-bg">
      <Navbar />

      <div className="max-w-4xl mx-auto px-6 py-10">
        {/* Header */}
        <div className="flex items-center justify-between mb-8 animate-fade-up">
          <div>
            <button
              onClick={() => navigate(`/dashboard/${serverId}`)}
              className="font-mono text-xs text-slate-600 hover:text-sky-400 transition-colors uppercase tracking-wider mb-2 flex items-center gap-1"
            >
              ← Back
            </button>
            <h1 className="font-display font-bold text-2xl text-white">Violations</h1>
            <p className="font-mono text-xs text-slate-600 mt-1">{serverId}</p>
          </div>
          <StatusDot active label="LIVE" />
        </div>

        {/* Stats */}
        <div className="grid grid-cols-3 gap-3 mb-6 animate-fade-up-delay-1">
          {[
            { label: 'Minor', count: minorCount, color: 'text-sky-400', bg: 'bg-sky-500/8' },
            { label: 'Medium', count: mediumCount, color: 'text-amber-400', bg: 'bg-amber-500/8' },
            { label: 'Major', count: majorCount, color: 'text-red-400', bg: 'bg-red-500/8' },
          ].map(s => (
            <div key={s.label} className={`s-card p-4 text-center ${s.bg}`}>
              <p className={`font-display font-bold text-2xl ${s.color}`}>{s.count}</p>
              <p className="font-mono text-xs text-slate-600 uppercase tracking-wider mt-1">{s.label}</p>
            </div>
          ))}
        </div>

        {/* Violation list */}
        <Card className="animate-fade-up-delay-2">
          <CardHeader>
            <CardTitle>Violation Log</CardTitle>
            <span className="font-mono text-xs text-slate-600">{violations.length} total</span>
          </CardHeader>

          {loading && (
            <div className="flex items-center justify-center py-12">
              <div className="w-6 h-6 border-2 border-sky-500/30 border-t-sky-500 rounded-full animate-spin" />
            </div>
          )}

          {!loading && violations.length === 0 && (
            <div className="text-center py-12">
              <div className="w-10 h-10 rounded-full bg-emerald-500/10 border border-emerald-500/20 flex items-center justify-center mx-auto mb-3">
                <svg viewBox="0 0 20 20" fill="none" className="w-5 h-5 text-emerald-400">
                  <path d="M9 12l2 2 4-4" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round"/>
                  <path d="M10 2L4 5v4c0 4 2.5 6.5 6 7.5 3.5-1 6-3.5 6-7.5V5L10 2z"
                    stroke="currentColor" strokeWidth="1.5" strokeLinejoin="round"/>
                </svg>
              </div>
              <p className="font-mono text-xs text-slate-600 uppercase tracking-widest">No violations recorded</p>
            </div>
          )}

          {violations.map((v, i) => (
            <ViolationRow key={v.id} violation={v} onRemove={remove} index={i} />
          ))}
        </Card>
      </div>
    </div>
  )
}
