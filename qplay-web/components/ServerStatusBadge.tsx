const STATUS_COLORS: Record<string, string> = {
  ONLINE: "bg-ok",
  STARTING: "bg-amber-500",
  STOPPING: "bg-amber-500",
  OFFLINE: "bg-zinc-400",
  UNKNOWN: "bg-zinc-400",
  CRASHED: "bg-red-600",
  SUSPENDED: "bg-blue-500",
};

export default function ServerStatusBadge({ status }: { status: string }) {
  const color = STATUS_COLORS[status] ?? "bg-zinc-400";
  return (
    <span className={`rounded-md px-2.5 py-1 text-xs font-semibold text-white ${color}`}>
      {status}
    </span>
  );
}
