"use client";

import Link from "next/link";
import { useState, useTransition } from "react";
import { assignTicketAction } from "@/lib/actions/tickets";
import { formatDateTime } from "@/lib/format";
import TicketStatusBadge from "@/components/TicketStatusBadge";
import type { Ticket } from "@/lib/types";

const FILTERS: { value: string; label: string }[] = [
  { value: "all", label: "Vše" },
  { value: "OPEN", label: "Otevřené" },
  { value: "ANSWERED", label: "Zodpovězené" },
  { value: "CLOSED", label: "Uzavřené" },
];

export default function AdminTicketQueue({ tickets, filter }: { tickets: Ticket[]; filter: string }) {
  const [error, setError] = useState<string | null>(null);
  const [pendingId, setPendingId] = useState<number | null>(null);
  const [, startTransition] = useTransition();

  function assign(id: number) {
    setError(null);
    setPendingId(id);
    startTransition(async () => {
      const result = await assignTicketAction(id);
      if (result.error) setError(result.error);
      setPendingId(null);
    });
  }

  return (
    <div className="flex flex-col gap-3">
      <div className="flex flex-wrap gap-2 text-sm">
        {FILTERS.map((f) => {
          const active = filter === f.value;
          return (
            <Link
              key={f.value}
              href={f.value === "all" ? "/panel/admin/tickety" : `/panel/admin/tickety?status=${f.value}`}
              className={`rounded-md px-2.5 py-1 font-medium transition-colors ${
                active ? "bg-qplay-red text-white" : "border border-zinc-300 text-zinc-600 hover:bg-zinc-100"
              }`}
            >
              {f.label}
            </Link>
          );
        })}
      </div>

      {error && <p className="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-600">{error}</p>}

      {tickets.length === 0 && <p className="px-1 py-6 text-center text-sm text-zinc-400">Žádné tickety.</p>}

      <div className="flex flex-col divide-y divide-zinc-100">
        {tickets.map((t) => (
          <div key={t.id} className="flex flex-col gap-1.5 py-3 sm:flex-row sm:items-center sm:justify-between">
            <Link href={`/panel/tickety/${t.id}`} className="min-w-0 flex-1">
              <p className="truncate text-sm font-medium text-zinc-900 hover:text-qplay-red">
                #{t.id} - {t.subject} <span className="font-normal text-zinc-400">({t.playerNick ?? "?"})</span>
              </p>
              <p className="text-xs text-zinc-500">
                {t.category} · založeno {formatDateTime(t.createdAt)}
                {t.assignedStaffNick && <> · řeší {t.assignedStaffNick}</>}
              </p>
            </Link>
            <div className="flex shrink-0 items-center gap-2">
              <TicketStatusBadge status={t.status} />
              {!t.assignedStaffUuid && t.status !== "CLOSED" && (
                <button
                  type="button"
                  onClick={() => assign(t.id)}
                  disabled={pendingId === t.id}
                  className="rounded-md border border-zinc-300 px-2.5 py-1 text-xs font-medium text-zinc-600 transition-colors hover:bg-zinc-100 disabled:opacity-50"
                >
                  {pendingId === t.id ? "…" : "Přiřadit mně"}
                </button>
              )}
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
