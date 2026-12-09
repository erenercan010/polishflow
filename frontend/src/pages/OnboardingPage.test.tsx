import { screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { tr } from '../i18n/tr'
import { ApiError } from '../services/apiClient'
import * as authService from '../services/authService'
import { saveToken } from '../services/tokenStorage'
import * as userService from '../services/userService'
import { renderApp } from '../test/renderApp'

vi.mock('../services/authService')
// The dashboard loads today's lesson; these tests do not need one.
vi.mock('../services/lessonService', () => ({ getToday: () => new Promise(() => {}), completeToday: vi.fn() }))
vi.mock('../services/userService')

const NEW_USER = { id: 7, username: 'eren', email: 'eren@example.com', cefrLevel: null, createdAt: '2026-01-01T00:00:00Z' }

beforeEach(() => {
  localStorage.clear()
  vi.resetAllMocks()
  saveToken('token-123')
})

describe('choosing a level', () => {
  it('sends a user without a level to onboarding instead of the dashboard', async () => {
    vi.mocked(authService.fetchCurrentUser).mockResolvedValue(NEW_USER)

    renderApp('/dashboard')

    expect(await screen.findByText(tr.onboarding.description)).toBeInTheDocument()
    expect(screen.getByRole('button', { name: tr.onboarding.start })).toBeDisabled()
  })

  it('saves the chosen level and opens the dashboard', async () => {
    vi.mocked(authService.fetchCurrentUser).mockResolvedValue(NEW_USER)
    vi.mocked(userService.updateLevel).mockResolvedValue({ ...NEW_USER, cefrLevel: 'A2' })
    const user = userEvent.setup()
    renderApp('/onboarding')

    await user.click(await screen.findByRole('radio', { name: /^A2/ }))
    await user.click(screen.getByRole('button', { name: tr.onboarding.start }))

    expect(await screen.findByText(tr.dashboard.yourLevel)).toBeInTheDocument()
    expect(userService.updateLevel).toHaveBeenCalledWith('A2')
  })

  it('shows an error and stays on the page when saving fails', async () => {
    vi.mocked(authService.fetchCurrentUser).mockResolvedValue(NEW_USER)
    vi.mocked(userService.updateLevel).mockRejectedValue(new ApiError(500, 'INTERNAL_ERROR', 'boom'))
    const user = userEvent.setup()
    renderApp('/onboarding')

    await user.click(await screen.findByRole('radio', { name: /^B1/ }))
    await user.click(screen.getByRole('button', { name: tr.onboarding.start }))

    expect(await screen.findByRole('alert')).toHaveTextContent(tr.errors.INTERNAL_ERROR)
    expect(screen.getByText(tr.onboarding.description)).toBeInTheDocument()
  })

  it('skips onboarding for a user who already has a level', async () => {
    vi.mocked(authService.fetchCurrentUser).mockResolvedValue({ ...NEW_USER, cefrLevel: 'B2' })

    renderApp('/onboarding')

    expect(await screen.findByText(tr.dashboard.yourLevel)).toBeInTheDocument()
  })

  it('changes the level from the settings page', async () => {
    vi.mocked(authService.fetchCurrentUser).mockResolvedValue({ ...NEW_USER, cefrLevel: 'A1' })
    vi.mocked(userService.updateLevel).mockResolvedValue({ ...NEW_USER, cefrLevel: 'B1' })
    const user = userEvent.setup()
    renderApp('/settings')

    const save = await screen.findByRole('button', { name: tr.common.save })
    expect(save).toBeDisabled()
    await user.click(screen.getByRole('radio', { name: /^B1/ }))
    await user.click(save)

    expect(await screen.findByText(tr.settings.levelSaved)).toBeInTheDocument()
    expect(userService.updateLevel).toHaveBeenCalledWith('B1')
  })
})
