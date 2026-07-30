"use client";

import { useActionState, useState } from "react";
import { rateTicketAction, type ActionState } from "@/lib/actions/tickets";

const initialState: ActionState = {};

export default function TicketRatingForm({ ticketId }: { ticketId: number }) {
  const boundAction = rateTicketAction.bind(null, ticketId);
  const [state, formAction, pending] = useActionState(boundAction, initialState);
  const [rating, setRating] = useState(0);
  const [hovered, setHovered] = useState(0);

  return (
    <form action={formAction} className="flex flex-col gap-3">
      <input type="hidden" name="rating" value={rating} />
      <div className="flex items-center gap-1">
        {[1, 2, 3, 4, 5].map((value) => (
          <button
            key={value}
            type="button"
            onClick={() => setRating(value)}
            onMouseEnter={() => setHovered(value)}
            onMouseLeave={() => setHovered(0)}
            className={`text-2xl leading-none transition-colors ${
              value <= (hovered || rating) ? "text-amber-400" : "text-zinc-300"
            }`}
            aria-label={`${value} hvězdiček`}
          >
            ★
          </button>
        ))}
      </div>
      <textarea
        name="comment"
        rows={2}
        placeholder="Nepovinný komentář k hodnocení…"
        className="rounded-lg border border-zinc-300 px-3.5 py-2.5 text-sm outline-none focus:border-qplay-red focus:ring-1 focus:ring-qplay-red"
      />
      {state.error && <p className="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-600">{state.error}</p>}
      {state.success && <p className="rounded-lg bg-emerald-50 px-3 py-2 text-sm text-emerald-700">{state.success}</p>}
      <button
        type="submit"
        disabled={pending || rating === 0}
        className="self-start rounded-lg bg-qplay-red px-4 py-2.5 text-sm font-semibold text-white transition-colors hover:bg-qplay-red-dark disabled:opacity-60"
      >
        {pending ? "Ukládám…" : "Odeslat hodnocení"}
      </button>
    </form>
  );
}
