import { useId, type TextareaHTMLAttributes } from 'react'
import { FieldShell } from './FieldShell'
import { fieldClasses } from './fieldStyles'

interface TextAreaProps extends TextareaHTMLAttributes<HTMLTextAreaElement> {
  label: string
  error?: string
  optional?: boolean
}

export function TextArea({ label, error, optional, rows = 2, ...textAreaProps }: TextAreaProps) {
  const id = useId()
  return (
    <FieldShell id={id} label={label} error={error} optional={optional}>
      <textarea
        id={id}
        rows={rows}
        aria-invalid={error ? true : undefined}
        aria-describedby={error ? `${id}-message` : undefined}
        className={fieldClasses(Boolean(error))}
        {...textAreaProps}
      />
    </FieldShell>
  )
}
