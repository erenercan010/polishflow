import { useCallback, useEffect, useMemo, useState, type ReactNode } from 'react'
import { setUnauthorizedHandler } from '../services/apiClient'
import * as authService from '../services/authService'
import { clearToken, getToken, saveToken } from '../services/tokenStorage'
import type { AuthResponse, LoginRequest, RegisterRequest, User } from '../types/auth'
import { AuthContext, type AuthContextValue, type AuthStatus } from './AuthContext'

interface AuthState {
  status: AuthStatus
  user: User | null
}

const ANONYMOUS: AuthState = { status: 'anonymous', user: null }

export function AuthProvider({ children }: { children: ReactNode }) {
  // With a stored token we do not know yet whether it is still valid, so we
  // start in "loading" until the server has answered.
  const [state, setState] = useState<AuthState>(() =>
    getToken() ? { status: 'loading', user: null } : ANONYMOUS,
  )

  // On page load: check the stored token by asking the server who we are.
  useEffect(() => {
    if (!getToken()) return

    let cancelled = false
    authService
      .fetchCurrentUser()
      .then((user) => {
        if (!cancelled) setState({ status: 'authenticated', user })
      })
      .catch(() => {
        if (cancelled) return
        clearToken()
        setState(ANONYMOUS)
      })
    return () => {
      cancelled = true
    }
  }, [])

  // If any later request is answered with 401, the token expired: log out.
  useEffect(() => {
    setUnauthorizedHandler(() => setState(ANONYMOUS))
    return () => setUnauthorizedHandler(null)
  }, [])

  const startSession = useCallback((response: AuthResponse) => {
    saveToken(response.token)
    setState({ status: 'authenticated', user: response.user })
  }, [])

  const login = useCallback(
    async (request: LoginRequest) => startSession(await authService.login(request)),
    [startSession],
  )

  const register = useCallback(
    async (request: RegisterRequest) => startSession(await authService.register(request)),
    [startSession],
  )

  // The server keeps no session, so logging out is simply forgetting the token.
  const logout = useCallback(() => {
    clearToken()
    setState(ANONYMOUS)
  }, [])

  const updateUser = useCallback((user: User) => {
    setState({ status: 'authenticated', user })
  }, [])

  const value = useMemo<AuthContextValue>(
    () => ({ ...state, login, register, logout, updateUser }),
    [state, login, register, logout, updateUser],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
