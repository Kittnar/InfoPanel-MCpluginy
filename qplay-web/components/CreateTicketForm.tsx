"use client";

import { useActionState } from "react";
import { createTicketAction, type ActionState } from "@/lib/actions/tickets";

const initialState: ActionState = {};

const CATEGORIES = [
  { value: "OBECNE", label: "Obecné" },
  { value: "HRA", label: "Herní problém" },
  { value: "PLATBA", label: "Platba / obchod" },
  { value: "STIZNOST", label: "Stížnost na hráče/staff" },
  { value: "TECHNICKY", label: "Technický problém" },
];

export default function CreateTicketForm() {
  const [state, formAction, pending] = useActionState(createTicketAction, initialState);

  return (
    <form action={formAction} className="flex flex-col gap-4">
      <div className="flex flex-col gap-1.5">
        <label htmlFor="subject" className="text-sm font-medium text-zinc-600">
          Předmět
        </label>
        <input
          id="subject"
          name="subject"
          type="text"
          required
          maxLength={120}
          className="rounded-lg border border-zinc-300 px-3.5 py-2.5 text-sm outline-none focus:border-qplay-red focus:ring-1 focus:ring-qplay-red"
          placeholder="Stručně popiš, o co jde"
        />
      </div>

      <div className="flex flex-col gap-1.5">
        <label htmlFor="category" className="text-sm font-medium text-zinc-600">
          Kategorie
        </label>
        <select
          id="category"
          name="category"
          defaultValue="OBECNE"
          className="rounded-lg border border-zinc-300 px-3.5 py-2.5 text-sm outline-none focus:border-qplay-red focus:ring-1 focus:ring-qplay-red"
        >
          {CATEGORIES.map((c) => (
            <option key={c.value} value={c.value}>
              {c.label}
            </option>
          ))}
        </select>
      </div>

      <div className="flex flex-col gap-1.5">
        <label htmlFor="message" className="text-sm font-medium text-zinc-600">
          Zpráva
        </label>
        <textarea
          id="message"
          name="message"
          required
          rows={6}
          className="rounded-lg border border-zinc-300 px-3.5 py-2.5 text-sm outline-none focus:border-qplay-red focus:ring-1 focus:ring-qplay-red"
          placeholder="Popiš svůj problém co nejpodrobněji, ať ti umíme rychle pomoct."
        />
      </div>

      {state.error && <p className="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-600">{state.error}</p>}

      <button
        type="submit"
        disabled={pending}
        className="self-start rounded-lg bg-qplay-red px-4 py-2.5 text-sm font-semibold text-white transition-colors hover:bg-qplay-red-dark disabled:opacity-60"
      >
        {pending ? "Zakládám…" : "Založit ticket"}
      </button>
    </form>
  );
}
