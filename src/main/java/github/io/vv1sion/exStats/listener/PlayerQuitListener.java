package github.io.vv1sion.exStats.listener;

import github.io.vv1sion.exStats.ExStats;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public final class PlayerQuitListener implements Listener {

    private final ExStats plugin;

    public PlayerQuitListener(ExStats plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.getCache().unload(event.getPlayer().getUniqueId());
    }
}
