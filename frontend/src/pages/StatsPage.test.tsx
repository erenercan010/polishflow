import { screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { tr } from '../i18n/tr'
import * as authService from '../services/authService'
import * as statsService from '../services/statsService'
import { saveToken } from '../services/tokenStorage'
import { renderApp } from '../test/renderApp'
import type { Stats } from '../types/stats'

vi.mock('../services/authService')
vi.mock('../services/statsService')
// The chart library needs real layout, which jsdom does not have; its numbers
// are checked through the table view instead.
vi.mock('../components/stats/WeeklyChart', () => ({ WeeklyChart: () => null }))

const EREN = { id: 7, username: 'eren', email: 'eren@example.com', cefrLevel: 'A1' as const, createdAt: '2026-01-01T00:00:00Z' }

const STATS: Stats = {
  wordsEncountered: 24,
  learning: 10,
  reviewing: 11,
  mastered: 3,
  dueToday: 5,
  lessonsCompleted: 2,
  currentStreak: 3,
  longestStreak: 8,
  quizzesTaken: 0,
  quizAccuracy: null,
  lastSevenDays: Array.from({ length: 7 }, (_, index) => ({
    date: `2026-12-0${index + 3}`,
    lessonsCompleted: 0,
    wordsReviewed: index === 6 ? 17 : 0,
    quizzesCompleted: 0,
  })),
  levels: [
    { level: 'A1', completedLessons: 2, totalLessons: 3 },
    { level: 'A2', completedLessons: 0, totalLessons: 3 },
    { level: 'B1', completedLessons: 0, totalLessons: 3 },
    { level: 'B2', completedLessons: 0, totalLessons: 3 },
  ],
}

beforeEach(() => {
  localStorage.clear()
  vi.resetAllMocks()
  saveToken('token-123')
  vi.mocked(authService.fetchCurrentUser).mockResolvedValue(EREN)
  vi.mocked(statsService.getStats).mockResolvedValue(STATS)
})

describe('Statistics page', () => {
  it('shows the totals, streaks and word stages', async () => {
    renderApp('/stats')

    expect(await screen.findByText(tr.stats.longestStreak(8))).toBeInTheDocument()
    expect(screen.getByText(tr.stats.noQuizzes)).toBeInTheDocument()
    const stages = screen.getByText(tr.stats.stages.mastered).closest('li') as HTMLElement
    expect(within(stages).getByText('3')).toBeInTheDocument()
    expect(screen.getByRole('progressbar', { name: tr.today.levelProgress('A1') })).toHaveAttribute('aria-valuenow', '2')
  })

  it('lists the last seven days as a table', async () => {
    const user = userEvent.setup()
    renderApp('/stats')

    await user.click(await screen.findByText(tr.stats.showTable))

    const rows = screen.getAllByRole('row')
    expect(rows).toHaveLength(8) // header + 7 days
    expect(within(rows[7]).getByText('17')).toBeInTheDocument()
  })
})

describe('Daily goal', () => {
  it('saves a new goal and refuses one outside the limits', async () => {
    vi.mocked(statsService.getGoal).mockResolvedValue({ dailyReviewsGoal: 20 })
    vi.mocked(statsService.updateGoal).mockResolvedValue({ dailyReviewsGoal: 35 })
    const user = userEvent.setup()
    renderApp('/settings')

    const input = await screen.findByLabelText(tr.settings.goalLabel)
    const save = within(input.closest('form') as HTMLElement).getByRole('button', { name: tr.common.save })
    expect(save).toBeDisabled()

    await user.clear(input)
    await user.type(input, '1000')
    expect(screen.getByText(tr.settings.goalRange(5, 200))).toBeInTheDocument()
    expect(save).toBeDisabled()

    await user.clear(input)
    await user.type(input, '35')
    await user.click(save)

    expect(statsService.updateGoal).toHaveBeenCalledWith(35)
    expect(await screen.findByText(tr.settings.goalSaved)).toBeInTheDocument()
  })
})
