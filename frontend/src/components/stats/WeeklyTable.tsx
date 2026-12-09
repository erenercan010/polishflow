import { tr } from '../../i18n/tr'
import type { DayActivity } from '../../types/stats'
import { longDate } from '../../utils/dates'

/** The chart's numbers as a table, for screen readers and exact values. */
export function WeeklyTable({ days }: { days: DayActivity[] }) {
  return (
    <details className="mt-3 text-sm">
      <summary className="cursor-pointer font-medium text-indigo-600 hover:text-indigo-800">{tr.stats.showTable}</summary>
      <table className="mt-2 w-full text-left">
        <thead className="text-slate-500">
          <tr>
            <th className="py-1 font-medium">{tr.stats.columns.day}</th>
            <th className="py-1 text-right font-medium">{tr.stats.columns.reviews}</th>
            <th className="py-1 text-right font-medium">{tr.stats.columns.lessons}</th>
            <th className="py-1 text-right font-medium">{tr.stats.columns.quizzes}</th>
          </tr>
        </thead>
        <tbody className="text-slate-700">
          {days.map((day) => (
            <tr key={day.date} className="border-t border-slate-100">
              <td className="py-1">{longDate(day.date)}</td>
              <td className="py-1 text-right tabular-nums">{day.wordsReviewed}</td>
              <td className="py-1 text-right tabular-nums">{day.lessonsCompleted}</td>
              <td className="py-1 text-right tabular-nums">{day.quizzesCompleted}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </details>
  )
}
