import type { CatalogItem } from './catalog'

export const REVIEW_RATINGS = ['AGAIN', 'HARD', 'GOOD', 'EASY'] as const
export type ReviewRating = (typeof REVIEW_RATINGS)[number]

export type LearningStatus = 'NEW' | 'LEARNING' | 'REVIEW' | 'MASTERED'

/** Mirrors the backend's ReviewCardResponse. */
export interface ReviewCard {
  item: CatalogItem
  status: LearningStatus
  repetitionCount: number
}

/** Mirrors the backend's ReviewResultResponse. */
export interface ReviewResult {
  status: LearningStatus
  intervalDays: number
  nextReviewDate: string
  remainingDue: number
}
