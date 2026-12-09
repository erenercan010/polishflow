import type { ReactNode } from 'react'

interface StatTileProps {
  icon: ReactNode
  label: string
  value: ReactNode
  hint?: string
  action?: ReactNode
}

export function StatTile({ icon, label, value, hint, action }: StatTileProps) {
  return (
    <div className="flex items-start gap-3 rounded-2xl bg-white p-4 shadow-sm ring-1 ring-slate-200">
      <div className="flex size-10 shrink-0 items-center justify-center rounded-xl bg-indigo-50 text-indigo-600">
        {icon}
      </div>
      <div className="min-w-0">
        <p className="text-sm text-slate-500">{label}</p>
        <p className="text-xl font-semibold text-slate-900">{value}</p>
        {hint && <p className="text-xs text-slate-400">{hint}</p>}
        {action && <div className="mt-1">{action}</div>}
      </div>
    </div>
  )
}
