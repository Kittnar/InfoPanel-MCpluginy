"use client";

import { useActionState } from "react";
import { grantAction, type GrantState } from "@/lib/actions/admin";
import { formatDateTime, formatNumber } from "@/lib/format";

const initialState: GrantState = {};

export default function GrantForm() {
  const [state, formAction, pending] = useActionState(grantAction, initialState);

  return (
    <div className="flex flex-col gap-5">
      <form action={formAction} className="flex flex-col gap-4">
        <Field id="playerNick" name="playerNick" label="Nick hráče" required />

        <div className="grid grid-cols-2 gap-4">
          <Field id="coinsDelta" name="coinsDelta" label="Coins (+/-)" type="number" />
          <Field id="cratesDelta" name="cratesDelta" label="Crates (+/-)" type="number" />
        </div>

        <Field id="vipDays" name="vipDays" label="VIP dní (+/-)" type="number" />

        <label className="flex items-center gap-2 text-sm text-zinc-600">
          <input type="checkbox" name="vipForever" className="h-4 w-4 rounded border-zinc-300 accent-qplay-red" />
          Udělit VIP navždy (má přednost před počtem dní)
        </label>

        {state.error && <p className="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-600">{state.error}</p>}
        {state.success && (
          <p className="rounded-lg bg-emerald-50 px-3 py-2 text-sm text-emerald-700">{state.success}</p>
        )}

        <button
          type="submit"
          disabled={pending}
          className="self-start rounded-lg bg-qplay-red px-4 py-2.5 text-sm font-semibold text-white transition-colors hover:bg-qplay-red-dark disabled:opacity-60"
        >
          {pending ? "Uděluji…" : "Udělit odměnu"}
        </button>
      </form>

      {state.profile && (
        <div className="rounded-xl border border-zinc-200 bg-zinc-50 p-4 text-sm">
          <p className="mb-2 font-medium text-zinc-700">Nový stav hráče &quot;{state.profile.nick}&quot;</p>
          <div className="flex flex-col gap-1 text-zinc-600">
            <span>Coins: {formatNumber(state.profile.coins)}</span>
            <span>Crates: {formatNumber(state.profile.crates)}</span>
            <span>
              VIP: {state.profile.vipActive ? "aktivní" : "neaktivní"}
              {state.profile.vipActive
                ? state.profile.vipExpiresAt
                  ? ` (do ${formatDateTime(state.profile.vipExpiresAt)})`
                  : " (navždy)"
                : ""}
            </span>
          </div>
        </div>
      )}
    </div>
  );
}

function Field({
  id,
  name,
  label,
  type = "text",
  required,
}: {
  id: string;
  name: string;
  label: string;
  type?: string;
  required?: boolean;
}) {
  return (
    <div className="flex flex-col gap-1.5">
      <label htmlFor={id} className="text-sm font-medium text-zinc-600">
        {label}
      </label>
      <input
        id={id}
        name={name}
        type={type}
        required={required}
        className="rounded-lg border border-zinc-300 px-3.5 py-2.5 text-sm outline-none focus:border-qplay-red focus:ring-1 focus:ring-qplay-red"
      />
    </div>
  );
}
