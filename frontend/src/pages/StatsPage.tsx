import { BookCheck, CalendarClock, Flame, Medal, Sparkles, Target, Trophy } from 'lucide-react'
import { AsyncContent } from '../components/AsyncContent'
import { LevelBadge } from '../components/LevelBadge'
import { ProgressBar } from '../components/lesson/ProgressBar'
import { StatTile } from '../components/lesson/StatTile'
import { WeeklyChart } from '../components/stats/WeeklyChart'
import { WeeklyTable } from '../components/stats/WeeklyTable'
import { WordStatusBar } from '../components/stats/WordStatusBar'
import { useAsyncData } from '../hooks/useAsyncData'
import { tr } from '../i18n/tr'
import { getStats } from '../services/statsService'
import type { Stats } from '../types/stats'

/** Everything the user has done so far, computed by the server. */
export function StatsPage() {
  const { data, error, loading, reload } = useAsyncData(getStats, 'stats')

  return (
    <div className="space-y-6">
      <header>
        <h1 className="text-2xl font-semibold text-slate-900">{tr.stats.title}</h1>
        <p className="mt-1 text-sm text-slate-600">{tr.stats.description}</p>
      </header>
      <AsyncContent loading={loading && !data} error={error} onRetry={reload}>
        {data && <StatsContent stats={data} />}
      </AsyncContent>
    </div>
  )
}

function StatsContent({ stats }: { stats: Stats }) {
  return (
    <>
      <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
        <StatTile icon={<Sparkles className="size-5" aria-hidden />} label={tr.stats.encountered} value={stats.wordsEncountered} />
        <StatTile icon={<Medal className="size-5" aria-hidden />} label={tr.stats.mastered} value={stats.mastered} hint={tr.stats.masteredHint} />
        <StatTile icon={<CalendarClock className="size-5" aria-hidden />} label={tr.stats.dueToday} value={stats.dueToday} />
        <StatTile icon={<BookCheck className="size-5" aria-hidden />} label={tr.stats.lessonsCompleted} value={stats.lessonsCompleted} />
        <StatTile
          icon={<Flame className="size-5" aria-hidden />}
          label={tr.stats.currentStreak}
          value={tr.today.days(stats.currentStreak)}
          hint={tr.stats.longestStreak(stats.longestStreak)}
        />
        <StatTile
          icon={<Target className="size-5" aria-hidden />}
          label={tr.stats.quizAccuracy}
          value={stats.quizAccuracy === null ? '—' : `%${stats.quizAccuracy}`}
          hint={stats.quizzesTaken === 0 ? tr.stats.noQuizzes : tr.stats.quizzesTaken(stats.quizzesTaken)}
        />
      </div>

      <section className="rounded-2xl bg-white p-5 shadow-sm ring-1 ring-slate-200">
        <h2 className="font-semibold text-slate-900">{tr.stats.wordStatusTitle}</h2>
        <p className="mb-4 text-sm text-slate-500">{tr.stats.wordStatusDescription}</p>
        <WordStatusBar learning={stats.learning} reviewing={stats.reviewing} mastered={stats.mastered} />
      </section>

      <section className="rounded-2xl bg-white p-5 shadow-sm ring-1 ring-slate-200">
        <h2 className="font-semibold text-slate-900">{tr.stats.weekTitle}</h2>
        <p className="mb-4 text-sm text-slate-500">{tr.stats.weekDescription}</p>
        <WeeklyChart days={stats.lastSevenDays} />
        <WeeklyTable days={stats.lastSevenDays} />
      </section>

      <section className="rounded-2xl bg-white p-5 shadow-sm ring-1 ring-slate-200">
        <h2 className="flex items-center gap-2 font-semibold text-slate-900">
          <Trophy className="size-5 text-indigo-600" aria-hidden />
          {tr.stats.levelsTitle}
        </h2>
        <ul className="mt-4 space-y-3">
          {stats.levels.map((level) => (
            <li key={level.level} className="flex items-center gap-3">
              <LevelBadge level={level.level} />
              <div className="flex-1">
                <ProgressBar
                  value={level.completedLessons}
                  max={level.totalLessons}
                  label={tr.today.levelProgress(level.level)}
                />
              </div>
              <span className="w-14 text-right text-sm tabular-nums text-slate-600">
                {level.completedLessons} / {level.totalLessons}
              </span>
            </li>
          ))}
        </ul>
      </section>
    </>
  )
}
