"use client";

import { useActionState, useState } from "react";
import { generateVipCodesAction, type GenerateVipCodesState } from "@/lib/actions/admin";

const initialState: GenerateVipCodesState = {};

export default function VipGeneratorForm() {
  const [state, formAction, pending] = useActionState(generateVipCodesAction, initialState);

  return (
    <div className="flex flex-col gap-5">
      <form action={formAction} className="grid grid-cols-1 gap-4 sm:grid-cols-2">
        <Field id="count" name="count" label="Počet kódů" type="number" defaultValue="1" min={1} max={100} />
        <Field
          id="durationDays"
          name="durationDays"
          label="Platnost VIP ve dnech (prázdné = navždy)"
          type="number"
          min={1}
        />
        <Field id="coinsBonus" name="coinsBonus" label="Bonus coins" type="number" defaultValue="0" min={0} />
        <Field id="cratesBonus" name="cratesBonus" label="Bonus crates" type="number" defaultValue="0" min={0} />

        <div className="sm:col-span-2">
          {state.error && (
            <p className="mb-3 rounded-lg bg-red-50 px-3 py-2 text-sm text-red-600">{state.error}</p>
          )}
          <button
            type="submit"
            disabled={pending}
            className="rounded-lg bg-qplay-red px-4 py-2.5 text-sm font-semibold text-white transition-colors hover:bg-qplay-red-dark disabled:opacity-60"
          >
            {pending ? "Generuji…" : "Vygenerovat kódy"}
          </button>
        </div>
      </form>

      {state.codes && state.codes.length > 0 && (
        <div className="rounded-xl border border-zinc-200 bg-zinc-50 p-4">
          <p className="mb-2 text-sm font-medium text-zinc-600">
            {state.success ?? "Nově vygenerované kódy:"}
          </p>
          <ul className="flex flex-col gap-1.5">
            {state.codes.map((code) => (
              <CopyableCode key={code} code={code} />
            ))}
          </ul>
        </div>
      )}
    </div>
  );
}

function CopyableCode({ code }: { code: string }) {
  const [copied, setCopied] = useState(false);

  return (
    <li className="flex items-center justify-between gap-3 rounded-lg bg-white px-3 py-2 font-mono text-sm">
      <span>{code}</span>
      <button
        type="button"
        onClick={() => {
          navigator.clipboard.writeText(code);
          setCopied(true);
          setTimeout(() => setCopied(false), 1500);
        }}
        className="rounded-md border border-zinc-300 px-2 py-1 text-xs font-medium text-zinc-600 transition-colors hover:bg-zinc-100"
      >
        {copied ? "Zkopírováno" : "Kopírovat"}
      </button>
    </li>
  );
}

function Field({
  id,
  name,
  label,
  type = "text",
  defaultValue,
  min,
  max,
}: {
  id: string;
  name: string;
  label: string;
  type?: string;
  defaultValue?: string;
  min?: number;
  max?: number;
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
        defaultValue={defaultValue}
        min={min}
        max={max}
        className="rounded-lg border border-zinc-300 px-3.5 py-2.5 text-sm outline-none focus:border-qplay-red focus:ring-1 focus:ring-qplay-red"
      />
    </div>
  );
}
