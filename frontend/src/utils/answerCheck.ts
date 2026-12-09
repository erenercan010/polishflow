import type { AnswerVerdict } from '../types/quiz'

/** Lower case, no surrounding spaces, single spaces, no final punctuation. */
function normalize(text: string): string {
  return text
    .toLocaleLowerCase('pl')
    .trim()
    .replace(/\s+/g, ' ')
    .replace(/[.!?,;:]+$/u, '')
}

/**
 * Removes Polish accents: ą→a, ę→e, ś→s ... NFD splits a letter from its
 * accent, which is then dropped. "ł" is a separate letter, not l + accent,
 * so it needs its own rule.
 */
function withoutAccents(text: string): string {
  return text.normalize('NFD').replace(/\p{M}/gu, '').replace(/ł/g, 'l')
}

/**
 * Checks a typed answer. Missing Polish letters (dziekuje for dziękuję) are
 * accepted as "almost": many learners do not have a Polish keyboard, but they
 * should still see the correct spelling.
 */
export function checkTypedAnswer(answer: string, correct: string): AnswerVerdict {
  const given = normalize(answer)
  const expected = normalize(correct)
  if (given === expected) return 'correct'
  if (given !== '' && withoutAccents(given) === withoutAccents(expected)) return 'almost'
  return 'wrong'
}
