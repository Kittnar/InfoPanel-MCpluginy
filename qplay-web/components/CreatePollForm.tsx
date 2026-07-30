"use client";

import { useActionState, useState } from "react";
import { createPollAction, type ActionState } from "@/lib/actions/poll";

const initialState: ActionState = {};

export default function CreatePollForm() {
  const [state, formAction, pending] = useActionState(createPollAction, initialState);
  const [optionCount, setOptionCount] = useState(2);

  return (
    <form action={formAction} className="flex flex-col gap-4">
      <div className="flex flex-col gap-1.5">
        <label htmlFor="question" className="text-sm font-medium text-zinc-600">
          Otázka
        </label>
        <input
          id="question"
          name="question"
          type="text"
          required
          className="rounded-lg border border-zinc-300 px-3.5 py-2.5 text-sm outline-none focus:border-qplay-red focus:ring-1 focus:ring-qplay-red"
          placeholder="Jaký event si přejete příště?"
        />
      </div>

      <div className="flex flex-col gap-2">
        <span className="text-sm font-medium text-zinc-600">Možnosti</span>
        {Array.from({ length: optionCount }).map((_, i) => (
          <input
            key={i}
            name="options"
            type="text"
            required
            className="rounded-lg border border-zinc-300 px-3.5 py-2.5 text-sm outline-none focus:border-qplay-red focus:ring-1 focus:ring-qplay-red"
            placeholder={`Možnost ${i + 1}`}
          />
        ))}
        <button
          type="button"
          onClick={() => setOptionCount((count) => count + 1)}
          className="self-start text-xs font-medium text-qplay-red hover:underline"
        >
          + Přidat další možnost
        </button>
      </div>

      <div className="flex flex-col gap-1.5">
        <label htmlFor="closesAt" className="text-sm font-medium text-zinc-600">
          Konec hlasování <span className="text-zinc-400">(nepovinné)</span>
        </label>
        <input
          id="closesAt"
          name="closesAt"
          type="datetime-local"
          className="rounded-lg border border-zinc-300 px-3.5 py-2.5 text-sm outline-none focus:border-qplay-red focus:ring-1 focus:ring-qplay-red"
        />
      </div>

      {state.error && <p className="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-600">{state.error}</p>}
      {state.success && <p className="rounded-lg bg-emerald-50 px-3 py-2 text-sm text-emerald-700">{state.success}</p>}

      <button
        type="submit"
        disabled={pending}
        className="self-start rounded-lg bg-qplay-red px-4 py-2.5 text-sm font-semibold text-white transition-colors hover:bg-qplay-red-dark disabled:opacity-60"
      >
        {pending ? "Vytvářím…" : "Vytvořit anketu"}
      </button>
    </form>
  );
}
