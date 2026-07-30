"use server";

import { revalidatePath } from "next/cache";
import { apiFetch, ApiRequestError } from "@/lib/api";

export interface ActionState {
  error?: string;
  success?: string;
}

export async function createExcuseAction(
  _prevState: ActionState,
  formData: FormData,
): Promise<ActionState> {
  const dateFrom = String(formData.get("dateFrom") ?? "");
  const dateTo = String(formData.get("dateTo") ?? "");
  const reason = String(formData.get("reason") ?? "").trim();

  if (!dateFrom || !dateTo) {
    return { error: "Vyplň období nepřítomnosti." };
  }
  if (!reason) {
    return { error: "Zadej důvod omluvenky." };
  }

  try {
    await apiFetch("/api/excuses", {
      method: "POST",
      body: JSON.stringify({ dateFrom, dateTo, reason }),
    });
  } catch (e) {
    return { error: e instanceof ApiRequestError ? e.message : "Odeslání omluvenky se nezdařilo." };
  }
  revalidatePath("/panel/omluvenky");
  return { success: "Omluvenka byla odeslána." };
}

export async function acknowledgeExcuseAction(excuseId: number): Promise<ActionState> {
  try {
    await apiFetch("/api/excuses/" + excuseId + "/acknowledge", { method: "POST" });
  } catch (e) {
    return { error: e instanceof ApiRequestError ? e.message : "Potvrzení omluvenky se nezdařilo." };
  }
  revalidatePath("/panel/omluvenky");
  return { success: "Omluvenka byla potvrzena." };
}
