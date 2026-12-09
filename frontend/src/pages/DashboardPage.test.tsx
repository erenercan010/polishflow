import { screen } from '@testing-library/react'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { tr } from '../i18n/tr'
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

describe('Today page', () => {
  it('shows today\'s lesson and the numbers next to it', async () => {
    vi.mocked(lessonService.getToday).mockResolvedValue(today(dailyLesson()))

    renderApp('/dashboard')

    expect(await screen.findByRole('heading', { name: 'Markette alışveriş' })).toBeInTheDocument()
    expect(screen.getByText(tr.today.contents(2, 1))).toBeInTheDocument()
    expect(screen.getByRole('link', { name: tr.today.start })).toHaveAttribute('href', '/lesson')
    expect(screen.getByText(tr.today.days(2))).toBeInTheDocument()
    expect(screen.getByText('1 / 3')).toBeInTheDocument()
    expect(screen.getByText(tr.today.goalProgress(6, 20))).toBeInTheDocument()
    // 4 cards are due, so the tile links to the review session.
    expect(screen.getByRole('link', { name: tr.today.startReview })).toHaveAttribute('href', '/review')
  })

  it('tells the user to come back tomorrow once the lesson is done', async () => {
    vi.mocked(lessonService.getToday).mockResolvedValue(today(dailyLesson('2026-12-09T08:00:00Z')))

    renderApp('/dashboard')

    expect(await screen.findByText(tr.today.completed)).toBeInTheDocument()
    expect(screen.getByRole('link', { name: tr.today.reviewLesson })).toBeInTheDocument()
    expect(screen.queryByRole('link', { name: tr.today.start })).not.toBeInTheDocument()
  })

  it('congratulates when every lesson of the level is finished', async () => {
    vi.mocked(lessonService.getToday).mockResolvedValue(today(null))

    renderApp('/dashboard')

    expect(await screen.findByText(tr.today.levelFinishedTitle('A1'))).toBeInTheDocument()
    expect(screen.getByRole('link', { name: tr.today.changeLevel })).toHaveAttribute('href', '/settings')
  })
})
