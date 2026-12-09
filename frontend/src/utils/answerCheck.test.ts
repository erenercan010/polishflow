import { describe, expect, it } from 'vitest'
import { checkTypedAnswer } from './answerCheck'

describe('checkTypedAnswer', () => {
  it('accepts the exact answer', () => {
    expect(checkTypedAnswer('dziękuję', 'dziękuję')).toBe('correct')
  })

  it('ignores case, extra spaces and final punctuation', () => {
    expect(checkTypedAnswer('  W   Lewo! ', 'w lewo')).toBe('correct')
    expect(checkTypedAnswer('chleb', 'Chleb.')).toBe('correct')
  })

  it('calls missing Polish letters "almost"', () => {
    expect(checkTypedAnswer('dziekuje', 'dziękuję')).toBe('almost')
    expect(checkTypedAnswer('zolty', 'żółty')).toBe('almost')
    expect(checkTypedAnswer('lyzka', 'łyżka')).toBe('almost')
  })

  it('rejects a different word and an empty answer', () => {
    expect(checkTypedAnswer('mleko', 'chleb')).toBe('wrong')
    expect(checkTypedAnswer('   ', 'chleb')).toBe('wrong')
  })
})
