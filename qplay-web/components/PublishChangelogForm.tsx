"use client";

import { useActionState } from "react";
import { publishChangelogAction } from "@/lib/actions/changelog";
import type { ActionState } from "@/lib/actions/player";

const initialState: ActionState = {};

export default function PublishChangelogForm() {
  const [state, formAction, pending] = useActionState(publishChangelogAction, initialState);

  return (
    <form action={formAction} className="flex flex-col gap-4">
      <div className="flex flex-col gap-1.5">
        <label htmlFor="title" className="text-sm font-medium text-zinc-600">
          Název
        </label>
        <input
          id="title"
          name="title"
          type="text"
          required
          maxLength={120}
          className="rounded-lg border border-zinc-300 px-3.5 py-2.5 text-sm outline-none focus:border-qplay-red focus:ring-1 focus:ring-qplay-red"
          placeholder="Nová sezóna žebříčků"
        />
      </div>

      <div className="flex flex-col gap-1.5">
        <label htmlFor="tag" className="text-sm font-medium text-zinc-600">
          Typ
        </label>
        <select
          id="tag"
          name="tag"
          defaultValue="ZMENA"
          className="rounded-lg border border-zinc-300 px-3.5 py-2.5 text-sm outline-none focus:border-qplay-red focus:ring-1 focus:ring-qplay-red"
        >
          <option value="NOVINKA">Novinka</option>
          <option value="ZMENA">Změna</option>
          <option value="OPRAVA">Oprava</option>
        </select>
      </div>

      <div className="flex flex-col gap-1.5">
        <label htmlFor="body" className="text-sm font-medium text-zinc-600">
          Text
        </label>
        <textarea
          id="body"
          name="body"
          required
          rows={5}
          className="rounded-lg border border-zinc-300 px-3.5 py-2.5 text-sm outline-none focus:border-qplay-red focus:ring-1 focus:ring-qplay-red"
          placeholder="Co se změnilo?"
        />
      </div>

      {state.error && <p className="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-600">{state.error}</p>}
      {state.success && <p className="rounded-lg bg-emerald-50 px-3 py-2 text-sm text-emerald-700">{state.success}</p>}

      <button
        type="submit"
        disabled={pending}
        className="self-start rounded-lg bg-qplay-red px-4 py-2.5 text-sm font-semibold text-white transition-colors hover:bg-qplay-red-dark disabled:opacity-60"
      >
        {pending ? "Publikuji…" : "Publikovat záznam"}
      </button>
    </form>
  );
}
