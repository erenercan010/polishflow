import type { CatalogItem } from './catalog'

export type QuestionType = 'CHOOSE_TURKISH' | 'CHOOSE_POLISH' | 'TYPE_POLISH' | 'COMPLETE_SENTENCE'

/** Mirrors the backend's QuizQuestionResponse. */
export interface QuizQuestion {
  type: QuestionType
  prompt: string
  promptTranslation: string | null
  /** null for questions where the answer is typed. */
  options: string[] | null
  correctAnswer: string
  item: CatalogItem
}

/** Mirrors the backend's QuizResultResponse. */
export interface QuizResult {
  id: number
  totalQuestions: number
  correctAnswers: number
  scorePercentage: number
  durationSeconds: number
  completedAt: string
}

export type AnswerVerdict = 'correct' | 'almost' | 'wrong'
