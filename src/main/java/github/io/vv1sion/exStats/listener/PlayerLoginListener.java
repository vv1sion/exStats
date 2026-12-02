package github.io.vv1sion.exStats.listener;

import github.io.vv1sion.exStats.ExStats;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerLoginEvent;

public final class PlayerLoginListener implements Listener {

    private final ExStats plugin;

    public PlayerLoginListener(ExStats plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onLogin(PlayerLoginEvent event) {
        var id = event.getPlayer().getUniqueId();
        if (event.getResult() != PlayerLoginEvent.Result.ALLOWED && plugin.getServer().getPlayer(id) == null) {
            plugin.getCache().discard(id);
        }
    }
}
