/**
 * Short Turkish weekday for an ISO date ("2026-12-09" → "Çar"). The date is
 * read at local midnight so it never shifts to the day before.
 */
export function shortWeekday(isoDate: string): string {
  return new Date(`${isoDate}T00:00:00`).toLocaleDateString('tr-TR', { weekday: 'short' })
}

/** "9 Aralık Çarşamba" */
export function longDate(isoDate: string): string {
  return new Date(`${isoDate}T00:00:00`).toLocaleDateString('tr-TR', { day: 'numeric', month: 'long', weekday: 'long' })
}
