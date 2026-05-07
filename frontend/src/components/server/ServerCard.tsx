import type { ServerResponse } from '../../types/server'
import { Badge } from '../ui/Badge'
import { Button } from '../ui/Button'

interface ServerCardProps {
  server: ServerResponse
  onSubscribe?: (id: string) => void
  onManage?: (id: string) => void
  style?: React.CSSProperties
}

export function ServerCard({ server, onSubscribe, onManage, style }: ServerCardProps) {
  return (
    <div
      className="s-card p-4 flex items-center gap-4 group animate-fade-up"
      style={style}
    >
      {/* Icon */}
      <div className="relative shrink-0">
        <div className={`w-12 h-12 rounded-xl overflow-hidden flex items-center justify-center font-display font-bold text-lg ${
          server.subscribed
            ? 'bg-sky-500/10 border border-sky-500/20 text-sky-400'
            : 'bg-white/5 border border-white/8 text-slate-500'
        }`}>
          {server.iconURL ? (
            <img src={server.iconURL} alt={server.name} className="w-full h-full object-cover" />
          ) : (
            server.name[0].toUpperCase()
          )}
        </div>
        {server.subscribed && (
          <div className="absolute -bottom-0.5 -right-0.5 w-3.5 h-3.5 rounded-full bg-[#07090F] flex items-center justify-center">
            <div className="relative w-2 h-2">
              <span className="absolute inset-0 rounded-full bg-emerald-500/40 animate-ping" />
              <span className="relative block w-2 h-2 rounded-full bg-emerald-400" />
            </div>
          </div>
        )}
      </div>

      {/* Info */}
      <div className="flex-1 min-w-0">
        <p className="font-display font-semibold text-slate-100 text-sm truncate">{server.name}</p>
        <p className="font-mono text-xs text-slate-600 truncate mt-0.5">{server.id}</p>
      </div>

      {/* Status + Actions */}
      <div className="flex items-center gap-3 shrink-0">
        <Badge variant={server.subscribed ? 'success' : 'warning'} dot>
          {server.subscribed ? 'Active' : 'Inactive'}
        </Badge>
        {server.subscribed ? (
          <Button variant="outline" size="sm" onClick={() => onManage?.(server.id)}>
            Manage →
          </Button>
        ) : (
          <Button size="sm" onClick={() => onSubscribe?.(server.id)}>
            Activate
          </Button>
        )}
      </div>
    </div>
  )
}
