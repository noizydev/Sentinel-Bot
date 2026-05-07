interface StatusDotProps {
  active: boolean
  label?: string
}

export function StatusDot({ active, label }: StatusDotProps) {
  return (
    <div className="flex items-center gap-2">
      <div className="relative w-2 h-2">
        {active && (
          <span className="absolute inset-0 rounded-full bg-emerald-500/40 animate-ping" />
        )}
        <span className={`relative block w-2 h-2 rounded-full ${active ? 'bg-emerald-400' : 'bg-slate-600'}`} />
      </div>
      {label && (
        <span className={`text-xs font-mono ${active ? 'text-emerald-400' : 'text-slate-500'}`}>
          {label}
        </span>
      )}
    </div>
  )
}
