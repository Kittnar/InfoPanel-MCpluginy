import Card from "@/components/Card";
import { InfoRow } from "@/components/InfoRow";
import ToggleRow from "@/components/ToggleRow";
import QuickLinks from "@/components/QuickLinks";
import StatsBlock from "@/components/StatsBlock";
import { MonthFilter, DayFilter } from "@/components/RewardsFilter";
import { apiFetch } from "@/lib/api";
import { formatDateTime, formatNumber, formatPlaytime } from "@/lib/format";
import type { PlayerProfile, StaffStats } from "@/lib/types";
import { EMPTY_STATS } from "@/lib/types";

export const metadata = { title: "Domů | QPlay" };

function currentMonthValue() {
  const now = new Date();
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, "0")}`;
}

function currentDayValue() {
  return new Date().toISOString().slice(0, 10);
}

async function safeStats(path: string): Promise<StaffStats> {
  try {
    return await apiFetch<StaffStats>(path);
  } catch {
    // API/DB zatím nemusí mít pro dané období žádná data (viz README - modul
    // ticketů/admin nástrojů, který tuto tabulku plní, je budoucí rozšíření)
    return EMPTY_STATS;
  }
}

export default async function PanelHomePage({
  searchParams,
}: {
  searchParams: Promise<{ month?: string; day?: string }>;
}) {
  const params = await searchParams;
  const month = params.month ?? currentMonthValue();
  const day = params.day ?? currentDayValue();

  const [profile, monthlyStats, dailyStats] = await Promise.all([
    apiFetch<PlayerProfile>("/api/player/me"),
    safeStats(`/api/stats/monthly?month=${month}`),
    safeStats(`/api/stats/daily?date=${day}`),
  ]);

  return (
    <div className="mx-auto flex max-w-5xl flex-col gap-5">
      <Card title="Základní informace">
        <div className="flex flex-col">
          <InfoRow label="Nick">
            <span className="text-emerald-600">{profile.nick}</span>
          </InfoRow>
          <InfoRow label="Email">{profile.email}</InfoRow>
          <InfoRow label="UUID">
            <span className="font-mono text-xs">{profile.uuid}</span>
          </InfoRow>
          <InfoRow label="Skupina">{profile.groupName}</InfoRow>
          <InfoRow label="VIP výhody">
            <span className={`rounded-md px-2.5 py-1 text-xs font-semibold text-white ${profile.vipActive ? "bg-ok" : "bg-zinc-400"}`}>
              {profile.vipActive ? "Ano" : "Ne"}
            </span>{" "}
            <span className="text-zinc-500">
              (expirace: {profile.vipExpiresAt ? formatDateTime(profile.vipExpiresAt) : "nikdy"})
            </span>
          </InfoRow>
          <InfoRow label="Coins">{formatNumber(profile.coins)}</InfoRow>
          <InfoRow label="Crates">{formatNumber(profile.crates)}</InfoRow>
          <InfoRow label="IP">{profile.lastIp ?? "---"}</InfoRow>
          <InfoRow label="První přihlášení">{formatDateTime(profile.firstLogin)}</InfoRow>
          <InfoRow label="Poslední přihlášení">{formatDateTime(profile.lastLogin)}</InfoRow>

          <ToggleRow
            label="Přihlášení na server bez hesla a zobrazení skinu (POUZE PRO ORIGINÁLKY)"
            field="allowPasswordlessLogin"
            initialValue={profile.allowPasswordlessLogin}
          />
          <ToggleRow
            label="Přístup z cizích zemí"
            field="allowForeignCountry"
            initialValue={profile.allowForeignCountry}
          />
          <ToggleRow
            label="Souhlas s posíláním informací na email"
            field="allowEmailNotifications"
            initialValue={profile.allowEmailNotifications}
          />

          <InfoRow label="Čas strávený na serveru">{formatPlaytime(profile.playtimeSeconds)}</InfoRow>
        </div>
      </Card>

      <QuickLinks />

      <div className="grid grid-cols-1 gap-5 md:grid-cols-2">
        <Card title="Odměny - měsíc">
          <div className="mb-3">
            <MonthFilter current={month} />
          </div>
          <StatsBlock stats={monthlyStats} />
        </Card>

        <Card title="Odměny - den">
          <div className="mb-3">
            <DayFilter current={day} />
          </div>
          <StatsBlock stats={dailyStats} />
        </Card>
      </div>
    </div>
  );
}
