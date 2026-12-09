import { tr } from '../i18n/tr'
import { CEFR_LEVELS, type CefrLevel } from '../types/catalog'
import { LevelBadge } from './LevelBadge'

interface LevelPickerProps {
  value: CefrLevel | null
  onChange: (level: CefrLevel) => void
  disabled?: boolean
}

/**
 * The four levels as large radio cards. Real radio inputs (visually hidden)
 * keep it usable with the keyboard and screen readers.
 */
export function LevelPicker({ value, onChange, disabled = false }: LevelPickerProps) {
  return (
    <fieldset disabled={disabled} className="grid gap-3 sm:grid-cols-2">
      <legend className="sr-only">{tr.levels.legend}</legend>
      {CEFR_LEVELS.map((level) => {
        const selected = value === level
        return (
          <label
            key={level}
            className={[
              'cursor-pointer rounded-2xl bg-white p-4 ring-1 transition-shadow',
              'has-focus-visible:outline-2 has-focus-visible:outline-offset-2 has-focus-visible:outline-indigo-600',
              selected ? 'shadow-sm ring-2 ring-indigo-600' : 'ring-slate-200 hover:ring-slate-300',
            ].join(' ')}
          >
            <input
              type="radio"
              name="cefr-level"
              className="sr-only"
              value={level}
              checked={selected}
              onChange={() => onChange(level)}
            />
            <span className="flex items-center gap-2">
              <LevelBadge level={level} />
              <span className="font-semibold text-slate-900">{tr.levels.names[level]}</span>
            </span>
            <span className="mt-2 block text-sm text-slate-600">{tr.levels.descriptions[level]}</span>
          </label>
        )
      })}
    </fieldset>
  )
}
