import { ApiError, apiRequestBlob, apiRequest } from './apiClient'

/**
 * The one place that plays Polish pronunciation. Every speaker button goes
 * through here, so there is one audio at a time, one cache and one fallback
 * rule for the whole app.
 *
 * 1. Natural neural speech generated on the server (Azure AI Speech). The key
 *    stays on the server; the browser only receives MP3.
 * 2. If the server cannot speak, a Polish voice built into the browser, but
 *    only when one really exists. Polish is never read by a Turkish or English
 *    voice: then the caller gets a NoPolishVoiceError to show instead.
 */

export interface SpeechStatus {
  enabled: boolean
  voice: string
}

export type PlaybackPhase = 'loading' | 'playing'

export interface PlaybackState {
  key: string
  phase: PlaybackPhase
}

export class NoPolishVoiceError extends Error {
  constructor() {
    super('No Polish voice available')
    this.name = 'NoPolishVoiceError'
  }
}

/** Identifies one button's sound, so a button knows when it is the one playing. */
export function playbackKey(text: string, slow: boolean): string {
  return `${slow ? 'slow' : 'normal'}|${text.trim()}`
}

// ---- current playback, observable by buttons ----------------------------

let state: PlaybackState | null = null
const listeners = new Set<() => void>()

function setState(next: PlaybackState | null): void {
  state = next
  listeners.forEach((listener) => listener())
}

export function subscribe(listener: () => void): () => void {
  listeners.add(listener)
  return () => listeners.delete(listener)
}

export function getPlaybackState(): PlaybackState | null {
  return state
}

// ---- server status and audio cache --------------------------------------

let statusPromise: Promise<SpeechStatus> | null = null

function serverStatus(): Promise<SpeechStatus> {
  statusPromise ??= apiRequest<SpeechStatus>('/api/tts/status').catch(() => {
    statusPromise = null // ask again next time; the server may be back
    return { enabled: false, voice: 'none' }
  })
  return statusPromise
}

/** Object URLs of audio already fetched in this tab; the server keeps the long-term copy. */
const MAX_CACHED = 150
const audioUrls = new Map<string, string>()

async function serverAudioUrl(text: string, slow: boolean): Promise<string> {
  const key = playbackKey(text, slow)
  const cached = audioUrls.get(key)
  if (cached) return cached

  const params = new URLSearchParams({ text: text.trim(), slow: String(slow) })
  const blob = await apiRequestBlob(`/api/tts?${params}`)
  const url = URL.createObjectURL(blob)
  audioUrls.set(key, url)
  if (audioUrls.size > MAX_CACHED) {
    const [oldestKey, oldestUrl] = audioUrls.entries().next().value!
    audioUrls.delete(oldestKey)
    URL.revokeObjectURL(oldestUrl)
  }
  return url
}

// ---- playback ------------------------------------------------------------

let audio: HTMLAudioElement | null = null
let requestId = 0

/** Stops whatever is speaking, from the server or the browser. */
export function stop(): void {
  requestId++
  audio?.pause()
  if (typeof window !== 'undefined' && 'speechSynthesis' in window) {
    window.speechSynthesis.cancel()
  }
  setState(null)
}

/**
 * Speaks Polish text. Resolves when playback has started (not finished).
 * @throws NoPolishVoiceError when neither the server nor the browser has a Polish voice
 * @throws ApiError e.g. TTS_LIMIT_REACHED, when the browser cannot step in either
 */
export async function playPolish(text: string, slow = false): Promise<void> {
  stop()
  const myRequest = requestId
  const key = playbackKey(text, slow)
  setState({ key, phase: 'loading' })
  const stillCurrent = () => myRequest === requestId

  try {
    let serverError: unknown = null
    if ((await serverStatus()).enabled) {
      try {
        const url = await serverAudioUrl(text, slow)
        if (!stillCurrent()) return
        await playUrl(url, key, stillCurrent)
        return
      } catch (error) {
        if (!stillCurrent()) return
        serverError = error
      }
    }

    const voice = await findPolishBrowserVoice()
    if (!stillCurrent()) return
    if (voice) {
      speakWithBrowser(text, slow, voice, key, stillCurrent)
      return
    }
    // Say why it failed when the server gave a reason (e.g. daily limit).
    throw serverError instanceof ApiError && serverError.code === 'TTS_LIMIT_REACHED'
      ? serverError
      : new NoPolishVoiceError()
  } catch (error) {
    if (stillCurrent()) setState(null)
    throw error
  }
}

function playUrl(url: string, key: string, stillCurrent: () => boolean): Promise<void> {
  audio ??= new Audio()
  const player = audio
  player.onended = () => stillCurrent() && setState(null)
  player.onerror = () => stillCurrent() && setState(null)
  player.src = url
  return player.play().then(() => {
    if (stillCurrent()) setState({ key, phase: 'playing' })
  })
}

// ---- browser voice, Polish only -------------------------------------------

/** Exported for tests. */
export async function findPolishBrowserVoice(): Promise<SpeechSynthesisVoice | null> {
  if (typeof window === 'undefined' || !('speechSynthesis' in window)) return null
  const synth = window.speechSynthesis
  let voices = synth.getVoices()
  if (voices.length === 0) {
    // Some browsers load their voice list a moment after the page.
    voices = await new Promise<SpeechSynthesisVoice[]>((resolve) => {
      const done = () => resolve(synth.getVoices())
      synth.addEventListener('voiceschanged', done, { once: true })
      setTimeout(done, 1000)
    })
  }
  const polish = voices.filter((voice) => voice.lang.replace('_', '-').toLowerCase().startsWith('pl'))
  // Neural "Natural" voices (Edge) and Google's voice sound far less robotic.
  return (
    polish.find((voice) => /natural|online|neural/i.test(voice.name)) ??
    polish.find((voice) => /google/i.test(voice.name)) ??
    polish[0] ??
    null
  )
}

function speakWithBrowser(
  text: string,
  slow: boolean,
  voice: SpeechSynthesisVoice,
  key: string,
  stillCurrent: () => boolean,
): void {
  const utterance = new SpeechSynthesisUtterance(text.trim())
  utterance.voice = voice // set explicitly: never let the browser pick its default voice
  utterance.lang = voice.lang
  const singleWord = !text.trim().includes(' ')
  utterance.rate = singleWord ? (slow ? 0.65 : 0.9) : slow ? 0.75 : 1
  utterance.onend = () => stillCurrent() && setState(null)
  utterance.onerror = () => stillCurrent() && setState(null)
  window.speechSynthesis.speak(utterance)
  setState({ key, phase: 'playing' })
}

/** Exported for tests: forgets status and cached audio. */
export function resetAudioServiceForTests(): void {
  stop()
  statusPromise = null
  audioUrls.clear()
  audio = null
}
