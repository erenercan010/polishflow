import type { HealthResponse } from '../types/health'

/** All HTTP calls live in services/, so components never call fetch directly. */
export async function fetchHealth(): Promise<HealthResponse> {
  const response = await fetch('/api/health')
  if (!response.ok) {
    throw new Error(`Health check failed with status ${response.status}`)
  }
  return response.json()
}
