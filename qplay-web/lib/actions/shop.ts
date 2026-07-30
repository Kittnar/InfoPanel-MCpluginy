"use server";

import { revalidatePath } from "next/cache";
import { apiFetch, ApiRequestError } from "@/lib/api";
import type { PlayerProfile, ShopItem } from "@/lib/types";

export interface ActionState {
  error?: string;
  success?: string;
}

interface PurchaseResult {
  profile: PlayerProfile;
  item: ShopItem;
}

export async function purchaseItemAction(itemId: number): Promise<ActionState> {
  let itemName: string;
  try {
    const result = await apiFetch<PurchaseResult>("/api/shop/purchase", {
      method: "POST",
      body: JSON.stringify({ itemId }),
    });
    itemName = result.item.name;
  } catch (e) {
    return { error: e instanceof ApiRequestError ? e.message : "Nákup se nezdařil." };
  }
  revalidatePath("/panel/obchod");
  revalidatePath("/panel");
  return { success: `Koupeno: ${itemName}.` };
}
