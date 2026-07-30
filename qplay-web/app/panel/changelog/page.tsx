import Card from "@/components/Card";
import PublishChangelogForm from "@/components/PublishChangelogForm";
import ChangelogFeed from "@/components/ChangelogFeed";
import { apiFetch } from "@/lib/api";
import { hasRole, rolesForGroup } from "@/lib/roles";
import type { ChangelogEntry, PlayerProfile } from "@/lib/types";

export const metadata = { title: "Changelog | QPlay" };

export default async function ChangelogPage() {
  const [profile, entries] = await Promise.all([
    apiFetch<PlayerProfile>("/api/player/me"),
    apiFetch<ChangelogEntry[]>("/api/changelog"),
  ]);

  const isAdmin = hasRole(rolesForGroup(profile.groupName), "ADMIN");

  return (
    <div className="mx-auto flex max-w-2xl flex-col gap-5">
      <h1 className="text-xl font-black tracking-wide text-zinc-900">Changelog</h1>

      {isAdmin && (
        <Card title="Přidat záznam">
          <PublishChangelogForm />
        </Card>
      )}

      <ChangelogFeed entries={entries} />
    </div>
  );
}
