import { ArrowLeft, ArrowRight, Check, PartyPopper } from 'lucide-react'
import { useEffect, useState } from 'react'
import { Link, Navigate } from 'react-router'
import { AsyncContent } from '../components/AsyncContent'
import { ProgressBar } from '../components/lesson/ProgressBar'
import { StudyCard } from '../components/lesson/StudyCard'
import { Alert } from '../components/ui/Alert'
import { Button } from '../components/ui/Button'
import { buttonClasses } from '../components/ui/buttonClasses'
import { useAsyncData } from '../hooks/useAsyncData'
import { tr } from '../i18n/tr'
import { completeToday, getToday } from '../services/lessonService'
import type { DailyLesson } from '../types/lesson'
import { toErrorMessage } from '../utils/errorMessages'

/** Goes through today's lesson one card at a time: first the words, then the expressions. */
export function LessonPage() {
  const { data, error, loading, reload } = useAsyncData(getToday, 'today')

  return (
    <AsyncContent loading={loading && !data} error={error} onRetry={reload}>
      {data && (data.lesson ? <LessonSteps lesson={data.lesson} /> : <Navigate to="/dashboard" replace />)}
    </AsyncContent>
  )
}

function LessonSteps({ lesson }: { lesson: DailyLesson }) {
  const items = [...lesson.words, ...lesson.expressions]
  const [index, setIndex] = useState(0)
  const [finished, setFinished] = useState(false)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const isLast = index === items.length - 1
  const item = items[index]
  const isWord = index < lesson.words.length
  const alreadyCompleted = lesson.completedAt !== null

  async function finish() {
    if (alreadyCompleted) {
      setFinished(true)
      return
    }
    setSaving(true)
    setError(null)
    try {
      await completeToday()
      setFinished(true)
    } catch (caught) {
      setError(toErrorMessage(caught))
    } finally {
      setSaving(false)
    }
  }

  // Arrow keys move between cards, as in most flashcard apps.
  useEffect(() => {
    function onKeyDown(event: KeyboardEvent) {
      if (finished || event.target instanceof HTMLInputElement) return
      if (event.key === 'ArrowRight') setIndex((current) => Math.min(current + 1, items.length - 1))
      if (event.key === 'ArrowLeft') setIndex((current) => Math.max(current - 1, 0))
    }
    window.addEventListener('keydown', onKeyDown)
    return () => window.removeEventListener('keydown', onKeyDown)
  }, [finished, items.length])

  if (finished) {
    return (
      <section className="mx-auto max-w-xl rounded-3xl bg-white p-8 text-center shadow-sm ring-1 ring-slate-200">
        <PartyPopper className="mx-auto size-10 text-indigo-600" aria-hidden />
        <h1 className="mt-4 text-2xl font-semibold text-slate-900">{tr.lesson.doneTitle}</h1>
        <p className="mt-2 text-slate-600">{tr.lesson.doneDescription(items.length)}</p>
        <Link to="/dashboard" className={`${buttonClasses('primary')} mt-6`}>
          {tr.lesson.backToToday}
        </Link>
      </section>
    )
  }

  return (
    <div className="mx-auto max-w-2xl space-y-5">
      <header className="space-y-3">
        <div className="flex items-center justify-between gap-3">
          <Link to="/dashboard" className="text-sm text-slate-500 hover:text-slate-900">
            ← {lesson.title}
          </Link>
          <span className="text-sm font-medium text-slate-600">
            {isWord
              ? tr.lesson.wordStep(index + 1, lesson.words.length)
              : tr.lesson.expressionStep(index - lesson.words.length + 1, lesson.expressions.length)}
          </span>
        </div>
        <ProgressBar value={index + 1} max={items.length} label={tr.lesson.progress(index + 1, items.length)} />
      </header>

      <StudyCard key={item.id} item={item} />

      {error && <Alert message={error} />}

      <div className="flex items-center justify-between gap-3">
        <Button variant="secondary" onClick={() => setIndex(index - 1)} disabled={index === 0}>
          <ArrowLeft className="size-4" aria-hidden />
          {tr.common.previous}
        </Button>
        {isLast ? (
          <Button onClick={finish} disabled={saving}>
            <Check className="size-4" aria-hidden />
            {saving ? tr.common.saving : alreadyCompleted ? tr.lesson.close : tr.lesson.complete}
          </Button>
        ) : (
          <Button onClick={() => setIndex(index + 1)}>
            {tr.common.next}
            <ArrowRight className="size-4" aria-hidden />
          </Button>
        )}
      </div>
    </div>
  )
}
