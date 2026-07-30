import { LogOut } from "lucide-react";
import { logoutAction } from "@/lib/actions/auth";
import type { PlayerProfile } from "@/lib/types";

export default function TopBar({ profile }: { profile: PlayerProfile }) {
  return (
    <header className="flex h-16 shrink-0 items-center justify-between gap-4 bg-topbar px-5 text-zinc-100">
      <div className="text-sm text-zinc-400 lg:hidden">
        <span className="font-black text-qplay-red">QPlay</span>
      </div>
      <div className="hidden text-sm text-zinc-400 lg:block">Online hráči: —</div>

      <div className="flex items-center gap-3">
        <div className="flex h-9 w-9 items-center justify-center rounded-full bg-zinc-700 text-sm font-bold uppercase">
          {profile.nick.slice(0, 2)}
        </div>
        <div className="hidden text-sm leading-tight sm:block">
          <p className="text-zinc-100">{profile.email}</p>
          <p className="text-zinc-400">
            <span className="font-semibold text-qplay-red">{profile.groupName}</span> {profile.nick}
          </p>
        </div>
        <form action={logoutAction}>
          <button
            type="submit"
            className="flex items-center gap-1.5 rounded-lg border border-zinc-700 px-3 py-1.5 text-sm text-zinc-200 transition-colors hover:bg-zinc-800"
          >
            <LogOut size={14} />
            Odhlásit se
          </button>
        </form>
      </div>
    </header>
  );
}
