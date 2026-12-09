import type { AiExplanation, AiStatus } from '../types/ai'
import { apiRequest } from './apiClient'

export function getAiStatus(): Promise<AiStatus> {
  return apiRequest<AiStatus>('/api/ai/status')
}

export function explainItem(catalogItemId: number): Promise<AiExplanation> {
  return apiRequest<AiExplanation>(`/api/ai/explanations/${catalogItemId}`, { method: 'POST' })
}
