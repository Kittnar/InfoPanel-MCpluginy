import Card from "@/components/Card";
import GrantForm from "@/components/GrantForm";
import { requireRole } from "@/lib/auth-guard";

export const metadata = { title: "Odměny | QPlay" };

export default async function OdmenyPage() {
  await requireRole("ADMIN");

  return (
    <div className="mx-auto max-w-lg">
      <Card title="Udělit odměnu hráči">
        <GrantForm />
      </Card>
    </div>
  );
}
