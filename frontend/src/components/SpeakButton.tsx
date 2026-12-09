import { Volume2 } from 'lucide-react'
import { tr } from '../i18n/tr'
import { canSpeak, speakPolish } from '../utils/speech'

/** Reads a Polish text aloud. Renders nothing in browsers without text-to-speech. */
export function SpeakButton({ text }: { text: string }) {
  if (!canSpeak()) return null

  return (
    <button
      type="button"
      onClick={() => speakPolish(text)}
      aria-label={`${tr.catalog.listen}: ${text}`}
      className="rounded-lg p-1.5 text-indigo-600 transition-colors hover:bg-indigo-50 focus-visible:outline-2 focus-visible:outline-indigo-600"
    >
      <Volume2 className="size-4" aria-hidden />
    </button>
  )
}
