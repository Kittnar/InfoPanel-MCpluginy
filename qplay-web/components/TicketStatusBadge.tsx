import type { TicketStatus } from "@/lib/types";

const STATUS_COLORS: Record<TicketStatus, string> = {
  OPEN: "bg-qplay-red",
  ANSWERED: "bg-ok",
  CLOSED: "bg-zinc-400",
};

const STATUS_LABELS: Record<TicketStatus, string> = {
  OPEN: "Otevřený",
  ANSWERED: "Zodpovězeno",
  CLOSED: "Uzavřeno",
};

export default function TicketStatusBadge({ status }: { status: TicketStatus }) {
  return (
    <span className={`rounded-md px-2.5 py-1 text-xs font-semibold text-white ${STATUS_COLORS[status]}`}>
      {STATUS_LABELS[status]}
    </span>
  );
}
