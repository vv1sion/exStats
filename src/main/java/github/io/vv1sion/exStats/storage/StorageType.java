package github.io.vv1sion.exStats.storage;

import java.util.Locale;

enum StorageType {
    SQLITE(
        "INSERT INTO player_stats (uuid, kills, deaths, killstreak) VALUES (?, ?, ?, ?) "
            + "ON CONFLICT(uuid) DO UPDATE SET kills = excluded.kills, deaths = excluded.deaths, killstreak = excluded.killstreak"
    ),
    MARIADB(
        "INSERT INTO player_stats (uuid, kills, deaths, killstreak) VALUES (?, ?, ?, ?) "
            + "ON DUPLICATE KEY UPDATE kills = VALUES(kills), deaths = VALUES(deaths), killstreak = VALUES(killstreak)"
    );

    private final String upsertSql;

    StorageType(String upsertSql) {
        this.upsertSql = upsertSql;
    }

    String upsertSql() {
        return upsertSql;
    }

    static StorageType parse(String value) {
        try {
            return valueOf(value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Unknown storage.type '" + value + "', expected sqlite or mariadb", e);
        }
    }
}
