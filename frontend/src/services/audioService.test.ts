import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { ApiError } from './apiClient'
import * as api from './apiClient'
import {
  NoPolishVoiceError,
  findPolishBrowserVoice,
  getPlaybackState,
  playPolish,
  resetAudioServiceForTests,
} from './audioService'

vi.mock('./apiClient', async (original) => ({
  ...(await original<typeof import('./apiClient')>()),
  apiRequest: vi.fn(),
  apiRequestBlob: vi.fn(),
}))

const play = vi.fn(() => Promise.resolve())
const pause = vi.fn()
const speak = vi.fn()
let voices: Partial<SpeechSynthesisVoice>[] = []

beforeEach(() => {
  vi.resetAllMocks()
  play.mockImplementation(() => Promise.resolve())
  vi.stubGlobal('Audio', class {
    src = ''
    onended: (() => void) | null = null
    onerror: (() => void) | null = null
    play = play
    pause = pause
  })
  vi.stubGlobal('SpeechSynthesisUtterance', class {
    text: string
    voice: unknown = null
    lang = ''
    rate = 1
    constructor(text: string) {
      this.text = text
    }
  })
  Object.defineProperty(window, 'speechSynthesis', {
    configurable: true,
    value: { speak, cancel: vi.fn(), getVoices: () => voices, addEventListener: vi.fn() },
  })
  URL.createObjectURL = vi.fn(() => 'blob:audio')
  URL.revokeObjectURL = vi.fn()
  voices = []
  resetAudioServiceForTests()
})

afterEach(() => {
  vi.unstubAllGlobals()
})

function serverOn() {
  vi.mocked(api.apiRequest).mockResolvedValue({ enabled: true, voice: 'pl-PL-ZofiaNeural' })
  vi.mocked(api.apiRequestBlob).mockResolvedValue(new Blob(['mp3']))
}

describe('audio service', () => {
  it('plays natural server audio and asks for Polish text unchanged', async () => {
    serverOn()

    await playPolish('Żółć, szczęście, źródło, przeziębienie.', true)

    const url = vi.mocked(api.apiRequestBlob).mock.calls[0][0]
    const params = new URLSearchParams(url.split('?')[1])
    expect(params.get('text')).toBe('Żółć, szczęście, źródło, przeziębienie.')
    expect(params.get('slow')).toBe('true')
    expect(play).toHaveBeenCalled()
    expect(getPlaybackState()?.phase).toBe('playing')
  })

  it('fetches the same audio only once', async () => {
    serverOn()

    await playPolish('kawa')
    await playPolish('kawa')

    expect(api.apiRequestBlob).toHaveBeenCalledTimes(1)
    expect(play).toHaveBeenCalledTimes(2)
  })

  it('stops the previous sound before a new one', async () => {
    serverOn()

    await playPolish('kawa')
    await playPolish('herbata')

    expect(pause).toHaveBeenCalled()
    expect(window.speechSynthesis.cancel).toHaveBeenCalled()
  })

  it('falls back to a Polish browser voice, chosen explicitly', async () => {
    vi.mocked(api.apiRequest).mockResolvedValue({ enabled: false, voice: 'none' })
    voices = [
      { name: 'Microsoft Tolga', lang: 'tr-TR' },
      { name: 'Microsoft Paulina', lang: 'pl-PL' },
      { name: 'Microsoft Zofia Online (Natural)', lang: 'pl-PL' },
    ]

    await playPolish('Dziękuję bardzo.')

    const utterance = speak.mock.calls[0][0]
    expect(utterance.voice.name).toBe('Microsoft Zofia Online (Natural)')
    expect(utterance.lang).toBe('pl-PL')
  })

  it('never reads Polish with a Turkish or English voice', async () => {
    vi.mocked(api.apiRequest).mockResolvedValue({ enabled: false, voice: 'none' })
    voices = [
      { name: 'Microsoft Tolga', lang: 'tr-TR' },
      { name: 'Microsoft Zira', lang: 'en-US' },
    ]

    await expect(playPolish('Cześć')).rejects.toBeInstanceOf(NoPolishVoiceError)
    expect(speak).not.toHaveBeenCalled()
    expect(getPlaybackState()).toBeNull()
  })

  it('uses the browser voice when the server is temporarily down', async () => {
    serverOn()
    vi.mocked(api.apiRequestBlob).mockRejectedValue(new ApiError(503, 'TTS_UNAVAILABLE', ''))
    voices = [{ name: 'Google polski', lang: 'pl-PL' }]

    await playPolish('Nie rozumiem tego słowa.')

    expect(speak).toHaveBeenCalled()
  })

  it('reports the daily limit when no Polish browser voice can step in', async () => {
    serverOn()
    vi.mocked(api.apiRequestBlob).mockRejectedValue(new ApiError(429, 'TTS_LIMIT_REACHED', ''))

    await expect(playPolish('kawa')).rejects.toMatchObject({ code: 'TTS_LIMIT_REACHED' })
  })

  it('recognises pl_PL voice names some systems use', async () => {
    voices = [{ name: 'polish', lang: 'pl_PL' }]

    expect((await findPolishBrowserVoice())?.name).toBe('polish')
  })
})
