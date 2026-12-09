import { screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { tr } from '../i18n/tr'
import { ApiError } from '../services/apiClient'
import * as authService from '../services/authService'
import { getToken } from '../services/tokenStorage'
import { renderApp } from '../test/renderApp'

// Replace the real HTTP calls with fakes we control in each test.
vi.mock('../services/authService')
// The dashboard loads today's lesson; these tests do not need one.
vi.mock('../services/lessonService', () => ({ getToday: () => new Promise(() => {}), completeToday: vi.fn() }))

const EREN = { id: 7, username: 'eren', email: 'eren@example.com', cefrLevel: 'A1' as const, createdAt: '2026-01-01T00:00:00Z' }

beforeEach(() => {
  localStorage.clear()
  vi.resetAllMocks()
})

async function fillAndSubmit(email: string, password: string) {
  const user = userEvent.setup()
  if (email) await user.type(screen.getByLabelText(tr.auth.email), email)
  if (password) await user.type(screen.getByLabelText(tr.auth.password), password)
  await user.click(screen.getByRole('button', { name: tr.auth.loginButton }))
}

describe('LoginPage', () => {
  it('shows validation messages and does not call the server for an empty form', async () => {
    renderApp('/login')

    await fillAndSubmit('', '')

    expect(screen.getAllByText(tr.validation.required)).toHaveLength(2)
    expect(authService.login).not.toHaveBeenCalled()
  })

  it('rejects a malformed email address', async () => {
    renderApp('/login')

    await fillAndSubmit('not-an-email', 'secret-password')

    expect(screen.getByText(tr.validation.emailInvalid)).toBeInTheDocument()
    expect(authService.login).not.toHaveBeenCalled()
  })

  it('logs in, stores the token and opens the dashboard', async () => {
    vi.mocked(authService.login).mockResolvedValue({ token: 'token-123', user: EREN })
    renderApp('/login')

    await fillAndSubmit('eren@example.com', 'secret-password')

    expect(await screen.findByText(tr.dashboard.welcome('eren'))).toBeInTheDocument()
    expect(authService.login).toHaveBeenCalledWith({ email: 'eren@example.com', password: 'secret-password' })
    expect(getToken()).toBe('token-123')
  })

  it('shows a Turkish error when the credentials are wrong', async () => {
    vi.mocked(authService.login).mockRejectedValue(new ApiError(401, 'INVALID_CREDENTIALS', 'Invalid email or password'))
    renderApp('/login')

    await fillAndSubmit('eren@example.com', 'wrong-password')

    expect(await screen.findByRole('alert')).toHaveTextContent(tr.errors.INVALID_CREDENTIALS)
    expect(getToken()).toBeNull()
    // The button is usable again so the user can retry.
    expect(screen.getByRole('button', { name: tr.auth.loginButton })).toBeEnabled()
  })
})
