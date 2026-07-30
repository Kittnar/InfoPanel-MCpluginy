import Card from "@/components/Card";
import PollCard from "@/components/PollCard";
import CreatePollForm from "@/components/CreatePollForm";
import { apiFetch, ApiRequestError } from "@/lib/api";
import { hasRole, rolesForGroup } from "@/lib/roles";
import type { PlayerProfile, Poll } from "@/lib/types";

export const metadata = { title: "Anketa | QPlay" };

async function loadActivePoll(): Promise<Poll | null> {
  try {
    return await apiFetch<Poll>("/api/polls/active");
  } catch (e) {
    if (e instanceof ApiRequestError && e.status === 404) {
      return null;
    }
    throw e;
  }
}

export default async function AnketaPage() {
  const [profile, poll] = await Promise.all([
    apiFetch<PlayerProfile>("/api/player/me"),
    loadActivePoll(),
  ]);

  const isModerator = hasRole(rolesForGroup(profile.groupName), "MODERATOR");

  return (
    <div className="mx-auto flex max-w-2xl flex-col gap-5">
      <Card title="Anketa">
        {poll ? (
          <PollCard poll={poll} />
        ) : (
          <p className="py-4 text-center text-sm text-zinc-500">Aktuálně neběží žádná anketa.</p>
        )}
      </Card>

      {isModerator && (
        <Card title="Vytvořit novou anketu">
          <CreatePollForm />
        </Card>
      )}
    </div>
  );
}
