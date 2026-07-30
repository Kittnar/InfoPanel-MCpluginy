import { NextResponse } from "next/server";
import { apiFetch, ApiRequestError } from "@/lib/api";

export async function POST(request: Request, { params }: { params: Promise<{ id: string }> }) {
  const { id } = await params;
  const body = await request.json().catch(() => null);
  const command = typeof body?.command === "string" ? body.command.trim() : "";

  if (!command) {
    return NextResponse.json({ message: "Zadej příkaz." }, { status: 400 });
  }

  try {
    const data = await apiFetch<{ response: string }>(`/api/admin/servers/${id}/console/command`, {
      method: "POST",
      body: JSON.stringify({ command }),
    });
    return NextResponse.json(data);
  } catch (e) {
    const status = e instanceof ApiRequestError ? e.status : 500;
    const message = e instanceof ApiRequestError ? e.message : "Odeslání příkazu se nezdařilo.";
    return NextResponse.json({ message }, { status });
  }
}
