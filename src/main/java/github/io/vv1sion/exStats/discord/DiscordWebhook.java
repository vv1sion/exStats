package github.io.vv1sion.exStats.discord;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import github.io.vv1sion.exStats.ExStats;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;
import java.util.regex.Pattern;

public final class DiscordWebhook {

    private static final Pattern MARKDOWN = Pattern.compile("([_*~`|>\\\\])");

    private final ExStats plugin;
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private final URI uri;
    private final Set<Integer> milestones = new HashSet<>();
    private final int color;
    private final String title;
    private final String description;
    private final String thumbnailUrl;

    public DiscordWebhook(ExStats plugin) {
        this.plugin = plugin;
        var config = plugin.getConfig();
        this.color = config.getInt("discord.color", 15844367);
        this.title = config.getString("discord.title", "");
        this.description = config.getString("discord.description", "");
        this.thumbnailUrl = config.getString("discord.thumbnail-url", "");
        milestones.addAll(config.getIntegerList("discord.milestones"));
        this.uri = config.getBoolean("discord.enabled", false) ? parseUri(config.getString("discord.webhook-url", "")) : null;
    }

    public boolean isActive() {
        return uri != null;
    }

    public void announceKillstreak(String playerName, UUID playerId, int streak) {
        if (uri == null || !milestones.contains(streak)) {
            return;
        }
        var request = HttpRequest.newBuilder(uri)
            .timeout(Duration.ofSeconds(10))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(payload(playerName, playerId, streak)))
            .build();
        client.sendAsync(request, HttpResponse.BodyHandlers.ofString()).whenComplete((response, error) -> {
            if (error != null) {
                plugin.getLogger().log(Level.WARNING, "Failed to send Discord webhook", error);
            } else if (response.statusCode() / 100 != 2) {
                plugin.getLogger().warning("Discord webhook returned HTTP " + response.statusCode() + ": " + response.body());
            }
        });
    }

    private String payload(String playerName, UUID playerId, int streak) {
        var embed = new JsonObject();
        embed.addProperty("title", fill(title, playerName, playerId, streak));
        embed.addProperty("description", fill(description, playerName, playerId, streak));
        embed.addProperty("color", color);
        embed.addProperty("timestamp", Instant.now().toString());
        if (!thumbnailUrl.isBlank()) {
            var thumbnail = new JsonObject();
            thumbnail.addProperty("url", fill(thumbnailUrl, playerName, playerId, streak));
            embed.add("thumbnail", thumbnail);
        }
        var embeds = new JsonArray();
        embeds.add(embed);
        var root = new JsonObject();
        root.add("embeds", embeds);
        return root.toString();
    }

    private static String fill(String template, String playerName, UUID playerId, int streak) {
        return template
            .replace("{player}", MARKDOWN.matcher(playerName).replaceAll("\\\\$1"))
            .replace("{uuid}", playerId.toString())
            .replace("{streak}", String.valueOf(streak));
    }

    private URI parseUri(String url) {
        try {
            var parsed = URI.create(url);
            if (!"https".equalsIgnoreCase(parsed.getScheme())) {
                throw new IllegalArgumentException("not an https URL");
            }
            return parsed;
        } catch (IllegalArgumentException e) {
            plugin.getLogger().warning("discord.webhook-url is invalid (" + e.getMessage() + ") - Discord announcements are disabled.");
            return null;
        }
    }
}
