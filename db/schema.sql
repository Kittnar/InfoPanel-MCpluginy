-- =====================================================================
-- QPlay — sdílené databázové schéma (MySQL 8+)
-- Používá ho jak qplay-plugin (Paper plugin, zapisuje herní data),
-- tak qplay-api (Spring Boot, čte/píše přes webový panel).
-- =====================================================================

CREATE DATABASE IF NOT EXISTS qplay
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE qplay;

-- ---------------------------------------------------------------------
-- Hráči — jádro celého systému, viz obrazovka "Domů" v panelu
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS players (
    uuid                        CHAR(36)      NOT NULL PRIMARY KEY,
    nick                        VARCHAR(16)   NOT NULL,
    email                       VARCHAR(255)  NULL,
    password_hash               VARCHAR(100)  NULL,          -- BCrypt, jen pro přihlášení do panelu
    group_name                  VARCHAR(32)   NOT NULL DEFAULT 'Hráč',
    vip_active                  BOOLEAN       NOT NULL DEFAULT FALSE,
    vip_expires_at               DATETIME      NULL,          -- NULL = nikdy
    coins                       BIGINT        NOT NULL DEFAULT 0,
    crates                      INT           NOT NULL DEFAULT 0,
    last_ip                     VARCHAR(45)   NULL,
    first_login                 DATETIME      NULL,
    last_login                  DATETIME      NULL,
    playtime_seconds            BIGINT        NOT NULL DEFAULT 0,
    allow_passwordless_login    BOOLEAN       NOT NULL DEFAULT TRUE,   -- "Přihlášení na server bez hesla" (jen originály)
    allow_foreign_country       BOOLEAN       NOT NULL DEFAULT TRUE,   -- "Přístup z cizích zemí"
    allow_email_notifications   BOOLEAN       NOT NULL DEFAULT TRUE,   -- "Souhlas s posíláním informací na email"
    created_at                  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at                  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    UNIQUE KEY uq_players_nick (nick),
    UNIQUE KEY uq_players_email (email)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Panelové session — každé přihlášení dostane vlastní session_id, které se
-- vloží jako claim do JWT. Token je sice podepsaný a sám o sobě platný, ale
-- při každém requestu se navíc ověřuje, že jeho session_id tady existuje a
-- není revoked = admin tak může sezení kdykoliv okamžitě zneplatnit
-- (viz obrazovka "Sessiony"), i když by JWT jinak platil dalších X minut.
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS panel_sessions (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id    CHAR(36)     NOT NULL,
    player_uuid   CHAR(36)     NOT NULL,
    ip            VARCHAR(45)  NULL,
    user_agent    VARCHAR(255) NULL,
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at    DATETIME     NOT NULL,
    revoked       BOOLEAN      NOT NULL DEFAULT FALSE,
    revoked_at    DATETIME     NULL,

    KEY idx_sessions_player (player_uuid),
    UNIQUE KEY uq_sessions_session_id (session_id),
    CONSTRAINT fk_sessions_player FOREIGN KEY (player_uuid) REFERENCES players(uuid) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- VIP kódy — generuje admin (VIP Kód generátor), aktivuje hráč v panelu
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS vip_codes (
    code            VARCHAR(32)  NOT NULL PRIMARY KEY,
    duration_days   INT          NULL,        -- NULL = navždy
    coins_bonus     BIGINT       NOT NULL DEFAULT 0,
    crates_bonus    INT          NOT NULL DEFAULT 0,
    created_by       VARCHAR(16)  NULL,
    created_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    used_by          CHAR(36)     NULL,
    used_at          DATETIME     NULL,

    CONSTRAINT fk_vip_used_by FOREIGN KEY (used_by) REFERENCES players(uuid) ON DELETE SET NULL
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Denní / měsíční statistiky (sekce "Odměny - den / měsíc")
-- Plní admin plugin (tickety, screenshare, bany...) — v jádru zatím
-- jen struktura + API pro čtení, zápis doplní budoucí Tickety/Admin modul.
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS staff_daily_stats (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    staff_uuid          CHAR(36)  NOT NULL,
    stat_date            DATE      NOT NULL,
    tickets_count        INT       NOT NULL DEFAULT 0,
    avg_message_length   INT       NOT NULL DEFAULT 0,
    avg_rating           DECIMAL(3,2) NOT NULL DEFAULT 0,
    rating_count          INT       NOT NULL DEFAULT 0,
    screenshares          INT       NOT NULL DEFAULT 0,
    permabans             INT       NOT NULL DEFAULT 0,
    permaunbans            INT       NOT NULL DEFAULT 0,
    tempbans               INT       NOT NULL DEFAULT 0,
    tempunbans              INT       NOT NULL DEFAULT 0,
    mutes                   INT       NOT NULL DEFAULT 0,
    unmutes                  INT       NOT NULL DEFAULT 0,
    coins_earned              BIGINT    NOT NULL DEFAULT 0,

    UNIQUE KEY uq_staff_day (staff_uuid, stat_date),
    CONSTRAINT fk_staff_daily_player FOREIGN KEY (staff_uuid) REFERENCES players(uuid) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Audit log — historie změn (změna nicku, hesla, přepínačů, VIP...)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS audit_log (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    player_uuid   CHAR(36)     NOT NULL,
    action        VARCHAR(64)  NOT NULL,
    detail        VARCHAR(255) NULL,
    ip            VARCHAR(45)  NULL,
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,

    KEY idx_audit_player (player_uuid),
    CONSTRAINT fk_audit_player FOREIGN KEY (player_uuid) REFERENCES players(uuid) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Bany a muty (Blacklist / Unbany) — nahlíží sem i qplay-plugin při
-- přihlašování hráče, aby banovaného hráče odmítl s uvedeným důvodem.
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS bans (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    player_uuid     CHAR(36)     NOT NULL,
    type            VARCHAR(16)  NOT NULL,        -- BAN | MUTE
    reason          VARCHAR(255) NOT NULL,
    moderator_uuid  CHAR(36)     NOT NULL,
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at      DATETIME     NULL,             -- NULL = permanentní
    revoked         BOOLEAN      NOT NULL DEFAULT FALSE,
    revoked_by      CHAR(36)     NULL,
    revoked_at      DATETIME     NULL,
    revoke_reason   VARCHAR(255) NULL,

    KEY idx_bans_player (player_uuid),
    KEY idx_bans_active (player_uuid, type, revoked, expires_at),
    CONSTRAINT fk_bans_player FOREIGN KEY (player_uuid) REFERENCES players(uuid) ON DELETE CASCADE,
    CONSTRAINT fk_bans_moderator FOREIGN KEY (moderator_uuid) REFERENCES players(uuid) ON DELETE CASCADE,
    CONSTRAINT fk_bans_revoked_by FOREIGN KEY (revoked_by) REFERENCES players(uuid) ON DELETE SET NULL
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Podpora — tickety a jejich zprávy
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS tickets (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    player_uuid         CHAR(36)     NOT NULL,
    subject             VARCHAR(120) NOT NULL,
    category            VARCHAR(32)  NOT NULL DEFAULT 'OBECNE',
    status              VARCHAR(16)  NOT NULL DEFAULT 'OPEN',   -- OPEN | ANSWERED | CLOSED
    assigned_staff_uuid CHAR(36)     NULL,
    rating              TINYINT      NULL,                      -- 1-5, vyplní hráč po uzavření
    rating_comment      VARCHAR(255) NULL,
    created_at          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    closed_at           DATETIME     NULL,

    KEY idx_tickets_player (player_uuid),
    KEY idx_tickets_status (status),
    KEY idx_tickets_staff (assigned_staff_uuid),
    CONSTRAINT fk_tickets_player FOREIGN KEY (player_uuid) REFERENCES players(uuid) ON DELETE CASCADE,
    CONSTRAINT fk_tickets_staff FOREIGN KEY (assigned_staff_uuid) REFERENCES players(uuid) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS ticket_messages (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    ticket_id   BIGINT       NOT NULL,
    author_uuid CHAR(36)     NOT NULL,
    is_staff    BOOLEAN      NOT NULL DEFAULT FALSE,
    message     TEXT         NOT NULL,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,

    KEY idx_ticket_messages_ticket (ticket_id),
    CONSTRAINT fk_ticket_messages_ticket FOREIGN KEY (ticket_id) REFERENCES tickets(id) ON DELETE CASCADE,
    CONSTRAINT fk_ticket_messages_author FOREIGN KEY (author_uuid) REFERENCES players(uuid) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Anketa
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS polls (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    question    VARCHAR(255) NOT NULL,
    created_by  CHAR(36)     NOT NULL,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    closes_at   DATETIME     NULL,
    active      BOOLEAN      NOT NULL DEFAULT TRUE,

    CONSTRAINT fk_polls_created_by FOREIGN KEY (created_by) REFERENCES players(uuid) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS poll_options (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    poll_id     BIGINT       NOT NULL,
    label       VARCHAR(120) NOT NULL,
    sort_order  INT          NOT NULL DEFAULT 0,

    KEY idx_poll_options_poll (poll_id),
    CONSTRAINT fk_poll_options_poll FOREIGN KEY (poll_id) REFERENCES polls(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS poll_votes (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    poll_id     BIGINT       NOT NULL,
    option_id   BIGINT       NOT NULL,
    player_uuid CHAR(36)     NOT NULL,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,

    UNIQUE KEY uq_poll_votes_player (poll_id, player_uuid),
    CONSTRAINT fk_poll_votes_poll FOREIGN KEY (poll_id) REFERENCES polls(id) ON DELETE CASCADE,
    CONSTRAINT fk_poll_votes_option FOREIGN KEY (option_id) REFERENCES poll_options(id) ON DELETE CASCADE,
    CONSTRAINT fk_poll_votes_player FOREIGN KEY (player_uuid) REFERENCES players(uuid) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Omluvenky (nepřítomnost staffu)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS staff_excuses (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    staff_uuid    CHAR(36)     NOT NULL,
    date_from     DATE         NOT NULL,
    date_to       DATE         NOT NULL,
    reason        VARCHAR(255) NOT NULL,
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    acknowledged  BOOLEAN      NOT NULL DEFAULT FALSE,
    acknowledged_by CHAR(36)   NULL,

    KEY idx_excuses_staff (staff_uuid),
    CONSTRAINT fk_excuses_staff FOREIGN KEY (staff_uuid) REFERENCES players(uuid) ON DELETE CASCADE,
    CONSTRAINT fk_excuses_ack_by FOREIGN KEY (acknowledged_by) REFERENCES players(uuid) ON DELETE SET NULL
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Zprávy — interní schránka (systémové i staff → hráč zprávy)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS mailbox_messages (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    recipient_uuid CHAR(36)     NOT NULL,
    sender_uuid    CHAR(36)     NULL,               -- NULL = systémová zpráva
    subject        VARCHAR(120) NOT NULL,
    body           TEXT         NOT NULL,
    read_at        DATETIME     NULL,
    created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,

    KEY idx_mailbox_recipient (recipient_uuid),
    CONSTRAINT fk_mailbox_recipient FOREIGN KEY (recipient_uuid) REFERENCES players(uuid) ON DELETE CASCADE,
    CONSTRAINT fk_mailbox_sender FOREIGN KEY (sender_uuid) REFERENCES players(uuid) ON DELETE SET NULL
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Servery — hostované herní instance zobrazené v "Servery" konzoli.
-- Připojovací údaje (ip/port/rcon/log_path) doplní admin po nasazení na
-- konkrétní hosting - do té doby zůstávají prázdné a server se v konzoli
-- zobrazí se stavem UNKNOWN.
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS servers (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    server_uuid       CHAR(36)     NOT NULL,
    name              VARCHAR(64)  NOT NULL,
    host_label        VARCHAR(64)  NULL,             -- např. "301" z hostingového panelu
    ip                VARCHAR(64)  NULL,
    port              INT          NULL,
    rcon_port         INT          NULL,
    rcon_password     VARCHAR(255) NULL,
    log_file_path     VARCHAR(255) NULL,              -- cesta k latest.log na hostu, čte qplay-api
    java_version      VARCHAR(64)  NULL,
    agent_version     VARCHAR(32)  NULL,
    autostart         BOOLEAN      NOT NULL DEFAULT FALSE,
    status            VARCHAR(24)  NOT NULL DEFAULT 'UNKNOWN',  -- UNKNOWN|STARTING|ONLINE|STOPPING|OFFLINE|SUSPENDED|CRASHED
    started_at        DATETIME     NULL,
    created_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    UNIQUE KEY uq_servers_uuid (server_uuid)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Obchod — položky nakupovatelné za herní coiny (VIP dny, crates, coin
-- balíčky). Žádná reálná platební brána - jde o interní ekonomiku, nákup
-- rovnou mění zůstatek hráče stejně jako VIP kódy nebo herní příkazy.
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS shop_items (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(80)  NOT NULL,
    description   VARCHAR(255) NOT NULL,
    type          VARCHAR(16)  NOT NULL,        -- VIP_DAYS | CRATES | COINS
    value         INT          NOT NULL,        -- počet dní VIP / crates / coinů, který nákup přidá
    price_coins   BIGINT       NOT NULL,
    active        BOOLEAN      NOT NULL DEFAULT TRUE,
    sort_order    INT          NOT NULL DEFAULT 0,
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS shop_purchases (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    item_id       BIGINT       NOT NULL,
    player_uuid   CHAR(36)     NOT NULL,
    price_paid    BIGINT       NOT NULL,
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,

    KEY idx_shop_purchases_player (player_uuid),
    CONSTRAINT fk_shop_purchases_item FOREIGN KEY (item_id) REFERENCES shop_items(id) ON DELETE CASCADE,
    CONSTRAINT fk_shop_purchases_player FOREIGN KEY (player_uuid) REFERENCES players(uuid) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Dárkové poukázky — hráč věnuje část svých coinů/crates jinému hráči
-- formou přenosného kódu (podobný princip jako vip_codes, ale vytváří ho
-- kterýkoliv hráč ze svého vlastního zůstatku, ne jen admin).
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS gift_vouchers (
    code           VARCHAR(32)  NOT NULL PRIMARY KEY,
    created_by     CHAR(36)     NOT NULL,
    coins_amount   BIGINT       NOT NULL DEFAULT 0,
    crates_amount  INT          NOT NULL DEFAULT 0,
    message        VARCHAR(140) NULL,
    created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    redeemed_by    CHAR(36)     NULL,
    redeemed_at    DATETIME     NULL,

    KEY idx_gift_vouchers_created_by (created_by),
    CONSTRAINT fk_gift_vouchers_created_by FOREIGN KEY (created_by) REFERENCES players(uuid) ON DELETE CASCADE,
    CONSTRAINT fk_gift_vouchers_redeemed_by FOREIGN KEY (redeemed_by) REFERENCES players(uuid) ON DELETE SET NULL
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Changelog — novinky/aktualizace publikované administrátory, zobrazené
-- hráčům v panelu.
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS changelog_entries (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    title         VARCHAR(120) NOT NULL,
    body          TEXT         NOT NULL,
    tag           VARCHAR(24)  NOT NULL DEFAULT 'ZMENA',   -- NOVINKA | ZMENA | OPRAVA
    published_by  CHAR(36)     NOT NULL,
    published_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_changelog_published_by FOREIGN KEY (published_by) REFERENCES players(uuid) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Demo data pro lokální vývoj (odpovídá screenshotu — "Profikk", Majitel)
-- Heslo pro přihlášení do panelu s tímto demo účtem: changeme123
-- (bcrypt hash níže byl skutečně vygenerován, přihlášení tedy funguje "z krabice"
-- v lokálním docker-compose prostředí - v produkci účet samozřejmě smaž/přenastav)
-- ---------------------------------------------------------------------
INSERT INTO players (
    uuid, nick, email, password_hash, group_name, vip_active, vip_expires_at,
    coins, crates, last_ip, first_login, last_login, playtime_seconds,
    allow_passwordless_login, allow_foreign_country, allow_email_notifications
) VALUES (
    'a5c3147a-8619-4fc2-9613-05331e721075', 'Profikk', 'mail@mail.com',
    '$2b$10$3/9ajTldCLrtDxT3Z4tMc.rcPNhZD/Cx5hc2JBIv9VCg.GNNhsANG', -- bcrypt("changeme123")
    'Majitel', TRUE, NULL,
    1666076, 130, NULL, '2015-05-11 23:39:45', '2024-03-31 00:32:34', 5449023,
    TRUE, TRUE, TRUE
) ON DUPLICATE KEY UPDATE nick = VALUES(nick);

INSERT INTO servers (
    server_uuid, name, host_label, ip, port, rcon_port, rcon_password,
    log_file_path, java_version, agent_version, autostart, status, started_at
) VALUES (
    '5bbe36b2-5389-4ffb-b7bc-7132999071bf', 'worldgeneratoruhc', '301',
    NULL, NULL, NULL, NULL, NULL, 'temurin-21-jdk', '2.12.1', TRUE, 'UNKNOWN', NULL
) ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO shop_items (name, description, type, value, price_coins, active, sort_order) VALUES
    ('VIP na 7 dní', 'Aktivuje VIP status na 7 dní (prodlužuje, pokud už VIP máš).', 'VIP_DAYS', 7, 50000, TRUE, 1),
    ('VIP na 30 dní', 'Aktivuje VIP status na 30 dní (prodlužuje, pokud už VIP máš).', 'VIP_DAYS', 30, 180000, TRUE, 2),
    ('1x Crate', 'Přidá jednu bednu (crate) do tvého inventáře.', 'CRATES', 1, 15000, TRUE, 3),
    ('5x Crate', 'Přidá pět beden (crates) do tvého inventáře - výhodněji než po jedné.', 'CRATES', 5, 65000, TRUE, 4)
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO changelog_entries (title, body, tag, published_by) VALUES
    ('Spuštění nového panelu QPlay', 'Panel prošel kompletní přestavbou - nové sekce Tickety, Blacklist, Anketa, Hodnocení, Zprávy, Omluvenky, Statistiky, Servery a Obchod jsou od teď plně funkční a propojené s Minecraft serverem.', 'NOVINKA', 'a5c3147a-8619-4fc2-9613-05331e721075')
ON DUPLICATE KEY UPDATE title = VALUES(title);
