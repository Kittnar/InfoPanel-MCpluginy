export interface PlayerProfile {
  uuid: string;
  nick: string;
  email: string | null;
  groupName: string;
  vipActive: boolean;
  vipExpiresAt: string | null;
  coins: number;
  crates: number;
  lastIp: string | null;
  firstLogin: string | null;
  lastLogin: string | null;
  playtimeSeconds: number;
  allowPasswordlessLogin: boolean;
  allowForeignCountry: boolean;
  allowEmailNotifications: boolean;
}

export interface StaffStats {
  ticketsCount: number;
  avgMessageLength: number;
  avgRating: number;
  ratingCount: number;
  screenshares: number;
  permabans: number;
  permaunbans: number;
  tempbans: number;
  tempunbans: number;
  mutes: number;
  unmutes: number;
  coinsEarned: number;
}

export const EMPTY_STATS: StaffStats = {
  ticketsCount: 0,
  avgMessageLength: 0,
  avgRating: 0,
  ratingCount: 0,
  screenshares: 0,
  permabans: 0,
  permaunbans: 0,
  tempbans: 0,
  tempunbans: 0,
  mutes: 0,
  unmutes: 0,
  coinsEarned: 0,
};

export interface ApiError {
  message: string;
}

export interface PollOptionResult {
  id: number;
  label: string;
  votes: number;
  percentage: number;
}

export interface Poll {
  id: number;
  question: string;
  createdAt: string;
  closesAt: string | null;
  active: boolean;
  votingOpen: boolean;
  options: PollOptionResult[];
  totalVotes: number;
  voted: boolean;
  votedOptionId: number | null;
}

export interface StaffRatingEntry {
  rank: number;
  staffUuid: string;
  staffNick: string;
  avgRating: number;
  ratingCount: number;
}

export interface MailboxMessage {
  id: number;
  senderNick: string;
  subject: string;
  body: string;
  createdAt: string;
  readAt: string | null;
  read: boolean;
}

export interface StaffExcuse {
  id: number;
  staffUuid: string;
  staffNick: string;
  dateFrom: string;
  dateTo: string;
  reason: string;
  createdAt: string;
  acknowledged: boolean;
  acknowledgedByNick: string | null;
}

export interface LeaderboardEntry {
  rank: number;
  nick: string;
  value: number;
}

export interface StatsLeaderboard {
  topCoins: LeaderboardEntry[];
  topPlaytime: LeaderboardEntry[];
  myCoinsRank: number;
  myCoins: number;
  myPlaytimeRank: number;
  myPlaytime: number;
}

export interface VipCodeAdmin {
  code: string;
  durationDays: number | null;
  coinsBonus: number;
  cratesBonus: number;
  createdBy: string | null;
  createdAt: string;
  used: boolean;
  usedBy: string | null;
  usedByNick: string | null;
  usedAt: string | null;
}

export interface SessionAdmin {
  id: number;
  playerUuid: string;
  playerNick: string;
  ip: string | null;
  userAgent: string | null;
  createdAt: string;
  expiresAt: string;
  revoked: boolean;
  revokedAt: string | null;
}

export interface ServerInfo {
  id: number;
  serverUuid: string;
  name: string;
  hostLabel: string | null;
  ip: string | null;
  port: number | null;
  rconPort: number | null;
  rconConfigured: boolean;
  logFilePath: string | null;
  javaVersion: string | null;
  agentVersion: string | null;
  autostart: boolean;
  status: string;
  startedAt: string | null;
  uptimeSeconds: number | null;
  reachable: boolean;
  createdAt: string;
  updatedAt: string;
}

export type BanType = "BAN" | "MUTE";

export interface Ban {
  id: number;
  playerUuid: string;
  playerNick: string | null;
  type: BanType;
  reason: string;
  moderatorUuid: string;
  moderatorNick: string | null;
  createdAt: string;
  expiresAt: string | null;
  permanent: boolean;
  revoked: boolean;
  revokedBy: string | null;
  revokedByNick: string | null;
  revokedAt: string | null;
  revokeReason: string | null;
  active: boolean;
}

export type TicketStatus = "OPEN" | "ANSWERED" | "CLOSED";

export interface Ticket {
  id: number;
  playerUuid: string;
  playerNick: string | null;
  subject: string;
  category: string;
  status: TicketStatus;
  assignedStaffUuid: string | null;
  assignedStaffNick: string | null;
  rating: number | null;
  ratingComment: string | null;
  createdAt: string;
  updatedAt: string;
  closedAt: string | null;
}

export interface TicketMessage {
  id: number;
  authorUuid: string;
  authorNick: string | null;
  staff: boolean;
  message: string;
  createdAt: string;
}

export interface TicketThread {
  ticket: Ticket;
  messages: TicketMessage[];
}

export interface AuditLogEntry {
  id: number;
  action: string;
  detail: string | null;
  ip: string | null;
  createdAt: string;
}

export interface LookupResult {
  profile: PlayerProfile;
  roles: string[];
  bans: Ban[];
  auditLog: AuditLogEntry[];
}

export type ShopItemType = "VIP_DAYS" | "CRATES" | "COINS";

export interface ShopItem {
  id: number;
  name: string;
  description: string;
  type: ShopItemType;
  value: number;
  priceCoins: number;
  active: boolean;
}

export interface GiftVoucherOwn {
  code: string;
  coinsAmount: number;
  cratesAmount: number;
  message: string | null;
  createdAt: string;
  redeemedByNick: string | null;
  redeemedAt: string | null;
}

export interface ChangelogEntry {
  id: number;
  title: string;
  body: string;
  tag: "NOVINKA" | "ZMENA" | "OPRAVA";
  publishedByNick: string | null;
  publishedAt: string;
}
