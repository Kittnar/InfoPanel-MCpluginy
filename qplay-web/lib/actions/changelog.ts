"use server";

import { revalidatePath } from "next/cache";
import { apiFetch, ApiRequestError } from "@/lib/api";
import type { ChangelogEntry } from "@/lib/types";
import type { ActionState } from "@/lib/actions/player";

export async function publishChangelogAction(
  _prevState: ActionState,
  formData: FormData,
): Promise<ActionState> {
  const title = String(formData.get("title") ?? "").trim();
  const body = String(formData.get("body") ?? "").trim();
  const tag = String(formData.get("tag") ?? "").trim();

  if (!title) {
    return { error: "Zadej název záznamu." };
  }
  if (!body) {
    return { error: "Zadej text záznamu." };
  }

  try {
    await apiFetch<ChangelogEntry>("/api/changelog", {
      method: "POST",
      body: JSON.stringify({ title, body, tag }),
    });
  } catch (e) {
    return { error: e instanceof ApiRequestError ? e.message : "Publikování záznamu se nezdařilo." };
  }
  revalidatePath("/panel/changelog");
  return { success: "Záznam byl publikován." };
}
