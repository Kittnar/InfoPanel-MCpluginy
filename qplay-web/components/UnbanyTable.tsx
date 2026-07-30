"use client";

import { useState, useTransition } from "react";
import { revokeBanAction } from "@/lib/actions/bans";
import { formatDateTime } from "@/lib/format";
import type { Ban } from "@/lib/types";

export default function UnbanyTable({ bans }: { bans: Ban[] }) {
  if (bans.length === 0) {
    return <p className="px-1 py-6 text-center text-sm text-zinc-400">Žádné aktivní bany ani muty.</p>;
  }

  return (
    <div className="overflow-x-auto">
      <table className="w-full min-w-[900px] text-left text-sm">
        <thead>
          <tr className="border-b border-zinc-200 text-xs uppercase tracking-wide text-zinc-500">
            <th className="px-2 py-2">Hráč</th>
            <th className="px-2 py-2">Typ</th>
            <th className="px-2 py-2">Důvod</th>
            <th className="px-2 py-2">Moderátor</th>
            <th className="px-2 py-2">Do</th>
            <th className="px-2 py-2">Zrušit</th>
          </tr>
        </thead>
        <tbody>
          {bans.map((b) => (
            <UnbanRow key={b.id} ban={b} />
          ))}
        </tbody>
      </table>
    </div>
  );
}

function UnbanRow({ ban }: { ban: Ban }) {
  const [reason, setReason] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [done, setDone] = useState(false);
  const [pending, startTransition] = useTransition();

  function revoke() {
    setError(null);
    startTransition(async () => {
      const result = await revokeBanAction(ban.id, reason);
      if (result.error) {
        setError(result.error);
      } else {
        setDone(true);
      }
    });
  }

  return (
    <tr className="border-b border-zinc-100 last:border-0 align-top">
      <td className="px-2 py-2 font-medium text-zinc-900">{ban.playerNick ?? ban.playerUuid}</td>
      <td className="px-2 py-2">{ban.type === "MUTE" ? "Mute" : "Ban"}</td>
      <td className="max-w-[220px] px-2 py-2 text-zinc-600">{ban.reason}</td>
      <td className="px-2 py-2">{ban.moderatorNick ?? ban.moderatorUuid}</td>
      <td className="px-2 py-2 whitespace-nowrap">{ban.permanent ? "navždy" : formatDateTime(ban.expiresAt)}</td>
      <td className="px-2 py-2">
        {done ? (
          <span className="rounded-md bg-ok px-2 py-1 text-xs font-semibold text-white">Zrušeno</span>
        ) : (
          <div className="flex flex-col gap-1.5">
            <div className="flex gap-1.5">
              <input
                type="text"
                value={reason}
                onChange={(e) => setReason(e.target.value)}
                placeholder="Důvod zrušení"
                className="w-40 rounded-md border border-zinc-300 px-2 py-1 text-xs outline-none focus:border-qplay-red focus:ring-1 focus:ring-qplay-red"
              />
              <button
                type="button"
                onClick={revoke}
                disabled={pending || reason.trim() === ""}
                className="shrink-0 rounded-md border border-zinc-300 px-2.5 py-1 text-xs font-medium text-zinc-600 transition-colors hover:bg-zinc-100 disabled:opacity-50"
              >
                {pending ? "…" : ban.type === "MUTE" ? "Odmutovat" : "Odbanovat"}
              </button>
            </div>
            {error && <p className="text-xs text-red-500">{error}</p>}
          </div>
        )}
      </td>
    </tr>
  );
}
