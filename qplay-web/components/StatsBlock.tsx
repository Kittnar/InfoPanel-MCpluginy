import type { StaffStats } from "@/lib/types";
import { formatNumber } from "@/lib/format";

export default function StatsBlock({ stats }: { stats: StaffStats }) {
  const rows: [string, string][] = [
    ["Počet ticketů", formatNumber(stats.ticketsCount)],
    ["Průměrná délka zprávy", formatNumber(stats.avgMessageLength)],
    ["Průměrné hodnocení", `${stats.avgRating.toFixed(2)} (${stats.ratingCount}x)`],
    ["ScreenShare", formatNumber(stats.screenshares)],
    ["Permaban/Unban", `${stats.permabans}/${stats.permaunbans}`],
    ["Tempban/Unban", `${stats.tempbans}/${stats.tempunbans}`],
    ["Mute/Unmute", `${stats.mutes}/${stats.unmutes}`],
  ];

  return (
    <div className="flex flex-col gap-0.5">
      {rows.map(([label, value]) => (
        <div key={label} className="flex items-center justify-between border-b border-zinc-100 py-2 text-sm last:border-0">
          <span className="text-zinc-500">{label}</span>
          <span className="font-medium text-zinc-900">{value}</span>
        </div>
      ))}
      <div className="flex items-center justify-between rounded-md bg-amber-100 px-2 py-2 text-sm">
        <span className="font-medium text-amber-900">Výdělek Coinů</span>
        <span className="font-semibold text-amber-900">{formatNumber(stats.coinsEarned)}</span>
      </div>
    </div>
  );
}
