export function formatDateTime(iso: string | null): string {
  if (!iso) return "---";
  const d = new Date(iso);
  const pad = (n: number) => n.toString().padStart(2, "0");
  return `${pad(d.getDate())}.${pad(d.getMonth() + 1)}.${d.getFullYear()} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`;
}

export function formatPlaytime(totalSeconds: number): string {
  const days = Math.floor(totalSeconds / 86400);
  const hours = Math.floor((totalSeconds % 86400) / 3600);
  const minutes = Math.floor((totalSeconds % 3600) / 60);
  const seconds = Math.floor(totalSeconds % 60);
  const pad = (n: number) => n.toString().padStart(2, "0");
  return `${days} dní ${pad(hours)}:${pad(minutes)}:${pad(seconds)}`;
}

export function formatNumber(n: number): string {
  return new Intl.NumberFormat("cs-CZ").format(n);
}

/** Formátuje čisté datum (LocalDate z API, tvar "yyyy-MM-dd") bez časové složky. */
export function formatDate(iso: string | null): string {
  if (!iso) return "---";
  const [year, month, day] = iso.split("-");
  if (!year || !month || !day) return iso;
  return `${day}.${month}.${year}`;
}
