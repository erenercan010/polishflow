import { useEffect, useState, type ReactNode } from 'react'
import { getAiStatus } from '../../services/aiService'
import { AiEnabledContext } from './aiEnabled'

/**
 * Asks the server once whether AI is switched on. Until it answers, or if it
 * fails, AI counts as off: the app must never depend on it.
 */
export function AiStatusProvider({ children }: { children: ReactNode }) {
  const [enabled, setEnabled] = useState(false)

  useEffect(() => {
    let active = true
    getAiStatus()
      .then((status) => active && setEnabled(status.enabled))
      .catch(() => active && setEnabled(false))
    return () => {
      active = false
    }
  }, [])

  return <AiEnabledContext.Provider value={enabled}>{children}</AiEnabledContext.Provider>
}
