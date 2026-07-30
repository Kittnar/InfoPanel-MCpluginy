import {
  Home,
  UserCog,
  KeyRound,
  Ticket as TicketIcon,
  HelpCircle,
  Table2,
  FileWarning,
  PlusSquare,
  Inbox,
  Shield,
  Users,
  Mail,
  Star,
  Search,
  Scale,
  Gift,
  KeySquare,
  UsersRound,
  Server,
  type LucideIcon,
} from "lucide-react";
import type { Role } from "@/lib/roles";

export interface NavItem {
  label: string;
  href: string;
  icon: LucideIcon;
  /** Minimální role potřebná k zobrazení položky v menu - bez ní se nezobrazí vůbec. */
  requiredRole?: Role;
}

export interface NavSection {
  title: string;
  items: NavItem[];
}

export const NAV_SECTIONS: NavSection[] = [
  {
    title: "Hráč",
    items: [
      { label: "Domů", href: "/panel", icon: Home },
      { label: "Změna nicku", href: "/panel/zmena-nicku", icon: UserCog },
      { label: "Změna hesla", href: "/panel/zmena-hesla", icon: KeyRound },
      { label: "Aktivovat VIP kód", href: "/panel/vip", icon: TicketIcon },
      { label: "Anketa", href: "/panel/anketa", icon: HelpCircle },
      { label: "Statistiky", href: "/panel/statistiky", icon: Table2 },
      { label: "Omluvenky", href: "/panel/omluvenky", icon: FileWarning },
    ],
  },
  {
    title: "Podpora",
    items: [
      { label: "Vytvořit ticket", href: "/panel/tickety/novy", icon: PlusSquare },
      { label: "Mé tickety", href: "/panel/tickety", icon: Inbox },
      { label: "Tickety - Admin", href: "/panel/admin/tickety", icon: Shield, requiredRole: "MODERATOR" },
      { label: "Blacklist", href: "/panel/admin/blacklist", icon: Users, requiredRole: "MODERATOR" },
      { label: "Zprávy", href: "/panel/zpravy", icon: Mail },
      { label: "Hodnocení", href: "/panel/hodnoceni", icon: Star },
    ],
  },
  {
    title: "Admin",
    items: [
      { label: "Lookup", href: "/panel/admin/lookup", icon: Search, requiredRole: "MODERATOR" },
      { label: "Unbany", href: "/panel/admin/unbany", icon: Scale, requiredRole: "MODERATOR" },
      { label: "Odměny", href: "/panel/admin/odmeny", icon: Gift, requiredRole: "ADMIN" },
      { label: "VIP Kód generátor", href: "/panel/admin/vip-generator", icon: KeySquare, requiredRole: "ADMIN" },
      { label: "Sessiony", href: "/panel/admin/sessiony", icon: UsersRound, requiredRole: "ADMIN" },
      { label: "Servery", href: "/panel/admin/servery", icon: Server, requiredRole: "ADMIN" },
    ],
  },
];
