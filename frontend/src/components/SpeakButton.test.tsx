import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { tr } from '../i18n/tr'
import * as audio from '../services/audioService'
import { SpeakButton } from './SpeakButton'

vi.mock('../services/audioService', async (original) => ({
  ...(await original<typeof import('../services/audioService')>()),
  playPolish: vi.fn(),
}))

beforeEach(() => {
  vi.mocked(audio.playPolish).mockReset()
})

describe('SpeakButton', () => {
  it('offers normal and slow speed', async () => {
    vi.mocked(audio.playPolish).mockResolvedValue()
    render(<SpeakButton text="Dziękuję bardzo." />)

    await userEvent.click(screen.getByRole('button', { name: `${tr.speech.listen}: Dziękuję bardzo.` }))
    await userEvent.click(screen.getByRole('button', { name: `${tr.speech.listenSlow}: Dziękuję bardzo.` }))

    expect(audio.playPolish).toHaveBeenNthCalledWith(1, 'Dziękuję bardzo.', false)
    expect(audio.playPolish).toHaveBeenNthCalledWith(2, 'Dziękuję bardzo.', true)
  })

  it('explains when no Polish voice is available', async () => {
    vi.mocked(audio.playPolish).mockRejectedValue(new audio.NoPolishVoiceError())
    render(<SpeakButton text="Cześć" />)

    await userEvent.click(screen.getByRole('button', { name: `${tr.speech.listen}: Cześć` }))

    expect(await screen.findByRole('alert')).toHaveTextContent(tr.speech.noPolishVoice)
  })
})
