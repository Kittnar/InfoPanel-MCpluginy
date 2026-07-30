package cz.qplay.api.server;

/** Odpovídá povoleným hodnotám sloupce {@code servers.status} v db/schema.sql. */
public enum ServerStatus {
    UNKNOWN,
    STARTING,
    ONLINE,
    STOPPING,
    OFFLINE,
    SUSPENDED,
    CRASHED
}
