package github.io.vv1sion.exStats.gui;

import github.io.vv1sion.exStats.ExStats;
import github.io.vv1sion.exStats.model.PlayerStats;
import github.io.vv1sion.exStats.model.StatsCategory;
import github.io.vv1sion.exStats.platform.PlatformAdapter;
import github.io.vv1sion.exStats.platform.Tasks;
import github.io.vv1sion.exStats.text.StatsPlaceholders;
import java.util.UUID;
import java.util.logging.Level;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

public final class StatsGui {

    private static final int SIZE = 27;
    private static final int HEAD_SLOT = 4;
    private static final int KILLS_SLOT = 10;
    private static final int DEATHS_SLOT = 12;
    private static final int KD_SLOT = 14;
    private static final int KILLSTREAK_SLOT = 16;
    private static final int TOP_SLOT = 22;

    private StatsGui() {
    }

    public static void openFor(ExStats plugin, Player viewer, String targetName, UUID targetId) {
        plugin.getCache().resolve(targetId).whenComplete((stats, error) -> Tasks.on(plugin, viewer, () -> {
            if (error != null) {
                plugin.getLogger().log(Level.SEVERE, "Failed to load stats of " + targetId, error);
                viewer.sendMessage(plugin.getLanguage().component("error.load-failed"));
                return;
            }
            if (viewer.isOnline()) {
                open(plugin, viewer, targetName, targetId, stats);
            }
        }));
    }

    private static void open(ExStats plugin, Player viewer, String targetName, UUID targetId, PlayerStats stats) {
        if (PlatformAdapter.isBedrock(viewer)) {
            BedrockStatsForm.open(plugin, viewer, targetName, stats);
            return;
        }
        var resolvers = StatsPlaceholders.of(targetName, stats);
        var holder = new GuiHolder();
        var inventory = Bukkit.createInventory(holder, SIZE, plugin.getLanguage().component("gui.stats.title", resolvers));
        holder.setInventory(inventory);
        GuiSupport.fill(inventory);

        inventory.setItem(HEAD_SLOT, head(plugin, targetId, resolvers));
        inventory.setItem(KILLS_SLOT, GuiSupport.item(plugin, Material.DIAMOND_SWORD, "gui.stats.kills", resolvers));
        inventory.setItem(DEATHS_SLOT, GuiSupport.item(plugin, Material.SKELETON_SKULL, "gui.stats.deaths", resolvers));
        inventory.setItem(KD_SLOT, GuiSupport.item(plugin, Material.EXPERIENCE_BOTTLE, "gui.stats.kd", resolvers));
        inventory.setItem(KILLSTREAK_SLOT, GuiSupport.item(plugin, Material.BLAZE_POWDER, "gui.stats.killstreak", resolvers));
        inventory.setItem(TOP_SLOT, GuiSupport.item(plugin, Material.NETHER_STAR, "gui.stats.top", resolvers));
        holder.onClick(TOP_SLOT, player -> TopGui.open(plugin, player, StatsCategory.KILLS));

        GuiSupport.show(plugin, viewer, inventory);
    }

    private static ItemStack head(ExStats plugin, UUID targetId, TagResolver[] resolvers) {
        var item = new ItemStack(Material.PLAYER_HEAD);
        item.editMeta(SkullMeta.class, meta -> {
            meta.setOwningPlayer(Bukkit.getOfflinePlayer(targetId));
            meta.displayName(plugin.getLanguage().component("gui.stats.head.name", resolvers));
            meta.lore(plugin.getLanguage().componentList("gui.stats.head.lore", resolvers));
        });
        return item;
    }
}
