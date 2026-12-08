import { useId, type InputHTMLAttributes } from 'react'

interface TextFieldProps extends InputHTMLAttributes<HTMLInputElement> {
  label: string
  error?: string
  hint?: string
}

/** A labelled input that shows either a hint or, when invalid, an error below it. */
export function TextField({ label, error, hint, ...inputProps }: TextFieldProps) {
  const id = useId()
  const messageId = `${id}-message`
  const message = error ?? hint

  return (
    <div>
      <label htmlFor={id} className="block text-sm font-medium text-slate-700">
        {label}
      </label>
      <input
        id={id}
        aria-invalid={error ? true : undefined}
        aria-describedby={message ? messageId : undefined}
        className={[
          'mt-1 block w-full rounded-lg border bg-white px-3 py-2.5 text-slate-900 placeholder:text-slate-400',
          'focus:outline-2 focus:outline-offset-0',
          error
            ? 'border-red-400 focus:outline-red-500'
            : 'border-slate-300 focus:border-indigo-500 focus:outline-indigo-500',
        ].join(' ')}
        {...inputProps}
      />
      {message && (
        <p id={messageId} className={`mt-1 text-sm ${error ? 'text-red-600' : 'text-slate-500'}`}>
          {message}
        </p>
      )}
    </div>
  )
}
