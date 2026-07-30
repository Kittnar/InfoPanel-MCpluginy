import { formatDateTime, formatNumber } from "@/lib/format";
import type { GiftVoucherOwn } from "@/lib/types";

export default function MyVouchersList({ vouchers }: { vouchers: GiftVoucherOwn[] }) {
  if (vouchers.length === 0) {
    return <p className="py-4 text-center text-sm text-zinc-500">Zatím jsi nevytvořil žádnou poukázku.</p>;
  }

  return (
    <div className="overflow-x-auto">
      <table className="w-full min-w-[760px] text-left text-sm">
        <thead>
          <tr className="border-b border-zinc-200 text-xs uppercase tracking-wide text-zinc-500">
            <th className="px-2 py-2">Kód</th>
            <th className="px-2 py-2">Hodnota</th>
            <th className="px-2 py-2">Vzkaz</th>
            <th className="px-2 py-2">Vytvořeno</th>
            <th className="px-2 py-2">Stav</th>
          </tr>
        </thead>
        <tbody>
          {vouchers.map((voucher) => (
            <tr key={voucher.code} className="border-b border-zinc-100 last:border-0">
              <td className="px-2 py-2 font-mono">{voucher.code}</td>
              <td className="px-2 py-2 whitespace-nowrap">
                {formatNumber(voucher.coinsAmount)} coins, {formatNumber(voucher.cratesAmount)} crates
              </td>
              <td className="px-2 py-2 text-zinc-500">{voucher.message ?? "---"}</td>
              <td className="px-2 py-2 whitespace-nowrap">{formatDateTime(voucher.createdAt)}</td>
              <td className="px-2 py-2">
                {voucher.redeemedAt ? (
                  <span className="rounded-md bg-ok px-2 py-1 text-xs font-semibold text-white">
                    Uplatněno uživatelem {voucher.redeemedByNick ?? "?"} · {formatDateTime(voucher.redeemedAt)}
                  </span>
                ) : (
                  <span className="rounded-md bg-zinc-400 px-2 py-1 text-xs font-semibold text-white">
                    Čeká na uplatnění
                  </span>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
