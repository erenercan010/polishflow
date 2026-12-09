import type { CefrLevel } from './catalog'

export interface DayActivity {
  /** ISO date, e.g. 2026-12-09 */
  date: string
  lessonsCompleted: number
  wordsReviewed: number
  quizzesCompleted: number
}

export interface LevelProgress {
  level: CefrLevel
  completedLessons: number
  totalLessons: number
}

/** Mirrors the backend's StatsResponse. */
export interface Stats {
  wordsEncountered: number
  learning: number
  reviewing: number
  mastered: number
  dueToday: number
  lessonsCompleted: number
  currentStreak: number
  longestStreak: number
  quizzesTaken: number
  /** null before the first quiz. */
  quizAccuracy: number | null
  lastSevenDays: DayActivity[]
  levels: LevelProgress[]
}

export interface Goal {
  dailyReviewsGoal: number
}

export const MIN_REVIEWS_GOAL = 5
export const MAX_REVIEWS_GOAL = 200
