import "server-only";
import { redirect } from "next/navigation";
import { apiFetch } from "@/lib/api";
import { hasRole, rolesForGroup, type Role } from "@/lib/roles";
import type { PlayerProfile } from "@/lib/types";

/**
 * Načte profil přihlášeného hráče a ověří, že má aspoň zadanou roli.
 * Použij na začátku každé admin/staff stránky - při nedostatečném oprávnění
 * přesměruje zpět na Domů (samotná autorizace na úrovni dat je vždy navíc
 * vynucená i na straně qplay-api přes @PreAuthorize, tohle je jen UX vrstva).
 */
export async function requireRole(role: Role): Promise<PlayerProfile> {
  const profile = await apiFetch<PlayerProfile>("/api/player/me");
  const roles = rolesForGroup(profile.groupName);
  if (!hasRole(roles, role)) {
    redirect("/panel");
  }
  return profile;
}
