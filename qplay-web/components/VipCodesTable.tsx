"use client";

import Link from "next/link";
import { useState, useTransition } from "react";
import { revokeVipCodeAction } from "@/lib/actions/admin";
import { formatDateTime, formatNumber } from "@/lib/format";
import type { VipCodeAdmin } from "@/lib/types";

export default function VipCodesTable({ codes, filter }: { codes: VipCodeAdmin[]; filter: string }) {
  const [error, setError] = useState<string | null>(null);
  const [pendingCode, setPendingCode] = useState<string | null>(null);
  const [, startTransition] = useTransition();

  function revoke(code: string) {
    setError(null);
    setPendingCode(code);
    startTransition(async () => {
      const result = await revokeVipCodeAction(code);
      if (result.error) setError(result.error);
      setPendingCode(null);
    });
  }

  return (
    <div className="flex flex-col gap-3">
      <div className="flex gap-2 text-sm">
        <FilterLink label="Vše" value="all" active={filter} />
        <FilterLink label="Nepoužité" value="unused" active={filter} />
        <FilterLink label="Použité" value="used" active={filter} />
      </div>

      {error && <p className="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-600">{error}</p>}

      <div className="overflow-x-auto">
        <table className="w-full min-w-[760px] text-left text-sm">
          <thead>
            <tr className="border-b border-zinc-200 text-xs uppercase tracking-wide text-zinc-500">
              <th className="px-2 py-2">Kód</th>
              <th className="px-2 py-2">Trvání</th>
              <th className="px-2 py-2">Bonus</th>
              <th className="px-2 py-2">Vytvořil</th>
              <th className="px-2 py-2">Vytvořeno</th>
              <th className="px-2 py-2">Stav</th>
              <th className="px-2 py-2" />
            </tr>
          </thead>
          <tbody>
            {codes.length === 0 && (
              <tr>
                <td colSpan={7} className="px-2 py-6 text-center text-zinc-400">
                  Žádné kódy.
                </td>
              </tr>
            )}
            {codes.map((c) => (
              <tr key={c.code} className="border-b border-zinc-100 last:border-0">
                <td className="px-2 py-2 font-mono">{c.code}</td>
                <td className="px-2 py-2">{c.durationDays == null ? "navždy" : `${c.durationDays} dní`}</td>
                <td className="px-2 py-2 whitespace-nowrap">
                  {formatNumber(c.coinsBonus)} coins, {c.cratesBonus} crates
                </td>
                <td className="px-2 py-2">{c.createdBy ?? "---"}</td>
                <td className="px-2 py-2 whitespace-nowrap">{formatDateTime(c.createdAt)}</td>
                <td className="px-2 py-2">
                  {c.used ? (
                    <span className="text-zinc-500">
                      použil {c.usedByNick ?? "?"} · {formatDateTime(c.usedAt)}
                    </span>
                  ) : (
                    <span className="rounded-md bg-ok px-2 py-1 text-xs font-semibold text-white">Aktivní</span>
                  )}
                </td>
                <td className="px-2 py-2 text-right">
                  {!c.used && (
                    <button
                      type="button"
                      onClick={() => revoke(c.code)}
                      disabled={pendingCode === c.code}
                      className="rounded-md border border-zinc-300 px-2.5 py-1 text-xs font-medium text-zinc-600 transition-colors hover:bg-zinc-100 disabled:opacity-50"
                    >
                      {pendingCode === c.code ? "…" : "Zneplatnit"}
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

function FilterLink({ label, value, active }: { label: string; value: string; active: string }) {
  const isActive = active === value;
  return (
    <Link
      href={value === "all" ? "/panel/admin/vip-generator" : `/panel/admin/vip-generator?filter=${value}`}
      className={`rounded-md px-2.5 py-1 font-medium transition-colors ${
        isActive ? "bg-qplay-red text-white" : "border border-zinc-300 text-zinc-600 hover:bg-zinc-100"
      }`}
    >
      {label}
    </Link>
  );
}
