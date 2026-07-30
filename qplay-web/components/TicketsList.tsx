import Link from "next/link";
import TicketStatusBadge from "@/components/TicketStatusBadge";
import { formatDateTime } from "@/lib/format";
import type { Ticket } from "@/lib/types";

export default function TicketsList({ tickets, showPlayer = false }: { tickets: Ticket[]; showPlayer?: boolean }) {
  if (tickets.length === 0) {
    return <p className="px-1 py-6 text-center text-sm text-zinc-400">Žádné tickety.</p>;
  }

  return (
    <div className="flex flex-col divide-y divide-zinc-100">
      {tickets.map((t) => (
        <Link
          key={t.id}
          href={`/panel/tickety/${t.id}`}
          className="flex flex-col gap-1.5 px-1 py-3 transition-colors hover:bg-zinc-50 sm:flex-row sm:items-center sm:justify-between"
        >
          <div className="min-w-0">
            <p className="truncate text-sm font-medium text-zinc-900">
              #{t.id} - {t.subject}
              {showPlayer && <span className="ml-2 font-normal text-zinc-400">({t.playerNick ?? "?"})</span>}
            </p>
            <p className="text-xs text-zinc-500">
              {t.category} · založeno {formatDateTime(t.createdAt)}
              {t.assignedStaffNick && <> · řeší {t.assignedStaffNick}</>}
            </p>
          </div>
          <div className="flex shrink-0 items-center gap-2">
            {t.rating && <span className="text-xs text-zinc-500">{"★".repeat(t.rating)}</span>}
            <TicketStatusBadge status={t.status} />
          </div>
        </Link>
      ))}
    </div>
  );
}
