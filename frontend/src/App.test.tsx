import { render, screen, waitFor } from '@testing-library/react'
import { afterEach, describe, expect, it, vi } from 'vitest'
import App from './App'
import { tr } from './i18n/tr'
import * as healthService from './services/healthService'

afterEach(() => {
  vi.restoreAllMocks()
})

describe('App', () => {
  it('shows every part as running when the backend reports UP', async () => {
    vi.spyOn(healthService, 'fetchHealth').mockResolvedValue({
      status: 'UP',
      database: 'UP',
      timestamp: '2026-01-01T00:00:00Z',
    })

    render(<App />)

    // The frontend row is "up" immediately; wait until the other two follow.
    await waitFor(() => expect(screen.getAllByText(tr.setup.up)).toHaveLength(3))
    expect(screen.queryByRole('alert')).not.toBeInTheDocument()
  })

  it('shows an error message when the backend cannot be reached', async () => {
    vi.spyOn(healthService, 'fetchHealth').mockRejectedValue(new Error('network'))

    render(<App />)

    expect(await screen.findByRole('alert')).toHaveTextContent(tr.setup.backendUnreachable)
    expect(screen.getAllByText(tr.setup.down)).toHaveLength(2)
  })
})
