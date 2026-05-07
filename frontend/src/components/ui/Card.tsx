interface CardProps {
  children: React.ReactNode
  className?: string
  scanlines?: boolean
  onClick?: () => void
}

export function Card({ children, className = '', scanlines, onClick }: CardProps) {
  return (
    <div
      className={`s-card p-5 ${scanlines ? 'scanlines' : ''} ${onClick ? 'cursor-pointer' : ''} ${className}`}
      onClick={onClick}
    >
      {children}
    </div>
  )
}

export function CardHeader({ children, className = '' }: { children: React.ReactNode; className?: string }) {
  return (
    <div className={`flex items-center justify-between mb-4 ${className}`}>
      {children}
    </div>
  )
}

export function CardTitle({ children }: { children: React.ReactNode }) {
  return (
    <h3 className="font-display font-semibold text-slate-100 text-sm tracking-wide uppercase">
      {children}
    </h3>
  )
}
