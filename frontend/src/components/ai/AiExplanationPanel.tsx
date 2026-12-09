import { Sparkles } from 'lucide-react'
import { useState } from 'react'
import { tr } from '../../i18n/tr'
import { explainItem } from '../../services/aiService'
import type { AiExplanation } from '../../types/ai'
import { toErrorMessage } from '../../utils/errorMessages'
import { SpeakButton } from '../SpeakButton'
import { useAiEnabled } from './aiEnabled'

/**
 * "Explain more" for one catalog item. Hidden when AI is off. Whatever the AI
 * writes is marked as such, with the model's name, and kept apart from the
 * checked course content.
 */
export function AiExplanationPanel({ catalogItemId }: { catalogItemId: number }) {
  const enabled = useAiEnabled()
  const [explanation, setExplanation] = useState<AiExplanation | null>(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)

  if (!enabled) return null

  async function load() {
    setLoading(true)
    setError(null)
    try {
      setExplanation(await explainItem(catalogItemId))
    } catch (caught) {
      setError(toErrorMessage(caught))
    } finally {
      setLoading(false)
    }
  }

  if (!explanation) {
    return (
      <div className="mt-3 text-left">
        <button
          type="button"
          onClick={load}
          disabled={loading}
          className="inline-flex items-center gap-1.5 rounded-lg px-2 py-1 text-sm font-medium text-violet-700 hover:bg-violet-50 disabled:opacity-60"
        >
          <Sparkles className="size-4" aria-hidden />
          {loading ? tr.ai.loading : tr.ai.explain}
        </button>
        {error && (
          <p role="alert" className="mt-1 text-sm text-rose-700">
            {error}
          </p>
        )}
      </div>
    )
  }

  return (
    <section aria-label={tr.ai.title} className="mt-3 rounded-xl border border-violet-200 bg-violet-50/60 p-4 text-left text-sm">
      <p className="flex flex-wrap items-center gap-2 text-xs font-medium text-violet-800">
        <span className="inline-flex items-center gap-1 rounded-full bg-violet-100 px-2 py-0.5">
          <Sparkles className="size-3.5" aria-hidden />
          {tr.ai.badge}
        </span>
        <span className="text-violet-600">{explanation.model}</span>
      </p>
      <p className="mt-3 text-slate-800">{explanation.grammarNote}</p>
      <ul className="mt-3 space-y-2">
        {explanation.examples.map((example) => (
          <li key={example.polish}>
            <p lang="pl" className="flex items-center gap-1 text-slate-900">
              {example.polish}
              <SpeakButton text={example.polish} />
            </p>
            <p className="text-slate-500">{example.turkish}</p>
          </li>
        ))}
      </ul>
      <p className="mt-3 text-slate-700">
        <span className="font-medium">{tr.ai.tip}: </span>
        {explanation.memoryTip}
      </p>
      <p className="mt-3 text-xs text-slate-500">{tr.ai.disclaimer}</p>
    </section>
  )
}
