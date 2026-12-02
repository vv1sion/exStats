package github.io.vv1sion.exStats.listener;

import github.io.vv1sion.exStats.ExStats;
import java.util.logging.Level;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;

public final class PlayerPreLoginListener implements Listener {

    private final ExStats plugin;

    public PlayerPreLoginListener(ExStats plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPreLogin(AsyncPlayerPreLoginEvent event) {
        if (event.getLoginResult() != AsyncPlayerPreLoginEvent.Result.ALLOWED) {
            return;
        }
        var id = event.getUniqueId();
        try {
            plugin.getCache().load(id).join();
        } catch (RuntimeException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to load stats of " + event.getName() + ", player is not tracked this session", e);
        }
    }
}
