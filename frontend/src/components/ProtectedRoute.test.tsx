import { screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { tr } from '../i18n/tr'
import { ApiError } from '../services/apiClient'
import * as authService from '../services/authService'
import { getToken, saveToken } from '../services/tokenStorage'
import { renderApp } from '../test/renderApp'

vi.mock('../services/authService')
// The dashboard loads today's lesson; these tests do not need one.
vi.mock('../services/lessonService', () => ({ getToday: () => new Promise(() => {}), completeToday: vi.fn() }))

const EREN = { id: 7, username: 'eren', email: 'eren@example.com', cefrLevel: 'A1' as const, createdAt: '2026-01-01T00:00:00Z' }

beforeEach(() => {
  localStorage.clear()
  vi.resetAllMocks()
})

describe('route protection', () => {
  it('sends an anonymous visitor from the dashboard to the login page', () => {
    renderApp('/dashboard')

    expect(screen.getByText(tr.auth.loginTitle)).toBeInTheDocument()
    expect(authService.fetchCurrentUser).not.toHaveBeenCalled()
  })

  it('restores the session from a stored token', async () => {
    saveToken('token-123')
    vi.mocked(authService.fetchCurrentUser).mockResolvedValue(EREN)

    renderApp('/dashboard')

    expect(screen.getByRole('status')).toHaveTextContent(tr.common.loading)
    expect(await screen.findByText(tr.dashboard.welcome('eren'))).toBeInTheDocument()
  })

  it('throws away an expired token and shows the login page', async () => {
    saveToken('expired-token')
    vi.mocked(authService.fetchCurrentUser).mockRejectedValue(new ApiError(401, 'UNAUTHORIZED', 'Authentication is required'))

    renderApp('/dashboard')

    expect(await screen.findByText(tr.auth.loginTitle)).toBeInTheDocument()
    expect(getToken()).toBeNull()
  })

  it('logs out: forgets the token and returns to the login page', async () => {
    saveToken('token-123')
    vi.mocked(authService.fetchCurrentUser).mockResolvedValue(EREN)
    renderApp('/dashboard')

    await userEvent.setup().click(await screen.findByRole('button', { name: tr.auth.logout }))

    expect(screen.getByText(tr.auth.loginTitle)).toBeInTheDocument()
    expect(getToken()).toBeNull()
  })
})
