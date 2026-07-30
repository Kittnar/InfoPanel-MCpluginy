import Card from "@/components/Card";
import ShopGrid from "@/components/ShopGrid";
import { apiFetch } from "@/lib/api";
import { formatNumber } from "@/lib/format";
import type { PlayerProfile, ShopItem } from "@/lib/types";

export const metadata = { title: "Obchod | QPlay" };

export default async function ObchodPage() {
  const [profile, items] = await Promise.all([
    apiFetch<PlayerProfile>("/api/player/me"),
    apiFetch<ShopItem[]>("/api/shop/items"),
  ]);

  return (
    <div className="mx-auto flex max-w-5xl flex-col gap-5">
      <Card title="Obchod">
        <p className="text-center text-sm text-zinc-500">
          Tvůj zůstatek: <span className="font-semibold text-zinc-900">{formatNumber(profile.coins)} coinů</span>
        </p>
      </Card>

      <ShopGrid items={items} playerCoins={profile.coins} />
    </div>
  );
}
