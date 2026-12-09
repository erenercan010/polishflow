import { useNavigate, useParams } from 'react-router'
import { AsyncContent } from '../components/AsyncContent'
import { VocabularyForm } from '../components/vocabulary/VocabularyForm'
import { useAsyncData } from '../hooks/useAsyncData'
import { tr } from '../i18n/tr'
import { getVocabulary, updateVocabulary } from '../services/vocabularyService'
import type { VocabularyRequest } from '../types/vocabulary'

export function VocabularyEditPage() {
  const navigate = useNavigate()
  // The ":id" part of the URL /vocabulary/:id/edit
  const id = Number(useParams().id)
  const { data: vocabulary, error, loading, reload } = useAsyncData(() => getVocabulary(id), `vocabulary-${id}`)

  async function handleSubmit(request: VocabularyRequest) {
    await updateVocabulary(id, request)
    navigate('/vocabulary', { state: { notice: tr.vocabulary.updated } })
  }

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-semibold text-slate-900">{tr.vocabulary.editTitle}</h1>
      <AsyncContent loading={loading} error={error} onRetry={reload}>
        {vocabulary && (
          <section className="rounded-2xl bg-white p-5 shadow-sm ring-1 ring-slate-200 sm:p-8">
            <VocabularyForm
              initialValue={vocabulary}
              onSubmit={handleSubmit}
              onCancel={() => navigate(`/vocabulary/${id}`)}
            />
          </section>
        )}
      </AsyncContent>
    </div>
  )
}
