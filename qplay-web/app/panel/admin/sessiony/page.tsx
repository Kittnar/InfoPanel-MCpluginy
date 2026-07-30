import Card from "@/components/Card";
import SessionsTable from "@/components/SessionsTable";
import { requireRole } from "@/lib/auth-guard";
import { apiFetch } from "@/lib/api";
import type { SessionAdmin } from "@/lib/types";

export const metadata = { title: "Sessiony | QPlay" };

export default async function SessionyPage() {
  await requireRole("ADMIN");

  const sessions = await apiFetch<SessionAdmin[]>("/api/admin/sessions");

  return (
    <div className="mx-auto max-w-5xl">
      <Card title="Panelová sezení">
        <SessionsTable sessions={sessions} />
      </Card>
    </div>
  );
}
