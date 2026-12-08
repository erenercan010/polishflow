import { CircleCheck, CircleX, LoaderCircle } from 'lucide-react'
import { tr } from '../i18n/tr'

export type Status = 'checking' | 'up' | 'down'

interface StatusRowProps {
  label: string
  status: Status
}

export function StatusRow({ label, status }: StatusRowProps) {
  return (
    <li className="flex items-center justify-between py-3">
      <span className="text-slate-700">{label}</span>
      <span className="flex items-center gap-2 text-sm font-medium">
        {status === 'checking' && (
          <>
            <LoaderCircle className="size-4 animate-spin text-slate-400" aria-hidden />
            <span className="text-slate-500">{tr.setup.checking}</span>
          </>
        )}
        {status === 'up' && (
          <>
            <CircleCheck className="size-4 text-emerald-600" aria-hidden />
            <span className="text-emerald-700">{tr.setup.up}</span>
          </>
        )}
        {status === 'down' && (
          <>
            <CircleX className="size-4 text-red-600" aria-hidden />
            <span className="text-red-700">{tr.setup.down}</span>
          </>
        )}
      </span>
    </li>
  )
}
