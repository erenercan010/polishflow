import { BookOpenCheck, Dumbbell, Trophy } from 'lucide-react'
import { useRef, useState } from 'react'
import { Link } from 'react-router'
import { ProgressBar } from '../components/lesson/ProgressBar'
import { QuestionView } from '../components/quiz/QuestionView'
import { Alert } from '../components/ui/Alert'
import { Button } from '../components/ui/Button'
import { buttonClasses } from '../components/ui/buttonClasses'
import { EmptyState } from '../components/ui/EmptyState'
import { tr } from '../i18n/tr'
import { ApiError } from '../services/apiClient'
import { createQuiz, saveQuizResult } from '../services/quizService'
import type { AnswerVerdict, QuizQuestion } from '../types/quiz'
import { toErrorMessage } from '../utils/errorMessages'

type Phase =
  | { name: 'intro' }
  | { name: 'notEnoughWords' }
  | { name: 'running'; questions: QuizQuestion[] }
  | { name: 'finished'; total: number; correct: number; seconds: number }

/** A ten-question test about words from finished lessons, with instant feedback. */
export function PracticePage() {
  const [phase, setPhase] = useState<Phase>({ name: 'intro' })
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [saveError, setSaveError] = useState<string | null>(null)
  const startedAt = useRef(0)

  async function start() {
    setLoading(true)
    setError(null)
    setSaveError(null)
    try {
      const questions = await createQuiz()
      startedAt.current = Date.now()
      setPhase({ name: 'running', questions })
    } catch (caught) {
      if (caught instanceof ApiError && caught.code === 'NOT_ENOUGH_WORDS') {
        setPhase({ name: 'notEnoughWords' })
      } else {
        setError(toErrorMessage(caught))
      }
    } finally {
      setLoading(false)
    }
  }

  function finish(total: number, correct: number) {
    const seconds = Math.round((Date.now() - startedAt.current) / 1000)
    setPhase({ name: 'finished', total, correct, seconds })
    // The score is already on screen; saving only feeds the statistics.
    saveQuizResult(total, correct, seconds).catch((caught: unknown) => setSaveError(toErrorMessage(caught)))
  }

  if (phase.name === 'notEnoughWords') {
    return (
      <EmptyState
        icon={<BookOpenCheck className="size-6" aria-hidden />}
        title={tr.practice.notEnoughTitle}
        description={tr.practice.notEnoughDescription}
        action={
          <Link to="/dashboard" className={buttonClasses('primary')}>
            {tr.lesson.backToToday}
          </Link>
        }
      />
    )
  }

  if (phase.name === 'running') {
    return <QuizRun questions={phase.questions} onFinish={finish} />
  }

  if (phase.name === 'finished') {
    return <QuizSummary {...phase} saveError={saveError} onRestart={start} restarting={loading} />
  }

  return (
    <section className="mx-auto max-w-xl rounded-3xl bg-white p-8 text-center shadow-sm ring-1 ring-slate-200">
      <Dumbbell className="mx-auto size-10 text-indigo-600" aria-hidden />
      <h1 className="mt-4 text-2xl font-semibold text-slate-900">{tr.practice.title}</h1>
      <p className="mt-2 text-slate-600">{tr.practice.description}</p>
      {error && (
        <div className="mt-4 text-left">
          <Alert message={error} />
        </div>
      )}
      <Button className="mt-6" onClick={start} disabled={loading}>
        {loading ? tr.common.loading : tr.practice.start}
      </Button>
    </section>
  )
}

interface QuizRunProps {
  questions: QuizQuestion[]
  onFinish: (total: number, correct: number) => void
}

function QuizRun({ questions, onFinish }: QuizRunProps) {
  const [index, setIndex] = useState(0)
  const [correct, setCorrect] = useState(0)
  const isLast = index === questions.length - 1

  function handleAnswered(verdict: AnswerVerdict) {
    // "Almost" (only Polish letters missing) still counts as known.
    if (verdict !== 'wrong') setCorrect((current) => current + 1)
  }

  function next() {
    if (isLast) onFinish(questions.length, correct)
    else setIndex(index + 1)
  }

  return (
    <div className="mx-auto max-w-2xl space-y-5">
      <header className="space-y-3">
        <div className="flex items-center justify-between gap-3">
          <h1 className="text-lg font-semibold text-slate-900">{tr.practice.title}</h1>
          <span className="text-sm font-medium text-slate-600">
            {tr.practice.step(index + 1, questions.length)} · {tr.practice.score(correct)}
          </span>
        </div>
        <ProgressBar value={index} max={questions.length} label={tr.practice.step(index + 1, questions.length)} />
      </header>
      {/* The key gives each question fresh state (no answer chosen yet). */}
      <QuestionView key={index} question={questions[index]} onAnswered={handleAnswered} onNext={next} isLast={isLast} />
    </div>
  )
}

interface QuizSummaryProps {
  total: number
  correct: number
  seconds: number
  saveError: string | null
  onRestart: () => void
  restarting: boolean
}

function QuizSummary({ total, correct, seconds, saveError, onRestart, restarting }: QuizSummaryProps) {
  const percent = Math.round((correct * 100) / total)

  return (
    <section className="mx-auto max-w-xl rounded-3xl bg-white p-8 text-center shadow-sm ring-1 ring-slate-200">
      <Trophy className="mx-auto size-10 text-indigo-600" aria-hidden />
      <h1 className="mt-4 text-2xl font-semibold text-slate-900">{tr.practice.doneTitle}</h1>
      <p className="mt-4 text-5xl font-semibold text-slate-900">%{percent}</p>
      <p className="mt-2 text-slate-600">{tr.practice.doneDescription(correct, total, seconds)}</p>
      {saveError && (
        <div className="mt-4 text-left">
          <Alert message={`${tr.practice.saveFailed} ${saveError}`} />
        </div>
      )}
      <div className="mt-6 flex flex-wrap justify-center gap-3">
        <Button onClick={onRestart} disabled={restarting}>
          {tr.practice.again}
        </Button>
        <Link to="/dashboard" className={buttonClasses('secondary')}>
          {tr.lesson.backToToday}
        </Link>
      </div>
    </section>
  )
}
