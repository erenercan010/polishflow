import { CircleCheck, CircleX, TriangleAlert } from 'lucide-react'
import { tr } from '../../i18n/tr'
import type { AnswerVerdict, QuizQuestion } from '../../types/quiz'
import { AiExplanationPanel } from '../ai/AiExplanationPanel'
import { SpeakButton } from '../SpeakButton'

const STYLES: Record<AnswerVerdict, string> = {
  correct: 'bg-emerald-50 ring-emerald-200 text-emerald-900',
  almost: 'bg-amber-50 ring-amber-200 text-amber-900',
  wrong: 'bg-rose-50 ring-rose-200 text-rose-900',
}

/** Says whether the answer was right and explains the word either way. */
export function AnswerFeedback({ verdict, question }: { verdict: AnswerVerdict; question: QuizQuestion }) {
  const { item } = question
  const Icon = verdict === 'correct' ? CircleCheck : verdict === 'almost' ? TriangleAlert : CircleX

  return (
    <div role="status" className={`rounded-2xl p-4 ring-1 ${STYLES[verdict]}`}>
      <p className="flex items-center gap-2 font-semibold">
        <Icon className="size-5" aria-hidden />
        {tr.practice.verdicts[verdict]}
      </p>
      {verdict !== 'correct' && (
        <p className="mt-1">
          {verdict === 'almost' ? tr.practice.correctSpelling : tr.practice.correctAnswer}{' '}
          <strong lang={question.type === 'CHOOSE_TURKISH' ? 'tr' : 'pl'}>{question.correctAnswer}</strong>
        </p>
      )}

      <div className="mt-3 space-y-1 border-t border-current/10 pt-3 text-sm text-slate-700">
        <p className="flex flex-wrap items-center gap-1">
          <strong lang="pl" className="text-slate-900">
            {item.polishText}
          </strong>
          <SpeakButton text={item.polishText} />
          <span>— {item.turkishTranslation}</span>
        </p>
        {item.exampleSentence && (
          <p>
            <span lang="pl" className="text-slate-900">
              {item.exampleSentence}
            </span>{' '}
            <span className="text-slate-500">({item.exampleTranslation})</span>
          </p>
        )}
        {item.usageNote && <p className="text-slate-600">{item.usageNote}</p>}
        <AiExplanationPanel catalogItemId={item.id} />
      </div>
    </div>
  )
}
