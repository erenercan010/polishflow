/**
 * Pronunciation uses the browser's built-in text-to-speech (Web Speech API).
 * It costs nothing and needs no server, but the voice depends on the device:
 * some have a good Polish voice, some have none at all.
 */
export function canSpeak(): boolean {
  return typeof window !== 'undefined' && 'speechSynthesis' in window
}

export function speakPolish(text: string): void {
  if (!canSpeak()) return

  const utterance = new SpeechSynthesisUtterance(text)
  utterance.lang = 'pl-PL'
  // Slightly slower than normal speech: easier for a learner to follow.
  utterance.rate = 0.85

  // Stop whatever is still being read, so quick clicks do not queue up.
  window.speechSynthesis.cancel()
  window.speechSynthesis.speak(utterance)
}
