import type { Today } from '../types/lesson'
import { apiRequest } from './apiClient'

/** Today's lesson. The server assigns it on the first call of the day. */
export function getToday(): Promise<Today> {
  return apiRequest<Today>('/api/lessons/today')
}

export function completeToday(): Promise<Today> {
  return apiRequest<Today>('/api/lessons/today/complete', { method: 'POST' })
}
