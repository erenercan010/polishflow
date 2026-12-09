import { Navigate, Outlet } from 'react-router'
import { useAuth } from '../context/AuthContext'

/**
 * Lessons depend on the user's level, so a user who has not chosen one yet
 * is sent to the onboarding page first.
 */
export function RequireLevel() {
  const { user } = useAuth()

  if (!user?.cefrLevel) return <Navigate to="/onboarding" replace />
  return <Outlet />
}
