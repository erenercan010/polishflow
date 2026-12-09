import { tr } from '../i18n/tr'
import type { CatalogItem } from '../types/catalog'

/**
 * Grammar of a word in one quiet line: gender and plural for nouns; aspect,
 * its pair and a fold-out conjugation for verbs. Renders nothing for other words.
 */
export function GrammarInfo({ item, className = '' }: { item: CatalogItem; className?: string }) {
  const g = tr.grammar
  const forms = item.verbConjugation

  if (item.grammaticalGender) {
    return (
      <p className={`text-sm text-slate-600 ${className}`}>
        {g.genders[item.grammaticalGender]}
        {item.pluralForm && (
          <>
            {' · '}
            {g.plural}: <span lang="pl" className="font-medium text-slate-800">{item.pluralForm}</span>
          </>
        )}
      </p>
    )
  }

  if (!item.verbAspect) return null

  return (
    <div className={`text-sm text-slate-600 ${className}`}>
      <p>
        {g.aspects[item.verbAspect]}
        {item.aspectPair && (
          <>
            {' · '}
            {g.aspectPair}: <span lang="pl" className="font-medium text-slate-800">{item.aspectPair}</span>
          </>
        )}
      </p>
      {forms && (
        <details className="mt-1">
          <summary className="cursor-pointer font-medium text-indigo-700">{g.conjugation}</summary>
          <div className="mt-2 rounded-lg bg-slate-50 p-3 text-left">
            <p className="text-xs text-slate-500">{forms.tense === 'FUTURE' ? g.future : g.present}</p>
            <dl lang="pl" className="mt-1 grid grid-cols-[auto_1fr_auto_1fr] gap-x-3 gap-y-0.5">
              {(
                [
                  ['ja', forms.ja, 'my', forms.my],
                  ['ty', forms.ty, 'wy', forms.wy],
                  ['on/ona', forms.onOna, 'oni', forms.oni],
                ] as const
              ).map(([p1, f1, p2, f2]) => (
                <div key={p1} className="contents">
                  <dt className="text-slate-400">{p1}</dt>
                  <dd className="text-slate-900">{f1}</dd>
                  <dt className="text-slate-400">{p2}</dt>
                  <dd className="text-slate-900">{f2}</dd>
                </div>
              ))}
            </dl>
            <p className="mt-2">
              <span className="text-xs text-slate-500">{g.past}: </span>
              <span lang="pl" className="text-slate-900">
                {forms.pastMasculine} ({g.masculine}) / {forms.pastFeminine} ({g.feminine})
              </span>
            </p>
            {forms.imperative && (
              <p>
                <span className="text-xs text-slate-500">{g.imperative}: </span>
                <span lang="pl" className="text-slate-900">{forms.imperative}</span>
              </p>
            )}
          </div>
        </details>
      )}
    </div>
  )
}
