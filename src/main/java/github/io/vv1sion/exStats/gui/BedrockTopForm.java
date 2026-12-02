package github.io.vv1sion.exStats.gui;

import github.io.vv1sion.exStats.ExStats;
import github.io.vv1sion.exStats.model.StatsCategory;
import github.io.vv1sion.exStats.model.TopEntry;
import github.io.vv1sion.exStats.text.StatsPlaceholders;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;
import org.geysermc.cumulus.form.SimpleForm;
import org.geysermc.cumulus.util.FormImage;

final class BedrockTopForm {

    private BedrockTopForm() {
    }

    static void open(ExStats plugin, Player viewer, StatsCategory selected, List<TopEntry> entries) {
        var language = plugin.getLanguage();
        var categoryResolver = Placeholder.unparsed("category", selected.displayName());
        var builder = SimpleForm.builder()
            .title(BedrockSupport.text(language.component("form.top.title", categoryResolver)))
            .content(content(plugin, selected, entries));

        for (var category : StatsCategory.values()) {
            var label = language.component("gui.top.category." + category.displayName() + ".name");
            if (category == selected) {
                label = label.appendNewline().append(language.component("gui.top.selected"));
            }
            builder.button(BedrockSupport.text(label), FormImage.Type.PATH, icon(category));
        }
        builder.button(BedrockSupport.text(language.component("form.top.back")), FormImage.Type.PATH, "textures/items/arrow");

        var categories = StatsCategory.values();
        builder.validResultHandler(response -> BedrockSupport.onMainThread(plugin, viewer, () -> {
            var id = response.clickedButtonId();
            if (id < categories.length) {
                TopGui.open(plugin, viewer, categories[id]);
            } else {
                StatsGui.openFor(plugin, viewer, viewer.getName(), viewer.getUniqueId());
            }
        }));
        BedrockSupport.send(plugin, viewer, builder.build());
    }

    private static String content(ExStats plugin, StatsCategory category, List<TopEntry> entries) {
        var language = plugin.getLanguage();
        if (entries.isEmpty()) {
            return BedrockSupport.text(language.component("form.top.empty"));
        }
        var lines = new ArrayList<Component>(entries.size());
        for (var index = 0; index < entries.size(); index++) {
            var entry = entries.get(index);
            var resolvers = new ArrayList<TagResolver>(Arrays.asList(StatsPlaceholders.of(GuiSupport.playerName(entry), entry.stats())));
            resolvers.add(Placeholder.unparsed("rank", String.valueOf(index + 1)));
            resolvers.add(Placeholder.unparsed("value", category.format(entry.stats())));
            lines.add(language.component("form.top.entry", resolvers.toArray(new TagResolver[0])));
        }
        return BedrockSupport.text(lines);
    }

    private static String icon(StatsCategory category) {
        return switch (category) {
            case KILLS -> "textures/items/diamond_sword";
            case DEATHS -> "textures/items/bone";
            case KILLSTREAK -> "textures/items/blaze_powder";
            case KD -> "textures/items/experience_bottle";
        };
    }
}
