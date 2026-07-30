"use server";

import { revalidatePath } from "next/cache";
import { apiFetch, ApiRequestError } from "@/lib/api";
import type { ActionState } from "@/lib/actions/player";
import type { PlayerProfile, VipCodeAdmin } from "@/lib/types";

export interface GenerateVipCodesState extends ActionState {
  codes?: string[];
}

export async function generateVipCodesAction(
  _prevState: GenerateVipCodesState,
  formData: FormData,
): Promise<GenerateVipCodesState> {
  const count = Number(formData.get("count") ?? 0);
  const durationRaw = String(formData.get("durationDays") ?? "").trim();
  const coinsBonus = Number(formData.get("coinsBonus") ?? 0);
  const cratesBonus = Number(formData.get("cratesBonus") ?? 0);

  if (!Number.isInteger(count) || count < 1) {
    return { error: "Zadej platný počet kódů (alespoň 1)." };
  }

  try {
    const generated = await apiFetch<VipCodeAdmin[]>("/api/admin/vip-codes", {
      method: "POST",
      body: JSON.stringify({
        count,
        durationDays: durationRaw === "" ? null : Number(durationRaw),
        coinsBonus,
        cratesBonus,
      }),
    });
    revalidatePath("/panel/admin/vip-generator");
    return {
      success: `Vygenerováno ${generated.length} nových VIP kódů.`,
      codes: generated.map((c) => c.code),
    };
  } catch (e) {
    return { error: e instanceof ApiRequestError ? e.message : "Generování kódů se nezdařilo." };
  }
}

export async function revokeVipCodeAction(code: string): Promise<ActionState> {
  try {
    await apiFetch(`/api/admin/vip-codes/${encodeURIComponent(code)}`, { method: "DELETE" });
  } catch (e) {
    return { error: e instanceof ApiRequestError ? e.message : "Zneplatnění kódu se nezdařilo." };
  }
  revalidatePath("/panel/admin/vip-generator");
  return { success: `Kód "${code}" byl zneplatněn.` };
}

export interface GrantState extends ActionState {
  profile?: PlayerProfile;
}

export async function grantAction(
  _prevState: GrantState,
  formData: FormData,
): Promise<GrantState> {
  const playerNick = String(formData.get("playerNick") ?? "").trim();
  const coinsRaw = String(formData.get("coinsDelta") ?? "").trim();
  const cratesRaw = String(formData.get("cratesDelta") ?? "").trim();
  const vipDaysRaw = String(formData.get("vipDays") ?? "").trim();
  const vipForever = formData.get("vipForever") === "on";

  if (!playerNick) {
    return { error: "Zadej nick hráče." };
  }

  try {
    const profile = await apiFetch<PlayerProfile>("/api/admin/grants", {
      method: "POST",
      body: JSON.stringify({
        playerNick,
        coinsDelta: coinsRaw === "" ? null : Number(coinsRaw),
        cratesDelta: cratesRaw === "" ? null : Number(cratesRaw),
        vipDays: vipForever || vipDaysRaw === "" ? null : Number(vipDaysRaw),
        vipForever,
      }),
    });
    return { success: `Odměna byla úspěšně udělena hráči "${profile.nick}".`, profile };
  } catch (e) {
    return { error: e instanceof ApiRequestError ? e.message : "Udělení odměny se nezdařilo." };
  }
}

export async function revokeSessionAction(id: number): Promise<ActionState> {
  try {
    await apiFetch(`/api/admin/sessions/${id}/revoke`, { method: "POST" });
  } catch (e) {
    return { error: e instanceof ApiRequestError ? e.message : "Odvolání sezení se nezdařilo." };
  }
  revalidatePath("/panel/admin/sessiony");
  return { success: "Sezení bylo odvoláno." };
}
