package cz.qplay.api.security;

/**
 * Hierarchie oprávnění napříč panelem. Vyšší role vždy dědí vše, co umí ta
 * nižší - kontroluje se to přes Spring Security GrantedAuthority, viz
 * {@link cz.qplay.api.config.RoleProperties} pro mapování na herní skupiny.
 */
public enum Role {
    PLAYER,
    MODERATOR,
    ADMIN,
    OWNER
}
