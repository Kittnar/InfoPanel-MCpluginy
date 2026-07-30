import Card from "@/components/Card";
import MailboxList from "@/components/MailboxList";
import ComposeMessageForm from "@/components/ComposeMessageForm";
import { apiFetch } from "@/lib/api";
import { hasRole, rolesForGroup } from "@/lib/roles";
import type { MailboxMessage, PlayerProfile } from "@/lib/types";

export const metadata = { title: "Zprávy | QPlay" };

export default async function ZpravyPage() {
  const [profile, messages] = await Promise.all([
    apiFetch<PlayerProfile>("/api/player/me"),
    apiFetch<MailboxMessage[]>("/api/mailbox/inbox"),
  ]);

  const isModerator = hasRole(rolesForGroup(profile.groupName), "MODERATOR");

  return (
    <div className="mx-auto flex max-w-2xl flex-col gap-5">
      {isModerator && (
        <Card title="Napsat zprávu hráči">
          <ComposeMessageForm />
        </Card>
      )}

      <Card title="Doručená pošta">
        {messages.length === 0 ? (
          <p className="py-4 text-center text-sm text-zinc-500">Zatím nemáš žádné zprávy.</p>
        ) : (
          <MailboxList messages={messages} />
        )}
      </Card>
    </div>
  );
}
