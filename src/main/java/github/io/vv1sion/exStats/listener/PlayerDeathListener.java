package github.io.vv1sion.exStats.listener;

import github.io.vv1sion.exStats.ExStats;
import github.io.vv1sion.exStats.model.PlayerStats;
import github.io.vv1sion.exStats.platform.PlatformAdapter;
import github.io.vv1sion.exStats.platform.Tasks;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

public final class PlayerDeathListener implements Listener {

    private final ExStats plugin;

    public PlayerDeathListener(ExStats plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onDeath(PlayerDeathEvent event) {
        var victim = event.getEntity();
        plugin.getCache().update(victim.getUniqueId(), PlayerStats::withDeath);

        var killer = victim.getKiller();
        if (killer != null && !killer.equals(victim) && plugin.getKillCooldown().tryRegister(killer.getUniqueId(), victim.getUniqueId())) {
            plugin.getCache().update(killer.getUniqueId(), PlayerStats::withKill)
                .ifPresent(stats -> {
                    Tasks.on(plugin, killer, () -> playKillSound(killer, stats.killstreak()));
                    plugin.getDiscordWebhook()
                        .announceKillstreak(killer.getName(), killer.getUniqueId(), stats.killstreak());
                });
        }
        plugin.getCache().flush();
    }

    private void playKillSound(Player killer, int streak) {
        var config = plugin.getConfig();
        var interval = Math.max(1, config.getInt("sounds.killstreak-interval", 5));
        if (streak % interval == 0) {
            var pitch = Math.min(2f, 1f + 0.1f * (streak / interval - 1));
            PlatformAdapter.play(killer, config.getString("sounds.killstreak", ""), 1f, pitch);
        } else {
            PlatformAdapter.play(killer, config.getString("sounds.kill", ""), 1f, 1f);
        }
    }
}
