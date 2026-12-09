import type { FormEvent } from 'react'
import { Navigate } from 'react-router'
import { LevelPicker } from '../components/LevelPicker'
import { Logo } from '../components/Logo'
import { Alert } from '../components/ui/Alert'
import { Button } from '../components/ui/Button'
import { useAuth } from '../context/AuthContext'
import { useLevelForm } from '../hooks/useLevelForm'
import { tr } from '../i18n/tr'

/** First screen after registering: the user picks the level they want to study. */
export function OnboardingPage() {
  const { user } = useAuth()
  const { level, setLevel, saving, error, save } = useLevelForm()

  // Already chosen (or just saved): nothing to do here.
  if (user?.cefrLevel) return <Navigate to="/dashboard" replace />

  function handleSubmit(event: FormEvent) {
    event.preventDefault()
    void save()
  }

  return (
    <div className="min-h-screen bg-slate-50 px-4 py-10">
      <form onSubmit={handleSubmit} className="mx-auto max-w-2xl space-y-6">
        <Logo />
        <header>
          <h1 className="text-2xl font-semibold text-slate-900">{tr.onboarding.title(user?.username ?? '')}</h1>
          <p className="mt-2 text-slate-600">{tr.onboarding.description}</p>
        </header>

        {error && <Alert message={error} />}
        <LevelPicker value={level} onChange={setLevel} disabled={saving} />

        <p className="text-sm text-slate-500">{tr.onboarding.hint}</p>
        <Button type="submit" disabled={!level || saving}>
          {saving ? tr.common.saving : tr.onboarding.start}
        </Button>
      </form>
    </div>
  )
}
