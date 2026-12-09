import { createContext, useContext } from 'react'
import type { LoginRequest, RegisterRequest, User } from '../types/auth'

export type AuthStatus = 'loading' | 'authenticated' | 'anonymous'

export interface AuthContextValue {
  status: AuthStatus
  user: User | null
  login: (request: LoginRequest) => Promise<void>
  register: (request: RegisterRequest) => Promise<void>
  logout: () => void
  /** Replaces the user in the session after the server changed it (e.g. a new level). */
  updateUser: (user: User) => void
}

export const AuthContext = createContext<AuthContextValue | null>(null)

/** Gives any component access to the logged-in user and the login/logout actions. */
export function useAuth(): AuthContextValue {
  const context = useContext(AuthContext)
  if (!context) {
    throw new Error('useAuth must be used inside <AuthProvider>')
  }
  return context
}
