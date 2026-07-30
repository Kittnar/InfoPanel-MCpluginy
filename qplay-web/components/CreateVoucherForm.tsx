"use client";

import { useActionState, useState } from "react";
import { createVoucherAction, type CreateVoucherState } from "@/lib/actions/vouchers";

const initialState: CreateVoucherState = {};

export default function CreateVoucherForm() {
  const [state, formAction, pending] = useActionState(createVoucherAction, initialState);
  const [copied, setCopied] = useState(false);

  return (
    <div className="flex flex-col gap-5">
      <form action={formAction} className="flex flex-col gap-4">
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
          <div className="flex flex-col gap-1.5">
            <label htmlFor="coinsAmount" className="text-sm font-medium text-zinc-600">
              Coiny
            </label>
            <input
              id="coinsAmount"
              name="coinsAmount"
              type="number"
              min={0}
              defaultValue={0}
              className="rounded-lg border border-zinc-300 px-3.5 py-2.5 text-sm outline-none focus:border-qplay-red focus:ring-1 focus:ring-qplay-red"
            />
          </div>
          <div className="flex flex-col gap-1.5">
            <label htmlFor="cratesAmount" className="text-sm font-medium text-zinc-600">
              Crates
            </label>
            <input
              id="cratesAmount"
              name="cratesAmount"
              type="number"
              min={0}
              defaultValue={0}
              className="rounded-lg border border-zinc-300 px-3.5 py-2.5 text-sm outline-none focus:border-qplay-red focus:ring-1 focus:ring-qplay-red"
            />
          </div>
        </div>

        <div className="flex flex-col gap-1.5">
          <label htmlFor="message" className="text-sm font-medium text-zinc-600">
            Vzkaz (nepovinné)
          </label>
          <input
            id="message"
            name="message"
            type="text"
            maxLength={140}
            placeholder="Např. Díky za pomoc na serveru!"
            className="rounded-lg border border-zinc-300 px-3.5 py-2.5 text-sm outline-none focus:border-qplay-red focus:ring-1 focus:ring-qplay-red"
          />
        </div>

        {state.error && <p className="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-600">{state.error}</p>}

        <button
          type="submit"
          disabled={pending}
          className="self-start rounded-lg bg-qplay-red px-4 py-2.5 text-sm font-semibold text-white transition-colors hover:bg-qplay-red-dark disabled:opacity-60"
        >
          {pending ? "Vytvářím…" : "Vytvořit poukázku"}
        </button>
      </form>

      {state.code && (
        <div className="rounded-xl border border-zinc-200 bg-zinc-50 p-4">
          <p className="mb-2 text-sm font-medium text-zinc-600">
            {state.success ?? "Poukázka byla vytvořena."} Pošli tento kód kamarádovi:
          </p>
          <div className="flex items-center justify-between gap-3 rounded-lg bg-white px-3.5 py-3">
            <span className="font-mono text-lg tracking-wider text-zinc-900">{state.code}</span>
            <button
              type="button"
              onClick={() => {
                navigator.clipboard.writeText(state.code ?? "");
                setCopied(true);
                setTimeout(() => setCopied(false), 1500);
              }}
              className="rounded-md border border-zinc-300 px-2.5 py-1 text-xs font-medium text-zinc-600 transition-colors hover:bg-zinc-100"
            >
              {copied ? "Zkopírováno" : "Kopírovat"}
            </button>
          </div>
        </div>
      )}
    </div>
  );
}
