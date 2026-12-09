import type { Goal, Stats } from '../types/stats'
import { apiRequest } from './apiClient'

export function getStats(): Promise<Stats> {
  return apiRequest<Stats>('/api/stats')
}

export function getGoal(): Promise<Goal> {
  return apiRequest<Goal>('/api/goals')
}

export function updateGoal(dailyReviewsGoal: number): Promise<Goal> {
  return apiRequest<Goal>('/api/goals', { method: 'PUT', body: { dailyReviewsGoal } })
}
