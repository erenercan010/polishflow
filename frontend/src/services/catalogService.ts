import type { CatalogItem, CatalogQuery, Page, Topic } from '../types/catalog'
import { apiRequest } from './apiClient'

export const CATALOG_PAGE_SIZE = 20

export function searchCatalog(query: CatalogQuery): Promise<Page<CatalogItem>> {
  // URLSearchParams takes care of encoding characters such as ż, ş or spaces.
  const params = new URLSearchParams({ page: String(query.page), size: String(CATALOG_PAGE_SIZE) })
  if (query.search.trim()) params.set('search', query.search.trim())
  if (query.level) params.set('level', query.level)
  if (query.topic) params.set('topic', query.topic)
  if (query.type) params.set('type', query.type)

  return apiRequest<Page<CatalogItem>>(`/api/catalog?${params}`)
}

export function listTopics(): Promise<Topic[]> {
  return apiRequest<Topic[]>('/api/catalog/topics')
}
