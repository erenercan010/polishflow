import { LoaderCircle } from 'lucide-react'
import { tr } from '../i18n/tr'

export function LoadingScreen() {
  return (
    <div role="status" className="flex min-h-screen items-center justify-center gap-2 bg-slate-50 text-slate-500">
      <LoaderCircle className="size-5 animate-spin" aria-hidden />
      <span>{tr.common.loading}</span>
    </div>
  )
}
