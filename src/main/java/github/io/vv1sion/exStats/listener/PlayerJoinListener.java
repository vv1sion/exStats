package github.io.vv1sion.exStats.listener;

import github.io.vv1sion.exStats.ExStats;
import github.io.vv1sion.exStats.platform.Tasks;
import java.util.logging.Level;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public final class PlayerJoinListener implements Listener {

    private final ExStats plugin;

    public PlayerJoinListener(ExStats plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        var player = event.getPlayer();
        var id = player.getUniqueId();
        if (plugin.getCache().get(id).isPresent()) {
            return;
        }
        plugin.getCache().load(id).whenComplete((stats, error) -> {
            if (error == null) {
                return;
            }
            plugin.getLogger().log(Level.SEVERE, "Failed to load stats of " + player.getName(), error);
            Tasks.on(plugin, player, () -> {
                if (player.isOnline()) {
                    player.sendMessage(plugin.getLanguage().component("error.stats-unavailable"));
                }
            });
        });
    }
}
