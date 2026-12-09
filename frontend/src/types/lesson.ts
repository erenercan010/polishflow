import type { CatalogItem, CefrLevel } from './catalog'

/** Mirrors the backend's DailyLessonResponse. */
export interface DailyLesson {
  title: string
  topicName: string
  cefrLevel: CefrLevel
  sequenceNumber: number
  /** null until the lesson is finished. */
  completedAt: string | null
  words: CatalogItem[]
  expressions: CatalogItem[]
}

/** Mirrors the backend's TodayResponse. */
export interface Today {
  date: string
  cefrLevel: CefrLevel
  /** null when every lesson of the level is finished. */
  lesson: DailyLesson | null
  completedLessonsInLevel: number
  totalLessonsInLevel: number
  reviewsDue: number
  /** Cards reviewed so far today. */
  reviewsToday: number
  dailyReviewsGoal: number
  currentStreak: number
}
