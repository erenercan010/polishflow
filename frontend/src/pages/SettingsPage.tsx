import { useState, type FormEvent } from 'react'
import { GoalForm } from '../components/GoalForm'
import { LevelPicker } from '../components/LevelPicker'
import { Alert } from '../components/ui/Alert'
import { Button } from '../components/ui/Button'
import { Notice } from '../components/ui/Notice'
import { useLevelForm } from '../hooks/useLevelForm'
import { tr } from '../i18n/tr'

export function SettingsPage() {
  const { level, setLevel, saving, error, save, savedLevel } = useLevelForm()
  const [saved, setSaved] = useState(false)

  async function handleSubmit(event: FormEvent) {
    event.preventDefault()
    setSaved(false)
    setSaved(await save())
  }

  return (
    <div className="space-y-6">
      <header>
        <h1 className="text-2xl font-semibold text-slate-900">{tr.settings.title}</h1>
      </header>

      <form onSubmit={handleSubmit} className="space-y-4">
        <div>
          <h2 className="text-lg font-semibold text-slate-900">{tr.settings.levelTitle}</h2>
          <p className="mt-1 text-sm text-slate-600">{tr.settings.levelDescription}</p>
        </div>

        {error && <Alert message={error} />}
        {saved && <Notice message={tr.settings.levelSaved} />}
        <LevelPicker
          value={level}
          onChange={(next) => {
            setLevel(next)
            setSaved(false)
          }}
          disabled={saving}
        />

        <Button type="submit" disabled={saving || level === savedLevel}>
          {saving ? tr.common.saving : tr.common.save}
        </Button>
      </form>

      <hr className="border-slate-200" />
      <GoalForm />
    </div>
  )
}
