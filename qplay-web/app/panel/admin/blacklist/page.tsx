import Card from "@/components/Card";
import CreateBanForm from "@/components/CreateBanForm";
import BlacklistTable from "@/components/BlacklistTable";
import { requireRole } from "@/lib/auth-guard";
import { apiFetch } from "@/lib/api";
import type { Ban } from "@/lib/types";

export const metadata = { title: "Blacklist | QPlay" };

export default async function BlacklistPage() {
  await requireRole("MODERATOR");

  const bans = await apiFetch<Ban[]>("/api/admin/bans");

  return (
    <div className="mx-auto flex max-w-5xl flex-col gap-5">
      <Card title="Nový ban / mute">
        <CreateBanForm />
      </Card>
      <Card title="Historie banů a mutů">
        <BlacklistTable bans={bans} />
      </Card>
    </div>
  );
}
