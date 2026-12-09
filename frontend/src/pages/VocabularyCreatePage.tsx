import { useNavigate } from 'react-router'
import { VocabularyForm } from '../components/vocabulary/VocabularyForm'
import { tr } from '../i18n/tr'
import { createVocabulary } from '../services/vocabularyService'
import type { VocabularyRequest } from '../types/vocabulary'

export function VocabularyCreatePage() {
  const navigate = useNavigate()

  async function handleSubmit(request: VocabularyRequest) {
    await createVocabulary(request)
    navigate('/vocabulary', { state: { notice: tr.vocabulary.created } })
  }

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-semibold text-slate-900">{tr.vocabulary.addTitle}</h1>
      <section className="rounded-2xl bg-white p-5 shadow-sm ring-1 ring-slate-200 sm:p-8">
        <VocabularyForm onSubmit={handleSubmit} onCancel={() => navigate('/vocabulary')} />
      </section>
    </div>
  )
}
