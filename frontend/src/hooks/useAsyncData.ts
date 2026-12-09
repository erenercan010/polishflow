import { useCallback, useEffect, useState } from 'react'

interface Settled<T> {
  requestKey: string
  data?: T
  error?: unknown
}

interface AsyncData<T> {
  /** The latest loaded data. While a newer request runs, the previous data stays visible. */
  data: T | undefined
  error: unknown
  loading: boolean
  reload: () => void
}

/**
 * Loads data from the server and keeps track of loading and error states.
 *
 * @param load function that starts the request
 * @param key  describes what is being loaded (for example the search filters
 *             as text). Whenever it changes, the data is loaded again.
 */
export function useAsyncData<T>(load: () => Promise<T>, key: string): AsyncData<T> {
  const [settled, setSettled] = useState<Settled<T> | null>(null)
  const [version, setVersion] = useState(0)
  const requestKey = `${key}#${version}`

  useEffect(() => {
    // If the key changes before the answer arrives, the old answer is ignored,
    // so a slow earlier request can never overwrite a newer one.
    let cancelled = false
    load()
      .then((data) => {
        if (!cancelled) setSettled({ requestKey, data })
      })
      .catch((error: unknown) => {
        if (!cancelled) setSettled((previous) => ({ requestKey, data: previous?.data, error }))
      })
    return () => {
      cancelled = true
    }
    // `load` is a new function on every render; `requestKey` is what really
    // identifies the request, so it is the only dependency.
    // oxlint-disable-next-line react-hooks/exhaustive-deps
  }, [requestKey])

  const reload = useCallback(() => setVersion((current) => current + 1), [])
  const isCurrent = settled?.requestKey === requestKey

  return {
    data: settled?.data,
    error: isCurrent ? settled?.error : undefined,
    loading: !isCurrent,
    reload,
  }
}
