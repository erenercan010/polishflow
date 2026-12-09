import { AiExplanationPanel } from '../ai/AiExplanationPanel'
import { tr } from '../../i18n/tr'
import type { CatalogItem } from '../../types/catalog'
import { GrammarInfo } from '../GrammarInfo'
import { LevelBadge } from '../LevelBadge'
import { SpeakButton } from '../SpeakButton'

const TAG = 'inline-flex rounded-full bg-slate-100 px-2 py-0.5 text-xs font-medium text-slate-600'

/** One word or expression with everything a learner needs to understand it. */
export function CatalogItemCard({ item }: { item: CatalogItem }) {
  return (
    <li className="rounded-2xl bg-white p-4 shadow-sm ring-1 ring-slate-200 sm:p-5">
      <div className="flex flex-wrap items-center gap-x-2 gap-y-1">
        {/* lang="pl" lets screen readers and the browser treat the text as Polish. */}
        <h2 lang="pl" className="text-lg font-semibold text-slate-900">
          {item.polishText}
        </h2>
        <SpeakButton text={item.polishText} />
        {item.pronunciation && (
          <span className="text-sm text-slate-500" title={tr.catalog.pronunciation}>
            [{item.pronunciation}]
          </span>
        )}
      </div>

      <p className="mt-1 text-slate-700">
        {item.turkishTranslation}
        {item.englishTranslation && <span className="text-slate-400"> · {item.englishTranslation}</span>}
      </p>
      <GrammarInfo item={item} className="mt-1" />

      {item.exampleSentence && (
        <div className="mt-3 border-l-2 border-indigo-200 pl-3 text-sm">
          <p lang="pl" className="flex items-center gap-1 text-slate-800">
            {item.exampleSentence}
            <SpeakButton text={item.exampleSentence} />
          </p>
          <p className="text-slate-500">{item.exampleTranslation}</p>
        </div>
      )}

      {item.usageNote && (
        <p className="mt-3 rounded-lg bg-amber-50 px-3 py-2 text-sm text-amber-900">
          <span className="font-medium">{tr.catalog.usage}: </span>
          {item.usageNote}
        </p>
      )}

      <div className="mt-3 flex flex-wrap items-center gap-2">
        <LevelBadge level={item.cefrLevel} />
        <span className={TAG}>{item.topicName}</span>
        <span className={TAG}>
          {item.partOfSpeech ? tr.catalog.partsOfSpeech[item.partOfSpeech] : tr.catalog.types.EXPRESSION}
        </span>
      </div>
      <AiExplanationPanel catalogItemId={item.id} />
    </li>
  )
}
