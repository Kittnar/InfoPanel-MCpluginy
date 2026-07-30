import Card from "@/components/Card";
import { apiFetch } from "@/lib/api";
import { formatNumber, formatPlaytime } from "@/lib/format";
import type { LeaderboardEntry, StatsLeaderboard } from "@/lib/types";

export const metadata = { title: "Statistiky | QPlay" };

function LeaderboardTable({
  entries,
  formatValue,
}: {
  entries: LeaderboardEntry[];
  formatValue: (n: number) => string;
}) {
  if (entries.length === 0) {
    return <p className="py-4 text-center text-sm text-zinc-500">Zatím žádná data.</p>;
  }
  return (
    <div className="flex flex-col divide-y divide-zinc-100">
      {entries.map((entry) => (
        <div key={`${entry.rank}-${entry.nick}`} className="flex items-center justify-between py-2 text-sm">
          <span className="flex items-center gap-2">
            <span className="w-5 text-right font-semibold text-zinc-400">{entry.rank}.</span>
            <span className="font-medium text-zinc-900">{entry.nick}</span>
          </span>
          <span className="text-zinc-600">{formatValue(entry.value)}</span>
        </div>
      ))}
    </div>
  );
}

export default async function StatistikyPage() {
  const leaderboard = await apiFetch<StatsLeaderboard>("/api/stats/leaderboard");

  return (
    <div className="mx-auto flex max-w-4xl flex-col gap-5">
      <Card>
        <div className="flex flex-col items-center gap-4 py-2 text-center sm:flex-row sm:justify-around">
          <div>
            <p className="text-xs uppercase tracking-wide text-zinc-400">Tvoje pozice - Coins</p>
            <p className="text-lg font-semibold text-zinc-900">
              {leaderboard.myCoinsRank > 0 ? `#${leaderboard.myCoinsRank}` : "---"}{" "}
              <span className="text-sm font-normal text-zinc-500">
                ({formatNumber(leaderboard.myCoins)})
              </span>
            </p>
          </div>
          <div>
            <p className="text-xs uppercase tracking-wide text-zinc-400">Tvoje pozice - Odehraný čas</p>
            <p className="text-lg font-semibold text-zinc-900">
              {leaderboard.myPlaytimeRank > 0 ? `#${leaderboard.myPlaytimeRank}` : "---"}{" "}
              <span className="text-sm font-normal text-zinc-500">
                ({formatPlaytime(leaderboard.myPlaytime)})
              </span>
            </p>
          </div>
        </div>
      </Card>

      <div className="grid grid-cols-1 gap-5 md:grid-cols-2">
        <Card title="Nejbohatší hráči">
          <LeaderboardTable entries={leaderboard.topCoins} formatValue={formatNumber} />
        </Card>
        <Card title="Nejaktivnější hráči">
          <LeaderboardTable entries={leaderboard.topPlaytime} formatValue={formatPlaytime} />
        </Card>
      </div>
    </div>
  );
}
