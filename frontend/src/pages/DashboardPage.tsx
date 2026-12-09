import { Link } from 'react-router'
import { LevelBadge } from '../components/LevelBadge'
import { buttonClasses } from '../components/ui/buttonClasses'
import { useAuth } from '../context/AuthContext'
import { tr } from '../i18n/tr'

/** Placeholder until the daily lesson page is built in the next stage. */
export function DashboardPage() {
  const { user } = useAuth()

  return (
    <section className="rounded-2xl bg-white p-8 shadow-sm ring-1 ring-slate-200">
      <h1 className="text-2xl font-semibold text-slate-900">{tr.dashboard.welcome(user?.username ?? '')}</h1>
      {user?.cefrLevel && (
        <p className="mt-3 flex items-center gap-2 text-slate-700">
          {tr.dashboard.yourLevel}
          <LevelBadge level={user.cefrLevel} />
          <span>{tr.levels.names[user.cefrLevel]}</span>
        </p>
      )}
      <p className="mt-2 text-slate-600">{tr.dashboard.comingSoon}</p>
      <Link to="/catalog" className={`${buttonClasses('primary')} mt-6`}>
        {tr.dashboard.browseCatalog}
      </Link>
    </section>
  )
}
