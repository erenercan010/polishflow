import { Bar, BarChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis, type TooltipContentProps } from 'recharts'
import type { NameType, ValueType } from 'recharts/types/component/DefaultTooltipContent'
import { tr } from '../../i18n/tr'
import type { DayActivity } from '../../types/stats'
import { longDate, shortWeekday } from '../../utils/dates'

/** Cards reviewed on each of the last seven days. One series, so no legend. */
export function WeeklyChart({ days }: { days: DayActivity[] }) {
  const data = days.map((day) => ({ ...day, label: shortWeekday(day.date) }))

  return (
    <div className="h-56">
      <ResponsiveContainer width="100%" height="100%">
        <BarChart data={data} margin={{ top: 8, right: 4, bottom: 0, left: -24 }}>
          <CartesianGrid vertical={false} stroke="#e2e8f0" />
          <XAxis dataKey="label" tickLine={false} axisLine={false} tick={{ fill: '#64748b', fontSize: 12 }} />
          <YAxis allowDecimals={false} tickLine={false} axisLine={false} tick={{ fill: '#64748b', fontSize: 12 }} />
          <Tooltip cursor={{ fill: '#eef2ff' }} content={DayTooltip} />
          <Bar dataKey="wordsReviewed" fill="#4f46e5" radius={[4, 4, 0, 0]} maxBarSize={32} />
        </BarChart>
      </ResponsiveContainer>
    </div>
  )
}

function DayTooltip({ active, payload }: TooltipContentProps<ValueType, NameType>) {
  if (!active || !payload?.length) return null
  const day = payload[0].payload as DayActivity
  return (
    <div className="rounded-lg bg-white px-3 py-2 text-sm shadow-md ring-1 ring-slate-200">
      <p className="font-medium text-slate-900">{longDate(day.date)}</p>
      <p className="text-slate-600">{tr.stats.dayReviews(day.wordsReviewed)}</p>
      <p className="text-slate-600">{tr.stats.dayLessons(day.lessonsCompleted)}</p>
      <p className="text-slate-600">{tr.stats.dayQuizzes(day.quizzesCompleted)}</p>
    </div>
  )
}
