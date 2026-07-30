"use client";

import { useState, useTransition } from "react";
import { assignTicketAction, closeTicketAction } from "@/lib/actions/tickets";
import type { Ticket } from "@/lib/types";

export default function TicketStaffControls({ ticket }: { ticket: Ticket }) {
  const [error, setError] = useState<string | null>(null);
  const [pendingAction, setPendingAction] = useState<"assign" | "close" | null>(null);
  const [, startTransition] = useTransition();

  function assign() {
    setError(null);
    setPendingAction("assign");
    startTransition(async () => {
      const result = await assignTicketAction(ticket.id);
      if (result.error) setError(result.error);
      setPendingAction(null);
    });
  }

  function close() {
    setError(null);
    setPendingAction("close");
    startTransition(async () => {
      const result = await closeTicketAction(ticket.id);
      if (result.error) setError(result.error);
      setPendingAction(null);
    });
  }

  return (
    <div className="flex flex-col gap-2">
      <div className="flex flex-wrap gap-2">
        {!ticket.assignedStaffUuid && ticket.status !== "CLOSED" && (
          <button
            type="button"
            onClick={assign}
            disabled={pendingAction !== null}
            className="rounded-md border border-zinc-300 px-3 py-1.5 text-xs font-medium text-zinc-600 transition-colors hover:bg-zinc-100 disabled:opacity-50"
          >
            {pendingAction === "assign" ? "…" : "Přiřadit mně"}
          </button>
        )}
        {ticket.status !== "CLOSED" && (
          <button
            type="button"
            onClick={close}
            disabled={pendingAction !== null}
            className="rounded-md border border-zinc-300 px-3 py-1.5 text-xs font-medium text-zinc-600 transition-colors hover:bg-zinc-100 disabled:opacity-50"
          >
            {pendingAction === "close" ? "…" : "Uzavřít ticket"}
          </button>
        )}
      </div>
      {error && <p className="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-600">{error}</p>}
    </div>
  );
}
