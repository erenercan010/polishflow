import { tr } from '../../i18n/tr'
import { CEFR_LEVELS, ITEM_TYPES, type CatalogQuery, type CefrLevel, type ItemType, type Topic } from '../../types/catalog'
import { Select } from '../ui/Select'
import { TextField } from '../ui/TextField'

interface CatalogFiltersProps {
  query: CatalogQuery
  topics: Topic[]
  onChange: (changes: Partial<CatalogQuery>) => void
}

const LEVEL_OPTIONS = [
  { value: '', label: tr.catalog.allLevels },
  ...CEFR_LEVELS.map((value) => ({ value, label: `${value} – ${tr.levels.names[value]}` })),
]

const TYPE_OPTIONS = [
  { value: '', label: tr.catalog.allTypes },
  ...ITEM_TYPES.map((value) => ({ value, label: tr.catalog.types[value] })),
]

export function CatalogFilters({ query, topics, onChange }: CatalogFiltersProps) {
  const topicOptions = [
    { value: '', label: tr.catalog.allTopics },
    ...topics.map((topic) => ({ value: topic.code, label: topic.nameTr })),
  ]

  return (
    <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-[minmax(0,2fr)_repeat(3,minmax(0,1fr))]">
      <TextField
        label={tr.catalog.searchLabel}
        hideLabel
        type="search"
        placeholder={tr.catalog.searchPlaceholder}
        value={query.search}
        onChange={(event) => onChange({ search: event.target.value })}
      />
      <Select
        label={tr.catalog.levelLabel}
        hideLabel
        options={LEVEL_OPTIONS}
        value={query.level}
        onChange={(event) => onChange({ level: event.target.value as CefrLevel | '' })}
      />
      <Select
        label={tr.catalog.topicLabel}
        hideLabel
        options={topicOptions}
        value={query.topic}
        onChange={(event) => onChange({ topic: event.target.value })}
      />
      <Select
        label={tr.catalog.typeLabel}
        hideLabel
        options={TYPE_OPTIONS}
        value={query.type}
        onChange={(event) => onChange({ type: event.target.value as ItemType | '' })}
      />
    </div>
  )
}
