"use client";

import { useActionState } from "react";
import { createBanAction, type ActionState } from "@/lib/actions/bans";

const initialState: ActionState = {};

export default function CreateBanForm() {
  const [state, formAction, pending] = useActionState(createBanAction, initialState);

  return (
    <form action={formAction} className="grid grid-cols-1 gap-4 sm:grid-cols-2">
      <div className="flex flex-col gap-1.5">
        <label htmlFor="playerNick" className="text-sm font-medium text-zinc-600">
          Nick hráče
        </label>
        <input
          id="playerNick"
          name="playerNick"
          type="text"
          required
          className="rounded-lg border border-zinc-300 px-3.5 py-2.5 text-sm outline-none focus:border-qplay-red focus:ring-1 focus:ring-qplay-red"
        />
      </div>

      <div className="flex flex-col gap-1.5">
        <label htmlFor="type" className="text-sm font-medium text-zinc-600">
          Typ
        </label>
        <select
          id="type"
          name="type"
          defaultValue="BAN"
          className="rounded-lg border border-zinc-300 px-3.5 py-2.5 text-sm outline-none focus:border-qplay-red focus:ring-1 focus:ring-qplay-red"
        >
          <option value="BAN">Ban</option>
          <option value="MUTE">Mute</option>
        </select>
      </div>

      <div className="flex flex-col gap-1.5 sm:col-span-2">
        <label htmlFor="reason" className="text-sm font-medium text-zinc-600">
          Důvod
        </label>
        <input
          id="reason"
          name="reason"
          type="text"
          required
          className="rounded-lg border border-zinc-300 px-3.5 py-2.5 text-sm outline-none focus:border-qplay-red focus:ring-1 focus:ring-qplay-red"
        />
      </div>

      <div className="flex flex-col gap-1.5">
        <label htmlFor="durationHours" className="text-sm font-medium text-zinc-600">
          Doba trvání v hodinách (prázdné = permanentní)
        </label>
        <input
          id="durationHours"
          name="durationHours"
          type="number"
          min={1}
          className="rounded-lg border border-zinc-300 px-3.5 py-2.5 text-sm outline-none focus:border-qplay-red focus:ring-1 focus:ring-qplay-red"
        />
      </div>

      <div className="sm:col-span-2">
        {state.error && <p className="mb-3 rounded-lg bg-red-50 px-3 py-2 text-sm text-red-600">{state.error}</p>}
        {state.success && (
          <p className="mb-3 rounded-lg bg-emerald-50 px-3 py-2 text-sm text-emerald-700">{state.success}</p>
        )}
        <button
          type="submit"
          disabled={pending}
          className="rounded-lg bg-qplay-red px-4 py-2.5 text-sm font-semibold text-white transition-colors hover:bg-qplay-red-dark disabled:opacity-60"
        >
          {pending ? "Ukládám…" : "Vytvořit záznam"}
        </button>
      </div>
    </form>
  );
}
