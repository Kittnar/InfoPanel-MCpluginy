import { NextResponse, type NextRequest } from "next/server";

const COOKIE_NAME = process.env.QPLAY_COOKIE_NAME ?? "qplay_token";

/**
 * Lehká ochrana rout /panel/** - jen ověří přítomnost cookie (Proxy běží
 * v edge/node runtime bez JWT secretu, takže nemůže plně ověřit podpis).
 * Skutečná validace tokenu probíhá na straně qplay-api při každém requestu -
 * pokud je token neplatný/expirovaný, `app/panel/layout.tsx` dostane 401
 * a přesměruje na /login.
 *
 * Pozn.: Next.js 16 přejmenoval konvenci "middleware.ts" na "proxy.ts"
 * (viz https://nextjs.org/docs/app/api-reference/file-conventions/proxy).
 */
export function proxy(request: NextRequest) {
  const hasToken = request.cookies.has(COOKIE_NAME);

  if (!hasToken) {
    return NextResponse.redirect(new URL("/login", request.url));
  }

  return NextResponse.next();
}

export const config = {
  matcher: ["/panel/:path*"],
};
