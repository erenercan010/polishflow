import { useState } from 'react'
import { useAuth } from '../context/AuthContext'
import { updateLevel } from '../services/userService'
import type { CefrLevel } from '../types/catalog'
import { toErrorMessage } from '../utils/errorMessages'

/**
 * State shared by the two places where a level is chosen (onboarding and
 * settings): the selected level, saving it, and the error if that fails.
 */
export function useLevelForm() {
  const { user, updateUser } = useAuth()
  const [level, setLevel] = useState<CefrLevel | null>(user?.cefrLevel ?? null)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState<string | null>(null)

  /** @returns true when the level was saved */
  async function save(): Promise<boolean> {
    if (!level) return false
    setSaving(true)
    setError(null)
    try {
      // The server answers with the updated user; put it into the session so
      // every page sees the new level without loading anything again.
      updateUser(await updateLevel(level))
      return true
    } catch (caught) {
      setError(toErrorMessage(caught))
      return false
    } finally {
      setSaving(false)
    }
  }

  return { level, setLevel, saving, error, save, savedLevel: user?.cefrLevel ?? null }
}
