/** Mirrors the backend's HealthResponse record. */
export interface HealthResponse {
  status: 'UP' | 'DOWN'
  database: 'UP' | 'DOWN'
  timestamp: string
}
