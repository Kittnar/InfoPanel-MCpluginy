import Link from "next/link";
import Card from "@/components/Card";
import ServerStatusBadge from "@/components/ServerStatusBadge";
import ServerForm from "@/components/ServerForm";
import { requireRole } from "@/lib/auth-guard";
import { apiFetch } from "@/lib/api";
import type { ServerInfo } from "@/lib/types";

export const metadata = { title: "Servery | QPlay" };

export default async function ServeryPage() {
  await requireRole("ADMIN");

  const servers = await apiFetch<ServerInfo[]>("/api/admin/servers");

  return (
    <div className="mx-auto flex max-w-5xl flex-col gap-5">
      <Card title="Servery">
        {servers.length === 0 ? (
          <p className="py-6 text-center text-sm text-zinc-500">Zatím není založený žádný server.</p>
        ) : (
          <div className="grid grid-cols-1 gap-3 sm:grid-cols-2">
            {servers.map((server) => (
              <Link
                key={server.id}
                href={`/panel/admin/servery/${server.id}`}
                className="flex flex-col gap-2 rounded-xl border border-zinc-200 p-4 transition-colors hover:border-qplay-red"
              >
                <div className="flex items-center justify-between gap-2">
                  <span className="font-semibold text-zinc-900">{server.name}</span>
                  <ServerStatusBadge status={server.status} />
                </div>
                <span className="text-xs text-zinc-500">
                  Host: {server.hostLabel ?? "---"}
                  {server.ip ? ` • ${server.ip}${server.port ? `:${server.port}` : ""}` : ""}
                </span>
              </Link>
            ))}
          </div>
        )}
      </Card>

      <Card title="Přidat server">
        <ServerForm mode="create" />
      </Card>
    </div>
  );
}
