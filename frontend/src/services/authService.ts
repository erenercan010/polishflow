import type { AuthResponse, LoginRequest, RegisterRequest, User } from '../types/auth'
import { apiRequest } from './apiClient'

export function login(request: LoginRequest): Promise<AuthResponse> {
  return apiRequest<AuthResponse>('/api/auth/login', { method: 'POST', body: request, authenticated: false })
}

export function register(request: RegisterRequest): Promise<AuthResponse> {
  return apiRequest<AuthResponse>('/api/auth/register', { method: 'POST', body: request, authenticated: false })
}

/** Asks the server who the stored token belongs to. Fails if it expired. */
export function fetchCurrentUser(): Promise<User> {
  return apiRequest<User>('/api/users/me')
}
