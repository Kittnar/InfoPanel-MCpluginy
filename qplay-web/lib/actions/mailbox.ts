"use server";

import { revalidatePath } from "next/cache";
import { apiFetch, ApiRequestError } from "@/lib/api";

export interface ActionState {
  error?: string;
  success?: string;
}

export async function markMessageReadAction(messageId: number): Promise<ActionState> {
  try {
    await apiFetch("/api/mailbox/" + messageId + "/read", { method: "POST" });
  } catch (e) {
    return { error: e instanceof ApiRequestError ? e.message : "Zprávu se nepodařilo označit jako přečtenou." };
  }
  revalidatePath("/panel/zpravy");
  return { success: "ok" };
}

export async function sendMessageAction(
  _prevState: ActionState,
  formData: FormData,
): Promise<ActionState> {
  const recipientNick = String(formData.get("recipientNick") ?? "").trim();
  const subject = String(formData.get("subject") ?? "").trim();
  const body = String(formData.get("body") ?? "").trim();

  if (!recipientNick || !subject || !body) {
    return { error: "Vyplň příjemce, předmět i text zprávy." };
  }

  try {
    await apiFetch("/api/mailbox/send", {
      method: "POST",
      body: JSON.stringify({ recipientNick, subject, body }),
    });
  } catch (e) {
    return { error: e instanceof ApiRequestError ? e.message : "Odeslání zprávy se nezdařilo." };
  }
  revalidatePath("/panel/zpravy");
  return { success: `Zpráva byla odeslána hráči "${recipientNick}".` };
}
