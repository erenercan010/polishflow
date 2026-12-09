import { tr } from '../../i18n/tr'

/**
 * Learning stages are ordered (learning → reviewing → mastered), so they use
 * one hue from light to dark instead of unrelated colours. Every segment is
 * also named with its count in the legend, so colour is never the only cue.
 */
const STAGES = [
  { key: 'learning', color: 'bg-indigo-300' },
  { key: 'reviewing', color: 'bg-indigo-500' },
  { key: 'mastered', color: 'bg-indigo-800' },
] as const

type Counts = Record<(typeof STAGES)[number]['key'], number>

export function WordStatusBar(counts: Counts) {
  const total = counts.learning + counts.reviewing + counts.mastered

  return (
    <div>
      {total === 0 ? (
        <div className="h-4 rounded-full bg-slate-100" />
      ) : (
        // gap-0.5 leaves a 2px white line between segments.
        <div className="flex h-4 gap-0.5 overflow-hidden rounded-full" aria-hidden>
          {STAGES.filter((stage) => counts[stage.key] > 0).map((stage) => (
            <div
              key={stage.key}
              className={stage.color}
              style={{ width: `${(counts[stage.key] * 100) / total}%` }}
              title={`${tr.stats.stages[stage.key]}: ${counts[stage.key]}`}
            />
          ))}
        </div>
      )}
      <ul className="mt-3 flex flex-wrap gap-x-5 gap-y-1 text-sm text-slate-600">
        {STAGES.map((stage) => (
          <li key={stage.key} className="flex items-center gap-2">
            <span className={`size-3 rounded-sm ${stage.color}`} aria-hidden />
            {tr.stats.stages[stage.key]}
            <strong className="text-slate-900">{counts[stage.key]}</strong>
          </li>
        ))}
      </ul>
    </div>
  )
}
