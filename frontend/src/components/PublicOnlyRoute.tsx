import { Navigate, Outlet } from 'react-router'
import { useAuth } from '../context/AuthContext'
import { LoadingScreen } from './LoadingScreen'

/** The opposite of ProtectedRoute: login/register are pointless for a logged-in user. */
export function PublicOnlyRoute() {
  const { status } = useAuth()

  if (status === 'loading') return <LoadingScreen />
  if (status === 'authenticated') return <Navigate to="/dashboard" replace />
  return <Outlet />
}
