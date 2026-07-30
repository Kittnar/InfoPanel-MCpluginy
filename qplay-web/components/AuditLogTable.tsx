import { formatDateTime } from "@/lib/format";
import type { AuditLogEntry } from "@/lib/types";

export default function AuditLogTable({ entries }: { entries: AuditLogEntry[] }) {
  if (entries.length === 0) {
    return <p className="px-1 py-6 text-center text-sm text-zinc-400">Žádné záznamy.</p>;
  }

  return (
    <div className="overflow-x-auto">
      <table className="w-full min-w-[640px] text-left text-sm">
        <thead>
          <tr className="border-b border-zinc-200 text-xs uppercase tracking-wide text-zinc-500">
            <th className="px-2 py-2">Akce</th>
            <th className="px-2 py-2">Detail</th>
            <th className="px-2 py-2">IP</th>
            <th className="px-2 py-2">Kdy</th>
          </tr>
        </thead>
        <tbody>
          {entries.map((e) => (
            <tr key={e.id} className="border-b border-zinc-100 last:border-0">
              <td className="px-2 py-2 font-mono text-xs text-zinc-700">{e.action}</td>
              <td className="max-w-[320px] px-2 py-2 text-zinc-600">{e.detail ?? "---"}</td>
              <td className="px-2 py-2">{e.ip ?? "---"}</td>
              <td className="px-2 py-2 whitespace-nowrap">{formatDateTime(e.createdAt)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
