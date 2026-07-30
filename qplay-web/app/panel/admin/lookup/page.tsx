import Card from "@/components/Card";
import { InfoRow } from "@/components/InfoRow";
import LookupSearchForm from "@/components/LookupSearchForm";
import BlacklistTable from "@/components/BlacklistTable";
import AuditLogTable from "@/components/AuditLogTable";
import { requireRole } from "@/lib/auth-guard";
import { apiFetch, ApiRequestError } from "@/lib/api";
import { formatDateTime, formatNumber, formatPlaytime } from "@/lib/format";
import type { LookupResult } from "@/lib/types";

export const metadata = { title: "Lookup | QPlay" };

export default async function LookupPage({
  searchParams,
}: {
  searchParams: Promise<{ query?: string }>;
}) {
  await requireRole("MODERATOR");

  const params = await searchParams;
  const query = (params.query ?? "").trim();

  let result: LookupResult | null = null;
  let notFoundMessage: string | null = null;

  if (query) {
    try {
      result = await apiFetch<LookupResult>(`/api/admin/lookup?query=${encodeURIComponent(query)}`);
    } catch (e) {
      if (e instanceof ApiRequestError && e.status === 404) {
        notFoundMessage = e.message;
      } else {
        throw e;
      }
    }
  }

  return (
    <div className="mx-auto flex max-w-4xl flex-col gap-5">
      <Card title="Lookup">
        <LookupSearchForm initialQuery={query} />
        {notFoundMessage && (
          <p className="mt-3 rounded-lg bg-red-50 px-3 py-2 text-sm text-red-600">{notFoundMessage}</p>
        )}
      </Card>

      {result && (
        <>
          <Card title="Profil hráče">
            <div className="flex flex-col">
              <InfoRow label="Nick">{result.profile.nick}</InfoRow>
              <InfoRow label="UUID">
                <span className="font-mono text-xs">{result.profile.uuid}</span>
              </InfoRow>
              <InfoRow label="Email">{result.profile.email ?? "---"}</InfoRow>
              <InfoRow label="Skupina">{result.profile.groupName}</InfoRow>
              <InfoRow label="Role">{result.roles.join(", ")}</InfoRow>
              <InfoRow label="VIP">
                {result.profile.vipActive
                  ? `Ano (do ${result.profile.vipExpiresAt ? formatDateTime(result.profile.vipExpiresAt) : "navždy"})`
                  : "Ne"}
              </InfoRow>
              <InfoRow label="Coins">{formatNumber(result.profile.coins)}</InfoRow>
              <InfoRow label="Crates">{formatNumber(result.profile.crates)}</InfoRow>
              <InfoRow label="Poslední IP">{result.profile.lastIp ?? "---"}</InfoRow>
              <InfoRow label="První přihlášení">{formatDateTime(result.profile.firstLogin)}</InfoRow>
              <InfoRow label="Poslední přihlášení">{formatDateTime(result.profile.lastLogin)}</InfoRow>
              <InfoRow label="Čas na serveru">{formatPlaytime(result.profile.playtimeSeconds)}</InfoRow>
            </div>
          </Card>

          <Card title="Historie banů a mutů">
            <BlacklistTable bans={result.bans} />
          </Card>

          <Card title="Audit log (posledních 25)">
            <AuditLogTable entries={result.auditLog} />
          </Card>
        </>
      )}
    </div>
  );
}
