package github.io.vv1sion.exStats.placeholder;

import github.io.vv1sion.exStats.ExStats;
import github.io.vv1sion.exStats.model.PlayerStats;
import github.io.vv1sion.exStats.model.StatsCategory;
import java.util.Locale;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class StatsExpansion extends PlaceholderExpansion {

    private final ExStats plugin;

    public StatsExpansion(ExStats plugin) {
        this.plugin = plugin;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "exstats";
    }

    @Override
    public @NotNull String getAuthor() {
        return String.join(", ", plugin.getPluginMeta().getAuthors());
    }

    @Override
    public @NotNull String getVersion() {
        return plugin.getPluginMeta().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public @Nullable String onRequest(OfflinePlayer player, @NotNull String params) {
        if (player == null) {
            return "";
        }
        var category = StatsCategory.parse(params.toLowerCase(Locale.ROOT));
        if (category.isEmpty()) {
            return null;
        }
        var stats = plugin.getCache().get(player.getUniqueId()).orElse(PlayerStats.EMPTY);
        return category.get().format(stats);
    }
}
