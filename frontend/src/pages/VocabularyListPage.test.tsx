import { render, screen, waitFor, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { tr } from '../i18n/tr'
import { ApiError } from '../services/apiClient'
import * as vocabularyService from '../services/vocabularyService'
import type { Page, Vocabulary } from '../types/vocabulary'
import { VocabularyListPage } from './VocabularyListPage'

vi.mock('../services/vocabularyService')

function word(id: number, polishWord: string, turkishTranslation: string): Vocabulary {
  return {
    id,
    polishWord,
    turkishTranslation,
    englishTranslation: null,
    exampleSentence: null,
    exampleTranslation: null,
    category: 'NOUN',
    difficulty: 'EASY',
    notes: null,
    createdAt: '2026-01-01T00:00:00Z',
    updatedAt: '2026-01-01T00:00:00Z',
  }
}

function pageOf(words: Vocabulary[], totalPages = 1): Page<Vocabulary> {
  return { content: words, page: 0, size: 20, totalElements: words.length, totalPages }
}

function renderPage() {
  return render(
    <MemoryRouter>
      <VocabularyListPage />
    </MemoryRouter>,
  )
}

beforeEach(() => {
  vi.resetAllMocks()
})

describe('VocabularyListPage', () => {
  it('lists the words returned by the server', async () => {
    vi.mocked(vocabularyService.listVocabulary).mockResolvedValue(pageOf([word(1, 'dom', 'ev'), word(2, 'kot', 'kedi')]))

    renderPage()

    expect(await screen.findByRole('link', { name: 'dom' })).toHaveAttribute('href', '/vocabulary/1')
    expect(screen.getByText('kedi')).toBeInTheDocument()
    expect(screen.getByText(tr.vocabulary.count(2))).toBeInTheDocument()
  })

  it('invites the user to add a first word when the list is empty', async () => {
    vi.mocked(vocabularyService.listVocabulary).mockResolvedValue(pageOf([]))

    renderPage()

    expect(await screen.findByText(tr.vocabulary.emptyTitle)).toBeInTheDocument()
  })

  it('sends the search text and filters to the server', async () => {
    vi.mocked(vocabularyService.listVocabulary).mockResolvedValue(pageOf([word(1, 'dom', 'ev')]))
    const user = userEvent.setup()
    renderPage()
    await screen.findByRole('link', { name: 'dom' })

    await user.type(screen.getByLabelText(tr.vocabulary.searchLabel), 'zam')
    await user.selectOptions(screen.getByLabelText(tr.vocabulary.fields.category), 'VERB')

    await waitFor(() =>
      expect(vocabularyService.listVocabulary).toHaveBeenLastCalledWith({
        search: 'zam',
        category: 'VERB',
        difficulty: '',
        sort: 'NEWEST',
        page: 0,
      }),
    )
    // Typing three letters quickly must not cause one request per letter.
    const searches = vi.mocked(vocabularyService.listVocabulary).mock.calls.map(([query]) => query.search)
    expect(searches).not.toContain('z')
    expect(searches).not.toContain('za')
  })

  it('explains when filters match nothing and can clear them', async () => {
    vi.mocked(vocabularyService.listVocabulary).mockImplementation(async (query) =>
      query.search ? pageOf([]) : pageOf([word(1, 'dom', 'ev')]),
    )
    const user = userEvent.setup()
    renderPage()
    await screen.findByRole('link', { name: 'dom' })

    await user.type(screen.getByLabelText(tr.vocabulary.searchLabel), 'xyz')
    expect(await screen.findByText(tr.vocabulary.noResultsTitle)).toBeInTheDocument()

    await user.click(screen.getByRole('button', { name: tr.vocabulary.clearFilters }))
    expect(await screen.findByRole('link', { name: 'dom' })).toBeInTheDocument()
  })

  it('deletes a word only after confirmation and then reloads the list', async () => {
    vi.mocked(vocabularyService.listVocabulary)
      .mockResolvedValueOnce(pageOf([word(1, 'dom', 'ev'), word(2, 'kot', 'kedi')]))
      .mockResolvedValue(pageOf([word(2, 'kot', 'kedi')]))
    vi.mocked(vocabularyService.deleteVocabulary).mockResolvedValue(undefined)
    const user = userEvent.setup()
    renderPage()

    await user.click(await screen.findByRole('button', { name: `${tr.common.delete}: dom` }))

    const dialog = screen.getByRole('dialog')
    expect(dialog).toHaveTextContent(tr.vocabulary.deleteMessage('dom'))
    expect(vocabularyService.deleteVocabulary).not.toHaveBeenCalled()

    await user.click(within(dialog).getByRole('button', { name: tr.common.delete }))

    await waitFor(() => expect(screen.queryByRole('link', { name: 'dom' })).not.toBeInTheDocument())
    expect(vocabularyService.deleteVocabulary).toHaveBeenCalledWith(1)
    expect(screen.getByText(tr.vocabulary.deleted)).toBeInTheDocument()
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
  })

  it('keeps the word when the confirmation is cancelled', async () => {
    vi.mocked(vocabularyService.listVocabulary).mockResolvedValue(pageOf([word(1, 'dom', 'ev')]))
    const user = userEvent.setup()
    renderPage()

    await user.click(await screen.findByRole('button', { name: `${tr.common.delete}: dom` }))
    await user.click(screen.getByRole('button', { name: tr.common.cancel }))

    expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
    expect(vocabularyService.deleteVocabulary).not.toHaveBeenCalled()
    expect(screen.getByRole('link', { name: 'dom' })).toBeInTheDocument()
  })

  it('shows an error with a retry button when loading fails', async () => {
    vi.mocked(vocabularyService.listVocabulary)
      .mockRejectedValueOnce(new ApiError(0, 'NETWORK_ERROR', 'down'))
      .mockResolvedValue(pageOf([word(1, 'dom', 'ev')]))
    const user = userEvent.setup()
    renderPage()

    expect(await screen.findByRole('alert')).toHaveTextContent(tr.errors.NETWORK_ERROR)

    await user.click(screen.getByRole('button', { name: tr.common.retry }))
    expect(await screen.findByRole('link', { name: 'dom' })).toBeInTheDocument()
  })
})
