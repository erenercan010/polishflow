/** These lists mirror the backend enums WordCategory, Difficulty and VocabularySort. */
export const WORD_CATEGORIES = [
  'NOUN',
  'VERB',
  'ADJECTIVE',
  'ADVERB',
  'PRONOUN',
  'PREPOSITION',
  'CONJUNCTION',
  'NUMERAL',
  'PHRASE',
  'OTHER',
] as const
export type WordCategory = (typeof WORD_CATEGORIES)[number]

export const DIFFICULTIES = ['EASY', 'MEDIUM', 'HARD'] as const
export type Difficulty = (typeof DIFFICULTIES)[number]

export const VOCABULARY_SORTS = ['NEWEST', 'OLDEST', 'WORD_ASC', 'WORD_DESC'] as const
export type VocabularySort = (typeof VOCABULARY_SORTS)[number]

/** Mirrors the backend's VocabularyResponse. */
export interface Vocabulary {
  id: number
  polishWord: string
  turkishTranslation: string
  englishTranslation: string | null
  exampleSentence: string | null
  exampleTranslation: string | null
  category: WordCategory
  difficulty: Difficulty
  notes: string | null
  createdAt: string
  updatedAt: string
}

/** Mirrors the backend's VocabularyRequest. */
export interface VocabularyRequest {
  polishWord: string
  turkishTranslation: string
  englishTranslation: string
  exampleSentence: string
  exampleTranslation: string
  category: WordCategory
  difficulty: Difficulty
  notes: string
}

export interface VocabularyQuery {
  search: string
  category: WordCategory | ''
  difficulty: Difficulty | ''
  sort: VocabularySort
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
