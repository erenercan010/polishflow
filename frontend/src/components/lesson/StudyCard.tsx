import { AiExplanationPanel } from '../ai/AiExplanationPanel'
import { tr } from '../../i18n/tr'
import type { CatalogItem } from '../../types/catalog'
import { GrammarInfo } from '../GrammarInfo'
import { SpeakButton } from '../SpeakButton'

/** One word or expression shown large, the way it is studied during a lesson. */
export function StudyCard({ item }: { item: CatalogItem }) {
  return (
    <article className="rounded-3xl bg-white p-6 shadow-sm ring-1 ring-slate-200 sm:p-8">
      <p className="text-xs font-medium tracking-wide text-indigo-600 uppercase">
        {item.partOfSpeech ? tr.catalog.partsOfSpeech[item.partOfSpeech] : tr.catalog.types.EXPRESSION}
      </p>

      <div className="mt-2 flex flex-wrap items-center gap-2">
        <h2 lang="pl" className="text-3xl font-semibold text-slate-900 sm:text-4xl">
          {item.polishText}
        </h2>
        <SpeakButton text={item.polishText} />
      </div>
      {item.pronunciation && (
        <p className="mt-1 text-slate-500">
          <span className="sr-only">{tr.catalog.pronunciation}: </span>[{item.pronunciation}]
        </p>
      )}

      <p className="mt-4 text-xl text-slate-800">{item.turkishTranslation}</p>
      {item.englishTranslation && <p className="text-slate-400">{item.englishTranslation}</p>}
      <GrammarInfo item={item} className="mt-2" />

      {item.exampleSentence && (
        <div className="mt-6 rounded-2xl bg-slate-50 p-4">
          <p className="text-xs font-medium text-slate-500">{tr.lesson.example}</p>
          <p lang="pl" className="mt-1 flex items-center gap-1 text-lg text-slate-900">
            {item.exampleSentence}
            <SpeakButton text={item.exampleSentence} />
          </p>
          <p className="text-slate-600">{item.exampleTranslation}</p>
        </div>
      )}

      {item.usageNote && (
        <p className="mt-4 rounded-2xl bg-amber-50 p-4 text-sm text-amber-900">
          <span className="font-medium">{tr.catalog.usage}: </span>
          {item.usageNote}
        </p>
      )}
      {/* The key starts each card with the panel closed. */}
      <AiExplanationPanel key={item.id} catalogItemId={item.id} />
    </article>
  )
}
