import { SearchX } from 'lucide-react'
import { useState } from 'react'
import { AsyncContent } from '../components/AsyncContent'
import { CatalogFilters } from '../components/catalog/CatalogFilters'
import { CatalogItemCard } from '../components/catalog/CatalogItemCard'
import { Button } from '../components/ui/Button'
import { EmptyState } from '../components/ui/EmptyState'
import { Pagination } from '../components/ui/Pagination'
import { useAuth } from '../context/AuthContext'
import { useAsyncData } from '../hooks/useAsyncData'
import { useDebouncedValue } from '../hooks/useDebouncedValue'
import { tr } from '../i18n/tr'
import { listTopics, searchCatalog } from '../services/catalogService'
import type { CatalogQuery } from '../types/catalog'

const SEARCH_DELAY_MS = 300
const NO_FILTERS: CatalogQuery = { search: '', level: '', topic: '', type: '', page: 0 }

/** Read-only view of the shared catalog: every word and expression PolishFlow teaches. */
export function CatalogPage() {
  const { user } = useAuth()
  // Start with the user's own level; they can look at the others with the filter.
  const [query, setQuery] = useState<CatalogQuery>({ ...NO_FILTERS, level: user?.cefrLevel ?? '' })

  // The input shows every key press immediately (query.search), but the
  // request uses the debounced value so we do not call the server per letter.
  const debouncedSearch = useDebouncedValue(query.search, SEARCH_DELAY_MS)
  const requestQuery: CatalogQuery = { ...query, search: debouncedSearch }

  const { data, error, loading, reload } = useAsyncData(() => searchCatalog(requestQuery), JSON.stringify(requestQuery))
  // The topic list never changes while the page is open, so it is loaded once.
  const topics = useAsyncData(listTopics, 'topics')

  /** Any change to search or filters starts again from the first page. */
  function changeFilters(changes: Partial<CatalogQuery>) {
    setQuery((current) => ({ ...current, ...changes, page: 0 }))
  }

  return (
    <div className="space-y-6">
      <header>
        <h1 className="text-2xl font-semibold text-slate-900">{tr.catalog.title}</h1>
        <p className="mt-1 text-sm text-slate-500">
          {data ? tr.catalog.count(data.totalElements) : tr.catalog.subtitle}
        </p>
      </header>

      <CatalogFilters query={query} topics={topics.data ?? []} onChange={changeFilters} />

      {/* Only the very first load shows a spinner; later loads keep the old list visible. */}
      <AsyncContent loading={loading && !data} error={error} onRetry={reload}>
        {data && data.content.length > 0 && (
          <div className={`space-y-4 transition-opacity ${loading ? 'opacity-60' : ''}`}>
            <ul className="grid gap-3 lg:grid-cols-2">
              {data.content.map((item) => (
                <CatalogItemCard key={item.id} item={item} />
              ))}
            </ul>
            <Pagination
              page={data.page}
              totalPages={data.totalPages}
              onPageChange={(page) => setQuery((current) => ({ ...current, page }))}
            />
          </div>
        )}

        {data && data.content.length === 0 && (
          <EmptyState
            icon={<SearchX className="size-6" aria-hidden />}
            title={tr.catalog.noResultsTitle}
            description={tr.catalog.noResultsDescription}
            action={
              <Button variant="secondary" onClick={() => setQuery(NO_FILTERS)}>
                {tr.catalog.clearFilters}
              </Button>
            }
          />
        )}
      </AsyncContent>
    </div>
  )
}
