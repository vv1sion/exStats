package github.io.vv1sion.exStats.storage;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import github.io.vv1sion.exStats.ExStats;
import github.io.vv1sion.exStats.model.PlayerStats;
import github.io.vv1sion.exStats.model.StatsCategory;
import github.io.vv1sion.exStats.model.TopEntry;
import java.io.File;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public final class StatsStorage {

    private static final String CREATE_TABLE = "CREATE TABLE IF NOT EXISTS player_stats ("
        + "uuid VARCHAR(36) NOT NULL PRIMARY KEY, "
        + "kills INT NOT NULL DEFAULT 0, "
        + "deaths INT NOT NULL DEFAULT 0, "
        + "killstreak INT NOT NULL DEFAULT 0)";
    private static final String SELECT_ONE = "SELECT kills, deaths, killstreak FROM player_stats WHERE uuid = ?";

    private final ExStats plugin;
    private final StorageType type;
    private final HikariDataSource dataSource;
    private final ExecutorService executor;
    private final ExecutorService writeExecutor;

    public StatsStorage(ExStats plugin) {
        this.plugin = plugin;
        this.type = StorageType.parse(plugin.getConfig().getString("storage.type", "sqlite"));
        var poolSize = type == StorageType.SQLITE ? 1 : 4;
        this.dataSource = new HikariDataSource(hikariConfig(poolSize));
        var threadFactory = daemonThreadFactory();
        this.executor = Executors.newFixedThreadPool(poolSize, threadFactory);
        this.writeExecutor = type == StorageType.SQLITE ? executor : Executors.newSingleThreadExecutor(threadFactory);
        try (var connection = dataSource.getConnection(); var statement = connection.createStatement()) {
            statement.execute(CREATE_TABLE);
        } catch (SQLException e) {
            close();
            throw new IllegalStateException("Failed to initialize database schema", e);
        }
    }

    public CompletableFuture<PlayerStats> load(UUID id) {
        return CompletableFuture.supplyAsync(() -> {
            try (var connection = dataSource.getConnection(); var statement = connection.prepareStatement(SELECT_ONE)) {
                statement.setString(1, id.toString());
                try (var rs = statement.executeQuery()) {
                    return rs.next()
                        ? new PlayerStats(rs.getInt("kills"), rs.getInt("deaths"), rs.getInt("killstreak"))
                        : PlayerStats.EMPTY;
                }
            } catch (SQLException e) {
                throw new CompletionException("Failed to load stats for " + id, e);
            }
        }, executor);
    }

    public CompletableFuture<List<TopEntry>> top(StatsCategory category, int limit) {
        var sql = "SELECT uuid, kills, deaths, killstreak FROM player_stats ORDER BY "
            + category.orderExpression() + " DESC, kills DESC LIMIT ?";
        return CompletableFuture.supplyAsync(() -> {
            try (var connection = dataSource.getConnection(); var statement = connection.prepareStatement(sql)) {
                statement.setInt(1, limit);
                try (var rs = statement.executeQuery()) {
                    var entries = new ArrayList<TopEntry>();
                    while (rs.next()) {
                        entries.add(new TopEntry(
                            UUID.fromString(rs.getString("uuid")),
                            new PlayerStats(rs.getInt("kills"), rs.getInt("deaths"), rs.getInt("killstreak"))
                        ));
                    }
                    return entries;
                }
            } catch (SQLException e) {
                throw new CompletionException("Failed to load top " + category.displayName(), e);
            }
        }, executor);
    }

    public CompletableFuture<Void> save(UUID id, PlayerStats stats) {
        return saveAll(Map.of(id, stats));
    }

    public CompletableFuture<Void> saveAll(Map<UUID, PlayerStats> snapshot) {
        var copy = Map.copyOf(snapshot);
        return CompletableFuture.runAsync(() -> {
            if (copy.isEmpty()) {
                return;
            }
            try (var connection = dataSource.getConnection()) {
                connection.setAutoCommit(false);
                try (var statement = connection.prepareStatement(type.upsertSql())) {
                    for (var entry : copy.entrySet()) {
                        bind(statement, entry.getKey(), entry.getValue());
                        statement.addBatch();
                    }
                    statement.executeBatch();
                    connection.commit();
                } catch (SQLException e) {
                    connection.rollback();
                    throw e;
                }
            } catch (SQLException e) {
                throw new CompletionException("Failed to save stats for " + copy.size() + " player(s)", e);
            }
        }, writeExecutor);
    }

    public void close() {
        shutdown(writeExecutor);
        shutdown(executor);
        dataSource.close();
    }

    private void shutdown(ExecutorService service) {
        service.shutdown();
        try {
            if (!service.awaitTermination(10, TimeUnit.SECONDS)) {
                plugin.getLogger().warning("Pending database tasks did not finish within 10s, discarding.");
                service.shutdownNow();
            }
        } catch (InterruptedException e) {
            service.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    private static void bind(PreparedStatement statement, UUID id, PlayerStats stats) throws SQLException {
        statement.setString(1, id.toString());
        statement.setInt(2, stats.kills());
        statement.setInt(3, stats.deaths());
        statement.setInt(4, stats.killstreak());
    }

    private HikariConfig hikariConfig(int poolSize) {
        var config = plugin.getConfig();
        var hikari = new HikariConfig();
        hikari.setPoolName("exStats");
        hikari.setMaximumPoolSize(poolSize);
        if (type == StorageType.SQLITE) {
            plugin.getDataFolder().mkdirs();
            var file = new File(plugin.getDataFolder(), config.getString("storage.file", "data.db"));
            hikari.setDriverClassName(org.sqlite.JDBC.class.getName());
            hikari.setJdbcUrl("jdbc:sqlite:" + file.getAbsolutePath());
        } else {
            var section = "storage.mariadb.";
            hikari.setDriverClassName(org.mariadb.jdbc.Driver.class.getName());
            hikari.setJdbcUrl("jdbc:mariadb://" + config.getString(section + "host", "localhost")
                + ":" + config.getInt(section + "port", 3306)
                + "/" + config.getString(section + "database", "exstats"));
            hikari.setUsername(config.getString(section + "user", "root"));
            hikari.setPassword(config.getString(section + "password", ""));
        }
        return hikari;
    }

    private static ThreadFactory daemonThreadFactory() {
        var counter = new AtomicInteger();
        return runnable -> {
            var thread = new Thread(runnable, "exStats-db-" + counter.incrementAndGet());
            thread.setDaemon(true);
            return thread;
        };
    }
}
