import { useId, type SelectHTMLAttributes } from 'react'
import { FieldShell } from './FieldShell'
import { fieldClasses } from './fieldStyles'

export interface SelectOption {
  value: string
  label: string
}

interface SelectProps extends SelectHTMLAttributes<HTMLSelectElement> {
  label: string
  options: SelectOption[]
  error?: string
  hideLabel?: boolean
}

export function Select({ label, options, error, hideLabel, ...selectProps }: SelectProps) {
  const id = useId()
  return (
    <FieldShell id={id} label={label} error={error} hideLabel={hideLabel}>
      <select
        id={id}
        aria-invalid={error ? true : undefined}
        aria-describedby={error ? `${id}-message` : undefined}
        className={fieldClasses(Boolean(error))}
        {...selectProps}
      >
        {options.map((option) => (
          <option key={option.value} value={option.value}>
            {option.label}
          </option>
        ))}
      </select>
    </FieldShell>
  )
}
