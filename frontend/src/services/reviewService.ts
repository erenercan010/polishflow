import type { ReviewCard, ReviewRating, ReviewResult } from '../types/review'
import { apiRequest } from './apiClient'

export const REVIEW_SESSION_SIZE = 20

export function getDueCards(): Promise<ReviewCard[]> {
  return apiRequest<ReviewCard[]>(`/api/reviews/due?limit=${REVIEW_SESSION_SIZE}`)
}

export function submitReview(catalogItemId: number, rating: ReviewRating): Promise<ReviewResult> {
  return apiRequest<ReviewResult>(`/api/reviews/${catalogItemId}`, { method: 'POST', body: { rating } })
}
