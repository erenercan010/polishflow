import { ChevronLeft, ChevronRight } from 'lucide-react'
import { tr } from '../../i18n/tr'
import { Button } from './Button'

interface PaginationProps {
  /** Zero-based, as the API uses it. */
  page: number
  totalPages: number
  onPageChange: (page: number) => void
}

export function Pagination({ page, totalPages, onPageChange }: PaginationProps) {
  if (totalPages <= 1) return null

  return (
    <nav className="flex items-center justify-between gap-3" aria-label={tr.common.pageOf(page + 1, totalPages)}>
      <Button variant="secondary" onClick={() => onPageChange(page - 1)} disabled={page === 0}>
        <ChevronLeft className="size-4" aria-hidden />
        {tr.common.previous}
      </Button>
      <span className="text-sm text-slate-600">{tr.common.pageOf(page + 1, totalPages)}</span>
      <Button variant="secondary" onClick={() => onPageChange(page + 1)} disabled={page >= totalPages - 1}>
        {tr.common.next}
        <ChevronRight className="size-4" aria-hidden />
      </Button>
    </nav>
  )
}
