import type { ReactNode } from 'react'
import { tr } from '../../i18n/tr'

interface FieldShellProps {
  id: string
  label: string
  error?: string
  hint?: string
  optional?: boolean
  /** Hide the label visually but keep it for screen readers (used in filter bars). */
  hideLabel?: boolean
  children: ReactNode
}

/** Label above, control in the middle, hint or error below. Used by every form control. */
export function FieldShell({ id, label, error, hint, optional, hideLabel, children }: FieldShellProps) {
  const message = error ?? hint
  return (
    <div>
      <label htmlFor={id} className={hideLabel ? 'sr-only' : 'block text-sm font-medium text-slate-700'}>
        {label}
        {optional && <span className="ml-1 font-normal text-slate-400">({tr.common.optional})</span>}
      </label>
      {children}
      {message && (
        <p id={`${id}-message`} className={`mt-1 text-sm ${error ? 'text-red-600' : 'text-slate-500'}`}>
          {message}
        </p>
      )}
    </div>
  )
}
