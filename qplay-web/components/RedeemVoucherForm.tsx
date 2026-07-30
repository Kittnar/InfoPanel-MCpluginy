"use client";

import { useActionState } from "react";
import { redeemVoucherAction } from "@/lib/actions/vouchers";
import type { ActionState } from "@/lib/actions/player";

const initialState: ActionState = {};

export default function RedeemVoucherForm() {
  const [state, formAction, pending] = useActionState(redeemVoucherAction, initialState);

  return (
    <form action={formAction} className="flex flex-col gap-4">
      <div className="flex flex-col gap-1.5">
        <label htmlFor="code" className="text-sm font-medium text-zinc-600">
          Kód poukázky
        </label>
        <input
          id="code"
          name="code"
          type="text"
          required
          className="rounded-lg border border-zinc-300 px-3.5 py-2.5 text-sm uppercase tracking-wider outline-none focus:border-qplay-red focus:ring-1 focus:ring-qplay-red"
          placeholder="XXXXXXXXXXXX"
        />
      </div>

      {state.error && <p className="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-600">{state.error}</p>}
      {state.success && <p className="rounded-lg bg-emerald-50 px-3 py-2 text-sm text-emerald-700">{state.success}</p>}

      <button
        type="submit"
        disabled={pending}
        className="self-start rounded-lg bg-qplay-red px-4 py-2.5 text-sm font-semibold text-white transition-colors hover:bg-qplay-red-dark disabled:opacity-60"
      >
        {pending ? "Uplatňuji…" : "Uplatnit poukázku"}
      </button>
    </form>
  );
}
