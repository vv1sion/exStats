package github.io.vv1sion.exStats.gui;

import github.io.vv1sion.exStats.ExStats;
import github.io.vv1sion.exStats.platform.FloodgateBridge;
import github.io.vv1sion.exStats.platform.PlatformAdapter;
import github.io.vv1sion.exStats.platform.Tasks;
import java.util.List;
import java.util.stream.Collectors;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.entity.Player;
import org.geysermc.cumulus.form.Form;

final class BedrockSupport {

    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacySection();

    private BedrockSupport() {
    }

    static String text(Component component) {
        return LEGACY.serialize(component);
    }

    static String text(List<Component> components) {
        return components.stream().map(LEGACY::serialize).collect(Collectors.joining("\n"));
    }

    static void send(ExStats plugin, Player viewer, Form form) {
        FloodgateBridge.send(viewer.getUniqueId(), form);
        var sound = plugin.getConfig().getString("gui.open-sound", "");
        if (!sound.isBlank()) {
            PlatformAdapter.play(viewer, sound, 0.6f, 1.2f);
        }
    }

    static void onMainThread(ExStats plugin, Player viewer, Runnable action) {
        Tasks.on(plugin, viewer, () -> {
            if (!viewer.isOnline()) {
                return;
            }
            PlatformAdapter.play(viewer, plugin.getConfig().getString("gui.click-sound", ""), 0.8f, 1f);
            action.run();
        });
    }
}
