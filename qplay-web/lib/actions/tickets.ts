"use server";

import { revalidatePath } from "next/cache";
import { redirect } from "next/navigation";
import { apiFetch, ApiRequestError } from "@/lib/api";
import type { ActionState } from "@/lib/actions/player";
import type { Ticket } from "@/lib/types";

export type { ActionState };

export async function createTicketAction(
  _prevState: ActionState,
  formData: FormData,
): Promise<ActionState> {
  const subject = String(formData.get("subject") ?? "").trim();
  const category = String(formData.get("category") ?? "").trim();
  const message = String(formData.get("message") ?? "").trim();

  if (!subject || !category || !message) {
    return { error: "Vyplň prosím předmět, kategorii i zprávu." };
  }

  let ticketId: number;
  try {
    const ticket = await apiFetch<Ticket>("/api/tickets", {
      method: "POST",
      body: JSON.stringify({ subject, category, message }),
    });
    ticketId = ticket.id;
  } catch (e) {
    return { error: e instanceof ApiRequestError ? e.message : "Ticket se nepodařilo založit." };
  }

  revalidatePath("/panel/tickety");
  redirect(`/panel/tickety/${ticketId}`);
}

export async function replyTicketAction(
  ticketId: number,
  staff: boolean,
  _prevState: ActionState,
  formData: FormData,
): Promise<ActionState> {
  const message = String(formData.get("message") ?? "").trim();
  if (!message) {
    return { error: "Napiš prosím zprávu." };
  }

  try {
    await apiFetch<Ticket>(`/api/${staff ? "admin/tickets" : "tickets"}/${ticketId}/reply`, {
      method: "POST",
      body: JSON.stringify({ message }),
    });
  } catch (e) {
    return { error: e instanceof ApiRequestError ? e.message : "Odpověď se nepodařilo odeslat." };
  }

  revalidatePath(`/panel/tickety/${ticketId}`);
  return { success: "Zpráva byla odeslána." };
}

export async function rateTicketAction(
  ticketId: number,
  _prevState: ActionState,
  formData: FormData,
): Promise<ActionState> {
  const rating = Number(formData.get("rating") ?? 0);
  const comment = String(formData.get("comment") ?? "").trim();

  if (!Number.isInteger(rating) || rating < 1 || rating > 5) {
    return { error: "Vyber prosím hodnocení 1-5 hvězdiček." };
  }

  try {
    await apiFetch<Ticket>(`/api/tickets/${ticketId}/rate`, {
      method: "POST",
      body: JSON.stringify({ rating, comment: comment || null }),
    });
  } catch (e) {
    return { error: e instanceof ApiRequestError ? e.message : "Hodnocení se nepodařilo uložit." };
  }

  revalidatePath(`/panel/tickety/${ticketId}`);
  return { success: "Díky za hodnocení!" };
}

export async function assignTicketAction(ticketId: number): Promise<ActionState> {
  try {
    await apiFetch<Ticket>(`/api/admin/tickets/${ticketId}/assign`, { method: "POST" });
  } catch (e) {
    return { error: e instanceof ApiRequestError ? e.message : "Přiřazení se nezdařilo." };
  }
  revalidatePath(`/panel/tickety/${ticketId}`);
  revalidatePath("/panel/admin/tickety");
  return { success: "Ticket byl přiřazen tobě." };
}

export async function closeTicketAction(ticketId: number): Promise<ActionState> {
  try {
    await apiFetch<Ticket>(`/api/admin/tickets/${ticketId}/close`, { method: "POST" });
  } catch (e) {
    return { error: e instanceof ApiRequestError ? e.message : "Uzavření se nezdařilo." };
  }
  revalidatePath(`/panel/tickety/${ticketId}`);
  revalidatePath("/panel/admin/tickety");
  return { success: "Ticket byl uzavřen." };
}
