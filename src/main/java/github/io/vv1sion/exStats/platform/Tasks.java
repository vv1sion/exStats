package github.io.vv1sion.exStats.platform;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;

public final class Tasks {

    private Tasks() {
    }

    public static void on(Plugin plugin, CommandSender sender, Runnable action) {
        if (sender instanceof Entity entity) {
            entity.getScheduler().run(plugin, task -> action.run(), null);
        } else {
            plugin.getServer().getGlobalRegionScheduler().execute(plugin, action);
        }
    }
}
