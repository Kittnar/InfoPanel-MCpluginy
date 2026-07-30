"use server";

import { revalidatePath } from "next/cache";
import { apiFetch, ApiRequestError } from "@/lib/api";
import type { PlayerProfile } from "@/lib/types";

export interface ActionState {
  error?: string;
  success?: string;
}

export async function toggleFieldAction(
  field: "allowPasswordlessLogin" | "allowForeignCountry" | "allowEmailNotifications",
  nextValue: boolean,
): Promise<ActionState> {
  try {
    await apiFetch<PlayerProfile>("/api/player/me/toggles", {
      method: "PATCH",
      body: JSON.stringify({ [field]: nextValue }),
    });
  } catch (e) {
    return { error: e instanceof ApiRequestError ? e.message : "Nepodařilo se uložit změnu." };
  }
  revalidatePath("/panel");
  return { success: "Uloženo." };
}

export async function changeNickAction(
  _prevState: ActionState,
  formData: FormData,
): Promise<ActionState> {
  const newNick = String(formData.get("newNick") ?? "").trim();
  try {
    await apiFetch<PlayerProfile>("/api/player/me/change-nick", {
      method: "POST",
      body: JSON.stringify({ newNick }),
    });
  } catch (e) {
    return { error: e instanceof ApiRequestError ? e.message : "Změna nicku se nezdařila." };
  }
  revalidatePath("/panel");
  return { success: `Nick úspěšně změněn na "${newNick}".` };
}

export async function changePasswordAction(
  _prevState: ActionState,
  formData: FormData,
): Promise<ActionState> {
  const currentPassword = String(formData.get("currentPassword") ?? "");
  const newPassword = String(formData.get("newPassword") ?? "");
  const newPasswordConfirm = String(formData.get("newPasswordConfirm") ?? "");

  if (newPassword !== newPasswordConfirm) {
    return { error: "Nová hesla se neshodují." };
  }
  if (newPassword.length < 8) {
    return { error: "Nové heslo musí mít alespoň 8 znaků." };
  }

  try {
    await apiFetch("/api/player/me/change-password", {
      method: "POST",
      body: JSON.stringify({ currentPassword, newPassword }),
    });
  } catch (e) {
    return { error: e instanceof ApiRequestError ? e.message : "Změna hesla se nezdařila." };
  }
  return { success: "Heslo bylo úspěšně změněno." };
}

export async function activateVipCodeAction(
  _prevState: ActionState,
  formData: FormData,
): Promise<ActionState> {
  const code = String(formData.get("code") ?? "").trim();
  if (!code) {
    return { error: "Zadej VIP kód." };
  }
  try {
    await apiFetch<PlayerProfile>("/api/vip/activate", {
      method: "POST",
      body: JSON.stringify({ code }),
    });
  } catch (e) {
    return { error: e instanceof ApiRequestError ? e.message : "Aktivace kódu se nezdařila." };
  }
  revalidatePath("/panel");
  return { success: `VIP kód "${code}" byl úspěšně aktivován!` };
}
