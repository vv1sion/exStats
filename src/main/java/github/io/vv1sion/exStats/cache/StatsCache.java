package github.io.vv1sion.exStats.cache;

import github.io.vv1sion.exStats.ExStats;
import github.io.vv1sion.exStats.model.PlayerStats;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.UnaryOperator;
import java.util.logging.Level;

public final class StatsCache {

    private final ExStats plugin;
    private final Map<UUID, PlayerStats> stats = new ConcurrentHashMap<>();
    private final Set<UUID> dirty = ConcurrentHashMap.newKeySet();
    private final Map<UUID, CompletableFuture<Void>> pendingSaves = new ConcurrentHashMap<>();

    public StatsCache(ExStats plugin) {
        this.plugin = plugin;
    }

    public CompletableFuture<PlayerStats> load(UUID id) {
        var cached = stats.get(id);
        if (cached != null) {
            return CompletableFuture.completedFuture(cached);
        }
        var pendingSave = pendingSaves.get(id);
        var ready = pendingSave == null ? CompletableFuture.<Void>completedFuture(null) : pendingSave.handle((ignored, error) -> null);
        return ready.thenCompose(ignored -> plugin.getStorage().load(id)).thenApply(loaded -> {
            stats.put(id, loaded);
            return loaded;
        });
    }

    public void discard(UUID id) {
        stats.remove(id);
        dirty.remove(id);
    }

    public Optional<PlayerStats> get(UUID id) {
        return Optional.ofNullable(stats.get(id));
    }

    public CompletableFuture<PlayerStats> resolve(UUID id) {
        var cached = stats.get(id);
        return cached != null ? CompletableFuture.completedFuture(cached) : plugin.getStorage().load(id);
    }

    public Optional<PlayerStats> update(UUID id, UnaryOperator<PlayerStats> change) {
        var updated = stats.computeIfPresent(id, (key, current) -> change.apply(current));
        if (updated != null) {
            dirty.add(id);
        }
        return Optional.ofNullable(updated);
    }

    public CompletableFuture<Void> unload(UUID id) {
        var removed = stats.remove(id);
        if (removed == null || !dirty.remove(id)) {
            return CompletableFuture.completedFuture(null);
        }
        var save = plugin.getStorage().save(id, removed);
        pendingSaves.put(id, save);
        return save.whenComplete((ignored, error) -> {
            pendingSaves.remove(id, save);
            if (error != null) {
                plugin.getLogger().log(Level.SEVERE, "Failed to save stats of " + id + " on quit", error);
            }
        });
    }

    public CompletableFuture<Void> flush() {
        var snapshot = new HashMap<UUID, PlayerStats>();
        for (var id : Set.copyOf(dirty)) {
            if (!dirty.remove(id)) {
                continue;
            }
            var current = stats.get(id);
            if (current != null) {
                snapshot.put(id, current);
            }
        }
        if (snapshot.isEmpty()) {
            return CompletableFuture.completedFuture(null);
        }
        return plugin.getStorage().saveAll(snapshot).whenComplete((ignored, error) -> {
            if (error != null) {
                dirty.addAll(snapshot.keySet());
                plugin.getLogger().log(Level.SEVERE, "Failed to save stats of " + snapshot.size() + " player(s)", error);
            }
        });
    }
}
