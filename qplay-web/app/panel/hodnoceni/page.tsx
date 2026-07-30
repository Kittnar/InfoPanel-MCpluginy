import Card from "@/components/Card";
import { apiFetch } from "@/lib/api";
import type { StaffRatingEntry } from "@/lib/types";

export const metadata = { title: "Hodnocení | QPlay" };

function Stars({ value }: { value: number }) {
  const rounded = Math.min(5, Math.max(0, Math.round(value)));
  return (
    <span>
      <span className="text-amber-500">{"★".repeat(rounded)}</span>
      <span className="text-zinc-300">{"★".repeat(5 - rounded)}</span>
    </span>
  );
}

export default async function HodnoceniPage() {
  const leaderboard = await apiFetch<StaffRatingEntry[]>("/api/ratings/leaderboard");

  return (
    <div className="mx-auto max-w-2xl">
      <Card title="Žebříček hodnocení staffu">
        {leaderboard.length === 0 ? (
          <p className="py-4 text-center text-sm text-zinc-500">
            Zatím nemá žádný člen staffu žádné hodnocení z ticketů.
          </p>
        ) : (
          <table className="w-full text-sm">
            <thead>
              <tr className="border-b border-zinc-200 text-left text-xs uppercase tracking-wide text-zinc-400">
                <th className="py-2 pr-2 font-medium">#</th>
                <th className="py-2 pr-2 font-medium">Staff</th>
                <th className="py-2 pr-2 font-medium">Hodnocení</th>
                <th className="py-2 text-right font-medium">Počet hodnocení</th>
              </tr>
            </thead>
            <tbody>
              {leaderboard.map((entry) => (
                <tr key={entry.staffUuid} className="border-b border-zinc-100 last:border-0">
                  <td className="py-2.5 pr-2 font-semibold text-zinc-500">{entry.rank}.</td>
                  <td className="py-2.5 pr-2 font-medium text-zinc-900">{entry.staffNick}</td>
                  <td className="py-2.5 pr-2">
                    <Stars value={entry.avgRating} />{" "}
                    <span className="text-zinc-500">({entry.avgRating.toFixed(2)})</span>
                  </td>
                  <td className="py-2.5 text-right text-zinc-500">{entry.ratingCount}x</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </Card>
    </div>
  );
}
