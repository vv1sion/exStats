package github.io.vv1sion.exStats.platform;

import java.util.Locale;
import java.util.Optional;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

public final class PlatformAdapter {

    private static boolean floodgateAvailable;

    private PlatformAdapter() {
    }

    public static void setFloodgateAvailable(boolean available) {
        floodgateAvailable = available;
    }

    public static boolean isBedrock(Player player) {
        return floodgateAvailable && FloodgateBridge.isBedrock(player.getUniqueId());
    }

    public static Optional<Sound> sound(String key) {
        NamespacedKey namespacedKey = NamespacedKey.fromString(key.toLowerCase(Locale.ROOT));
        if (namespacedKey == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(Registry.SOUNDS.get(namespacedKey));
    }

    public static void play(Player player, String key, float volume, float pitch) {
        sound(key).ifPresent(s -> player.playSound(player.getLocation(), s, volume, pitch));
    }
}
