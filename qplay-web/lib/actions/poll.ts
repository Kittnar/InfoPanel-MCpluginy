"use server";

import { revalidatePath } from "next/cache";
import { apiFetch, ApiRequestError } from "@/lib/api";
import type { Poll } from "@/lib/types";

export interface ActionState {
  error?: string;
  success?: string;
}

export async function voteAction(pollId: number, optionId: number): Promise<ActionState> {
  try {
    await apiFetch("/api/polls/" + pollId + "/vote", {
      method: "POST",
      body: JSON.stringify({ optionId }),
    });
  } catch (e) {
    return { error: e instanceof ApiRequestError ? e.message : "Hlasování se nezdařilo." };
  }
  revalidatePath("/panel/anketa");
  return { success: "Hlas byl zaznamenán." };
}

export async function createPollAction(
  _prevState: ActionState,
  formData: FormData,
): Promise<ActionState> {
  const question = String(formData.get("question") ?? "").trim();
  const options = formData
    .getAll("options")
    .map((value) => String(value).trim())
    .filter((value) => value.length > 0);
  const closesAtRaw = String(formData.get("closesAt") ?? "").trim();

  if (!question) {
    return { error: "Zadej znění otázky." };
  }
  if (options.length < 2) {
    return { error: "Anketa musí mít alespoň 2 možnosti." };
  }

  try {
    await apiFetch<Poll>("/api/polls", {
      method: "POST",
      body: JSON.stringify({
        question,
        options,
        closesAt: closesAtRaw ? new Date(closesAtRaw).toISOString() : null,
      }),
    });
  } catch (e) {
    return { error: e instanceof ApiRequestError ? e.message : "Vytvoření ankety se nezdařilo." };
  }
  revalidatePath("/panel/anketa");
  return { success: "Anketa byla vytvořena." };
}

export async function closePollAction(pollId: number): Promise<ActionState> {
  try {
    await apiFetch("/api/polls/" + pollId + "/close", { method: "POST" });
  } catch (e) {
    return { error: e instanceof ApiRequestError ? e.message : "Uzavření ankety se nezdařilo." };
  }
  revalidatePath("/panel/anketa");
  return { success: "Anketa byla uzavřena." };
}
