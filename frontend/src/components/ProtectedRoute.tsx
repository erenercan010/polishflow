import { Navigate, Outlet, useLocation } from 'react-router'
import { useAuth } from '../context/AuthContext'
import { LoadingScreen } from './LoadingScreen'

/**
 * Wraps the pages that need a login. Anonymous visitors are sent to /login,
 * and we remember where they wanted to go so login can send them back.
 *
 * This only decides what the browser shows. The real protection is on the
 * server, which rejects every API request that has no valid token.
 */
export function ProtectedRoute() {
  const { status } = useAuth()
  const location = useLocation()

  if (status === 'loading') return <LoadingScreen />
  if (status === 'anonymous') return <Navigate to="/login" replace state={{ from: location.pathname }} />
  return <Outlet />
}
