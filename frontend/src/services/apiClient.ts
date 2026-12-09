import { clearToken, getToken } from './tokenStorage'

/** Error codes sent by the backend (ErrorCode.java) plus one for "server unreachable". */
export type ErrorCode =
  | 'VALIDATION_FAILED'
  | 'MALFORMED_REQUEST'
  | 'INVALID_CREDENTIALS'
  | 'UNAUTHORIZED'
  | 'NOT_FOUND'
  | 'METHOD_NOT_ALLOWED'
  | 'EMAIL_TAKEN'
  | 'USERNAME_TAKEN'
  | 'CONFLICT'
  | 'LEVEL_NOT_SELECTED'
  | 'REVIEW_NOT_DUE'
  | 'NOT_ENOUGH_WORDS'
  | 'AI_DISABLED'
  | 'AI_UNAVAILABLE'
  | 'AI_LIMIT_REACHED'
  | 'TTS_DISABLED'
  | 'TTS_UNAVAILABLE'
  | 'TTS_LIMIT_REACHED'
  | 'INTERNAL_ERROR'
  | 'NETWORK_ERROR'

/** Thrown for every failed API call, so callers handle one error type. */
export class ApiError extends Error {
  readonly status: number
  readonly code: ErrorCode
  readonly fieldErrors: Record<string, string>

  constructor(status: number, code: ErrorCode, message: string, fieldErrors: Record<string, string> = {}) {
    super(message)
    this.name = 'ApiError'
    this.status = status
    this.code = code
    this.fieldErrors = fieldErrors
  }
}

interface RequestOptions {
  method?: 'GET' | 'POST' | 'PUT' | 'DELETE'
  body?: unknown
  /** Send the login token. False for login/register, which have none yet. */
  authenticated?: boolean
}

// Set by the AuthProvider: called when the server says our token is no longer valid.
let unauthorizedHandler: (() => void) | null = null

export function setUnauthorizedHandler(handler: (() => void) | null): void {
  unauthorizedHandler = handler
}

/**
 * The one place that talks HTTP. It adds the token, sends and parses JSON,
 * and converts every failure into an ApiError.
 */
export async function apiRequest<T>(path: string, options: RequestOptions = {}): Promise<T> {
  const response = await send(path, options)
  // 204 No Content has no body to parse.
  return response.status === 204 ? (undefined as T) : ((await response.json()) as T)
}

/** Like apiRequest, for binary answers such as pronunciation audio. */
export async function apiRequestBlob(path: string): Promise<Blob> {
  const response = await send(path, {})
  return response.blob()
}

async function send(path: string, options: RequestOptions): Promise<Response> {
  const { method = 'GET', body, authenticated = true } = options

  const headers: Record<string, string> = {}
  if (body !== undefined) {
    headers['Content-Type'] = 'application/json'
  }
  const token = authenticated ? getToken() : null
  if (token) {
    headers['Authorization'] = `Bearer ${token}`
  }

  let response: Response
  try {
    response = await fetch(path, {
      method,
      headers,
      body: body === undefined ? undefined : JSON.stringify(body),
    })
  } catch {
    // fetch only rejects when no response arrived at all (server down, no network).
    throw new ApiError(0, 'NETWORK_ERROR', 'Could not reach the server')
  }

  if (response.ok) {
    return response
  }

  if (response.status === 401 && authenticated) {
    clearToken()
    unauthorizedHandler?.()
  }

  throw await toApiError(response)
}

async function toApiError(response: Response): Promise<ApiError> {
  try {
    const data = await response.json()
    return new ApiError(response.status, data.code ?? 'INTERNAL_ERROR', data.message ?? '', data.fieldErrors ?? {})
  } catch {
    // The body was not our ErrorResponse JSON (for example a proxy error page).
    return new ApiError(response.status, 'INTERNAL_ERROR', response.statusText)
  }
}
