package github.io.vv1sion.exStats.gui;

import github.io.vv1sion.exStats.ExStats;
import github.io.vv1sion.exStats.model.PlayerStats;
import github.io.vv1sion.exStats.model.StatsCategory;
import github.io.vv1sion.exStats.text.StatsPlaceholders;
import org.bukkit.entity.Player;
import org.geysermc.cumulus.form.SimpleForm;
import org.geysermc.cumulus.util.FormImage;

final class BedrockStatsForm {

    private BedrockStatsForm() {
    }

    static void open(ExStats plugin, Player viewer, String targetName, PlayerStats stats) {
        var language = plugin.getLanguage();
        var resolvers = StatsPlaceholders.of(targetName, stats);
        var form = SimpleForm.builder()
            .title(BedrockSupport.text(language.component("form.stats.title", resolvers)))
            .content(BedrockSupport.text(language.componentList("form.stats.lines", resolvers)))
            .button(BedrockSupport.text(language.component("form.stats.top")), FormImage.Type.PATH, "textures/items/nether_star")
            .validResultHandler(response -> BedrockSupport.onMainThread(plugin, viewer,
                () -> TopGui.open(plugin, viewer, StatsCategory.KILLS)))
            .build();
        BedrockSupport.send(plugin, viewer, form);
    }
}
