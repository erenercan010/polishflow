import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it } from 'vitest'
import { catalogItem } from '../test/lessonFixtures'
import { GrammarInfo } from './GrammarInfo'

describe('GrammarInfo', () => {
  it('shows gender and plural of a noun', () => {
    render(<GrammarInfo item={{ ...catalogItem(1, 'kawa'), grammaticalGender: 'FEMININE', pluralForm: 'kawy' }} />)

    expect(screen.getByText(/dişil/)).toBeInTheDocument()
    expect(screen.getByText('kawy')).toBeInTheDocument()
  })

  it('shows the aspect pair of a verb and its conjugation on request', async () => {
    const verb = {
      ...catalogItem(2, 'robić'),
      partOfSpeech: 'VERB' as const,
      verbAspect: 'IMPERFECTIVE' as const,
      aspectPair: 'zrobić',
      verbConjugation: {
        tense: 'PRESENT' as const,
        ja: 'robię',
        ty: 'robisz',
        onOna: 'robi',
        my: 'robimy',
        wy: 'robicie',
        oni: 'robią',
        pastMasculine: 'robił',
        pastFeminine: 'robiła',
        imperative: 'rób',
      },
    }
    render(<GrammarInfo item={verb} />)

    expect(screen.getByText('zrobić')).toBeInTheDocument()
    await userEvent.click(screen.getByText('Çekim'))
    expect(screen.getByText('robicie')).toBeVisible()
    expect(screen.getByText(/robił \(er\.\) \/ robiła/)).toBeInTheDocument()
  })

  it('renders nothing for words without grammar data', () => {
    const { container } = render(<GrammarInfo item={catalogItem(3, 'tak')} />)

    expect(container).toBeEmptyDOMElement()
  })
})
