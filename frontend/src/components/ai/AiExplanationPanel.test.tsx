import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { tr } from '../../i18n/tr'
import * as aiService from '../../services/aiService'
import { ApiError } from '../../services/apiClient'
import { AiExplanationPanel } from './AiExplanationPanel'
import { AiStatusProvider } from './AiStatusContext'

vi.mock('../../services/aiService')

const EXPLANATION = {
  grammarNote: 'Chleb eril bir isimdir.',
  examples: [{ polish: 'Kupuję świeży chleb.', turkish: 'Taze ekmek alıyorum.' }],
  memoryTip: 'Chleb, "hleb" gibi okunur.',
  model: 'claude-opus-5-5',
  generatedAt: '2026-12-09T10:00:00Z',
}

function renderPanel() {
  return render(
    <AiStatusProvider>
      <AiExplanationPanel catalogItemId={1} />
    </AiStatusProvider>,
  )
}

beforeEach(() => {
  vi.resetAllMocks()
})

describe('AI explanation panel', () => {
  it('is hidden when AI is switched off on the server', async () => {
    vi.mocked(aiService.getAiStatus).mockResolvedValue({ enabled: false, dailyLimit: 20 })
    renderPanel()

    await vi.waitFor(() => expect(aiService.getAiStatus).toHaveBeenCalled())
    expect(screen.queryByRole('button', { name: tr.ai.explain })).not.toBeInTheDocument()
  })

  it('is hidden when the status cannot be loaded', async () => {
    vi.mocked(aiService.getAiStatus).mockRejectedValue(new ApiError(0, 'NETWORK_ERROR', 'offline'))
    renderPanel()

    await vi.waitFor(() => expect(aiService.getAiStatus).toHaveBeenCalled())
    expect(screen.queryByRole('button', { name: tr.ai.explain })).not.toBeInTheDocument()
  })

  it('shows the explanation clearly labelled as AI-written', async () => {
    vi.mocked(aiService.getAiStatus).mockResolvedValue({ enabled: true, dailyLimit: 20 })
    vi.mocked(aiService.explainItem).mockResolvedValue(EXPLANATION)
    const user = userEvent.setup()
    renderPanel()

    await user.click(await screen.findByRole('button', { name: tr.ai.explain }))

    const panel = await screen.findByRole('region', { name: tr.ai.title })
    expect(panel).toHaveTextContent(tr.ai.badge)
    expect(panel).toHaveTextContent('claude-opus-5-5')
    expect(panel).toHaveTextContent(tr.ai.disclaimer)
    expect(panel).toHaveTextContent('Kupuję świeży chleb.')
    expect(aiService.explainItem).toHaveBeenCalledWith(1)
  })

  it('explains a failure and lets the user try again', async () => {
    vi.mocked(aiService.getAiStatus).mockResolvedValue({ enabled: true, dailyLimit: 20 })
    vi.mocked(aiService.explainItem).mockRejectedValue(new ApiError(429, 'AI_LIMIT_REACHED', 'limit'))
    const user = userEvent.setup()
    renderPanel()

    await user.click(await screen.findByRole('button', { name: tr.ai.explain }))

    expect(await screen.findByRole('alert')).toHaveTextContent(tr.errors.AI_LIMIT_REACHED)
    expect(screen.getByRole('button', { name: tr.ai.explain })).toBeEnabled()
  })
})
