import { tr } from '../i18n/tr'

/**
 * These rules repeat the backend's RegisterRequest rules. The browser checks
 * give instant feedback; the backend checks are the ones that actually protect
 * the data, because anyone can call the API without using this page.
 *
 * Each function returns an error message, or undefined when the value is fine.
 */

const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
const USERNAME_PATTERN = /^[A-Za-z0-9._-]+$/

export function validateEmail(email: string): string | undefined {
  if (!email.trim()) return tr.validation.required
  if (!EMAIL_PATTERN.test(email.trim())) return tr.validation.emailInvalid
  return undefined
}

export function validateUsername(username: string): string | undefined {
  const value = username.trim()
  if (!value) return tr.validation.required
  if (value.length < 3 || value.length > 50) return tr.validation.usernameLength
  if (!USERNAME_PATTERN.test(value)) return tr.validation.usernameCharacters
  return undefined
}

export function validatePassword(password: string): string | undefined {
  if (!password) return tr.validation.required
  if (password.length < 8 || password.length > 72) return tr.validation.passwordLength
  return undefined
}

export function validateRequired(value: string): string | undefined {
  return value ? undefined : tr.validation.required
}

export function validateMaxLength(value: string, max: number): string | undefined {
  return value.trim().length > max ? tr.validation.maxLength(max) : undefined
}

export function validateRequiredText(value: string, max: number): string | undefined {
  if (!value.trim()) return tr.validation.required
  return validateMaxLength(value, max)
}
