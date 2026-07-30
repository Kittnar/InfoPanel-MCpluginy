import { formatDateTime } from "@/lib/format";
import type { Ban } from "@/lib/types";

function statusBadge(ban: Ban) {
  if (ban.revoked) {
    return <span className="rounded-md bg-zinc-400 px-2 py-1 text-xs font-semibold text-white">Zrušeno</span>;
  }
  if (ban.active) {
    return <span className="rounded-md bg-qplay-red px-2 py-1 text-xs font-semibold text-white">Aktivní</span>;
  }
  return <span className="rounded-md bg-zinc-300 px-2 py-1 text-xs font-semibold text-white">Vypršelo</span>;
}

export default function BlacklistTable({ bans }: { bans: Ban[] }) {
  return (
    <div className="overflow-x-auto">
      <table className="w-full min-w-[960px] text-left text-sm">
        <thead>
          <tr className="border-b border-zinc-200 text-xs uppercase tracking-wide text-zinc-500">
            <th className="px-2 py-2">Hráč</th>
            <th className="px-2 py-2">Typ</th>
            <th className="px-2 py-2">Důvod</th>
            <th className="px-2 py-2">Moderátor</th>
            <th className="px-2 py-2">Vytvořeno</th>
            <th className="px-2 py-2">Do</th>
            <th className="px-2 py-2">Stav</th>
          </tr>
        </thead>
        <tbody>
          {bans.length === 0 && (
            <tr>
              <td colSpan={7} className="px-2 py-6 text-center text-zinc-400">
                Žádné záznamy.
              </td>
            </tr>
          )}
          {bans.map((b) => (
            <tr key={b.id} className="border-b border-zinc-100 last:border-0 align-top">
              <td className="px-2 py-2 font-medium text-zinc-900">{b.playerNick ?? b.playerUuid}</td>
              <td className="px-2 py-2">{b.type === "MUTE" ? "Mute" : "Ban"}</td>
              <td className="max-w-[260px] px-2 py-2 text-zinc-600">
                {b.reason}
                {b.revoked && (
                  <p className="mt-1 text-xs text-zinc-400">
                    Zrušil {b.revokedByNick ?? "?"} ({formatDateTime(b.revokedAt)}): {b.revokeReason}
                  </p>
                )}
              </td>
              <td className="px-2 py-2">{b.moderatorNick ?? b.moderatorUuid}</td>
              <td className="px-2 py-2 whitespace-nowrap">{formatDateTime(b.createdAt)}</td>
              <td className="px-2 py-2 whitespace-nowrap">{b.permanent ? "navždy" : formatDateTime(b.expiresAt)}</td>
              <td className="px-2 py-2">{statusBadge(b)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
