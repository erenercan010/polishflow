import { useState, type FormEvent } from 'react'
import { tr } from '../../i18n/tr'
import { ApiError } from '../../services/apiClient'
import {
  DIFFICULTIES,
  WORD_CATEGORIES,
  type Difficulty,
  type Vocabulary,
  type VocabularyRequest,
  type WordCategory,
} from '../../types/vocabulary'
import { toErrorMessage } from '../../utils/errorMessages'
import { validateMaxLength, validateRequiredText } from '../../utils/validation'
import { Alert } from '../ui/Alert'
import { Button } from '../ui/Button'
import { Select } from '../ui/Select'
import { TextArea } from '../ui/TextArea'
import { TextField } from '../ui/TextField'

interface VocabularyFormProps {
  /** Present when editing; absent when adding a new word. */
  initialValue?: Vocabulary
  onSubmit: (request: VocabularyRequest) => Promise<void>
  onCancel: () => void
}

type FieldErrors = Partial<Record<keyof VocabularyRequest, string>>

const CATEGORY_OPTIONS = WORD_CATEGORIES.map((value) => ({ value, label: tr.vocabulary.categories[value] }))
const DIFFICULTY_OPTIONS = DIFFICULTIES.map((value) => ({ value, label: tr.vocabulary.difficulties[value] }))

function toFormValues(vocabulary?: Vocabulary): VocabularyRequest {
  return {
    polishWord: vocabulary?.polishWord ?? '',
    turkishTranslation: vocabulary?.turkishTranslation ?? '',
    englishTranslation: vocabulary?.englishTranslation ?? '',
    exampleSentence: vocabulary?.exampleSentence ?? '',
    exampleTranslation: vocabulary?.exampleTranslation ?? '',
    category: vocabulary?.category ?? 'NOUN',
    difficulty: vocabulary?.difficulty ?? 'MEDIUM',
    notes: vocabulary?.notes ?? '',
  }
}

/** The limits match VocabularyRequest.java on the backend. */
function validate(values: VocabularyRequest): FieldErrors {
  return {
    polishWord: validateRequiredText(values.polishWord, 100),
    turkishTranslation: validateRequiredText(values.turkishTranslation, 200),
    englishTranslation: validateMaxLength(values.englishTranslation, 200),
    exampleSentence: validateMaxLength(values.exampleSentence, 500),
    exampleTranslation: validateMaxLength(values.exampleTranslation, 500),
    notes: validateMaxLength(values.notes, 1000),
  }
}

/** The form shared by "add word" and "edit word". */
export function VocabularyForm({ initialValue, onSubmit, onCancel }: VocabularyFormProps) {
  const [values, setValues] = useState<VocabularyRequest>(() => toFormValues(initialValue))
  const [fieldErrors, setFieldErrors] = useState<FieldErrors>({})
  const [formError, setFormError] = useState<string | null>(null)
  const [submitting, setSubmitting] = useState(false)

  /** Updates one field and keeps the others. */
  function setField<K extends keyof VocabularyRequest>(field: K, value: VocabularyRequest[K]) {
    setValues((current) => ({ ...current, [field]: value }))
  }

  async function handleSubmit(event: FormEvent) {
    event.preventDefault()

    const errors = validate(values)
    setFieldErrors(errors)
    setFormError(null)
    if (Object.values(errors).some(Boolean)) return

    setSubmitting(true)
    try {
      await onSubmit({
        ...values,
        polishWord: values.polishWord.trim(),
        turkishTranslation: values.turkishTranslation.trim(),
      })
    } catch (error) {
      const message = toErrorMessage(error)
      if (error instanceof ApiError && error.code === 'VOCABULARY_DUPLICATE') {
        setFieldErrors({ polishWord: message })
      } else {
        setFormError(message)
      }
      setSubmitting(false)
    }
  }

  const labels = tr.vocabulary.fields

  return (
    <form onSubmit={handleSubmit} noValidate className="space-y-5">
      {formError && <Alert message={formError} />}

      <div className="grid gap-5 sm:grid-cols-2">
        <TextField
          label={labels.polishWord}
          lang="pl"
          value={values.polishWord}
          onChange={(event) => setField('polishWord', event.target.value)}
          error={fieldErrors.polishWord}
          autoFocus={!initialValue}
        />
        <TextField
          label={labels.turkishTranslation}
          value={values.turkishTranslation}
          onChange={(event) => setField('turkishTranslation', event.target.value)}
          error={fieldErrors.turkishTranslation}
        />
        <TextField
          label={labels.englishTranslation}
          optional
          lang="en"
          value={values.englishTranslation}
          onChange={(event) => setField('englishTranslation', event.target.value)}
          error={fieldErrors.englishTranslation}
        />
        <div className="grid grid-cols-2 gap-4">
          <Select
            label={labels.category}
            options={CATEGORY_OPTIONS}
            value={values.category}
            onChange={(event) => setField('category', event.target.value as WordCategory)}
          />
          <Select
            label={labels.difficulty}
            options={DIFFICULTY_OPTIONS}
            value={values.difficulty}
            onChange={(event) => setField('difficulty', event.target.value as Difficulty)}
          />
        </div>
      </div>

      <TextArea
        label={labels.exampleSentence}
        optional
        lang="pl"
        value={values.exampleSentence}
        onChange={(event) => setField('exampleSentence', event.target.value)}
        error={fieldErrors.exampleSentence}
      />
      <TextArea
        label={labels.exampleTranslation}
        optional
        value={values.exampleTranslation}
        onChange={(event) => setField('exampleTranslation', event.target.value)}
        error={fieldErrors.exampleTranslation}
      />
      <TextArea
        label={labels.notes}
        optional
        rows={3}
        value={values.notes}
        onChange={(event) => setField('notes', event.target.value)}
        error={fieldErrors.notes}
      />

      <div className="flex justify-end gap-3 border-t border-slate-100 pt-5">
        <Button type="button" variant="secondary" onClick={onCancel} disabled={submitting}>
          {tr.common.cancel}
        </Button>
        <Button type="submit" disabled={submitting}>
          {submitting ? tr.common.saving : tr.common.save}
        </Button>
      </div>
    </form>
  )
}
