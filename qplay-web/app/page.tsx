import { redirect } from "next/navigation";
import { cookies } from "next/headers";
import { getCookieName } from "@/lib/api";

export default async function RootPage() {
  const hasToken = (await cookies()).has(getCookieName());
  redirect(hasToken ? "/panel" : "/login");
}
