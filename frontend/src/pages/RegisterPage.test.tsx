import { screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { tr } from '../i18n/tr'
import { ApiError } from '../services/apiClient'
import * as authService from '../services/authService'
import { renderApp } from '../test/renderApp'

vi.mock('../services/authService')
// The dashboard loads today's lesson; these tests do not need one.
vi.mock('../services/lessonService', () => ({ getToday: () => new Promise(() => {}), completeToday: vi.fn() }))

const EREN = { id: 7, username: 'eren', email: 'eren@example.com', cefrLevel: null, createdAt: '2026-01-01T00:00:00Z' }

beforeEach(() => {
  localStorage.clear()
  vi.resetAllMocks()
})

async function fillAndSubmit(values: { username: string; email: string; password: string; confirm: string }) {
  const user = userEvent.setup()
  await user.type(screen.getByLabelText(tr.auth.username), values.username)
  await user.type(screen.getByLabelText(tr.auth.email), values.email)
  await user.type(screen.getByLabelText(tr.auth.password), values.password)
  await user.type(screen.getByLabelText(tr.auth.passwordConfirm), values.confirm)
  await user.click(screen.getByRole('button', { name: tr.auth.registerButton }))
}

describe('RegisterPage', () => {
  it('rejects a short password and mismatching confirmation without calling the server', async () => {
    renderApp('/register')

    await fillAndSubmit({ username: 'eren', email: 'eren@example.com', password: 'short', confirm: 'other' })

    expect(screen.getByText(tr.validation.passwordLength)).toBeInTheDocument()
    expect(screen.getByText(tr.validation.passwordMismatch)).toBeInTheDocument()
    expect(authService.register).not.toHaveBeenCalled()
  })

  it('creates the account and asks for the level', async () => {
    vi.mocked(authService.register).mockResolvedValue({ token: 'token-123', user: EREN })
    renderApp('/register')

    await fillAndSubmit({
      username: 'eren',
      email: 'eren@example.com',
      password: 'secret-password',
      confirm: 'secret-password',
    })

    expect(await screen.findByText(tr.onboarding.description)).toBeInTheDocument()
    expect(authService.register).toHaveBeenCalledWith({
      username: 'eren',
      email: 'eren@example.com',
      password: 'secret-password',
    })
  })

  it('shows "email already registered" next to the email field', async () => {
    vi.mocked(authService.register).mockRejectedValue(new ApiError(409, 'EMAIL_TAKEN', 'Email is already registered'))
    renderApp('/register')

    await fillAndSubmit({
      username: 'eren',
      email: 'eren@example.com',
      password: 'secret-password',
      confirm: 'secret-password',
    })

    expect(await screen.findByText(tr.errors.EMAIL_TAKEN)).toBeInTheDocument()
    expect(screen.getByLabelText(tr.auth.email)).toBeInvalid()
  })
})
