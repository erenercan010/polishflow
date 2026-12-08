import { tr } from '../i18n/tr'
import { ApiError } from '../services/apiClient'

/** Turns any thrown value into a Turkish message that is safe to show the user. */
export function toErrorMessage(error: unknown): string {
  if (error instanceof ApiError) {
    return tr.errors[error.code] ?? tr.errors.INTERNAL_ERROR
  }
  return tr.errors.INTERNAL_ERROR
}
