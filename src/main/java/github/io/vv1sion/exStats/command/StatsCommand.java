package github.io.vv1sion.exStats.command;

import github.io.vv1sion.exStats.ExStats;
import github.io.vv1sion.exStats.gui.StatsGui;
import github.io.vv1sion.exStats.platform.Tasks;
import github.io.vv1sion.exStats.text.StatsPlaceholders;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.logging.Level;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public final class StatsCommand implements CommandExecutor, TabCompleter {

    private final ExStats plugin;

    public StatsCommand(ExStats plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        var language = plugin.getLanguage();
        if (args.length == 0) {
            if (sender instanceof Player player) {
                showStats(sender, player.getName(), player.getUniqueId());
            } else {
                sender.sendMessage(language.component("error.player-only"));
            }
            return true;
        }
        var online = Bukkit.getPlayerExact(args[0]);
        if (online != null) {
            showStats(sender, online.getName(), online.getUniqueId());
            return true;
        }
        var offline = Bukkit.getOfflinePlayerIfCached(args[0]);
        if (offline == null) {
            sender.sendMessage(language.component("error.unknown-player", Placeholder.unparsed("player", args[0])));
            return true;
        }
        showStats(sender, offline.getName() != null ? offline.getName() : args[0], offline.getUniqueId());
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1) {
            return List.of();
        }
        var prefix = args[0].toLowerCase(Locale.ROOT);
        return Bukkit.getOnlinePlayers().stream()
            .map(Player::getName)
            .filter(name -> name.toLowerCase(Locale.ROOT).startsWith(prefix))
            .toList();
    }

    private void showStats(CommandSender sender, String name, UUID id) {
        if (sender instanceof Player viewer) {
            StatsGui.openFor(plugin, viewer, name, id);
            return;
        }
        plugin.getCache().resolve(id).whenComplete((stats, error) -> Tasks.on(plugin, sender, () -> {
            var language = plugin.getLanguage();
            if (error != null) {
                plugin.getLogger().log(Level.SEVERE, "Failed to load stats of " + id, error);
                sender.sendMessage(language.component("error.load-failed"));
                return;
            }
            language.componentList("stats.lines", StatsPlaceholders.of(name, stats)).forEach(sender::sendMessage);
        }));
    }
}
