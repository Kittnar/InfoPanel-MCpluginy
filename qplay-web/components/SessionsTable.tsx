"use client";

import { useState, useTransition } from "react";
import { revokeSessionAction } from "@/lib/actions/admin";
import { formatDateTime } from "@/lib/format";
import type { SessionAdmin } from "@/lib/types";

export default function SessionsTable({ sessions }: { sessions: SessionAdmin[] }) {
  const [error, setError] = useState<string | null>(null);
  const [pendingId, setPendingId] = useState<number | null>(null);
  const [, startTransition] = useTransition();

  function revoke(id: number) {
    setError(null);
    setPendingId(id);
    startTransition(async () => {
      const result = await revokeSessionAction(id);
      if (result.error) setError(result.error);
      setPendingId(null);
    });
  }

  return (
    <div className="flex flex-col gap-3">
      {error && <p className="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-600">{error}</p>}

      <div className="overflow-x-auto">
        <table className="w-full min-w-[860px] text-left text-sm">
          <thead>
            <tr className="border-b border-zinc-200 text-xs uppercase tracking-wide text-zinc-500">
              <th className="px-2 py-2">Hráč</th>
              <th className="px-2 py-2">IP</th>
              <th className="px-2 py-2">Zařízení</th>
              <th className="px-2 py-2">Vytvořeno</th>
              <th className="px-2 py-2">Expirace</th>
              <th className="px-2 py-2">Stav</th>
              <th className="px-2 py-2" />
            </tr>
          </thead>
          <tbody>
            {sessions.length === 0 && (
              <tr>
                <td colSpan={7} className="px-2 py-6 text-center text-zinc-400">
                  Žádná sezení.
                </td>
              </tr>
            )}
            {sessions.map((s) => (
              <tr key={s.id} className="border-b border-zinc-100 last:border-0">
                <td className="px-2 py-2 font-medium text-zinc-900">{s.playerNick}</td>
                <td className="px-2 py-2">{s.ip ?? "---"}</td>
                <td className="max-w-[220px] truncate px-2 py-2 text-zinc-500" title={s.userAgent ?? undefined}>
                  {s.userAgent ?? "---"}
                </td>
                <td className="px-2 py-2 whitespace-nowrap">{formatDateTime(s.createdAt)}</td>
                <td className="px-2 py-2 whitespace-nowrap">{formatDateTime(s.expiresAt)}</td>
                <td className="px-2 py-2">
                  {s.revoked ? (
                    <span className="rounded-md bg-zinc-400 px-2 py-1 text-xs font-semibold text-white">
                      Odvoláno
                    </span>
                  ) : (
                    <span className="rounded-md bg-ok px-2 py-1 text-xs font-semibold text-white">Aktivní</span>
                  )}
                </td>
                <td className="px-2 py-2 text-right">
                  {!s.revoked && (
                    <button
                      type="button"
                      onClick={() => revoke(s.id)}
                      disabled={pendingId === s.id}
                      className="rounded-md border border-zinc-300 px-2.5 py-1 text-xs font-medium text-zinc-600 transition-colors hover:bg-zinc-100 disabled:opacity-50"
                    >
                      {pendingId === s.id ? "…" : "Odvolat"}
                    </button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
