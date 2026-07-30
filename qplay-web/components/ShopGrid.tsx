"use client";

import { useState, useTransition } from "react";
import { purchaseItemAction } from "@/lib/actions/shop";
import { formatNumber } from "@/lib/format";
import type { ShopItem, ShopItemType } from "@/lib/types";

const TYPE_LABELS: Record<ShopItemType, string> = {
  VIP_DAYS: "VIP dny",
  CRATES: "Crates",
  COINS: "Coiny",
};

const TYPE_COLORS: Record<ShopItemType, string> = {
  VIP_DAYS: "bg-qplay-red",
  CRATES: "bg-ok",
  COINS: "bg-zinc-400",
};

function ShopItemCard({ item, playerCoins }: { item: ShopItem; playerCoins: number }) {
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);
  const [pending, startTransition] = useTransition();

  const canAfford = playerCoins >= item.priceCoins;

  function buy() {
    setError(null);
    setSuccess(null);
    startTransition(async () => {
      const result = await purchaseItemAction(item.id);
      if (result.error) {
        setError(result.error);
      } else {
        setSuccess(result.success ?? "Nákup proběhl úspěšně.");
      }
    });
  }

  return (
    <section className="flex flex-col gap-3 rounded-2xl border border-zinc-200 bg-white p-5 shadow-sm">
      <div className="flex items-start justify-between gap-2">
        <h3 className="text-base font-semibold text-zinc-900">{item.name}</h3>
        <span className={`shrink-0 rounded-md px-2.5 py-1 text-xs font-semibold text-white ${TYPE_COLORS[item.type]}`}>
          {TYPE_LABELS[item.type]}
        </span>
      </div>

      <p className="flex-1 text-sm text-zinc-500">{item.description}</p>

      <p className="text-lg font-semibold text-zinc-900">{formatNumber(item.priceCoins)} coinů</p>

      {!canAfford && (
        <p className="text-xs font-medium text-qplay-red">Nemáš dostatek coinů na tento nákup.</p>
      )}

      <button
        type="button"
        onClick={buy}
        disabled={pending || !canAfford}
        className="w-full rounded-lg bg-qplay-red px-4 py-2.5 text-sm font-semibold text-white transition-colors hover:bg-qplay-red-dark disabled:cursor-not-allowed disabled:opacity-60"
      >
        {pending ? "Kupuji…" : "Koupit"}
      </button>

      {error && <p className="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-600">{error}</p>}
      {success && <p className="rounded-lg bg-emerald-50 px-3 py-2 text-sm text-emerald-700">{success}</p>}
    </section>
  );
}

export default function ShopGrid({ items, playerCoins }: { items: ShopItem[]; playerCoins: number }) {
  if (items.length === 0) {
    return <p className="py-4 text-center text-sm text-zinc-500">V obchodě aktuálně nejsou žádné položky.</p>;
  }

  return (
    <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3">
      {items.map((item) => (
        <ShopItemCard key={item.id} item={item} playerCoins={playerCoins} />
      ))}
    </div>
  );
}
