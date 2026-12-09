import { screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { tr } from '../i18n/tr'
import * as authService from '../services/authService'
import * as catalogService from '../services/catalogService'
import { saveToken } from '../services/tokenStorage'
import { renderApp } from '../test/renderApp'
import type { CatalogItem, Page } from '../types/catalog'

vi.mock('../services/authService')
vi.mock('../services/catalogService')

const EREN = { id: 7, username: 'eren', email: 'eren@example.com', cefrLevel: 'A2' as const, createdAt: '2026-01-01T00:00:00Z' }

const BREAD: CatalogItem = {
  id: 1,
  type: 'WORD',
  polishText: 'chleb',
  turkishTranslation: 'ekmek',
  englishTranslation: 'bread',
  partOfSpeech: 'NOUN',
  exampleSentence: 'Poproszę chleb.',
  exampleTranslation: 'Bir ekmek lütfen.',
  pronunciation: 'hlep',
  usageNote: null,
  cefrLevel: 'A1',
  topicCode: 'SHOPPING',
  topicName: 'Alışveriş',
  lessonTitle: 'Markette alışveriş',
  grammaticalGender: null,
  pluralForm: null,
  verbAspect: null,
  aspectPair: null,
  verbConjugation: null,
}

function pageOf(items: CatalogItem[]): Page<CatalogItem> {
  return { content: items, page: 0, size: 20, totalElements: items.length, totalPages: 1 }
}

beforeEach(() => {
  localStorage.clear()
  vi.resetAllMocks()
  saveToken('token-123')
  vi.mocked(authService.fetchCurrentUser).mockResolvedValue(EREN)
  vi.mocked(catalogService.listTopics).mockResolvedValue([{ code: 'SHOPPING', nameTr: 'Alışveriş', nameEn: 'Shopping' }])
})

describe('CatalogPage', () => {
  it('shows the items of the user\'s own level first', async () => {
    vi.mocked(catalogService.searchCatalog).mockResolvedValue(pageOf([BREAD]))

    renderApp('/catalog')

    expect(await screen.findByRole('heading', { name: 'chleb' })).toBeInTheDocument()
    expect(screen.getByText('Poproszę chleb.')).toBeInTheDocument()
    expect(screen.getByText('Bir ekmek lütfen.')).toBeInTheDocument()
    expect(screen.getByText('[hlep]')).toBeInTheDocument()
    expect(screen.getByText(tr.catalog.count(1))).toBeInTheDocument()
    expect(catalogService.searchCatalog).toHaveBeenCalledWith(expect.objectContaining({ level: 'A2', page: 0 }))
  })

  it('asks the server again when a filter changes', async () => {
    vi.mocked(catalogService.searchCatalog).mockResolvedValue(pageOf([BREAD]))
    renderApp('/catalog')
    await screen.findByRole('heading', { name: 'chleb' })

    await userEvent.setup().selectOptions(await screen.findByLabelText(tr.catalog.topicLabel), 'SHOPPING')

    await waitFor(() =>
      expect(catalogService.searchCatalog).toHaveBeenLastCalledWith(expect.objectContaining({ topic: 'SHOPPING' })),
    )
  })

  it('offers to clear the filters when nothing matches', async () => {
    vi.mocked(catalogService.searchCatalog).mockResolvedValue(pageOf([]))
    renderApp('/catalog')

    await userEvent.setup().click(await screen.findByRole('button', { name: tr.catalog.clearFilters }))

    await waitFor(() =>
      expect(catalogService.searchCatalog).toHaveBeenLastCalledWith(expect.objectContaining({ level: '' })),
    )
  })
})
