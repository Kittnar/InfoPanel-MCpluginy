import Card from "@/components/Card";
import CreateVoucherForm from "@/components/CreateVoucherForm";
import RedeemVoucherForm from "@/components/RedeemVoucherForm";
import MyVouchersList from "@/components/MyVouchersList";
import { apiFetch } from "@/lib/api";
import type { GiftVoucherOwn } from "@/lib/types";

export const metadata = { title: "Dárková poukázka | QPlay" };

export default async function GiftVoucherPage() {
  const vouchers = await apiFetch<GiftVoucherOwn[]>("/api/vouchers/mine");

  return (
    <div className="mx-auto flex max-w-4xl flex-col gap-5">
      <div className="flex flex-col gap-1.5">
        <h1 className="text-xl font-bold text-zinc-900">Dárková poukázka</h1>
        <p className="text-sm text-zinc-500">
          Vytvoř poukázku a vlož do ní část svých coinů nebo crates. Dostaneš jedinečný kód, který můžeš
          poslat kamarádovi třeba na Discordu nebo v herním chatu - ten si ho pak sám uplatní v panelu a
          coiny/crates se mu připíší na účet.
        </p>
      </div>

      <div className="grid grid-cols-1 gap-5 md:grid-cols-2">
        <Card title="Vytvořit poukázku">
          <CreateVoucherForm />
        </Card>

        <Card title="Uplatnit poukázku">
          <RedeemVoucherForm />
        </Card>
      </div>

      <Card title="Moje poukázky">
        <MyVouchersList vouchers={vouchers} />
      </Card>
    </div>
  );
}
