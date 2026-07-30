"use client";

import { useActionState } from "react";
import { changeNickAction, type ActionState } from "@/lib/actions/player";

const initialState: ActionState = {};

export default function ChangeNickForm({ currentNick }: { currentNick: string }) {
  const [state, formAction, pending] = useActionState(changeNickAction, initialState);

  return (
    <form action={formAction} className="flex flex-col gap-4">
      <div className="flex flex-col gap-1.5">
        <label htmlFor="newNick" className="text-sm font-medium text-zinc-600">
          Nový nick <span className="text-zinc-400">(současný: {currentNick})</span>
        </label>
        <input
          id="newNick"
          name="newNick"
          type="text"
          required
          minLength={3}
          maxLength={16}
          pattern="[a-zA-Z0-9_]{3,16}"
          title="3-16 znaků, jen písmena, čísla a podtržítko"
          className="rounded-lg border border-zinc-300 px-3.5 py-2.5 text-sm outline-none focus:border-qplay-red focus:ring-1 focus:ring-qplay-red"
          placeholder="NovyNick123"
        />
      </div>

      {state.error && <p className="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-600">{state.error}</p>}
      {state.success && <p className="rounded-lg bg-emerald-50 px-3 py-2 text-sm text-emerald-700">{state.success}</p>}

      <button
        type="submit"
        disabled={pending}
        className="self-start rounded-lg bg-qplay-red px-4 py-2.5 text-sm font-semibold text-white transition-colors hover:bg-qplay-red-dark disabled:opacity-60"
      >
        {pending ? "Ukládám…" : "Změnit nick"}
      </button>
    </form>
  );
}
