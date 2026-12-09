import { CircleCheck, PartyPopper } from 'lucide-react'
import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { AsyncContent } from '../components/AsyncContent'
import { ProgressBar } from '../components/lesson/ProgressBar'
import { Flashcard } from '../components/review/Flashcard'
import { Alert } from '../components/ui/Alert'
import { Button } from '../components/ui/Button'
import { buttonClasses } from '../components/ui/buttonClasses'
import { EmptyState } from '../components/ui/EmptyState'
import { useAsyncData } from '../hooks/useAsyncData'
import { tr } from '../i18n/tr'
import { ApiError } from '../services/apiClient'
import { getDueCards, submitReview } from '../services/reviewService'
import { REVIEW_RATINGS, type ReviewCard, type ReviewRating } from '../types/review'
import { toErrorMessage } from '../utils/errorMessages'

const RATING_STYLES: Record<ReviewRating, string> = {
  AGAIN: 'bg-rose-600 text-white hover:bg-rose-700',
  HARD: 'bg-amber-500 text-white hover:bg-amber-600',
  GOOD: 'bg-emerald-600 text-white hover:bg-emerald-700',
  EASY: 'bg-sky-600 text-white hover:bg-sky-700',
}

export function ReviewPage() {
  // Changing the key loads a fresh batch for "continue" after a session.
  const [batch, setBatch] = useState(0)
  const { data, error, loading, reload } = useAsyncData(getDueCards, `due#${batch}`)

  return (
    <AsyncContent loading={loading} error={error} onRetry={reload}>
      {data && data.length === 0 && (
        <EmptyState
          icon={<CircleCheck className="size-6" aria-hidden />}
          title={tr.review.emptyTitle}
          description={tr.review.emptyDescription}
          action={
            <Link to="/dashboard" className={buttonClasses('primary')}>
              {tr.lesson.backToToday}
            </Link>
          }
        />
      )}
      {data && data.length > 0 && (
        <ReviewSession key={batch} cards={data} onContinue={() => setBatch((current) => current + 1)} />
      )}
    </AsyncContent>
  )
}

interface ReviewSessionProps {
  cards: ReviewCard[]
  onContinue: () => void
}

function ReviewSession({ cards, onContinue }: ReviewSessionProps) {
  const [index, setIndex] = useState(0)
  const [revealed, setRevealed] = useState(false)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [knownCount, setKnownCount] = useState(0)
  const [remainingDue, setRemainingDue] = useState<number | null>(null)

  const finished = index >= cards.length
  const card = cards[Math.min(index, cards.length - 1)]

  function nextCard() {
    setIndex((current) => current + 1)
    setRevealed(false)
  }

  async function rate(rating: ReviewRating) {
    if (saving) return
    setSaving(true)
    setError(null)
    try {
      const result = await submitReview(card.item.id, rating)
      if (rating !== 'AGAIN') setKnownCount((current) => current + 1)
      setRemainingDue(result.remainingDue)
      nextCard()
    } catch (caught) {
      // Already answered (for example in another tab): nothing to save, move on.
      if (caught instanceof ApiError && caught.code === 'REVIEW_NOT_DUE') {
        nextCard()
      } else {
        setError(toErrorMessage(caught))
      }
    } finally {
      setSaving(false)
    }
  }

  // Keyboard: Space shows the answer, 1-4 choose a rating.
  useEffect(() => {
    function onKeyDown(event: KeyboardEvent) {
      if (finished || event.target instanceof HTMLInputElement) return
      if (!revealed && (event.key === ' ' || event.key === 'Enter')) {
        event.preventDefault()
        setRevealed(true)
        return
      }
      const choice = Number(event.key)
      if (revealed && choice >= 1 && choice <= REVIEW_RATINGS.length) {
        void rate(REVIEW_RATINGS[choice - 1])
      }
    }
    window.addEventListener('keydown', onKeyDown)
    return () => window.removeEventListener('keydown', onKeyDown)
  })

  if (finished) {
    return (
      <section className="mx-auto max-w-xl rounded-3xl bg-white p-8 text-center shadow-sm ring-1 ring-slate-200">
        <PartyPopper className="mx-auto size-10 text-indigo-600" aria-hidden />
        <h1 className="mt-4 text-2xl font-semibold text-slate-900">{tr.review.doneTitle}</h1>
        <p className="mt-2 text-slate-600">{tr.review.doneDescription(cards.length, knownCount)}</p>
        <div className="mt-6 flex flex-wrap justify-center gap-3">
          {remainingDue !== null && remainingDue > 0 && (
            <Button onClick={onContinue}>{tr.review.continue(remainingDue)}</Button>
          )}
          <Link to="/dashboard" className={buttonClasses(remainingDue ? 'secondary' : 'primary')}>
            {tr.lesson.backToToday}
          </Link>
        </div>
      </section>
    )
  }

  return (
    <div className="mx-auto max-w-2xl space-y-5">
      <header className="space-y-3">
        <div className="flex items-center justify-between gap-3">
          <h1 className="text-lg font-semibold text-slate-900">{tr.review.title}</h1>
          <span className="text-sm font-medium text-slate-600">{tr.review.step(index + 1, cards.length)}</span>
        </div>
        <ProgressBar value={index} max={cards.length} label={tr.review.step(index + 1, cards.length)} />
      </header>

      <Flashcard key={card.item.id} item={card.item} revealed={revealed} />

      {error && <Alert message={error} />}

      {revealed ? (
        <div>
          <p className="mb-2 text-center text-sm text-slate-500">{tr.review.howWell}</p>
          <div className="grid grid-cols-2 gap-2 sm:grid-cols-4">
            {REVIEW_RATINGS.map((rating, position) => (
              <button
                key={rating}
                type="button"
                disabled={saving}
                onClick={() => rate(rating)}
                className={`rounded-xl px-3 py-3 text-sm font-medium transition-colors focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-indigo-600 disabled:opacity-60 ${RATING_STYLES[rating]}`}
              >
                {tr.review.ratings[rating]}
                <span className="ml-1 hidden opacity-70 sm:inline">({position + 1})</span>
              </button>
            ))}
          </div>
        </div>
      ) : (
        <Button fullWidth onClick={() => setRevealed(true)}>
          {tr.review.showAnswer}
        </Button>
      )}
    </div>
  )
}
