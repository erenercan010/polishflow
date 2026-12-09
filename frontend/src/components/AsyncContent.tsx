import { LoaderCircle } from 'lucide-react'
import type { ReactNode } from 'react'
import { tr } from '../i18n/tr'
import { toErrorMessage } from '../utils/errorMessages'
import { Alert } from './ui/Alert'
import { Button } from './ui/Button'

interface AsyncContentProps {
  loading: boolean
  error: unknown
  onRetry: () => void
  children: ReactNode
}

/** Shows a spinner, an error with a retry button, or the content once it has loaded. */
export function AsyncContent({ loading, error, onRetry, children }: AsyncContentProps) {
  if (error) {
    return (
      <div className="space-y-3">
        <Alert message={toErrorMessage(error)} />
        <Button variant="secondary" onClick={onRetry}>
          {tr.common.retry}
        </Button>
      </div>
    )
  }
  if (loading) {
    return (
      <div role="status" className="flex items-center justify-center gap-2 py-16 text-slate-500">
        <LoaderCircle className="size-5 animate-spin" aria-hidden />
        <span>{tr.common.loading}</span>
      </div>
    )
  }
  return <>{children}</>
}
