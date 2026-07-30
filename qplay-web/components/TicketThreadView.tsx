import Card from "@/components/Card";
import TicketStatusBadge from "@/components/TicketStatusBadge";
import TicketReplyForm from "@/components/TicketReplyForm";
import TicketRatingForm from "@/components/TicketRatingForm";
import TicketStaffControls from "@/components/TicketStaffControls";
import { formatDateTime } from "@/lib/format";
import type { TicketThread } from "@/lib/types";

export default function TicketThreadView({
  thread,
  viewerUuid,
  isStaff,
}: {
  thread: TicketThread;
  viewerUuid: string;
  isStaff: boolean;
}) {
  const { ticket, messages } = thread;
  const isOwner = ticket.playerUuid === viewerUuid;
  const canManage = isStaff && !isOwner;
  const canRate = isOwner && ticket.status === "CLOSED" && ticket.rating == null;

  return (
    <div className="mx-auto flex max-w-3xl flex-col gap-5">
      <Card>
        <div className="flex flex-wrap items-start justify-between gap-3">
          <div>
            <h1 className="text-lg font-semibold text-zinc-900">
              #{ticket.id} - {ticket.subject}
            </h1>
            <p className="mt-1 text-sm text-zinc-500">
              {ticket.category} · založil {ticket.playerNick ?? "?"} · {formatDateTime(ticket.createdAt)}
            </p>
            {ticket.assignedStaffNick && (
              <p className="text-sm text-zinc-500">Řeší: {ticket.assignedStaffNick}</p>
            )}
            {ticket.rating && (
              <p className="text-sm text-amber-500">
                Hodnocení: {"★".repeat(ticket.rating)}{"☆".repeat(5 - ticket.rating)}
                {ticket.ratingComment && <span className="ml-2 text-zinc-500">„{ticket.ratingComment}“</span>}
              </p>
            )}
          </div>
          <TicketStatusBadge status={ticket.status} />
        </div>

        {canManage && (
          <div className="mt-4 border-t border-zinc-100 pt-4">
            <TicketStaffControls ticket={ticket} />
          </div>
        )}
      </Card>

      <Card title="Konverzace">
        <div className="flex flex-col gap-3">
          {messages.length === 0 && (
            <p className="py-4 text-center text-sm text-zinc-400">Zatím žádné zprávy.</p>
          )}
          {messages.map((m) => (
            <div
              key={m.id}
              className={`max-w-[85%] rounded-xl px-4 py-2.5 text-sm ${
                m.staff
                  ? "self-start bg-zinc-100 text-zinc-800"
                  : "self-end bg-qplay-red text-white"
              }`}
            >
              <p className="mb-1 flex items-center gap-2 text-xs font-semibold opacity-80">
                {m.authorNick ?? "?"}
                {m.staff && (
                  <span className="rounded bg-white/20 px-1.5 py-0.5 text-[10px] uppercase tracking-wide">
                    staff
                  </span>
                )}
              </p>
              <p className="whitespace-pre-wrap">{m.message}</p>
              <p className="mt-1 text-[11px] opacity-70">{formatDateTime(m.createdAt)}</p>
            </div>
          ))}
        </div>
      </Card>

      {ticket.status !== "CLOSED" && (isOwner || isStaff) && (
        <Card title="Odpovědět">
          <TicketReplyForm ticketId={ticket.id} staff={isStaff && !isOwner} />
        </Card>
      )}

      {canRate && (
        <Card title="Ohodnoť vyřízení ticketu">
          <TicketRatingForm ticketId={ticket.id} />
        </Card>
      )}
    </div>
  );
}
