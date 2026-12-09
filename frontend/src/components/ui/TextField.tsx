import { useId, type InputHTMLAttributes } from 'react'
import { FieldShell } from './FieldShell'
import { fieldClasses } from './fieldStyles'

interface TextFieldProps extends InputHTMLAttributes<HTMLInputElement> {
  label: string
  error?: string
  hint?: string
  optional?: boolean
  hideLabel?: boolean
}

export function TextField({ label, error, hint, optional, hideLabel, ...inputProps }: TextFieldProps) {
  const id = useId()
  return (
    <FieldShell id={id} label={label} error={error} hint={hint} optional={optional} hideLabel={hideLabel}>
      <input
        id={id}
        aria-invalid={error ? true : undefined}
        aria-describedby={error || hint ? `${id}-message` : undefined}
        className={fieldClasses(Boolean(error))}
        {...inputProps}
      />
    </FieldShell>
  )
}
