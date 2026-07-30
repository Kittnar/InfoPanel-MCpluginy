import Card from "@/components/Card";
import TicketsList from "@/components/TicketsList";
import { apiFetch } from "@/lib/api";
import type { Ticket } from "@/lib/types";

export const metadata = { title: "Mé tickety | QPlay" };

export default async function MyTicketsPage() {
  const tickets = await apiFetch<Ticket[]>("/api/tickets");

  return (
    <div className="mx-auto max-w-3xl">
      <Card title="Mé tickety">
        <TicketsList tickets={tickets} />
      </Card>
    </div>
  );
}
