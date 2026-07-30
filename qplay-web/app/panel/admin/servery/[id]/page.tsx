import { notFound } from "next/navigation";
import Card from "@/components/Card";
import ServerStatusBadge from "@/components/ServerStatusBadge";
import ServerConsole from "@/components/ServerConsole";
import { requireRole } from "@/lib/auth-guard";
import { apiFetch, ApiRequestError } from "@/lib/api";
import type { ServerInfo } from "@/lib/types";

export const metadata = { title: "Detail serveru | QPlay" };

export default async function ServerDetailPage({
  params,
}: {
  params: Promise<{ id: string }>;
}) {
  await requireRole("ADMIN");
  const { id } = await params;

  let server: ServerInfo;
  try {
    server = await apiFetch<ServerInfo>(`/api/admin/servers/${id}`);
  } catch (e) {
    if (e instanceof ApiRequestError && e.status === 404) {
      notFound();
    }
    throw e;
  }

  return (
    <div className="mx-auto flex max-w-5xl flex-col gap-5">
      <Card>
        <div className="mb-5 flex flex-wrap items-center gap-3">
          <h1 className="text-xl font-black tracking-wide text-zinc-900">{server.name.toUpperCase()}</h1>
          <ServerStatusBadge status={server.status} />
        </div>

        <ServerConsole server={server} />
      </Card>
    </div>
  );
}
