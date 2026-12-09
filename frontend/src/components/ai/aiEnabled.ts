import { createContext, useContext } from 'react'

export const AiEnabledContext = createContext(false)

/** True only when the server said AI is switched on. */
export function useAiEnabled(): boolean {
  return useContext(AiEnabledContext)
}
