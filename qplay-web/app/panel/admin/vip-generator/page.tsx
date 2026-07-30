import Card from "@/components/Card";
import VipGeneratorForm from "@/components/VipGeneratorForm";
import VipCodesTable from "@/components/VipCodesTable";
import { requireRole } from "@/lib/auth-guard";
import { apiFetch } from "@/lib/api";
import type { VipCodeAdmin } from "@/lib/types";

export const metadata = { title: "VIP Kód generátor | QPlay" };

export default async function VipGeneratorPage({
  searchParams,
}: {
  searchParams: Promise<{ filter?: string }>;
}) {
  await requireRole("ADMIN");

  const params = await searchParams;
  const filter = params.filter === "used" || params.filter === "unused" ? params.filter : "all";
  const query = filter === "used" ? "?used=true" : filter === "unused" ? "?used=false" : "";

  const codes = await apiFetch<VipCodeAdmin[]>(`/api/admin/vip-codes${query}`);

  return (
    <div className="mx-auto flex max-w-4xl flex-col gap-5">
      <Card title="Vygenerovat VIP kódy">
        <VipGeneratorForm />
      </Card>
      <Card title="Přehled VIP kódů">
        <VipCodesTable codes={codes} filter={filter} />
      </Card>
    </div>
  );
}
