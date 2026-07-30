import { notFound } from "next/navigation";
import TicketThreadView from "@/components/TicketThreadView";
import { apiFetch, ApiRequestError } from "@/lib/api";
import { rolesForGroup, hasRole } from "@/lib/roles";
import type { PlayerProfile, TicketThread } from "@/lib/types";

export const metadata = { title: "Detail ticketu | QPlay" };

export default async function TicketDetailPage({
  params,
}: {
  params: Promise<{ id: string }>;
}) {
  const { id } = await params;

  const profile = await apiFetch<PlayerProfile>("/api/player/me");
  const isStaff = hasRole(rolesForGroup(profile.groupName), "MODERATOR");

  let thread: TicketThread;
  try {
    thread = await apiFetch<TicketThread>(`/api/tickets/${id}`);
  } catch (e) {
    if (e instanceof ApiRequestError && (e.status === 404 || e.status === 403)) {
      notFound();
    }
    throw e;
  }

  return <TicketThreadView thread={thread} viewerUuid={profile.uuid} isStaff={isStaff} />;
}
