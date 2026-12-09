export interface AiExample {
  polish: string
  turkish: string
}

/** Mirrors the backend's AiExplanationResponse. */
export interface AiExplanation {
  grammarNote: string
  examples: AiExample[]
  memoryTip: string
  /** Which AI model wrote it; shown next to the text. */
  model: string
  generatedAt: string
}

export interface AiStatus {
  enabled: boolean
  dailyLimit: number
}
