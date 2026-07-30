import Card from "@/components/Card";
import ChangeNickForm from "@/components/ChangeNickForm";
import { apiFetch } from "@/lib/api";
import type { PlayerProfile } from "@/lib/types";

export const metadata = { title: "Změna nicku | QPlay" };

export default async function ChangeNickPage() {
  const profile = await apiFetch<PlayerProfile>("/api/player/me");
  return (
    <div className="mx-auto max-w-lg">
      <Card title="Změna nicku">
        <ChangeNickForm currentNick={profile.nick} />
      </Card>
    </div>
  );
}
