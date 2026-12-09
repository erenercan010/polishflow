import { BookOpen, Plus, SearchX } from 'lucide-react'
import { useState } from 'react'
import { Link, useLocation } from 'react-router'
import { AsyncContent } from '../components/AsyncContent'
import { Button } from '../components/ui/Button'
import { buttonClasses } from '../components/ui/buttonClasses'
import { EmptyState } from '../components/ui/EmptyState'
import { Notice } from '../components/ui/Notice'
import { Pagination } from '../components/ui/Pagination'
import { DeleteVocabularyDialog } from '../components/vocabulary/DeleteVocabularyDialog'
import { VocabularyFilters } from '../components/vocabulary/VocabularyFilters'
import { VocabularyListItem } from '../components/vocabulary/VocabularyListItem'
import { useAsyncData } from '../hooks/useAsyncData'
import { useDebouncedValue } from '../hooks/useDebouncedValue'
import { tr } from '../i18n/tr'
import { listVocabulary } from '../services/vocabularyService'
import type { Vocabulary, VocabularyQuery } from '../types/vocabulary'

const DEFAULT_QUERY: VocabularyQuery = { search: '', category: '', difficulty: '', sort: 'NEWEST', page: 0 }
const SEARCH_DELAY_MS = 300

export function VocabularyListPage() {
  const location = useLocation()
  const [query, setQuery] = useState<VocabularyQuery>(DEFAULT_QUERY)
  const [wordToDelete, setWordToDelete] = useState<Vocabulary | null>(null)
  // The create/edit pages pass a message such as "Word added" when they send the user back here.
  const [notice, setNotice] = useState<string | null>((location.state as { notice?: string } | null)?.notice ?? null)

  // The input shows every key press immediately (query.search), but the
  // request uses the debounced value so we do not call the server per letter.
  const debouncedSearch = useDebouncedValue(query.search, SEARCH_DELAY_MS)
  const requestQuery: VocabularyQuery = { ...query, search: debouncedSearch }
  const { data, error, loading, reload } = useAsyncData(
    () => listVocabulary(requestQuery),
    JSON.stringify(requestQuery),
  )

  const hasFilters = Boolean(query.search || query.category || query.difficulty)

  /** Any change to search, filters or sorting starts again from the first page. */
  function changeFilters(changes: Partial<VocabularyQuery>) {
    setQuery((current) => ({ ...current, ...changes, page: 0 }))
  }

  function handleDeleted() {
    setWordToDelete(null)
    setNotice(tr.vocabulary.deleted)
    // If that was the last word on this page, step back so we do not show an empty page.
    if (data && data.content.length === 1 && query.page > 0) {
      setQuery((current) => ({ ...current, page: current.page - 1 }))
    } else {
      reload()
    }
  }

  return (
    <div className="space-y-6">
      <header className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-semibold text-slate-900">{tr.vocabulary.title}</h1>
          {data && <p className="mt-1 text-sm text-slate-500">{tr.vocabulary.count(data.totalElements)}</p>}
        </div>
        <Link to="/vocabulary/new" className={buttonClasses('primary')}>
          <Plus className="size-4" aria-hidden />
          {tr.vocabulary.add}
        </Link>
      </header>

      {notice && <Notice message={notice} />}

      <VocabularyFilters query={query} onChange={changeFilters} />

      {/* Only the very first load shows a spinner; later loads keep the old list visible. */}
      <AsyncContent loading={loading && !data} error={error} onRetry={reload}>
        {data && data.content.length > 0 && (
          <div className={`space-y-4 transition-opacity ${loading ? 'opacity-60' : ''}`}>
            <ul className="divide-y divide-slate-100 rounded-2xl bg-white shadow-sm ring-1 ring-slate-200">
              {data.content.map((vocabulary) => (
                <VocabularyListItem key={vocabulary.id} vocabulary={vocabulary} onDelete={setWordToDelete} />
              ))}
            </ul>
            <Pagination
              page={data.page}
              totalPages={data.totalPages}
              onPageChange={(page) => setQuery((current) => ({ ...current, page }))}
            />
          </div>
        )}

        {data && data.content.length === 0 && hasFilters && (
          <EmptyState
            icon={<SearchX className="size-6" aria-hidden />}
            title={tr.vocabulary.noResultsTitle}
            description={tr.vocabulary.noResultsDescription}
            action={
              <Button variant="secondary" onClick={() => setQuery(DEFAULT_QUERY)}>
                {tr.vocabulary.clearFilters}
              </Button>
            }
          />
        )}

        {data && data.content.length === 0 && !hasFilters && (
          <EmptyState
            icon={<BookOpen className="size-6" aria-hidden />}
            title={tr.vocabulary.emptyTitle}
            description={tr.vocabulary.emptyDescription}
            action={
              <Link to="/vocabulary/new" className={buttonClasses('primary')}>
                <Plus className="size-4" aria-hidden />
                {tr.vocabulary.add}
              </Link>
            }
          />
        )}
      </AsyncContent>

      {wordToDelete && (
        <DeleteVocabularyDialog
          vocabulary={wordToDelete}
          onDeleted={handleDeleted}
          onCancel={() => setWordToDelete(null)}
        />
      )}
    </div>
  )
}
