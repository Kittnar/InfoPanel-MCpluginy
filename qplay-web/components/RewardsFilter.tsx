"use client";

import { useRouter, useSearchParams } from "next/navigation";

export function MonthFilter({ current }: { current: string }) {
  const router = useRouter();
  const params = useSearchParams();

  return (
    <input
      type="month"
      defaultValue={current}
      onChange={(e) => {
        const next = new URLSearchParams(params.toString());
        next.set("month", e.target.value);
        router.push(`/panel?${next.toString()}`);
      }}
      className="w-full rounded-lg border border-zinc-300 px-3 py-2 text-sm text-zinc-700 outline-none focus:border-qplay-red focus:ring-1 focus:ring-qplay-red"
    />
  );
}

export function DayFilter({ current }: { current: string }) {
  const router = useRouter();
  const params = useSearchParams();

  return (
    <input
      type="date"
      defaultValue={current}
      onChange={(e) => {
        const next = new URLSearchParams(params.toString());
        next.set("day", e.target.value);
        router.push(`/panel?${next.toString()}`);
      }}
      className="w-full rounded-lg border border-zinc-300 px-3 py-2 text-sm text-zinc-700 outline-none focus:border-qplay-red focus:ring-1 focus:ring-qplay-red"
    />
  );
}
