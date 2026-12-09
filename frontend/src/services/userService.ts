import type { User } from '../types/auth'
import type { CefrLevel } from '../types/catalog'
import { apiRequest } from './apiClient'

/** Chooses or changes the level whose lessons the user receives. */
export function updateLevel(cefrLevel: CefrLevel): Promise<User> {
  return apiRequest<User>('/api/users/me/level', { method: 'PUT', body: { cefrLevel } })
}
