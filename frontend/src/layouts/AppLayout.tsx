import { AiStatusProvider } from '../components/ai/AiStatusContext'
import { BarChart3, BookOpen, Dumbbell, LayoutDashboard, LogOut, RotateCcw, Settings, type LucideIcon } from 'lucide-react'
import { NavLink, Outlet } from 'react-router'
import { Logo } from '../components/Logo'
import { Button } from '../components/ui/Button'
import { useAuth } from '../context/AuthContext'
import { tr } from '../i18n/tr'

interface NavItem {
  to: string
  label: string
  icon: LucideIcon
}

/** Add a line here when a new page is built; the navigation updates itself. */
const NAV_ITEMS: NavItem[] = [
  { to: '/dashboard', label: tr.nav.dashboard, icon: LayoutDashboard },
  { to: '/review', label: tr.nav.review, icon: RotateCcw },
  { to: '/practice', label: tr.nav.practice, icon: Dumbbell },
  { to: '/stats', label: tr.nav.stats, icon: BarChart3 },
  { to: '/catalog', label: tr.nav.catalog, icon: BookOpen },
  { to: '/settings', label: tr.nav.settings, icon: Settings },
]

function navLinkClasses({ isActive }: { isActive: boolean }): string {
  return [
    'flex shrink-0 items-center gap-2 rounded-lg px-3 py-2 text-sm font-medium transition-colors',
    isActive ? 'bg-indigo-50 text-indigo-700' : 'text-slate-600 hover:bg-slate-100',
  ].join(' ')
}

/**
 * Frame around every logged-in page: a sidebar on wide screens, which turns
 * into a top bar with a scrollable row of links on phones. It is one element
 * rearranged with CSS, so nothing is rendered twice.
 */
export function AppLayout() {
  const { user, logout } = useAuth()

  return (
    <div className="min-h-screen bg-slate-50 md:flex">
      <aside className="flex flex-wrap items-center gap-x-4 gap-y-2 border-b border-slate-200 bg-white px-4 py-3 md:sticky md:top-0 md:h-screen md:w-60 md:shrink-0 md:flex-col md:flex-nowrap md:items-stretch md:gap-6 md:border-r md:border-b-0 md:py-6">
        <div className="order-1">
          <Logo />
        </div>

        <nav className="order-3 flex w-full gap-1 overflow-x-auto md:order-2 md:flex-col" aria-label={tr.appName}>
          {NAV_ITEMS.map(({ to, label, icon: Icon }) => (
            <NavLink key={to} to={to} className={navLinkClasses}>
              <Icon className="size-4" aria-hidden />
              {label}
            </NavLink>
          ))}
        </nav>

        <div className="order-2 ml-auto flex items-center gap-2 md:order-3 md:mt-auto md:ml-0 md:flex-col md:items-stretch md:border-t md:border-slate-100 md:pt-4">
          <span className="hidden truncate px-3 text-sm text-slate-500 sm:inline">{user?.username}</span>
          <Button variant="ghost" onClick={logout} className="md:justify-start">
            <LogOut className="size-4" aria-hidden />
            {tr.auth.logout}
          </Button>
        </div>
      </aside>

      <main className="min-w-0 flex-1">
        <div className="mx-auto max-w-5xl px-4 py-6 md:px-8 md:py-8">
          <AiStatusProvider>
            <Outlet />
          </AiStatusProvider>
        </div>
      </main>
    </div>
  )
}
