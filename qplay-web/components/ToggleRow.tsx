"use client";

import { useState, useTransition } from "react";
import { toggleFieldAction } from "@/lib/actions/player";

type ToggleField = "allowPasswordlessLogin" | "allowForeignCountry" | "allowEmailNotifications";

export default function ToggleRow({
  label,
  field,
  initialValue,
}: {
  label: string;
  field: ToggleField;
  initialValue: boolean;
}) {
  const [value, setValue] = useState(initialValue);
  const [error, setError] = useState<string | null>(null);
  const [pending, startTransition] = useTransition();

  function toggle() {
    const next = !value;
    setError(null);
    startTransition(async () => {
      const result = await toggleFieldAction(field, next);
      if (result.error) {
        setError(result.error);
      } else {
        setValue(next);
      }
    });
  }

  return (
    <div className="flex flex-col gap-1 border-b border-zinc-100 px-1 py-3 last:border-0 sm:flex-row sm:items-center sm:justify-between">
      <span className="text-sm text-zinc-500">{label}</span>
      <div className="flex items-center gap-2">
        <span
          className={`rounded-md px-2.5 py-1 text-xs font-semibold text-white ${
            value ? "bg-ok" : "bg-zinc-400"
          }`}
        >
          {value ? "Ano" : "Ne"}
        </span>
        <button
          type="button"
          onClick={toggle}
          disabled={pending}
          className="rounded-md border border-zinc-300 px-2.5 py-1 text-xs font-medium text-zinc-600 transition-colors hover:bg-zinc-100 disabled:opacity-50"
        >
          {pending ? "…" : value ? "Vypnout" : "Zapnout"}
        </button>
      </div>
      {error && <span className="text-xs text-red-500 sm:hidden">{error}</span>}
    </div>
  );
}
