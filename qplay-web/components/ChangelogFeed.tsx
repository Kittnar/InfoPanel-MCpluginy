import { formatDateTime } from "@/lib/format";
import type { ChangelogEntry } from "@/lib/types";

const TAG_COLORS: Record<ChangelogEntry["tag"], string> = {
  NOVINKA: "bg-emerald-500",
  ZMENA: "bg-blue-500",
  OPRAVA: "bg-amber-500",
};

const TAG_LABELS: Record<ChangelogEntry["tag"], string> = {
  NOVINKA: "Novinka",
  ZMENA: "Změna",
  OPRAVA: "Oprava",
};

export default function ChangelogFeed({ entries }: { entries: ChangelogEntry[] }) {
  if (entries.length === 0) {
    return <p className="py-4 text-center text-sm text-zinc-500">Zatím tu nejsou žádné záznamy.</p>;
  }

  return (
    <div className="flex flex-col gap-4">
      {entries.map((entry) => (
        <article
          key={entry.id}
          className="rounded-2xl border border-zinc-200 bg-white p-5 shadow-sm"
        >
          <div className="mb-2 flex items-center gap-2">
            <span className={`rounded-md px-2.5 py-1 text-xs font-semibold text-white ${TAG_COLORS[entry.tag]}`}>
              {TAG_LABELS[entry.tag]}
            </span>
            <h3 className="text-base font-semibold text-zinc-900">{entry.title}</h3>
          </div>
          <p className="whitespace-pre-line text-sm text-zinc-700">{entry.body}</p>
          <p className="mt-3 text-xs text-zinc-400">
            publikoval {entry.publishedByNick ?? "systém"} · {formatDateTime(entry.publishedAt)}
          </p>
        </article>
      ))}
    </div>
  );
}
