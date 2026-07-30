import { NextResponse } from "next/server";
import { apiFetch, ApiRequestError } from "@/lib/api";

/**
 * Tenký proxy handler pro polling konzole z klientské komponenty
 * (ServerConsole) - ta neumí volat server-only apiFetch přímo, takže si přes
 * tuto route jen přeposílá požadavek na qplay-api.
 */
export async function GET(_request: Request, { params }: { params: Promise<{ id: string }> }) {
  const { id } = await params;

  try {
    const data = await apiFetch<{ lines: string[] }>(`/api/admin/servers/${id}/console`);
    return NextResponse.json(data);
  } catch (e) {
    const status = e instanceof ApiRequestError ? e.status : 500;
    const message = e instanceof ApiRequestError ? e.message : "Log se nepodařilo načíst.";
    return NextResponse.json({ message }, { status });
  }
}
