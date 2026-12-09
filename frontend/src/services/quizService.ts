import type { QuizQuestion, QuizResult } from '../types/quiz'
import { apiRequest } from './apiClient'

export const QUIZ_SIZE = 10

export function createQuiz(): Promise<QuizQuestion[]> {
  return apiRequest<QuizQuestion[]>(`/api/quizzes?size=${QUIZ_SIZE}`, { method: 'POST' })
}

export function saveQuizResult(totalQuestions: number, correctAnswers: number, durationSeconds: number): Promise<QuizResult> {
  return apiRequest<QuizResult>('/api/quizzes/results', {
    method: 'POST',
    body: { totalQuestions, correctAnswers, durationSeconds },
  })
}
