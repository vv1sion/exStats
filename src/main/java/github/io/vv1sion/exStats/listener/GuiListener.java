package github.io.vv1sion.exStats.listener;

import github.io.vv1sion.exStats.ExStats;
import github.io.vv1sion.exStats.gui.GuiHolder;
import github.io.vv1sion.exStats.platform.PlatformAdapter;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

public final class GuiListener implements Listener {

    private final ExStats plugin;

    public GuiListener(ExStats plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof GuiHolder holder)) {
            return;
        }
        event.setCancelled(true);
        if (event.getClickedInventory() == event.getInventory()
            && event.getWhoClicked() instanceof Player player
            && holder.handle(event.getSlot(), player)) {
            PlatformAdapter.play(player, plugin.getConfig().getString("gui.click-sound", ""), 0.8f, 1f);
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getInventory().getHolder() instanceof GuiHolder) {
            event.setCancelled(true);
        }
    }
}
