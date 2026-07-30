"use client";

import { useActionState } from "react";
import { createExcuseAction, type ActionState } from "@/lib/actions/excuse";

const initialState: ActionState = {};

export default function ExcuseForm() {
  const [state, formAction, pending] = useActionState(createExcuseAction, initialState);

  return (
    <form action={formAction} className="flex flex-col gap-4">
      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
        <div className="flex flex-col gap-1.5">
          <label htmlFor="dateFrom" className="text-sm font-medium text-zinc-600">
            Od
          </label>
          <input
            id="dateFrom"
            name="dateFrom"
            type="date"
            required
            className="rounded-lg border border-zinc-300 px-3.5 py-2.5 text-sm outline-none focus:border-qplay-red focus:ring-1 focus:ring-qplay-red"
          />
        </div>
        <div className="flex flex-col gap-1.5">
          <label htmlFor="dateTo" className="text-sm font-medium text-zinc-600">
            Do
          </label>
          <input
            id="dateTo"
            name="dateTo"
            type="date"
            required
            className="rounded-lg border border-zinc-300 px-3.5 py-2.5 text-sm outline-none focus:border-qplay-red focus:ring-1 focus:ring-qplay-red"
          />
        </div>
      </div>
      <div className="flex flex-col gap-1.5">
        <label htmlFor="reason" className="text-sm font-medium text-zinc-600">
          Důvod
        </label>
        <textarea
          id="reason"
          name="reason"
          required
          rows={3}
          className="rounded-lg border border-zinc-300 px-3.5 py-2.5 text-sm outline-none focus:border-qplay-red focus:ring-1 focus:ring-qplay-red"
          placeholder="Např. dovolená, škola v přírodě…"
        />
      </div>

      {state.error && <p className="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-600">{state.error}</p>}
      {state.success && <p className="rounded-lg bg-emerald-50 px-3 py-2 text-sm text-emerald-700">{state.success}</p>}

      <button
        type="submit"
        disabled={pending}
        className="self-start rounded-lg bg-qplay-red px-4 py-2.5 text-sm font-semibold text-white transition-colors hover:bg-qplay-red-dark disabled:opacity-60"
      >
        {pending ? "Odesílám…" : "Odeslat omluvenku"}
      </button>
    </form>
  );
}
