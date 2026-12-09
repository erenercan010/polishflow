import { useState, type FormEvent } from 'react'
import { useAsyncData } from '../hooks/useAsyncData'
import { tr } from '../i18n/tr'
import { getGoal, updateGoal } from '../services/statsService'
import { MAX_REVIEWS_GOAL, MIN_REVIEWS_GOAL } from '../types/stats'
import { toErrorMessage } from '../utils/errorMessages'
import { Alert } from './ui/Alert'
import { Button } from './ui/Button'
import { Notice } from './ui/Notice'
import { TextField } from './ui/TextField'

/** The daily review goal on the settings page. */
export function GoalForm() {
  const { data } = useAsyncData(getGoal, 'goal')
  return data ? <GoalFields initial={data.dailyReviewsGoal} /> : null
}

function GoalFields({ initial }: { initial: number }) {
  const [saved, setSaved] = useState(initial)
  const [value, setValue] = useState(String(initial))
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [done, setDone] = useState(false)

  const number = Number(value)
  const valid = Number.isInteger(number) && number >= MIN_REVIEWS_GOAL && number <= MAX_REVIEWS_GOAL

  async function handleSubmit(event: FormEvent) {
    event.preventDefault()
    if (!valid) return
    setSaving(true)
    setError(null)
    setDone(false)
    try {
      const goal = await updateGoal(number)
      setSaved(goal.dailyReviewsGoal)
      setDone(true)
    } catch (caught) {
      setError(toErrorMessage(caught))
    } finally {
      setSaving(false)
    }
  }

  return (
    <form onSubmit={handleSubmit} className="space-y-4">
      <div>
        <h2 className="text-lg font-semibold text-slate-900">{tr.settings.goalTitle}</h2>
        <p className="mt-1 text-sm text-slate-600">{tr.settings.goalDescription}</p>
      </div>
      {error && <Alert message={error} />}
      {done && <Notice message={tr.settings.goalSaved} />}
      <div className="max-w-xs">
        <TextField
          label={tr.settings.goalLabel}
          type="number"
          inputMode="numeric"
          min={MIN_REVIEWS_GOAL}
          max={MAX_REVIEWS_GOAL}
          value={value}
          onChange={(event) => {
            setValue(event.target.value)
            setDone(false)
          }}
          error={value !== '' && !valid ? tr.settings.goalRange(MIN_REVIEWS_GOAL, MAX_REVIEWS_GOAL) : undefined}
          disabled={saving}
        />
      </div>
      <Button type="submit" disabled={saving || !valid || number === saved}>
        {saving ? tr.common.saving : tr.common.save}
      </Button>
    </form>
  )
}
