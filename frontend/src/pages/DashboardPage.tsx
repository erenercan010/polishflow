import { BookOpenCheck, CircleCheck, Flame, PartyPopper, RotateCcw, Trophy } from 'lucide-react'
import { Link } from 'react-router'
import { AsyncContent } from '../components/AsyncContent'
import { LevelBadge } from '../components/LevelBadge'
import { StatTile } from '../components/lesson/StatTile'
import { buttonClasses } from '../components/ui/buttonClasses'
import { useAuth } from '../context/AuthContext'
import { useAsyncData } from '../hooks/useAsyncData'
import { tr } from '../i18n/tr'
import { getToday } from '../services/lessonService'
import type { Today } from '../types/lesson'

const dateFormatter = new Intl.DateTimeFormat('tr-TR', { weekday: 'long', day: 'numeric', month: 'long' })

/** The "Today" page: the first thing a user sees every day. */
export function DashboardPage() {
  const { user } = useAuth()
  const { data, error, loading, reload } = useAsyncData(getToday, 'today')

  return (
    <div className="space-y-6">
      <header>
        {/* The date comes from the server, which decides what "today" is. */}
        <p className="h-5 text-sm text-slate-500 first-letter:uppercase">
          {data && dateFormatter.format(new Date(`${data.date}T12:00:00`))}
        </p>
        <h1 className="mt-1 text-2xl font-semibold text-slate-900">{tr.dashboard.welcome(user?.username ?? '')}</h1>
        {user?.cefrLevel && (
          <p className="mt-2 flex items-center gap-2 text-sm text-slate-600">
            <span>{tr.dashboard.yourLevel}</span>
            <LevelBadge level={user.cefrLevel} />
            <span>{tr.levels.names[user.cefrLevel]}</span>
          </p>
        )}
      </header>

      <AsyncContent loading={loading && !data} error={error} onRetry={reload}>
        {data && <TodayContent today={data} />}
      </AsyncContent>
    </div>
  )
}

function TodayContent({ today }: { today: Today }) {
  return (
    <>
      <LessonCard today={today} />

      <div className="grid gap-3 sm:grid-cols-3">
        <StatTile
          icon={<Flame className="size-5" aria-hidden />}
          label={tr.today.streak}
          value={tr.today.days(today.currentStreak)}
        />
        <StatTile
          icon={<RotateCcw className="size-5" aria-hidden />}
          label={tr.today.reviewsDue}
          value={today.reviewsDue}
          hint={
            today.reviewsToday >= today.dailyReviewsGoal
              ? tr.today.goalReached(today.dailyReviewsGoal)
              : tr.today.goalProgress(today.reviewsToday, today.dailyReviewsGoal)
          }
          action={
            today.reviewsDue > 0 ? (
              <Link to="/review" className="text-sm font-medium text-indigo-600 hover:text-indigo-800">
                {tr.today.startReview}
              </Link>
            ) : (
              <span className="text-xs text-slate-400">{tr.today.noReviews}</span>
            )
          }
        />
        <StatTile
          icon={<Trophy className="size-5" aria-hidden />}
          label={tr.today.levelProgress(today.cefrLevel)}
          value={`${today.completedLessonsInLevel} / ${today.totalLessonsInLevel}`}
          hint={tr.today.lessonsLabel}
        />
      </div>
    </>
  )
}

function LessonCard({ today }: { today: Today }) {
  const { lesson } = today

  if (!lesson) {
    return (
      <section className="rounded-3xl bg-white p-6 shadow-sm ring-1 ring-slate-200 sm:p-8">
        <PartyPopper className="size-8 text-indigo-600" aria-hidden />
        <h2 className="mt-3 text-xl font-semibold text-slate-900">{tr.today.levelFinishedTitle(today.cefrLevel)}</h2>
        <p className="mt-2 text-slate-600">{tr.today.levelFinishedDescription}</p>
        <Link to="/settings" className={`${buttonClasses('secondary')} mt-6`}>
          {tr.today.changeLevel}
        </Link>
      </section>
    )
  }

  return (
    <section className="rounded-3xl bg-gradient-to-br from-indigo-600 to-indigo-500 p-6 text-white shadow-sm sm:p-8">
      <p className="text-sm font-medium text-indigo-100">
        {tr.today.lessonLabel(lesson.cefrLevel, lesson.sequenceNumber)} · {lesson.topicName}
      </p>
      <h2 className="mt-2 text-2xl font-semibold">{lesson.title}</h2>
      <p className="mt-1 text-indigo-100">{tr.today.contents(lesson.words.length, lesson.expressions.length)}</p>

      {lesson.completedAt ? (
        <>
          <p className="mt-6 flex items-center gap-2 font-medium">
            <CircleCheck className="size-5" aria-hidden />
            {tr.today.completed}
          </p>
          <p className="mt-1 text-sm text-indigo-100">{tr.today.comeBackTomorrow}</p>
          <Link to="/lesson" className={`${buttonClasses('secondary')} mt-6`}>
            {tr.today.reviewLesson}
          </Link>
        </>
      ) : (
        <>
          <Link to="/lesson" className={`${buttonClasses('secondary')} mt-6`}>
            <BookOpenCheck className="size-4" aria-hidden />
            {tr.today.start}
          </Link>
        </>
      )}
    </section>
  )
}
