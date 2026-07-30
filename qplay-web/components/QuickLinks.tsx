import Link from "next/link";
import { List, Star, Store, Ticket } from "lucide-react";

const LINKS = [
  { label: "Changelog", href: "/panel/changelog", icon: List },
  { label: "Jak si koupit VIP?", href: "/panel/vip", icon: Star },
  { label: "Obchod", href: "/panel/obchod", icon: Store },
  { label: "Dárková poukázka", href: "/panel/darkova-poukazka", icon: Ticket },
];

export default function QuickLinks() {
  return (
    <div className="grid grid-cols-2 gap-3 sm:grid-cols-4">
      {LINKS.map(({ label, href, icon: Icon }) => (
        <Link
          key={label}
          href={href}
          className="flex flex-col items-center justify-center gap-2 rounded-xl border border-zinc-200 bg-white px-4 py-6 text-center transition-colors hover:border-qplay-red/40 hover:bg-red-50/40"
        >
          <Icon size={20} className="text-zinc-700" />
          <span className="text-sm font-medium text-zinc-700">{label}</span>
        </Link>
      ))}
    </div>
  );
}
