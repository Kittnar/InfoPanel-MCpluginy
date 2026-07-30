"use server";

import { revalidatePath } from "next/cache";
import { apiFetch, ApiRequestError } from "@/lib/api";
import type { ActionState } from "@/lib/actions/player";

interface RedeemResponse {
  profile: { coins: number; crates: number };
  coinsAmount: number;
  cratesAmount: number;
}

export interface CreateVoucherState extends ActionState {
  code?: string;
}

export async function createVoucherAction(
  _prevState: CreateVoucherState,
  formData: FormData,
): Promise<CreateVoucherState> {
  const coinsAmount = Number(formData.get("coinsAmount") ?? 0);
  const cratesAmount = Number(formData.get("cratesAmount") ?? 0);
  const message = String(formData.get("message") ?? "").trim();

  if (!Number.isFinite(coinsAmount) || coinsAmount < 0 || !Number.isFinite(cratesAmount) || cratesAmount < 0) {
    return { error: "Zadej platné množství coinů a crates." };
  }
  if (coinsAmount <= 0 && cratesAmount <= 0) {
    return { error: "Poukázka musí obsahovat aspoň nějaké coiny nebo crates." };
  }

  try {
    const voucher = await apiFetch<{ code: string }>("/api/vouchers", {
      method: "POST",
      body: JSON.stringify({
        coinsAmount,
        cratesAmount,
        message: message === "" ? null : message,
      }),
    });
    revalidatePath("/panel/darkova-poukazka");
    revalidatePath("/panel");
    return { success: "Poukázka byla vytvořena.", code: voucher.code };
  } catch (e) {
    return { error: e instanceof ApiRequestError ? e.message : "Vytvoření poukázky se nezdařilo." };
  }
}

export async function redeemVoucherAction(
  _prevState: ActionState,
  formData: FormData,
): Promise<ActionState> {
  const code = String(formData.get("code") ?? "").trim();
  if (!code) {
    return { error: "Zadej kód poukázky." };
  }

  try {
    const result = await apiFetch<RedeemResponse>("/api/vouchers/redeem", {
      method: "POST",
      body: JSON.stringify({ code }),
    });
    revalidatePath("/panel/darkova-poukazka");
    revalidatePath("/panel");
    return {
      success: `Poukázka uplatněna! Připsáno ${result.coinsAmount} coinů a ${result.cratesAmount} crates.`,
    };
  } catch (e) {
    return { error: e instanceof ApiRequestError ? e.message : "Uplatnění poukázky se nezdařilo." };
  }
}
