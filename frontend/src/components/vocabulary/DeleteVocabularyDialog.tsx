import { useState } from 'react'
import { tr } from '../../i18n/tr'
import { deleteVocabulary } from '../../services/vocabularyService'
import type { Vocabulary } from '../../types/vocabulary'
import { toErrorMessage } from '../../utils/errorMessages'
import { ConfirmDialog } from '../ui/ConfirmDialog'

interface DeleteVocabularyDialogProps {
  vocabulary: Vocabulary
  onDeleted: () => void
  onCancel: () => void
}

/** Confirms and performs the deletion of one word. Used by the list and the detail page. */
export function DeleteVocabularyDialog({ vocabulary, onDeleted, onCancel }: DeleteVocabularyDialogProps) {
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState<string | null>(null)

  async function handleConfirm() {
    setBusy(true)
    setError(null)
    try {
      await deleteVocabulary(vocabulary.id)
      onDeleted()
    } catch (caught) {
      setError(toErrorMessage(caught))
      setBusy(false)
    }
  }

  return (
    <ConfirmDialog
      title={tr.vocabulary.deleteTitle}
      message={error ?? tr.vocabulary.deleteMessage(vocabulary.polishWord)}
      confirmLabel={tr.common.delete}
      busyLabel={tr.common.deleting}
      busy={busy}
      onConfirm={handleConfirm}
      onCancel={onCancel}
    />
  )
}
