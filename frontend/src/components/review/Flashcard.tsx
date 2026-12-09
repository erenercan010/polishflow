import { tr } from '../../i18n/tr'
import type { CatalogItem } from '../../types/catalog'
import { GrammarInfo } from '../GrammarInfo'
import { SpeakButton } from '../SpeakButton'

interface FlashcardProps {
  item: CatalogItem
  revealed: boolean
}

/**
 * Front: only the Polish text, so the learner has to recall the meaning.
 * Back: the translation and the example that show whether they were right.
 */
export function Flashcard({ item, revealed }: FlashcardProps) {
  return (
    <article className="min-h-72 rounded-3xl bg-white p-6 text-center shadow-sm ring-1 ring-slate-200 sm:p-10">
      <p className="text-sm text-slate-500">{tr.review.prompt}</p>
      <div className="mt-4 flex flex-wrap items-center justify-center gap-2">
        <h2 lang="pl" className="text-3xl font-semibold text-slate-900 sm:text-4xl">
          {item.polishText}
        </h2>
        <SpeakButton text={item.polishText} />
      </div>

      {revealed && (
        <div className="mt-6 space-y-4 border-t border-slate-100 pt-6">
          <div>
            <p className="text-2xl text-slate-800">{item.turkishTranslation}</p>
            {item.englishTranslation && <p className="text-slate-400">{item.englishTranslation}</p>}
            <GrammarInfo item={item} className="mt-1" />
          </div>
          {item.exampleSentence && (
            <div className="rounded-2xl bg-slate-50 p-4 text-left">
              <p lang="pl" className="flex items-center gap-1 text-slate-900">
                {item.exampleSentence}
                <SpeakButton text={item.exampleSentence} />
              </p>
              <p className="text-slate-600">{item.exampleTranslation}</p>
            </div>
          )}
          {item.usageNote && (
            <p className="rounded-2xl bg-amber-50 p-4 text-left text-sm text-amber-900">
              <span className="font-medium">{tr.catalog.usage}: </span>
              {item.usageNote}
            </p>
          )}
        </div>
      )}
    </article>
  )
}
