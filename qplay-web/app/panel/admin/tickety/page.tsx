import Card from "@/components/Card";
import AdminTicketQueue from "@/components/AdminTicketQueue";
import { requireRole } from "@/lib/auth-guard";
import { apiFetch } from "@/lib/api";
import type { Ticket } from "@/lib/types";

export const metadata = { title: "Tickety - Admin | QPlay" };

export default async function AdminTicketsPage({
  searchParams,
}: {
  searchParams: Promise<{ status?: string }>;
}) {
  await requireRole("MODERATOR");

  const params = await searchParams;
  const filter = ["OPEN", "ANSWERED", "CLOSED"].includes(params.status ?? "") ? params.status! : "all";
  const query = filter === "all" ? "" : `?status=${filter}`;

  const tickets = await apiFetch<Ticket[]>(`/api/admin/tickets${query}`);

  return (
    <div className="mx-auto max-w-4xl">
      <Card title="Tickety - fronta staffu">
        <AdminTicketQueue tickets={tickets} filter={filter} />
      </Card>
    </div>
  );
}
