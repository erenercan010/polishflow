import { tr } from '../../i18n/tr'
import {
  DIFFICULTIES,
  VOCABULARY_SORTS,
  WORD_CATEGORIES,
  type Difficulty,
  type VocabularyQuery,
  type VocabularySort,
  type WordCategory,
} from '../../types/vocabulary'
import { Select } from '../ui/Select'
import { TextField } from '../ui/TextField'

interface VocabularyFiltersProps {
  query: VocabularyQuery
  onChange: (changes: Partial<VocabularyQuery>) => void
}

const CATEGORY_OPTIONS = [
  { value: '', label: tr.vocabulary.allCategories },
  ...WORD_CATEGORIES.map((value) => ({ value, label: tr.vocabulary.categories[value] })),
]
const DIFFICULTY_OPTIONS = [
  { value: '', label: tr.vocabulary.allDifficulties },
  ...DIFFICULTIES.map((value) => ({ value, label: tr.vocabulary.difficulties[value] })),
]
const SORT_OPTIONS = VOCABULARY_SORTS.map((value) => ({ value, label: tr.vocabulary.sorts[value] }))

export function VocabularyFilters({ query, onChange }: VocabularyFiltersProps) {
  return (
    <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-[minmax(0,2fr)_repeat(3,minmax(0,1fr))]">
      <TextField
        label={tr.vocabulary.searchLabel}
        hideLabel
        type="search"
        placeholder={tr.vocabulary.searchPlaceholder}
        value={query.search}
        onChange={(event) => onChange({ search: event.target.value })}
      />
      <Select
        label={tr.vocabulary.fields.category}
        hideLabel
        options={CATEGORY_OPTIONS}
        value={query.category}
        onChange={(event) => onChange({ category: event.target.value as WordCategory | '' })}
      />
      <Select
        label={tr.vocabulary.fields.difficulty}
        hideLabel
        options={DIFFICULTY_OPTIONS}
        value={query.difficulty}
        onChange={(event) => onChange({ difficulty: event.target.value as Difficulty | '' })}
      />
      <Select
        label={tr.vocabulary.sortLabel}
        hideLabel
        options={SORT_OPTIONS}
        value={query.sort}
        onChange={(event) => onChange({ sort: event.target.value as VocabularySort })}
      />
    </div>
  )
}
