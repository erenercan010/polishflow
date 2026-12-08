/**
 * The login token is kept in localStorage so the user stays logged in after
 * refreshing the page. This is the only file that knows where it is stored.
 */
const TOKEN_KEY = 'polishflow.token'

export function getToken(): string | null {
  return localStorage.getItem(TOKEN_KEY)
}

export function saveToken(token: string): void {
  localStorage.setItem(TOKEN_KEY, token)
}

export function clearToken(): void {
  localStorage.removeItem(TOKEN_KEY)
}
