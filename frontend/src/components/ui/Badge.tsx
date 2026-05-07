type BadgeVariant = 'success' | 'warning' | 'danger' | 'info'

const variantClass: Record<BadgeVariant, string> = {
  success: 's-tag s-tag-success',
  warning: 's-tag s-tag-warning',
  danger: 's-tag s-tag-danger',
  info: 's-tag s-tag-info',
}

interface BadgeProps {
  children: React.ReactNode
  variant?: BadgeVariant
  dot?: boolean
}

export function Badge({ children, variant = 'info', dot }: BadgeProps) {
  return (
    <span className={variantClass[variant]}>
      {dot && (
        <span
          className={`inline-block w-1.5 h-1.5 rounded-full ${
            variant === 'success' ? 'bg-emerald-400' :
            variant === 'warning' ? 'bg-amber-400' :
            variant === 'danger' ? 'bg-red-400' : 'bg-sky-400'
          }`}
        />
      )}
      {children}
    </span>
  )
}
