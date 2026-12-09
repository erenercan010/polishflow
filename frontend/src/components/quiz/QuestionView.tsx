import { useState, type FormEvent } from 'react'
import { tr } from '../../i18n/tr'
import type { AnswerVerdict, QuizQuestion } from '../../types/quiz'
import { checkTypedAnswer } from '../../utils/answerCheck'
import { SpeakButton } from '../SpeakButton'
import { Button } from '../ui/Button'
import { TextField } from '../ui/TextField'
import { AnswerFeedback } from './AnswerFeedback'

interface QuestionViewProps {
  question: QuizQuestion
  onAnswered: (verdict: AnswerVerdict) => void
  onNext: () => void
  isLast: boolean
}

/** One question: the prompt, the way to answer, then instant feedback. */
export function QuestionView({ question, onAnswered, onNext, isLast }: QuestionViewProps) {
  const [chosen, setChosen] = useState<string | null>(null)
  const [typed, setTyped] = useState('')
  const [verdict, setVerdict] = useState<AnswerVerdict | null>(null)

  function answer(value: string) {
    if (verdict) return
    const result: AnswerVerdict =
      question.options === null ? checkTypedAnswer(value, question.correctAnswer) : value === question.correctAnswer ? 'correct' : 'wrong'
    setChosen(value)
    setVerdict(result)
    onAnswered(result)
  }

  function submitTyped(event: FormEvent) {
    event.preventDefault()
    if (typed.trim()) answer(typed)
  }

  const polishPrompt = question.type === 'CHOOSE_TURKISH' || question.type === 'COMPLETE_SENTENCE'

  return (
    <div className="space-y-5">
      <section className="rounded-3xl bg-white p-6 text-center shadow-sm ring-1 ring-slate-200 sm:p-8">
        <p className="text-sm text-slate-500">{tr.practice.instructions[question.type]}</p>
        <div className="mt-3 flex flex-wrap items-center justify-center gap-2">
          <h2 lang={polishPrompt ? 'pl' : 'tr'} className="text-2xl font-semibold text-slate-900 sm:text-3xl">
            {question.prompt}
          </h2>
          {question.type === 'CHOOSE_TURKISH' && <SpeakButton text={question.prompt} />}
        </div>
        {question.promptTranslation && <p className="mt-2 text-slate-500">{question.promptTranslation}</p>}
      </section>

      {question.options ? (
        <div className="grid gap-2 sm:grid-cols-2">
          {question.options.map((option) => (
            <button
              key={option}
              type="button"
              disabled={verdict !== null}
              onClick={() => answer(option)}
              lang={question.type === 'CHOOSE_TURKISH' ? 'tr' : 'pl'}
              className={optionClasses(option, question.correctAnswer, chosen, verdict !== null)}
            >
              {option}
            </button>
          ))}
        </div>
      ) : (
        <form onSubmit={submitTyped} className="flex flex-col gap-2 sm:flex-row sm:items-start">
          <div className="flex-1">
            <TextField
              label={tr.practice.typeLabel}
              hideLabel
              lang="pl"
              autoComplete="off"
              autoCapitalize="off"
              spellCheck={false}
              placeholder={tr.practice.typePlaceholder}
              value={typed}
              disabled={verdict !== null}
              onChange={(event) => setTyped(event.target.value)}
              autoFocus
            />
          </div>
          {!verdict && (
            <Button type="submit" disabled={!typed.trim()}>
              {tr.practice.check}
            </Button>
          )}
        </form>
      )}

      {verdict && (
        <>
          <AnswerFeedback verdict={verdict} question={question} />
          <Button fullWidth onClick={onNext} autoFocus>
            {isLast ? tr.practice.seeResult : tr.practice.nextQuestion}
          </Button>
        </>
      )}
    </div>
  )
}

function optionClasses(option: string, correct: string, chosen: string | null, answered: boolean): string {
  const base =
    'rounded-xl px-4 py-3 text-left font-medium ring-1 transition-colors focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-indigo-600'
  if (!answered) return `${base} bg-white text-slate-800 ring-slate-200 hover:bg-indigo-50 hover:ring-indigo-300`
  if (option === correct) return `${base} bg-emerald-50 text-emerald-900 ring-2 ring-emerald-500`
  if (option === chosen) return `${base} bg-rose-50 text-rose-900 ring-2 ring-rose-500`
  return `${base} bg-white text-slate-400 ring-slate-200`
}
