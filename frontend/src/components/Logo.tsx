import { Languages } from 'lucide-react'
import { tr } from '../i18n/tr'

export function Logo() {
  return (
    <span className="inline-flex items-center gap-2 text-lg font-semibold text-slate-900">
      <span className="flex size-8 items-center justify-center rounded-lg bg-indigo-600 text-white">
        <Languages className="size-5" aria-hidden />
      </span>
      {tr.appName}
    </span>
  )
}
