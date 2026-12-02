package github.io.vv1sion.exStats.command;

import github.io.vv1sion.exStats.ExStats;
import github.io.vv1sion.exStats.platform.PlatformAdapter;
import java.util.List;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public final class StatsReloadCommand implements CommandExecutor, TabCompleter {

    private final ExStats plugin;

    public StatsReloadCommand(ExStats plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        plugin.reload();
        sender.sendMessage(plugin.getLanguage().component("reload.done"));
        if (sender instanceof Player player) {
            PlatformAdapter.play(player, plugin.getConfig().getString("sounds.reload", ""), 1f, 1.2f);
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        return List.of();
    }
}
