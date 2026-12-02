package github.io.vv1sion.exStats.gui;

import github.io.vv1sion.exStats.ExStats;
import github.io.vv1sion.exStats.model.StatsCategory;
import github.io.vv1sion.exStats.model.TopEntry;
import github.io.vv1sion.exStats.platform.PlatformAdapter;
import github.io.vv1sion.exStats.platform.Tasks;
import github.io.vv1sion.exStats.text.StatsPlaceholders;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Level;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

public final class TopGui {

    private static final int SIZE = 54;
    private static final int[] ENTRY_SLOTS = {10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 31, 32, 33, 34};
    private static final int BACK_SLOT = 45;
    private static final int FIRST_CATEGORY_SLOT = 47;

    private TopGui() {
    }

    public static void open(ExStats plugin, Player viewer, StatsCategory category) {
        var limit = Math.min(Math.max(1, plugin.getConfig().getInt("top-size", 10)), ENTRY_SLOTS.length);
        plugin.getCache().flush()
            .thenCompose(ignored -> plugin.getStorage().top(category, limit))
            .whenComplete((entries, error) -> Tasks.on(plugin, viewer, () -> {
                if (error != null) {
                    plugin.getLogger().log(Level.SEVERE, "Failed to load top list", error);
                    viewer.sendMessage(plugin.getLanguage().component("error.load-failed"));
                    return;
                }
                if (viewer.isOnline()) {
                    render(plugin, viewer, category, entries);
                }
            }));
    }

    private static void render(ExStats plugin, Player viewer, StatsCategory selected, List<TopEntry> entries) {
        if (PlatformAdapter.isBedrock(viewer)) {
            BedrockTopForm.open(plugin, viewer, selected, entries);
            return;
        }
        var categoryResolver = Placeholder.unparsed("category", selected.displayName());
        var holder = new GuiHolder();
        var inventory = Bukkit.createInventory(holder, SIZE, plugin.getLanguage().component("gui.top.title", categoryResolver));
        holder.setInventory(inventory);
        GuiSupport.fill(inventory);

        for (var index = 0; index < entries.size(); index++) {
            inventory.setItem(ENTRY_SLOTS[index], entryItem(plugin, selected, entries.get(index), index + 1));
        }

        for (var category : StatsCategory.values()) {
            var slot = FIRST_CATEGORY_SLOT + category.ordinal();
            inventory.setItem(slot, categoryItem(plugin, category, category == selected));
            holder.onClick(slot, player -> open(plugin, player, category));
        }

        inventory.setItem(BACK_SLOT, GuiSupport.item(plugin, Material.ARROW, "gui.top.back", categoryResolver));
        holder.onClick(BACK_SLOT, player -> StatsGui.openFor(plugin, player, player.getName(), player.getUniqueId()));

        GuiSupport.show(plugin, viewer, inventory);
    }

    private static ItemStack entryItem(ExStats plugin, StatsCategory category, TopEntry entry, int rank) {
        var offline = Bukkit.getOfflinePlayer(entry.id());
        var resolvers = new ArrayList<TagResolver>(Arrays.asList(StatsPlaceholders.of(GuiSupport.playerName(entry), entry.stats())));
        resolvers.add(Placeholder.unparsed("rank", String.valueOf(rank)));
        resolvers.add(Placeholder.unparsed("category", category.displayName()));
        resolvers.add(Placeholder.unparsed("value", category.format(entry.stats())));
        var array = resolvers.toArray(new TagResolver[0]);

        var item = new ItemStack(Material.PLAYER_HEAD);
        item.editMeta(SkullMeta.class, meta -> {
            meta.setOwningPlayer(offline);
            meta.displayName(plugin.getLanguage().component("gui.top.entry.name", array));
            meta.lore(plugin.getLanguage().componentList("gui.top.entry.lore", array));
        });
        return item;
    }

    private static ItemStack categoryItem(ExStats plugin, StatsCategory category, boolean selected) {
        var material = switch (category) {
            case KILLS -> Material.DIAMOND_SWORD;
            case DEATHS -> Material.SKELETON_SKULL;
            case KILLSTREAK -> Material.BLAZE_POWDER;
            case KD -> Material.EXPERIENCE_BOTTLE;
        };
        var item = GuiSupport.item(plugin, material, "gui.top.category." + category.displayName());
        if (selected) {
            item.editMeta(meta -> {
                meta.setEnchantmentGlintOverride(true);
                var lore = new ArrayList<>(meta.lore() == null ? List.of() : meta.lore());
                lore.add(plugin.getLanguage().component("gui.top.selected"));
                meta.lore(lore);
            });
        }
        return item;
    }
}
