"use client";

import { useActionState } from "react";
import { replyTicketAction, type ActionState } from "@/lib/actions/tickets";

const initialState: ActionState = {};

export default function TicketReplyForm({ ticketId, staff }: { ticketId: number; staff: boolean }) {
  const boundAction = replyTicketAction.bind(null, ticketId, staff);
  const [state, formAction, pending] = useActionState(boundAction, initialState);

  return (
    <form action={formAction} className="flex flex-col gap-3">
      <textarea
        name="message"
        required
        rows={4}
        placeholder={staff ? "Odpověď hráči…" : "Tvoje odpověď…"}
        className="rounded-lg border border-zinc-300 px-3.5 py-2.5 text-sm outline-none focus:border-qplay-red focus:ring-1 focus:ring-qplay-red"
      />
      {state.error && <p className="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-600">{state.error}</p>}
      <button
        type="submit"
        disabled={pending}
        className="self-start rounded-lg bg-qplay-red px-4 py-2.5 text-sm font-semibold text-white transition-colors hover:bg-qplay-red-dark disabled:opacity-60"
      >
        {pending ? "Odesílám…" : "Odeslat odpověď"}
      </button>
    </form>
  );
}
