import type { Page, Vocabulary, VocabularyQuery, VocabularyRequest } from '../types/vocabulary'
import { apiRequest } from './apiClient'

export const VOCABULARY_PAGE_SIZE = 20

export function listVocabulary(query: VocabularyQuery): Promise<Page<Vocabulary>> {
  // URLSearchParams takes care of encoding characters such as ż, ş or spaces.
  const params = new URLSearchParams({
    sort: query.sort,
    page: String(query.page),
    size: String(VOCABULARY_PAGE_SIZE),
  })
  if (query.search.trim()) params.set('search', query.search.trim())
  if (query.category) params.set('category', query.category)
  if (query.difficulty) params.set('difficulty', query.difficulty)

  return apiRequest<Page<Vocabulary>>(`/api/vocabulary?${params}`)
}

export function getVocabulary(id: number): Promise<Vocabulary> {
  return apiRequest<Vocabulary>(`/api/vocabulary/${id}`)
}

export function createVocabulary(request: VocabularyRequest): Promise<Vocabulary> {
  return apiRequest<Vocabulary>('/api/vocabulary', { method: 'POST', body: request })
}

export function updateVocabulary(id: number, request: VocabularyRequest): Promise<Vocabulary> {
  return apiRequest<Vocabulary>(`/api/vocabulary/${id}`, { method: 'PUT', body: request })
}

export function deleteVocabulary(id: number): Promise<void> {
  return apiRequest<void>(`/api/vocabulary/${id}`, { method: 'DELETE' })
}
