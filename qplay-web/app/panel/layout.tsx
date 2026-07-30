import { redirect } from "next/navigation";
import Sidebar from "@/components/Sidebar";
import TopBar from "@/components/TopBar";
import { apiFetch, ApiRequestError } from "@/lib/api";
import { rolesForGroup } from "@/lib/roles";
import type { PlayerProfile } from "@/lib/types";

export default async function PanelLayout({ children }: { children: React.ReactNode }) {
  let profile: PlayerProfile;
  try {
    profile = await apiFetch<PlayerProfile>("/api/player/me");
  } catch (e) {
    if (e instanceof ApiRequestError && (e.status === 401 || e.status === 403)) {
      redirect("/login");
    }
    throw e;
  }

  const roles = rolesForGroup(profile.groupName);

  return (
    <div className="flex min-h-screen">
      <Sidebar roles={roles} />
      <div className="flex min-w-0 flex-1 flex-col">
        <TopBar profile={profile} />
        <main className="flex-1 overflow-y-auto p-4 sm:p-6">{children}</main>
      </div>
    </div>
  );
}
