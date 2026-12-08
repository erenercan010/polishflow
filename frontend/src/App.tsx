import { useEffect, useState } from 'react'
import { StatusRow, type Status } from './components/StatusRow'
import { tr } from './i18n/tr'
import { fetchHealth } from './services/healthService'

/**
 * Phase 1 placeholder: proves that browser -> React -> Spring Boot -> PostgreSQL
 * works end to end. It will be replaced by the real pages and router.
 */
function App() {
  const [backend, setBackend] = useState<Status>('checking')
  const [database, setDatabase] = useState<Status>('checking')

  useEffect(() => {
    fetchHealth()
      .then((health) => {
        setBackend(health.status === 'UP' ? 'up' : 'down')
        setDatabase(health.database === 'UP' ? 'up' : 'down')
      })
      .catch(() => {
        setBackend('down')
        setDatabase('down')
      })
  }, [])

  return (
    <main className="flex min-h-screen items-center justify-center bg-slate-50 p-4">
      <section className="w-full max-w-md rounded-2xl bg-white p-8 shadow-sm ring-1 ring-slate-200">
        <h1 className="text-2xl font-semibold text-slate-900">{tr.appName}</h1>
        <p className="mt-1 text-slate-500">{tr.tagline}</p>

        <h2 className="mt-8 text-xs font-semibold uppercase tracking-wide text-slate-400">
          {tr.setup.title}
        </h2>
        <ul className="mt-2 divide-y divide-slate-100">
          <StatusRow label={tr.setup.frontend} status="up" />
          <StatusRow label={tr.setup.backend} status={backend} />
          <StatusRow label={tr.setup.database} status={database} />
        </ul>

        {backend === 'down' && (
          <p role="alert" className="mt-4 rounded-lg bg-red-50 p-3 text-sm text-red-700">
            {tr.setup.backendUnreachable}
          </p>
        )}
      </section>
    </main>
  )
}

export default App
