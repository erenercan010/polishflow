import type { CefrLevel } from './catalog'

/** Mirrors the backend's UserResponse record. */
export interface User {
  id: number
  username: string
  email: string
  /** null until the user has chosen a level (onboarding). */
  cefrLevel: CefrLevel | null
  createdAt: string
}

/** Mirrors the backend's AuthResponse record. */
export interface AuthResponse {
  token: string
  user: User
}

export interface LoginRequest {
  email: string
  password: string
}

export interface RegisterRequest {
  username: string
  email: string
  password: string
}
