import { CircleCheck } from 'lucide-react'

/** A green confirmation such as "Word added". */
export function Notice({ message }: { message: string }) {
  return (
    <div role="status" className="flex items-center gap-2 rounded-lg bg-emerald-50 p-3 text-sm text-emerald-800">
      <CircleCheck className="size-4 shrink-0" aria-hidden />
      <span>{message}</span>
    </div>
  )
}
