import { Pencil, Trash2 } from 'lucide-react'
import { Link } from 'react-router'
import { tr } from '../../i18n/tr'
import type { Vocabulary } from '../../types/vocabulary'
import { CategoryBadge, DifficultyBadge } from './DifficultyBadge'

interface VocabularyListItemProps {
  vocabulary: Vocabulary
  onDelete: (vocabulary: Vocabulary) => void
}

const ICON_BUTTON =
  'rounded-lg p-2 text-slate-500 transition-colors hover:bg-slate-100 hover:text-slate-900 focus-visible:outline-2 focus-visible:outline-indigo-600'

export function VocabularyListItem({ vocabulary, onDelete }: VocabularyListItemProps) {
  const { id, polishWord, turkishTranslation, englishTranslation, category, difficulty } = vocabulary

  return (
    <li className="flex items-center gap-3 px-4 py-3 sm:px-5">
      <div className="min-w-0 flex-1">
        <div className="flex flex-wrap items-center gap-x-3 gap-y-1">
          <Link
            to={`/vocabulary/${id}`}
            lang="pl"
            className="truncate text-base font-semibold text-slate-900 hover:text-indigo-700"
          >
            {polishWord}
          </Link>
          <CategoryBadge label={tr.vocabulary.categories[category]} />
          <DifficultyBadge difficulty={difficulty} />
        </div>
        <p className="mt-0.5 truncate text-sm text-slate-600">
          {turkishTranslation}
          {englishTranslation && <span className="text-slate-400"> · {englishTranslation}</span>}
        </p>
      </div>

      {/* Icon-only buttons need a text label for screen readers. */}
      <Link to={`/vocabulary/${id}/edit`} className={ICON_BUTTON} aria-label={`${tr.common.edit}: ${polishWord}`}>
        <Pencil className="size-4" aria-hidden />
      </Link>
      <button
        type="button"
        className={`${ICON_BUTTON} hover:text-red-600`}
        aria-label={`${tr.common.delete}: ${polishWord}`}
        onClick={() => onDelete(vocabulary)}
      >
        <Trash2 className="size-4" aria-hidden />
      </button>
    </li>
  )
}
