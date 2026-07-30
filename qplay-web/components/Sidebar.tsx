"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import { NAV_SECTIONS } from "@/lib/nav";
import { hasRole, type Role } from "@/lib/roles";

export default function Sidebar({ roles }: { roles: Role[] }) {
  const pathname = usePathname();

  return (
    <aside className="hidden w-64 shrink-0 flex-col overflow-y-auto bg-sidebar py-4 text-zinc-300 lg:flex">
      <div className="mb-4 flex items-center gap-2 px-5">
        <span className="text-xl font-black tracking-tight text-qplay-red">QPlay</span>
      </div>

      <nav className="flex flex-1 flex-col gap-5 px-3">
        {NAV_SECTIONS.map((section) => {
          const visibleItems = section.items.filter(
            (item) => !item.requiredRole || hasRole(roles, item.requiredRole),
          );
          if (visibleItems.length === 0) return null;

          return (
            <div key={section.title}>
              <p className="mb-1.5 px-2.5 text-[11px] font-semibold uppercase tracking-wider text-zinc-500">
                {section.title}
              </p>
              <ul className="flex flex-col gap-0.5">
                {visibleItems.map((item) => {
                  const active = pathname === item.href;
                  const Icon = item.icon;
                  return (
                    <li key={item.href}>
                      <Link
                        href={item.href}
                        className={`flex items-center gap-2.5 rounded-lg px-2.5 py-2 text-sm transition-colors ${
                          active
                            ? "bg-qplay-red font-medium text-white"
                            : "text-zinc-300 hover:bg-sidebar-hover hover:text-white"
                        }`}
                      >
                        <Icon size={16} className="shrink-0" />
                        <span className="flex-1 truncate">{item.label}</span>
                      </Link>
                    </li>
                  );
                })}
              </ul>
            </div>
          );
        })}
      </nav>
    </aside>
  );
}
