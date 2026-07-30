"use server";

import { revalidatePath } from "next/cache";
import { apiFetch, ApiRequestError } from "@/lib/api";
import type { ActionState } from "@/lib/actions/player";
import type { ServerInfo } from "@/lib/types";

export interface ServerFormPayload {
  name: string;
  hostLabel: string | null;
  ip: string | null;
  port: number | null;
  rconPort: number | null;
  rconPassword: string | null;
  logFilePath: string | null;
  javaVersion: string | null;
  agentVersion: string | null;
  autostart: boolean;
}

export async function createServerAction(payload: ServerFormPayload): Promise<ActionState> {
  try {
    await apiFetch<ServerInfo>("/api/admin/servers", {
      method: "POST",
      body: JSON.stringify(payload),
    });
  } catch (e) {
    return { error: e instanceof ApiRequestError ? e.message : "Vytvoření serveru se nezdařilo." };
  }
  revalidatePath("/panel/admin/servery");
  return { success: "Server byl vytvořen." };
}

export async function updateServerAction(id: number, payload: ServerFormPayload): Promise<ActionState> {
  try {
    await apiFetch<ServerInfo>(`/api/admin/servers/${id}`, {
      method: "PUT",
      body: JSON.stringify(payload),
    });
  } catch (e) {
    return { error: e instanceof ApiRequestError ? e.message : "Uložení změn se nezdařilo." };
  }
  revalidatePath("/panel/admin/servery");
  revalidatePath(`/panel/admin/servery/${id}`);
  return { success: "Změny byly uloženy." };
}

export async function deleteServerAction(id: number): Promise<ActionState> {
  try {
    await apiFetch(`/api/admin/servers/${id}`, { method: "DELETE" });
  } catch (e) {
    return { error: e instanceof ApiRequestError ? e.message : "Smazání serveru se nezdařilo." };
  }
  revalidatePath("/panel/admin/servery");
  return { success: "Server byl smazán." };
}

export async function startServerAction(id: number): Promise<ActionState> {
  try {
    await apiFetch(`/api/admin/servers/${id}/start`, { method: "POST" });
  } catch (e) {
    return { error: e instanceof ApiRequestError ? e.message : "Spuštění se nezdařilo." };
  }
  revalidatePath(`/panel/admin/servery/${id}`);
  return { success: "Požadavek na spuštění byl odeslán." };
}

export async function gracefulShutdownServerAction(id: number): Promise<ActionState> {
  try {
    await apiFetch(`/api/admin/servers/${id}/graceful-shutdown`, { method: "POST" });
  } catch (e) {
    return { error: e instanceof ApiRequestError ? e.message : "Vypnutí se nezdařilo." };
  }
  revalidatePath(`/panel/admin/servery/${id}`);
  return { success: "Požadavek na vypnutí byl odeslán." };
}

export async function suspendServerAction(id: number): Promise<ActionState> {
  try {
    await apiFetch(`/api/admin/servers/${id}/suspend`, { method: "POST" });
  } catch (e) {
    return { error: e instanceof ApiRequestError ? e.message : "Pozastavení se nezdařilo." };
  }
  revalidatePath(`/panel/admin/servery/${id}`);
  return { success: "Server byl pozastaven." };
}

export async function killServerAction(id: number): Promise<ActionState> {
  try {
    await apiFetch(`/api/admin/servers/${id}/kill`, { method: "POST" });
  } catch (e) {
    return { error: e instanceof ApiRequestError ? e.message : "Ukončení se nezdařilo." };
  }
  revalidatePath(`/panel/admin/servery/${id}`);
  return { success: "Server byl ukončen." };
}
