"use client";

import { useActionState } from "react";
import { changePasswordAction, type ActionState } from "@/lib/actions/player";

const initialState: ActionState = {};

export default function ChangePasswordForm() {
  const [state, formAction, pending] = useActionState(changePasswordAction, initialState);

  return (
    <form action={formAction} className="flex flex-col gap-4">
      <Field id="currentPassword" name="currentPassword" label="Současné heslo" />
      <Field id="newPassword" name="newPassword" label="Nové heslo (min. 8 znaků)" minLength={8} />
      <Field id="newPasswordConfirm" name="newPasswordConfirm" label="Nové heslo znovu" minLength={8} />

      {state.error && <p className="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-600">{state.error}</p>}
      {state.success && <p className="rounded-lg bg-emerald-50 px-3 py-2 text-sm text-emerald-700">{state.success}</p>}

      <button
        type="submit"
        disabled={pending}
        className="self-start rounded-lg bg-qplay-red px-4 py-2.5 text-sm font-semibold text-white transition-colors hover:bg-qplay-red-dark disabled:opacity-60"
      >
        {pending ? "Ukládám…" : "Změnit heslo"}
      </button>
    </form>
  );
}

function Field({
  id,
  name,
  label,
  minLength,
}: {
  id: string;
  name: string;
  label: string;
  minLength?: number;
}) {
  return (
    <div className="flex flex-col gap-1.5">
      <label htmlFor={id} className="text-sm font-medium text-zinc-600">
        {label}
      </label>
      <input
        id={id}
        name={name}
        type="password"
        required
        minLength={minLength}
        autoComplete="new-password"
        className="rounded-lg border border-zinc-300 px-3.5 py-2.5 text-sm outline-none focus:border-qplay-red focus:ring-1 focus:ring-qplay-red"
        placeholder="••••••••"
      />
    </div>
  );
}
