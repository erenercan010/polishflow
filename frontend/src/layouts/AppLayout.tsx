import { LogOut } from 'lucide-react'
import { Outlet } from 'react-router'
import { Logo } from '../components/Logo'
import { Button } from '../components/ui/Button'
import { useAuth } from '../context/AuthContext'
import { tr } from '../i18n/tr'

/** Frame around every logged-in page. The navigation grows as pages are added. */
export function AppLayout() {
  const { user, logout } = useAuth()

  return (
    <div className="min-h-screen bg-slate-50">
      <header className="border-b border-slate-200 bg-white">
        <div className="mx-auto flex max-w-5xl items-center justify-between gap-4 px-4 py-3">
          <Logo />
          <div className="flex items-center gap-3">
            <span className="hidden text-sm text-slate-600 sm:inline">{user?.username}</span>
            <Button variant="ghost" onClick={logout}>
              <LogOut className="size-4" aria-hidden />
              {tr.auth.logout}
            </Button>
          </div>
        </div>
      </header>
      <main className="mx-auto max-w-5xl px-4 py-8">
        <Outlet />
      </main>
    </div>
  )
}
