"use client";

import { useEffect, useRef, useState, useTransition, type FormEvent } from "react";
import { useRouter } from "next/navigation";
import { InfoRow } from "@/components/InfoRow";
import ServerForm from "@/components/ServerForm";
import {
  deleteServerAction,
  gracefulShutdownServerAction,
  killServerAction,
  startServerAction,
  suspendServerAction,
} from "@/lib/actions/servers";
import { formatDateTime } from "@/lib/format";
import type { ServerInfo } from "@/lib/types";

const POLL_INTERVAL_MS = 3500;

function formatUptime(totalSeconds: number): string {
  const days = Math.floor(totalSeconds / 86400);
  const hours = Math.floor((totalSeconds % 86400) / 3600);
  const minutes = Math.floor((totalSeconds % 3600) / 60);
  const seconds = Math.floor(totalSeconds % 60);
  return `${days} dní, ${hours} hodin, ${minutes} minut, ${seconds} sekund`;
}

/**
 * Interaktivní část detailu serveru - info řádky, ovládací tlačítka a živá
 * konzole. Musí být klientská komponenta kvůli pollingu logu a pending
 * stavům tlačítek, které Server Component nezvládne.
 */
export default function ServerConsole({ server }: { server: ServerInfo }) {
  const router = useRouter();
  const [editing, setEditing] = useState(false);

  const [actionError, setActionError] = useState<string | null>(null);
  const [pendingAction, setPendingAction] = useState<string | null>(null);
  const [, startTransition] = useTransition();

  const [lines, setLines] = useState<string[]>([]);
  const [logError, setLogError] = useState<string | null>(null);
  const [command, setCommand] = useState("");
  const [sending, setSending] = useState(false);
  const logRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    let cancelled = false;

    async function loadLines() {
      try {
        const res = await fetch(`/api/servers/${server.id}/console`, { cache: "no-store" });
        const body = await res.json();
        if (cancelled) return;
        if (!res.ok) {
          setLogError(body?.message ?? "Log se nepodařilo načíst.");
          return;
        }
        setLogError(null);
        setLines(body.lines ?? []);
      } catch {
        if (!cancelled) setLogError("Log se nepodařilo načíst.");
      }
    }

    loadLines();
    const interval = setInterval(loadLines, POLL_INTERVAL_MS);
    return () => {
      cancelled = true;
      clearInterval(interval);
    };
  }, [server.id]);

  useEffect(() => {
    logRef.current?.scrollTo({ top: logRef.current.scrollHeight });
  }, [lines]);

  function runAction(name: string, action: () => Promise<{ error?: string; success?: string }>) {
    setActionError(null);
    setPendingAction(name);
    startTransition(async () => {
      const result = await action();
      setPendingAction(null);
      if (result.error) {
        setActionError(result.error);
      } else {
        router.refresh();
      }
    });
  }

  function handleDelete() {
    if (!window.confirm(`Opravdu smazat server "${server.name}"? Tuto akci nelze vzít zpět.`)) {
      return;
    }
    setActionError(null);
    setPendingAction("delete");
    startTransition(async () => {
      const result = await deleteServerAction(server.id);
      if (result.error) {
        setPendingAction(null);
        setActionError(result.error);
        return;
      }
      router.push("/panel/admin/servery");
    });
  }

  async function handleSendCommand(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    const trimmed = command.trim();
    if (!trimmed) return;

    setSending(true);
    setLines((prev) => [...prev, `> ${trimmed}`]);
    setCommand("");

    try {
      const res = await fetch(`/api/servers/${server.id}/console/command`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ command: trimmed }),
      });
      const body = await res.json();
      if (!res.ok) {
        setLines((prev) => [...prev, `Chyba: ${body?.message ?? "Příkaz se nepodařilo odeslat."}`]);
      } else if (body.response) {
        setLines((prev) => [...prev, ...String(body.response).split("\n")]);
      }
    } catch {
      setLines((prev) => [...prev, "Chyba: Příkaz se nepodařilo odeslat."]);
    } finally {
      setSending(false);
    }
  }

  if (editing) {
    return (
      <ServerForm
        mode="edit"
        server={server}
        onCancel={() => setEditing(false)}
        onDone={() => {
          setEditing(false);
          router.refresh();
        }}
      />
    );
  }

  const busy = pendingAction !== null;

  return (
    <div className="flex flex-col gap-6">
      <div className="grid grid-cols-1 gap-6 lg:grid-cols-2">
        <div className="flex flex-col">
          <InfoRow label="UUID">
            <span className="font-mono text-xs">{server.serverUuid}</span>
          </InfoRow>
          <InfoRow label="Host">{server.hostLabel ?? "---"}</InfoRow>
          <InfoRow label="IP">
            {server.ip ? `${server.ip}${server.port ? `:${server.port}` : ""}` : "---"}
          </InfoRow>
          <InfoRow label="AutoStart">{server.autostart ? "Ano" : "Ne"}</InfoRow>
          <InfoRow label="Agent Version">{server.agentVersion ?? "---"}</InfoRow>
          <InfoRow label="Java Version">{server.javaVersion ?? "---"}</InfoRow>
          <InfoRow label="Start time">
            <span className="flex flex-col items-end sm:items-end">
              <span>{server.startedAt ? formatDateTime(server.startedAt) : "---"}</span>
              {server.uptimeSeconds != null && (
                <span className="text-xs text-zinc-500">{formatUptime(server.uptimeSeconds)}</span>
              )}
            </span>
          </InfoRow>
          <InfoRow label="RCON">
            {server.rconConfigured ? (server.reachable ? "Dostupný" : "Nastavený, nedostupný") : "Nenastaven"}
          </InfoRow>
        </div>

        <div className="flex flex-col gap-2">
          <button
            type="button"
            onClick={() => setEditing(true)}
            disabled={busy}
            className="rounded-lg border border-zinc-300 px-4 py-2.5 text-sm font-medium text-zinc-700 transition-colors hover:bg-zinc-100 disabled:opacity-50"
          >
            Upravit
          </button>
          <button
            type="button"
            onClick={() => runAction("start", () => startServerAction(server.id))}
            disabled={busy}
            className="rounded-lg bg-blue-600 px-4 py-2.5 text-sm font-semibold text-white transition-colors hover:bg-blue-700 disabled:opacity-60"
          >
            {pendingAction === "start" ? "Spouštím…" : "Start"}
          </button>
          <button
            type="button"
            onClick={() => runAction("graceful", () => gracefulShutdownServerAction(server.id))}
            disabled={busy}
            className="rounded-lg bg-amber-500 px-4 py-2.5 text-sm font-semibold text-white transition-colors hover:bg-amber-600 disabled:opacity-60"
          >
            {pendingAction === "graceful" ? "Vypínám…" : "Graceful shutdown"}
          </button>
          <button
            type="button"
            onClick={() => runAction("suspend", () => suspendServerAction(server.id))}
            disabled={busy}
            className="rounded-lg bg-amber-600 px-4 py-2.5 text-sm font-semibold text-white transition-colors hover:bg-amber-700 disabled:opacity-60"
          >
            {pendingAction === "suspend" ? "Pozastavuji…" : "Suspend"}
          </button>
          <button
            type="button"
            onClick={() => runAction("kill", () => killServerAction(server.id))}
            disabled={busy}
            className="rounded-lg bg-zinc-800 px-4 py-2.5 text-sm font-semibold text-white transition-colors hover:bg-zinc-900 disabled:opacity-60"
          >
            {pendingAction === "kill" ? "Ukončuji…" : "Kill"}
          </button>
          <button
            type="button"
            onClick={handleDelete}
            disabled={busy}
            className="rounded-lg bg-qplay-red px-4 py-2.5 text-sm font-semibold text-white transition-colors hover:bg-qplay-red-dark disabled:opacity-60"
          >
            {pendingAction === "delete" ? "Mažu…" : "Delete"}
          </button>
          {actionError && <p className="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-600">{actionError}</p>}
        </div>
      </div>

      <div className="flex flex-col gap-2">
        <h3 className="text-sm font-semibold text-zinc-900">Konzole</h3>
        <div
          ref={logRef}
          className="h-80 overflow-y-auto rounded-lg bg-black p-3 font-mono text-xs text-emerald-400"
        >
          {logError ? (
            <p className="text-red-400">{logError}</p>
          ) : lines.length === 0 ? (
            <p className="text-zinc-500">Žádné záznamy - buď je log prázdný, nebo cesta k logu není nastavena.</p>
          ) : (
            lines.map((line, i) => (
              <div key={i} className="whitespace-pre-wrap break-all">
                {line}
              </div>
            ))
          )}
        </div>
        <form onSubmit={handleSendCommand} className="flex gap-2">
          <input
            value={command}
            onChange={(e) => setCommand(e.target.value)}
            placeholder="Napiš příkaz…"
            className="flex-1 rounded-lg border border-zinc-300 px-3.5 py-2.5 text-sm font-mono outline-none focus:border-qplay-red focus:ring-1 focus:ring-qplay-red"
          />
          <button
            type="submit"
            disabled={sending || !command.trim()}
            className="rounded-lg bg-qplay-red px-4 py-2.5 text-sm font-semibold text-white transition-colors hover:bg-qplay-red-dark disabled:opacity-60"
          >
            Odeslat
          </button>
        </form>
      </div>
    </div>
  );
}
