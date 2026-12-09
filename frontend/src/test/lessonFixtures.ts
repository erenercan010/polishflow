import type { CatalogItem } from '../types/catalog'
import type { DailyLesson, Today } from '../types/lesson'

/** Small test data for the Today and Lesson pages. */
export function catalogItem(id: number, polishText: string, type: CatalogItem['type'] = 'WORD'): CatalogItem {
  return {
    id,
    type,
    polishText,
    turkishTranslation: `tr-${polishText}`,
    englishTranslation: null,
    partOfSpeech: type === 'WORD' ? 'NOUN' : null,
    exampleSentence: null,
    exampleTranslation: null,
    pronunciation: null,
    usageNote: null,
    cefrLevel: 'A1',
    topicCode: 'SHOPPING',
    topicName: 'Alışveriş',
    lessonTitle: 'Markette alışveriş',
    grammaticalGender: null,
    pluralForm: null,
    verbAspect: null,
    aspectPair: null,
    verbConjugation: null,
  }
}

export function dailyLesson(completedAt: string | null = null): DailyLesson {
  return {
    title: 'Markette alışveriş',
    topicName: 'Alışveriş',
    cefrLevel: 'A1',
    sequenceNumber: 2,
    completedAt,
    words: [catalogItem(1, 'chleb'), catalogItem(2, 'mleko')],
    expressions: [catalogItem(3, 'Ile to kosztuje?', 'EXPRESSION')],
  }
}

export function today(lesson: DailyLesson | null): Today {
  return {
    date: '2026-12-09',
    cefrLevel: 'A1',
    lesson,
    completedLessonsInLevel: 1,
    totalLessonsInLevel: 3,
    reviewsDue: 4,
    reviewsToday: 6,
    dailyReviewsGoal: 20,
    currentStreak: 2,
  }
}
