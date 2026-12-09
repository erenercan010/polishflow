import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import { tr } from '../../i18n/tr'
import { ApiError } from '../../services/apiClient'
import type { Vocabulary } from '../../types/vocabulary'
import { VocabularyForm } from './VocabularyForm'

const labels = tr.vocabulary.fields

const DOM: Vocabulary = {
  id: 1,
  polishWord: 'dom',
  turkishTranslation: 'ev',
  englishTranslation: 'house',
  exampleSentence: null,
  exampleTranslation: null,
  category: 'NOUN',
  difficulty: 'EASY',
  notes: null,
  createdAt: '2026-01-01T00:00:00Z',
  updatedAt: '2026-01-01T00:00:00Z',
}

function save() {
  return userEvent.setup().click(screen.getByRole('button', { name: tr.common.save }))
}

describe('VocabularyForm', () => {
  it('requires the Polish word and the Turkish translation', async () => {
    const onSubmit = vi.fn()
    render(<VocabularyForm onSubmit={onSubmit} onCancel={vi.fn()} />)

    await save()

    expect(screen.getAllByText(tr.validation.required)).toHaveLength(2)
    expect(screen.getByLabelText(labels.polishWord)).toBeInvalid()
    expect(onSubmit).not.toHaveBeenCalled()
  })

  it('submits the entered values, trimmed', async () => {
    const onSubmit = vi.fn().mockResolvedValue(undefined)
    const user = userEvent.setup()
    render(<VocabularyForm onSubmit={onSubmit} onCancel={vi.fn()} />)

    await user.type(screen.getByLabelText(labels.polishWord), '  biegać ')
    await user.type(screen.getByLabelText(labels.turkishTranslation), 'koşmak')
    await user.selectOptions(screen.getByLabelText(labels.category), 'VERB')
    await user.selectOptions(screen.getByLabelText(labels.difficulty), 'HARD')
    await user.type(screen.getByLabelText(new RegExp(labels.notes)), 'düzensiz fiil')
    await save()

    expect(onSubmit).toHaveBeenCalledWith({
      polishWord: 'biegać',
      turkishTranslation: 'koşmak',
      englishTranslation: '',
      exampleSentence: '',
      exampleTranslation: '',
      category: 'VERB',
      difficulty: 'HARD',
      notes: 'düzensiz fiil',
    })
  })

  it('starts with the existing values when editing', () => {
    render(<VocabularyForm initialValue={DOM} onSubmit={vi.fn()} onCancel={vi.fn()} />)

    expect(screen.getByLabelText(labels.polishWord)).toHaveValue('dom')
    expect(screen.getByLabelText(labels.turkishTranslation)).toHaveValue('ev')
    expect(screen.getByLabelText(new RegExp(labels.englishTranslation))).toHaveValue('house')
    expect(screen.getByLabelText(labels.difficulty)).toHaveValue('EASY')
  })

  it('shows a duplicate error next to the Polish word and lets the user try again', async () => {
    const onSubmit = vi.fn().mockRejectedValue(new ApiError(409, 'VOCABULARY_DUPLICATE', 'duplicate'))
    render(<VocabularyForm initialValue={DOM} onSubmit={onSubmit} onCancel={vi.fn()} />)

    await save()

    expect(await screen.findByText(tr.errors.VOCABULARY_DUPLICATE)).toBeInTheDocument()
    expect(screen.getByLabelText(labels.polishWord)).toBeInvalid()
    expect(screen.getByRole('button', { name: tr.common.save })).toBeEnabled()
  })

  it('rejects text that is longer than the database allows', async () => {
    const onSubmit = vi.fn()
    const user = userEvent.setup()
    render(<VocabularyForm initialValue={DOM} onSubmit={onSubmit} onCancel={vi.fn()} />)

    const polishWord = screen.getByLabelText(labels.polishWord)
    await user.clear(polishWord)
    // paste() is much faster than typing 101 separate characters
    await user.click(polishWord)
    await user.paste('a'.repeat(101))
    await save()

    expect(screen.getByText(tr.validation.maxLength(100))).toBeInTheDocument()
    expect(onSubmit).not.toHaveBeenCalled()
  })
})
