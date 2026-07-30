import "server-only";
import { cookies } from "next/headers";

const API_URL = process.env.QPLAY_API_URL ?? "http://localhost:8080";
const COOKIE_NAME = process.env.QPLAY_COOKIE_NAME ?? "qplay_token";

export class ApiRequestError extends Error {
  constructor(
    message: string,
    public status: number,
  ) {
    super(message);
  }
}

/**
 * Server-side fetch helper volaný z Server Components / Server Actions.
 * Přeposílá JWT cookie z aktuálního requestu do qplay-api backendu
 * (BFF vzor - prohlížeč komunikuje jen s Next.js, ne přímo s API).
 */
export async function apiFetch<T>(
  path: string,
  init: RequestInit = {},
): Promise<T> {
  const token = (await cookies()).get(COOKIE_NAME)?.value;

  const res = await fetch(`${API_URL}${path}`, {
    ...init,
    headers: {
      "Content-Type": "application/json",
      ...(token ? { Cookie: `${COOKIE_NAME}=${token}` } : {}),
      ...init.headers,
    },
    cache: "no-store",
  });

  if (!res.ok) {
    let message = `Požadavek na API selhal (${res.status})`;
    try {
      const body = await res.json();
      if (body?.message) message = body.message;
    } catch {
      // odpověď nebyla JSON, ponecháme výchozí zprávu
    }
    throw new ApiRequestError(message, res.status);
  }

  if (res.status === 204) {
    return undefined as T;
  }

  return res.json() as Promise<T>;
}

export function getCookieName() {
  return COOKIE_NAME;
}

export function getApiUrl() {
  return API_URL;
}
