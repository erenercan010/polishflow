import { screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { tr } from '../i18n/tr'
import { ApiError } from '../services/apiClient'
import * as authService from '../services/authService'
import * as quizService from '../services/quizService'
import { saveToken } from '../services/tokenStorage'
import { catalogItem } from '../test/lessonFixtures'
import { renderApp } from '../test/renderApp'
import type { QuizQuestion } from '../types/quiz'

vi.mock('../services/authService')
vi.mock('../services/quizService')

const EREN = { id: 7, username: 'eren', email: 'eren@example.com', cefrLevel: 'A1' as const, createdAt: '2026-01-01T00:00:00Z' }

const CHOOSE: QuizQuestion = {
  type: 'CHOOSE_TURKISH',
  prompt: 'chleb',
  promptTranslation: null,
  options: ['süt', 'ekmek', 'su', 'peynir'],
  correctAnswer: 'ekmek',
  item: { ...catalogItem(1, 'chleb'), turkishTranslation: 'ekmek', usageNote: 'Fırından alınır.' },
}

const TYPE: QuizQuestion = {
  type: 'TYPE_POLISH',
  prompt: 'teşekkür ederim',
  promptTranslation: null,
  options: null,
  correctAnswer: 'dziękuję',
  item: catalogItem(2, 'dziękuję'),
}

const SENTENCE: QuizQuestion = {
  type: 'COMPLETE_SENTENCE',
  prompt: '___ jest zimne.',
  promptTranslation: 'Süt soğuk.',
  options: ['Chleb', 'mleko', 'woda', 'ser'],
  correctAnswer: 'mleko',
  item: catalogItem(3, 'mleko'),
}

beforeEach(() => {
  localStorage.clear()
  vi.resetAllMocks()
  saveToken('token-123')
  vi.mocked(authService.fetchCurrentUser).mockResolvedValue(EREN)
})

async function startQuiz(questions: QuizQuestion[]) {
  vi.mocked(quizService.createQuiz).mockResolvedValue(questions)
  vi.mocked(quizService.saveQuizResult).mockResolvedValue({
    id: 1, totalQuestions: questions.length, correctAnswers: 0, scorePercentage: 0, durationSeconds: 1, completedAt: '',
  })
  const user = userEvent.setup()
  renderApp('/practice')
  await user.click(await screen.findByRole('button', { name: tr.practice.start }))
  return user
}

describe('Practice page', () => {
  it('marks a wrong choice, shows the right answer and the explanation', async () => {
    const user = await startQuiz([CHOOSE, SENTENCE])

    await user.click(await screen.findByRole('button', { name: 'süt' }))

    expect(screen.getByText(tr.practice.verdicts.wrong)).toBeInTheDocument()
    expect(screen.getByText(tr.practice.correctAnswer)).toBeInTheDocument()
    expect(screen.getByText('Fırından alınır.')).toBeInTheDocument()
    // After answering, the options are locked.
    expect(screen.getByRole('button', { name: 'ekmek' })).toBeDisabled()
    expect(screen.getByText(tr.practice.score(0), { exact: false })).toBeInTheDocument()
  })

  it('accepts a typed answer without Polish letters as almost right', async () => {
    const user = await startQuiz([TYPE, CHOOSE])

    await user.type(await screen.findByRole('textbox', { name: tr.practice.typeLabel }), 'dziekuje')
    await user.click(screen.getByRole('button', { name: tr.practice.check }))

    expect(screen.getByText(tr.practice.verdicts.almost)).toBeInTheDocument()
    expect(screen.getByText(tr.practice.correctSpelling)).toBeInTheDocument()
    expect(screen.getByText(tr.practice.score(1), { exact: false })).toBeInTheDocument()
  })

  it('shows the score at the end and saves the result', async () => {
    const user = await startQuiz([CHOOSE, SENTENCE])

    await user.click(await screen.findByRole('button', { name: 'ekmek' }))
    await user.click(screen.getByRole('button', { name: tr.practice.nextQuestion }))
    expect(screen.getByText('Süt soğuk.')).toBeInTheDocument()
    await user.click(screen.getByRole('button', { name: 'woda' }))
    await user.click(screen.getByRole('button', { name: tr.practice.seeResult }))

    expect(screen.getByText(tr.practice.doneTitle)).toBeInTheDocument()
    expect(screen.getByText('%50')).toBeInTheDocument()
    expect(quizService.saveQuizResult).toHaveBeenCalledWith(2, 1, expect.any(Number))
  })

  it('explains that lessons come first when too few words are learned', async () => {
    vi.mocked(quizService.createQuiz).mockRejectedValue(new ApiError(409, 'NOT_ENOUGH_WORDS', 'not enough'))
    const user = userEvent.setup()
    renderApp('/practice')

    await user.click(await screen.findByRole('button', { name: tr.practice.start }))

    expect(await screen.findByText(tr.practice.notEnoughTitle)).toBeInTheDocument()
  })
})
