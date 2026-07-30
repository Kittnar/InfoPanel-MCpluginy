export type Role = "PLAYER" | "MODERATOR" | "ADMIN" | "OWNER";

/**
 * Musí zůstat v souladu s `qplay-api/src/main/resources/application.yml`
 * (klíč `qplay.roles`) - obě strany mapují herní skupinu na stejnou
 * kumulativní množinu oprávnění. Pokud přidáš novou skupinu na jedné
 * straně, přidej ji i na druhé.
 */
const GROUP_ROLES: Record<string, Role[]> = {
  "Hráč": ["PLAYER"],
  VIP: ["PLAYER"],
  Helper: ["PLAYER", "MODERATOR"],
  "Moderátor": ["PLAYER", "MODERATOR"],
  Admin: ["PLAYER", "MODERATOR", "ADMIN"],
  "Majitel": ["PLAYER", "MODERATOR", "ADMIN", "OWNER"],
};

export function rolesForGroup(groupName: string): Role[] {
  const entry = Object.entries(GROUP_ROLES).find(
    ([key]) => key.toLowerCase() === groupName.toLowerCase(),
  );
  return entry ? entry[1] : ["PLAYER"];
}

export function hasRole(roles: Role[], required: Role): boolean {
  return roles.includes(required);
}
