package github.io.vv1sion.exStats.command;

import github.io.vv1sion.exStats.ExStats;
import github.io.vv1sion.exStats.gui.TopGui;
import github.io.vv1sion.exStats.model.StatsCategory;
import github.io.vv1sion.exStats.platform.Tasks;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public final class StatsTopCommand implements CommandExecutor, TabCompleter {

    private final ExStats plugin;

    public StatsTopCommand(ExStats plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        var category = StatsCategory.KILLS;
        if (args.length > 0) {
            var parsed = StatsCategory.parse(args[0]);
            if (parsed.isEmpty()) {
                sender.sendMessage(plugin.getLanguage().component("error.unknown-category",
                    Placeholder.unparsed("categories", String.join(", ", categoryNames()))));
                return true;
            }
            category = parsed.get();
        }
        if (sender instanceof Player viewer) {
            TopGui.open(plugin, viewer, category);
        } else {
            sendChatTop(sender, category);
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1) {
            return List.of();
        }
        var prefix = args[0].toLowerCase(Locale.ROOT);
        return categoryNames().stream().filter(name -> name.startsWith(prefix)).toList();
    }

    private void sendChatTop(CommandSender sender, StatsCategory category) {
        var limit = Math.max(1, plugin.getConfig().getInt("top-size", 10));
        plugin.getCache().flush()
            .thenCompose(ignored -> plugin.getStorage().top(category, limit))
            .whenComplete((entries, error) -> Tasks.on(plugin, sender, () -> {
                var language = plugin.getLanguage();
                if (error != null) {
                    plugin.getLogger().log(Level.SEVERE, "Failed to load top list", error);
                    sender.sendMessage(language.component("error.load-failed"));
                    return;
                }
                if (entries.isEmpty()) {
                    sender.sendMessage(language.component("top.empty"));
                    return;
                }
                sender.sendMessage(language.component("top.header",
                    Placeholder.unparsed("limit", String.valueOf(limit)),
                    Placeholder.unparsed("category", category.displayName())));
                var rank = 1;
                for (var entry : entries) {
                    var name = Bukkit.getOfflinePlayer(entry.id()).getName();
                    sender.sendMessage(language.component("top.entry",
                        Placeholder.unparsed("rank", String.valueOf(rank++)),
                        Placeholder.unparsed("player", name != null ? name : entry.id().toString().substring(0, 8)),
                        Placeholder.unparsed("value", category.format(entry.stats()))));
                }
            }));
    }

    private static List<String> categoryNames() {
        return Arrays.stream(StatsCategory.values()).map(StatsCategory::displayName).toList();
    }
}
