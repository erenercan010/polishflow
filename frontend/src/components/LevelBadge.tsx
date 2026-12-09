import type { CefrLevel } from '../types/catalog'

const COLORS: Record<CefrLevel, string> = {
  A1: 'bg-emerald-50 text-emerald-700 ring-emerald-200',
  A2: 'bg-sky-50 text-sky-700 ring-sky-200',
  B1: 'bg-amber-50 text-amber-700 ring-amber-200',
  B2: 'bg-rose-50 text-rose-700 ring-rose-200',
}

export function LevelBadge({ level }: { level: CefrLevel }) {
  return (
    <span className={`inline-flex rounded-full px-2 py-0.5 text-xs font-semibold ring-1 ${COLORS[level]}`}>
      {level}
    </span>
  )
}
