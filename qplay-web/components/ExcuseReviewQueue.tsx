"use client";

import { useState, useTransition } from "react";
import { acknowledgeExcuseAction } from "@/lib/actions/excuse";
import { formatDate } from "@/lib/format";
import type { StaffExcuse } from "@/lib/types";

export default function ExcuseReviewQueue({ excuses }: { excuses: StaffExcuse[] }) {
  const [pendingId, setPendingId] = useState<number | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [pending, startTransition] = useTransition();

  function acknowledge(id: number) {
    setError(null);
    setPendingId(id);
    startTransition(async () => {
      const result = await acknowledgeExcuseAction(id);
      if (result.error) {
        setError(result.error);
      }
      setPendingId(null);
    });
  }

  return (
    <div className="flex flex-col gap-2">
      {error && <p className="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-600">{error}</p>}
      <div className="flex flex-col divide-y divide-zinc-100">
        {excuses.map((excuse) => (
          <div
            key={excuse.id}
            className="flex flex-col gap-1.5 py-3 text-sm sm:flex-row sm:items-center sm:justify-between"
          >
            <div>
              <p className="font-medium text-zinc-900">
                {excuse.staffNick}{" "}
                <span className="font-normal text-zinc-400">
                  ({formatDate(excuse.dateFrom)} – {formatDate(excuse.dateTo)})
                </span>
              </p>
              <p className="text-zinc-500">{excuse.reason}</p>
            </div>
            {excuse.acknowledged ? (
              <span className="self-start rounded-md bg-ok px-2.5 py-1 text-xs font-semibold text-white sm:self-center">
                Potvrdil {excuse.acknowledgedByNick}
              </span>
            ) : (
              <button
                type="button"
                onClick={() => acknowledge(excuse.id)}
                disabled={pending && pendingId === excuse.id}
                className="self-start rounded-md border border-zinc-300 px-2.5 py-1.5 text-xs font-medium text-zinc-600 transition-colors hover:bg-zinc-100 disabled:opacity-50 sm:self-center"
              >
                {pending && pendingId === excuse.id ? "…" : "Potvrdit"}
              </button>
            )}
          </div>
        ))}
      </div>
    </div>
  );
}
