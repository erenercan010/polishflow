import { Link } from 'react-router'
import { Logo } from '../components/Logo'
import { buttonClasses } from '../components/ui/buttonClasses'
import { tr } from '../i18n/tr'

export function LandingPage() {
  return (
    <div className="flex min-h-screen flex-col bg-slate-50">
      <header className="mx-auto flex w-full max-w-5xl items-center justify-between px-4 py-4">
        <Logo />
        <Link to="/login" className={buttonClasses('ghost')}>
          {tr.landing.login}
        </Link>
      </header>
      <main className="mx-auto flex w-full max-w-3xl flex-1 flex-col items-center justify-center px-4 pb-24 text-center">
        <p className="text-sm font-medium text-indigo-600">{tr.tagline}</p>
        <h1 className="mt-3 text-4xl font-semibold tracking-tight text-slate-900 sm:text-5xl">
          {tr.landing.title}
        </h1>
        <p className="mt-4 max-w-xl text-lg text-slate-600">{tr.landing.description}</p>
        <div className="mt-8">
          <Link to="/register" className={buttonClasses('primary')}>
            {tr.landing.getStarted}
          </Link>
        </div>
      </main>
    </div>
  )
}
