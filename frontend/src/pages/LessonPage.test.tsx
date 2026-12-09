import { screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { tr } from '../i18n/tr'
import { ApiError } from '../services/apiClient'
import * as authService from '../services/authService'
import * as lessonService from '../services/lessonService'
import { saveToken } from '../services/tokenStorage'
import { renderApp } from '../test/renderApp'
import { dailyLesson, today } from '../test/lessonFixtures'

vi.mock('../services/authService')
vi.mock('../services/lessonService')

const EREN = { id: 7, username: 'eren', email: 'eren@example.com', cefrLevel: 'A1' as const, createdAt: '2026-01-01T00:00:00Z' }

beforeEach(() => {
  localStorage.clear()
  vi.resetAllMocks()
  saveToken('token-123')
  vi.mocked(authService.fetchCurrentUser).mockResolvedValue(EREN)
})

describe('Lesson page', () => {
  it('goes through the words, then the expressions, and completes the lesson', async () => {
    vi.mocked(lessonService.getToday).mockResolvedValue(today(dailyLesson()))
    vi.mocked(lessonService.completeToday).mockResolvedValue(today(dailyLesson('2026-12-09T08:00:00Z')))
    const user = userEvent.setup()
    renderApp('/lesson')

    expect(await screen.findByRole('heading', { name: 'chleb' })).toBeInTheDocument()
    expect(screen.getByText(tr.lesson.wordStep(1, 2))).toBeInTheDocument()
    expect(screen.getByRole('button', { name: tr.common.previous })).toBeDisabled()

    await user.click(screen.getByRole('button', { name: tr.common.next }))
    expect(screen.getByRole('heading', { name: 'mleko' })).toBeInTheDocument()

    await user.click(screen.getByRole('button', { name: tr.common.next }))
    expect(screen.getByRole('heading', { name: 'Ile to kosztuje?' })).toBeInTheDocument()
    expect(screen.getByText(tr.lesson.expressionStep(1, 1))).toBeInTheDocument()

    await user.click(screen.getByRole('button', { name: tr.lesson.complete }))

    expect(await screen.findByText(tr.lesson.doneTitle)).toBeInTheDocument()
    expect(lessonService.completeToday).toHaveBeenCalledOnce()
  })

  it('arrow keys move between cards', async () => {
    vi.mocked(lessonService.getToday).mockResolvedValue(today(dailyLesson()))
    const user = userEvent.setup()
    renderApp('/lesson')
    await screen.findByRole('heading', { name: 'chleb' })

    await user.keyboard('{ArrowRight}')
    expect(screen.getByRole('heading', { name: 'mleko' })).toBeInTheDocument()
    await user.keyboard('{ArrowLeft}')
    expect(screen.getByRole('heading', { name: 'chleb' })).toBeInTheDocument()
  })

  it('does not complete an already finished lesson again', async () => {
    vi.mocked(lessonService.getToday).mockResolvedValue(today(dailyLesson('2026-12-09T08:00:00Z')))
    const user = userEvent.setup()
    renderApp('/lesson')
    await screen.findByRole('heading', { name: 'chleb' })

    await user.click(screen.getByRole('button', { name: tr.common.next }))
    await user.click(screen.getByRole('button', { name: tr.common.next }))
    await user.click(screen.getByRole('button', { name: tr.lesson.close }))

    expect(await screen.findByText(tr.lesson.doneTitle)).toBeInTheDocument()
    expect(lessonService.completeToday).not.toHaveBeenCalled()
  })

  it('keeps the user on the last card when saving fails', async () => {
    vi.mocked(lessonService.getToday).mockResolvedValue(today(dailyLesson()))
    vi.mocked(lessonService.completeToday).mockRejectedValue(new ApiError(500, 'INTERNAL_ERROR', 'boom'))
    const user = userEvent.setup()
    renderApp('/lesson')
    await screen.findByRole('heading', { name: 'chleb' })

    await user.click(screen.getByRole('button', { name: tr.common.next }))
    await user.click(screen.getByRole('button', { name: tr.common.next }))
    await user.click(screen.getByRole('button', { name: tr.lesson.complete }))

    expect(await screen.findByRole('alert')).toHaveTextContent(tr.errors.INTERNAL_ERROR)
    expect(screen.getByRole('heading', { name: 'Ile to kosztuje?' })).toBeInTheDocument()
  })

  it('goes back to the Today page when there is no lesson', async () => {
    vi.mocked(lessonService.getToday).mockResolvedValue(today(null))

    renderApp('/lesson')

    expect(await screen.findByText(tr.today.levelFinishedTitle('A1'))).toBeInTheDocument()
  })
})
