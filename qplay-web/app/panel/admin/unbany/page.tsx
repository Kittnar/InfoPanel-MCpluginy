import Card from "@/components/Card";
import UnbanyTable from "@/components/UnbanyTable";
import { requireRole } from "@/lib/auth-guard";
import { apiFetch } from "@/lib/api";
import type { Ban } from "@/lib/types";

export const metadata = { title: "Unbany | QPlay" };

export default async function UnbanyPage() {
  await requireRole("MODERATOR");

  const bans = await apiFetch<Ban[]>("/api/admin/bans?active=true");

  return (
    <div className="mx-auto max-w-5xl">
      <Card title="Aktivní bany a muty">
        <UnbanyTable bans={bans} />
      </Card>
    </div>
  );
}
