import { useEffect, useState } from 'react'

/**
 * Returns the value only after it has stopped changing for `delayMs`.
 * Used for the search box, so we call the server once the user pauses
 * typing instead of on every key press.
 */
export function useDebouncedValue<T>(value: T, delayMs: number): T {
  const [debounced, setDebounced] = useState(value)

  useEffect(() => {
    const timer = setTimeout(() => setDebounced(value), delayMs)
    return () => clearTimeout(timer)
  }, [value, delayMs])

  return debounced
}
