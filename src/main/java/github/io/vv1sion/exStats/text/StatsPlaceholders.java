package github.io.vv1sion.exStats.text;

import github.io.vv1sion.exStats.model.PlayerStats;
import github.io.vv1sion.exStats.model.StatsCategory;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

public final class StatsPlaceholders {

    private StatsPlaceholders() {
    }

    public static TagResolver[] of(String playerName, PlayerStats stats) {
        return new TagResolver[] {
            Placeholder.unparsed("player", playerName),
            Placeholder.unparsed("kills", String.valueOf(stats.kills())),
            Placeholder.unparsed("deaths", String.valueOf(stats.deaths())),
            Placeholder.unparsed("kd", StatsCategory.KD.format(stats)),
            Placeholder.unparsed("killstreak", String.valueOf(stats.killstreak()))
        };
    }
}
