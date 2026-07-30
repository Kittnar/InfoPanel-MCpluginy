"use server";

import { revalidatePath } from "next/cache";
import { apiFetch, ApiRequestError } from "@/lib/api";
import type { ActionState } from "@/lib/actions/player";
import type { Ban } from "@/lib/types";

export type { ActionState };

export async function createBanAction(
  _prevState: ActionState,
  formData: FormData,
): Promise<ActionState> {
  const playerNick = String(formData.get("playerNick") ?? "").trim();
  const type = String(formData.get("type") ?? "BAN");
  const reason = String(formData.get("reason") ?? "").trim();
  const durationRaw = String(formData.get("durationHours") ?? "").trim();

  if (!playerNick) {
    return { error: "Zadej nick hráče." };
  }
  if (!reason) {
    return { error: "Zadej důvod." };
  }

  let durationHours: number | null = null;
  if (durationRaw !== "") {
    durationHours = Number(durationRaw);
    if (!Number.isFinite(durationHours) || durationHours <= 0) {
      return { error: "Doba trvání musí být kladné číslo hodin (nebo nech pole prázdné pro permanentní záznam)." };
    }
  }

  try {
    await apiFetch<Ban>("/api/admin/bans", {
      method: "POST",
      body: JSON.stringify({ playerNick, type, reason, durationHours }),
    });
  } catch (e) {
    return { error: e instanceof ApiRequestError ? e.message : "Záznam se nepodařilo vytvořit." };
  }

  revalidatePath("/panel/admin/blacklist");
  revalidatePath("/panel/admin/unbany");
  return { success: `Záznam (${type === "MUTE" ? "mute" : "ban"}) pro hráče "${playerNick}" byl vytvořen.` };
}

export async function revokeBanAction(banId: number, reason: string): Promise<ActionState> {
  if (!reason.trim()) {
    return { error: "Musíš zadat důvod zrušení." };
  }

  try {
    await apiFetch<Ban>(`/api/admin/bans/${banId}/revoke`, {
      method: "POST",
      body: JSON.stringify({ reason }),
    });
  } catch (e) {
    return { error: e instanceof ApiRequestError ? e.message : "Zrušení záznamu se nezdařilo." };
  }

  revalidatePath("/panel/admin/blacklist");
  revalidatePath("/panel/admin/unbany");
  return { success: "Záznam byl zrušen." };
}
