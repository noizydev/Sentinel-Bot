import type { Violation, ViolationType } from '../../types/violation'
import { Badge } from '../ui/Badge'
import { Button } from '../ui/Button'

const actionLabel: Record<number, string> = { 1: 'TIMEOUT', 2: 'KICK', 3: 'BAN' }
const typeBadge: Record<ViolationType, 'info' | 'warning' | 'danger'> = {
  MINOR: 'info',
  MEDIUM: 'warning',
  MAJOR: 'danger',
}

function timeAgo(ts: string) {
  const diff = Date.now() - new Date(ts).getTime()
  const mins = Math.floor(diff / 60000)
  if (mins < 60) return `${mins}m ago`
  const hrs = Math.floor(mins / 60)
  if (hrs < 24) return `${hrs}h ago`
  return `${Math.floor(hrs / 24)}d ago`
}

interface ViolationRowProps {
  violation: Violation
  onRemove?: (id: string) => void
  index?: number
}

export function ViolationRow({ violation, onRemove, index = 0 }: ViolationRowProps) {
  return (
    <div
      className="flex items-center gap-4 py-3 border-b border-white/5 last:border-0 group animate-fade-up"
      style={{ animationDelay: `${index * 0.05}s`, animationFillMode: 'both' }}
    >
      {/* Severity */}
      <Badge variant={typeBadge[violation.type]}>{violation.type}</Badge>

      {/* Action taken */}
      <span className="font-mono text-xs text-slate-600 w-16 shrink-0">
        {actionLabel[violation.action] ?? 'N/A'}
      </span>

      {/* Info */}
      <div className="flex-1 min-w-0">
        <p className="text-sm text-slate-200 truncate">{violation.reason}</p>
        <p className="font-mono text-xs text-slate-600 truncate mt-0.5">uid: {violation.userId}</p>
      </div>

      {/* Timestamp */}
      <span className="font-mono text-xs text-slate-600 shrink-0 tabular-nums">
        {timeAgo(violation.timestamp)}
      </span>

      {/* Remove */}
      <Button
        variant="danger"
        size="sm"
        onClick={() => onRemove?.(violation.id)}
        className="opacity-0 group-hover:opacity-100 transition-opacity"
      >
        Remove
      </Button>
    </div>
  )
}
