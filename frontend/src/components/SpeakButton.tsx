import { useEffect, useState, useSyncExternalStore } from 'react'
import { Loader2, Snail, Square, Volume2 } from 'lucide-react'
import { tr } from '../i18n/tr'
import { getPlaybackState, playbackKey, playPolish, stop, subscribe } from '../services/audioService'
import { toErrorMessage } from '../utils/errorMessages'

/**
 * Speaker buttons for a Polish text: normal speed and slower. All sound goes
 * through audioService, so starting one button stops any other.
 */
export function SpeakButton({ text }: { text: string }) {
  const playback = useSyncExternalStore(subscribe, getPlaybackState, getPlaybackState)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    if (!error) return
    const timer = setTimeout(() => setError(null), 6000)
    return () => clearTimeout(timer)
  }, [error])

  function handleClick(slow: boolean) {
    const key = playbackKey(text, slow)
    if (playback?.key === key) {
      stop()
      return
    }
    setError(null)
    playPolish(text, slow).catch((err: unknown) => {
      setError(err instanceof Error && err.name === 'NoPolishVoiceError' ? tr.speech.noPolishVoice : toErrorMessage(err))
    })
  }

  return (
    <span className="relative inline-flex items-center">
      <SpeedButton
        label={`${tr.speech.listen}: ${text}`}
        phase={playback?.key === playbackKey(text, false) ? playback.phase : null}
        onClick={() => handleClick(false)}
        icon={<Volume2 className="size-4" aria-hidden />}
      />
      <SpeedButton
        label={`${tr.speech.listenSlow}: ${text}`}
        phase={playback?.key === playbackKey(text, true) ? playback.phase : null}
        onClick={() => handleClick(true)}
        icon={<Snail className="size-3.5" aria-hidden />}
      />
      {error && (
        <span
          role="alert"
          className="absolute left-0 top-full z-10 mt-1 w-64 rounded-lg border border-red-200 bg-white p-2 text-xs font-normal text-red-700 shadow-sm"
        >
          {error}
        </span>
      )}
    </span>
  )
}

function SpeedButton({
  label,
  phase,
  onClick,
  icon,
}: {
  label: string
  phase: 'loading' | 'playing' | null
  onClick: () => void
  icon: React.ReactNode
}) {
  return (
    <button
      type="button"
      onClick={onClick}
      aria-label={phase ? `${tr.speech.stop}: ${label}` : label}
      aria-busy={phase === 'loading'}
      title={phase === 'loading' ? tr.speech.loading : label.split(':')[0]}
      className="rounded-lg p-1.5 text-indigo-600 transition-colors hover:bg-indigo-50 focus-visible:outline-2 focus-visible:outline-indigo-600"
    >
      {phase === 'loading' ? (
        <Loader2 className="size-4 animate-spin" aria-hidden />
      ) : phase === 'playing' ? (
        <Square className="size-3.5 fill-current" aria-hidden />
      ) : (
        icon
      )}
    </button>
  )
}
