/** Shared look of text inputs, text areas and selects. */
export function fieldClasses(hasError: boolean): string {
  return [
    'mt-1 block w-full rounded-lg border bg-white px-3 py-2.5 text-slate-900 placeholder:text-slate-400',
    'focus:outline-2 focus:outline-offset-0',
    hasError
      ? 'border-red-400 focus:outline-red-500'
      : 'border-slate-300 focus:border-indigo-500 focus:outline-indigo-500',
  ].join(' ')
}
