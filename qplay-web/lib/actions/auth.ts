"use server";

import { cookies } from "next/headers";
import { redirect } from "next/navigation";
import { getApiUrl, getCookieName } from "@/lib/api";

export interface LoginState {
  error?: string;
}

const ACCESS_TOKEN_TTL_SECONDS = 15 * 60; // musí odpovídat qplay.jwt.access-token-ttl-minutes v qplay-api

/**
 * Server Action pro přihlašovací formulář (progressive enhancement - funguje
 * i bez JS). Volá qplay-api server-to-server (žádný CORS problém), vytáhne
 * JWT z jeho Set-Cookie hlavičky a znovu ho nastaví jako cookie na doméně
 * Next.js aplikace (BFF vzor) - prohlížeč pak komunikuje jen s tímto originem.
 */
export async function loginAction(
  _prevState: LoginState,
  formData: FormData,
): Promise<LoginState> {
  const email = String(formData.get("email") ?? "").trim();
  const password = String(formData.get("password") ?? "");

  if (!email || !password) {
    return { error: "Vyplň email i heslo." };
  }

  let res: Response;
  try {
    res = await fetch(`${getApiUrl()}/api/auth/login`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ email, password }),
      cache: "no-store",
    });
  } catch {
    return { error: "Server QPlay API není dostupný. Zkus to prosím později." };
  }

  if (!res.ok) {
    const body = await res.json().catch(() => null);
    return { error: body?.message ?? "Přihlášení se nezdařilo." };
  }

  const setCookie = res.headers.get("set-cookie");
  const token = extractCookieValue(setCookie, getCookieName());
  if (!token) {
    return { error: "Přihlášení se nezdařilo (chybí token v odpovědi API)." };
  }

  (await cookies()).set(getCookieName(), token, {
    httpOnly: true,
    secure: process.env.NODE_ENV === "production",
    sameSite: "lax",
    path: "/",
    maxAge: ACCESS_TOKEN_TTL_SECONDS,
  });

  redirect("/panel");
}

export async function logoutAction() {
  (await cookies()).delete(getCookieName());
  redirect("/login");
}

function extractCookieValue(setCookieHeader: string | null, name: string): string | null {
  if (!setCookieHeader) return null;
  const match = setCookieHeader.match(new RegExp(`${name}=([^;]+)`));
  return match ? decodeURIComponent(match[1]) : null;
}
