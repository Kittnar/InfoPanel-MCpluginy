"use client";

import { useState, useTransition } from "react";
import { createServerAction, updateServerAction, type ServerFormPayload } from "@/lib/actions/servers";
import type { ServerInfo } from "@/lib/types";

export default function ServerForm({
  mode,
  server,
  onDone,
  onCancel,
}: {
  mode: "create" | "edit";
  server?: ServerInfo;
  onDone?: () => void;
  onCancel?: () => void;
}) {
  const [pending, startTransition] = useTransition();
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  function handleSubmit(formData: FormData) {
    setError(null);
    setSuccess(null);

    const payload: ServerFormPayload = {
      name: String(formData.get("name") ?? "").trim(),
      hostLabel: emptyToNull(formData.get("hostLabel")),
      ip: emptyToNull(formData.get("ip")),
      port: emptyToNumber(formData.get("port")),
      rconPort: emptyToNumber(formData.get("rconPort")),
      rconPassword: emptyToNull(formData.get("rconPassword")),
      logFilePath: emptyToNull(formData.get("logFilePath")),
      javaVersion: emptyToNull(formData.get("javaVersion")),
      agentVersion: emptyToNull(formData.get("agentVersion")),
      autostart: formData.get("autostart") === "on",
    };

    if (!payload.name) {
      setError("Zadej název serveru.");
      return;
    }

    startTransition(async () => {
      const result =
        mode === "create" ? await createServerAction(payload) : await updateServerAction(server!.id, payload);

      if (result.error) {
        setError(result.error);
        return;
      }
      setSuccess(result.success ?? "Uloženo.");
      onDone?.();
    });
  }

  return (
    <form action={handleSubmit} className="flex flex-col gap-4">
      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
        <Field label="Název serveru" name="name" defaultValue={server?.name} required />
        <Field label="Host label" name="hostLabel" defaultValue={server?.hostLabel} placeholder="např. 301" />
        <Field label="IP adresa" name="ip" defaultValue={server?.ip} placeholder="např. 51.68.10.20" />
        <Field label="Port" name="port" type="number" defaultValue={server?.port ?? undefined} />
        <Field label="RCON port" name="rconPort" type="number" defaultValue={server?.rconPort ?? undefined} />
        <Field
          label="RCON heslo"
          name="rconPassword"
          type="password"
          placeholder={mode === "edit" && server?.rconConfigured ? "Ponechat beze změny" : ""}
        />
        <Field
          label="Cesta k log souboru"
          name="logFilePath"
          defaultValue={server?.logFilePath}
          placeholder="/home/mc/301/logs/latest.log"
        />
        <Field label="Java verze" name="javaVersion" defaultValue={server?.javaVersion} placeholder="např. 21.0.3" />
        <Field label="Agent verze" name="agentVersion" defaultValue={server?.agentVersion} placeholder="např. 1.4.2" />
      </div>

      <label className="flex items-center gap-2 text-sm text-zinc-600">
        <input
          type="checkbox"
          name="autostart"
          defaultChecked={server?.autostart}
          className="h-4 w-4 rounded border-zinc-300"
        />
        AutoStart
      </label>

      {error && <p className="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-600">{error}</p>}
      {success && <p className="rounded-lg bg-emerald-50 px-3 py-2 text-sm text-emerald-700">{success}</p>}

      <div className="flex gap-2">
        <button
          type="submit"
          disabled={pending}
          className="rounded-lg bg-qplay-red px-4 py-2.5 text-sm font-semibold text-white transition-colors hover:bg-qplay-red-dark disabled:opacity-60"
        >
          {pending ? "Ukládám…" : mode === "create" ? "Vytvořit server" : "Uložit změny"}
        </button>
        {onCancel && (
          <button
            type="button"
            onClick={onCancel}
            disabled={pending}
            className="rounded-lg border border-zinc-300 px-4 py-2.5 text-sm font-medium text-zinc-700 transition-colors hover:bg-zinc-100 disabled:opacity-50"
          >
            Zrušit
          </button>
        )}
      </div>
    </form>
  );
}

function emptyToNull(value: FormDataEntryValue | null): string | null {
  const s = String(value ?? "").trim();
  return s === "" ? null : s;
}

function emptyToNumber(value: FormDataEntryValue | null): number | null {
  const s = String(value ?? "").trim();
  if (s === "") return null;
  const n = Number(s);
  return Number.isFinite(n) ? n : null;
}

function Field({
  label,
  name,
  type = "text",
  defaultValue,
  placeholder,
  required,
}: {
  label: string;
  name: string;
  type?: string;
  defaultValue?: string | number | null;
  placeholder?: string;
  required?: boolean;
}) {
  return (
    <div className="flex flex-col gap-1.5">
      <label htmlFor={name} className="text-sm font-medium text-zinc-600">
        {label}
      </label>
      <input
        id={name}
        name={name}
        type={type}
        required={required}
        defaultValue={defaultValue ?? ""}
        placeholder={placeholder}
        className="rounded-lg border border-zinc-300 px-3.5 py-2.5 text-sm outline-none focus:border-qplay-red focus:ring-1 focus:ring-qplay-red"
      />
    </div>
  );
}
