/** These lists mirror the backend enums CefrLevel, ItemType and PartOfSpeech. */
export const CEFR_LEVELS = ['A1', 'A2', 'B1', 'B2'] as const
export type CefrLevel = (typeof CEFR_LEVELS)[number]

export const ITEM_TYPES = ['WORD', 'EXPRESSION'] as const
export type ItemType = (typeof ITEM_TYPES)[number]

export type PartOfSpeech =
  | 'NOUN'
  | 'VERB'
  | 'ADJECTIVE'
  | 'ADVERB'
  | 'PRONOUN'
  | 'PREPOSITION'
  | 'CONJUNCTION'
  | 'NUMERAL'
  | 'INTERJECTION'
  | 'OTHER'

/** Mirror the backend enums GrammaticalGender and VerbAspect. */
export type GrammaticalGender =
  | 'MASCULINE_PERSONAL'
  | 'MASCULINE_ANIMATE'
  | 'MASCULINE_INANIMATE'
  | 'FEMININE'
  | 'NEUTER'
  | 'PLURAL_ONLY'

export type VerbAspect = 'IMPERFECTIVE' | 'PERFECTIVE' | 'BIASPECTUAL'

/** Mirrors the backend's VerbConjugation. */
export interface VerbConjugation {
  tense: 'PRESENT' | 'FUTURE'
  ja: string
  ty: string
  onOna: string
  my: string
  wy: string
  oni: string
  pastMasculine: string
  pastFeminine: string
  imperative: string | null
}

/** Mirrors the backend's CatalogItemResponse. */
export interface CatalogItem {
  id: number
  type: ItemType
  polishText: string
  turkishTranslation: string
  englishTranslation: string | null
  partOfSpeech: PartOfSpeech | null
  exampleSentence: string | null
  exampleTranslation: string | null
  pronunciation: string | null
  usageNote: string | null
  cefrLevel: CefrLevel
  topicCode: string
  topicName: string
  lessonTitle: string
  // Grammar: null when it does not apply (gender for a verb, aspect for a noun ...).
  grammaticalGender: GrammaticalGender | null
  pluralForm: string | null
  verbAspect: VerbAspect | null
  aspectPair: string | null
  verbConjugation: VerbConjugation | null
}

/** Mirrors the backend's TopicResponse. */
export interface Topic {
  code: string
  nameTr: string
  nameEn: string
}

export interface CatalogQuery {
  search: string
  level: CefrLevel | ''
  topic: string
  type: ItemType | ''
  page: number
}

/** Mirrors the backend's PageResponse. */
export interface Page<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}
