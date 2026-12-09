import { screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { tr } from '../i18n/tr'
import { ApiError } from '../services/apiClient'
import * as authService from '../services/authService'
import * as reviewService from '../services/reviewService'
import { saveToken } from '../services/tokenStorage'
import { catalogItem } from '../test/lessonFixtures'
import { renderApp } from '../test/renderApp'
import type { ReviewCard, ReviewResult } from '../types/review'

vi.mock('../services/authService')
vi.mock('../services/reviewService')

const EREN = { id: 7, username: 'eren', email: 'eren@example.com', cefrLevel: 'A1' as const, createdAt: '2026-01-01T00:00:00Z' }

function card(id: number, polishText: string): ReviewCard {
  return { item: catalogItem(id, polishText), status: 'NEW', repetitionCount: 0 }
}

function result(remainingDue: number): ReviewResult {
  return { status: 'REVIEW', intervalDays: 1, nextReviewDate: '2026-12-10', remainingDue }
}

beforeEach(() => {
  localStorage.clear()
  vi.resetAllMocks()
  saveToken('token-123')
  vi.mocked(authService.fetchCurrentUser).mockResolvedValue(EREN)
})

describe('Review page', () => {
  it('hides the meaning until the answer is shown, then sends the rating', async () => {
    vi.mocked(reviewService.getDueCards).mockResolvedValue([card(1, 'chleb'), card(2, 'mleko')])
    vi.mocked(reviewService.submitReview).mockResolvedValue(result(1))
    const user = userEvent.setup()
    renderApp('/review')

    expect(await screen.findByRole('heading', { name: 'chleb' })).toBeInTheDocument()
    expect(screen.queryByText('tr-chleb')).not.toBeInTheDocument()
    expect(screen.queryByRole('button', { name: /İyi/ })).not.toBeInTheDocument()

    await user.click(screen.getByRole('button', { name: tr.review.showAnswer }))
    expect(screen.getByText('tr-chleb')).toBeInTheDocument()

    await user.click(screen.getByRole('button', { name: /İyi/ }))

    expect(reviewService.submitReview).toHaveBeenCalledWith(1, 'GOOD')
    expect(await screen.findByRole('heading', { name: 'mleko' })).toBeInTheDocument()
    expect(screen.queryByText('tr-mleko')).not.toBeInTheDocument()
  })

  it('works with the keyboard and summarises the session', async () => {
    vi.mocked(reviewService.getDueCards).mockResolvedValue([card(1, 'chleb'), card(2, 'mleko')])
    vi.mocked(reviewService.submitReview).mockResolvedValue(result(0))
    const user = userEvent.setup()
    renderApp('/review')
    await screen.findByRole('heading', { name: 'chleb' })

    await user.keyboard(' ')
    await user.keyboard('1')
    await screen.findByRole('heading', { name: 'mleko' })
    await user.keyboard(' ')
    await user.keyboard('4')

    expect(await screen.findByText(tr.review.doneTitle)).toBeInTheDocument()
    expect(screen.getByText(tr.review.doneDescription(2, 1))).toBeInTheDocument()
    expect(reviewService.submitReview).toHaveBeenNthCalledWith(1, 1, 'AGAIN')
    expect(reviewService.submitReview).toHaveBeenNthCalledWith(2, 2, 'EASY')
  })

  it('offers to continue when more cards are due', async () => {
    vi.mocked(reviewService.getDueCards).mockResolvedValueOnce([card(1, 'chleb')]).mockResolvedValueOnce([card(3, 'woda')])
    vi.mocked(reviewService.submitReview).mockResolvedValue(result(5))
    const user = userEvent.setup()
    renderApp('/review')
    await screen.findByRole('heading', { name: 'chleb' })

    await user.click(screen.getByRole('button', { name: tr.review.showAnswer }))
    await user.click(screen.getByRole('button', { name: /Kolay/ }))
    await user.click(await screen.findByRole('button', { name: tr.review.continue(5) }))

    expect(await screen.findByRole('heading', { name: 'woda' })).toBeInTheDocument()
  })

  it('skips a card that was already answered elsewhere', async () => {
    vi.mocked(reviewService.getDueCards).mockResolvedValue([card(1, 'chleb'), card(2, 'mleko')])
    vi.mocked(reviewService.submitReview).mockRejectedValueOnce(new ApiError(409, 'REVIEW_NOT_DUE', 'not due'))
    const user = userEvent.setup()
    renderApp('/review')
    await screen.findByRole('heading', { name: 'chleb' })

    await user.click(screen.getByRole('button', { name: tr.review.showAnswer }))
    await user.click(screen.getByRole('button', { name: /İyi/ }))

    expect(await screen.findByRole('heading', { name: 'mleko' })).toBeInTheDocument()
    expect(screen.queryByRole('alert')).not.toBeInTheDocument()
  })

  it('keeps the card and shows the error when saving fails', async () => {
    vi.mocked(reviewService.getDueCards).mockResolvedValue([card(1, 'chleb')])
    vi.mocked(reviewService.submitReview).mockRejectedValue(new ApiError(500, 'INTERNAL_ERROR', 'boom'))
    const user = userEvent.setup()
    renderApp('/review')
    await screen.findByRole('heading', { name: 'chleb' })

    await user.click(screen.getByRole('button', { name: tr.review.showAnswer }))
    await user.click(screen.getByRole('button', { name: /İyi/ }))

    expect(await screen.findByRole('alert')).toHaveTextContent(tr.errors.INTERNAL_ERROR)
    expect(screen.getByRole('heading', { name: 'chleb' })).toBeInTheDocument()
  })

  it('says so when nothing is due', async () => {
    vi.mocked(reviewService.getDueCards).mockResolvedValue([])

    renderApp('/review')

    expect(await screen.findByText(tr.review.emptyTitle)).toBeInTheDocument()
  })
})
