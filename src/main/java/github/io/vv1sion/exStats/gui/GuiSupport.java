package github.io.vv1sion.exStats.gui;

import github.io.vv1sion.exStats.ExStats;
import github.io.vv1sion.exStats.model.TopEntry;
import github.io.vv1sion.exStats.platform.PlatformAdapter;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

final class GuiSupport {

    private GuiSupport() {
    }

    static String playerName(TopEntry entry) {
        var name = Bukkit.getOfflinePlayer(entry.id()).getName();
        return name != null ? name : entry.id().toString().substring(0, 8);
    }

    static void fill(Inventory inventory) {
        var filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        filler.editMeta(meta -> meta.setHideTooltip(true));
        for (var slot = 0; slot < inventory.getSize(); slot++) {
            inventory.setItem(slot, filler);
        }
    }

    static ItemStack item(ExStats plugin, Material material, String languageKey, TagResolver... resolvers) {
        var item = new ItemStack(material);
        item.editMeta(meta -> {
            meta.displayName(plugin.getLanguage().component(languageKey + ".name", resolvers));
            meta.lore(plugin.getLanguage().componentList(languageKey + ".lore", resolvers));
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        });
        return item;
    }

    static void show(ExStats plugin, Player viewer, Inventory inventory) {
        var alreadyInGui = viewer.getOpenInventory().getTopInventory().getHolder() instanceof GuiHolder;
        viewer.openInventory(inventory);
        var sound = plugin.getConfig().getString("gui.open-sound", "");
        if (!alreadyInGui && !sound.isBlank()) {
            PlatformAdapter.play(viewer, sound, 0.6f, 1.2f);
        }
    }
}
