import { ArrowLeft, Pencil, Trash2 } from 'lucide-react'
import { useState, type ReactNode } from 'react'
import { Link, useNavigate, useParams } from 'react-router'
import { AsyncContent } from '../components/AsyncContent'
import { Button } from '../components/ui/Button'
import { buttonClasses } from '../components/ui/buttonClasses'
import { DeleteVocabularyDialog } from '../components/vocabulary/DeleteVocabularyDialog'
import { CategoryBadge, DifficultyBadge } from '../components/vocabulary/DifficultyBadge'
import { useAsyncData } from '../hooks/useAsyncData'
import { tr } from '../i18n/tr'
import { getVocabulary } from '../services/vocabularyService'

const dateFormatter = new Intl.DateTimeFormat('tr-TR', { dateStyle: 'long' })

function Field({ label, children }: { label: string; children: ReactNode }) {
  return (
    <div>
      <dt className="text-xs font-semibold tracking-wide text-slate-400 uppercase">{label}</dt>
      <dd className="mt-1 whitespace-pre-line text-slate-800">{children}</dd>
    </div>
  )
}

export function VocabularyDetailPage() {
  const navigate = useNavigate()
  const id = Number(useParams().id)
  const { data: vocabulary, error, loading, reload } = useAsyncData(() => getVocabulary(id), `vocabulary-${id}`)
  const [confirmingDelete, setConfirmingDelete] = useState(false)
  const labels = tr.vocabulary.fields

  return (
    <div className="space-y-6">
      <Link to="/vocabulary" className="inline-flex items-center gap-1 text-sm text-slate-600 hover:text-slate-900">
        <ArrowLeft className="size-4" aria-hidden />
        {tr.vocabulary.title}
      </Link>

      <AsyncContent loading={loading} error={error} onRetry={reload}>
        {vocabulary && (
          <article className="rounded-2xl bg-white p-5 shadow-sm ring-1 ring-slate-200 sm:p-8">
            <header className="flex flex-wrap items-start justify-between gap-4">
              <div>
                <h1 lang="pl" className="text-3xl font-semibold text-slate-900">
                  {vocabulary.polishWord}
                </h1>
                <p className="mt-1 text-lg text-slate-600">{vocabulary.turkishTranslation}</p>
                <div className="mt-3 flex gap-2">
                  <CategoryBadge label={tr.vocabulary.categories[vocabulary.category]} />
                  <DifficultyBadge difficulty={vocabulary.difficulty} />
                </div>
              </div>
              <div className="flex gap-2">
                <Link to={`/vocabulary/${id}/edit`} className={buttonClasses('secondary')}>
                  <Pencil className="size-4" aria-hidden />
                  {tr.common.edit}
                </Link>
                <Button variant="secondary" onClick={() => setConfirmingDelete(true)}>
                  <Trash2 className="size-4" aria-hidden />
                  {tr.common.delete}
                </Button>
              </div>
            </header>

            <dl className="mt-8 grid gap-6 border-t border-slate-100 pt-6 sm:grid-cols-2">
              {vocabulary.englishTranslation && (
                <Field label={labels.englishTranslation}>{vocabulary.englishTranslation}</Field>
              )}
              <Field label={tr.vocabulary.addedOn}>{dateFormatter.format(new Date(vocabulary.createdAt))}</Field>
              {vocabulary.exampleSentence && (
                <Field label={labels.exampleSentence}>
                  <span lang="pl">{vocabulary.exampleSentence}</span>
                </Field>
              )}
              {vocabulary.exampleTranslation && (
                <Field label={labels.exampleTranslation}>{vocabulary.exampleTranslation}</Field>
              )}
              {vocabulary.notes && (
                <div className="sm:col-span-2">
                  <Field label={labels.notes}>{vocabulary.notes}</Field>
                </div>
              )}
            </dl>
          </article>
        )}
      </AsyncContent>

      {confirmingDelete && vocabulary && (
        <DeleteVocabularyDialog
          vocabulary={vocabulary}
          onDeleted={() => navigate('/vocabulary', { state: { notice: tr.vocabulary.deleted } })}
          onCancel={() => setConfirmingDelete(false)}
        />
      )}
    </div>
  )
}
