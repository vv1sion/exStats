package github.io.vv1sion.exStats;

import github.io.vv1sion.exStats.cache.StatsCache;
import github.io.vv1sion.exStats.combat.KillCooldown;
import github.io.vv1sion.exStats.command.StatsCommand;
import github.io.vv1sion.exStats.command.StatsReloadCommand;
import github.io.vv1sion.exStats.command.StatsTopCommand;
import github.io.vv1sion.exStats.config.ConfigUpdater;
import github.io.vv1sion.exStats.discord.DiscordWebhook;
import github.io.vv1sion.exStats.listener.GuiListener;
import github.io.vv1sion.exStats.listener.PlayerDeathListener;
import github.io.vv1sion.exStats.listener.PlayerPreLoginListener;
import github.io.vv1sion.exStats.listener.PlayerJoinListener;
import github.io.vv1sion.exStats.listener.PlayerLoginListener;
import github.io.vv1sion.exStats.listener.PlayerQuitListener;
import github.io.vv1sion.exStats.placeholder.StatsExpansion;
import github.io.vv1sion.exStats.platform.PlatformAdapter;
import github.io.vv1sion.exStats.storage.StatsStorage;
import github.io.vv1sion.exStats.text.Language;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import org.bstats.bukkit.Metrics;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.TabCompleter;
import org.bukkit.plugin.java.JavaPlugin;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;

public final class ExStats extends JavaPlugin {

    private static final int BSTATS_PLUGIN_ID = 35351;

    private Language language;
    private StatsStorage storage;
    private StatsCache cache;
    private StatsExpansion expansion;
    private DiscordWebhook discordWebhook;
    private KillCooldown killCooldown;
    private ScheduledTask autosaveTask;

    @Override
    public void onEnable() {
        ConfigUpdater.update(this, "config.yml");
        saveDefaultConfig();
        reloadConfig();

        language = new Language(this);

        try {
            storage = new StatsStorage(this);
        } catch (RuntimeException e) {
            getLogger().log(Level.SEVERE, "Failed to initialize storage - disabling.", e);
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        cache = new StatsCache(this);

        getServer().getPluginManager().registerEvents(new PlayerPreLoginListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerLoginListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerJoinListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerQuitListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerDeathListener(this), this);
        getServer().getPluginManager().registerEvents(new GuiListener(this), this);

        registerCommand("stats", new StatsCommand(this));
        registerCommand("statstop", new StatsTopCommand(this));
        registerCommand("statsreload", new StatsReloadCommand(this));

        PlatformAdapter.setFloodgateAvailable(getServer().getPluginManager().isPluginEnabled("floodgate"));

        if (getServer().getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            expansion = new StatsExpansion(this);
            expansion.register();
        } else {
            getLogger().info("PlaceholderAPI not found - placeholders are unavailable.");
        }

        applyConfig();
        new Metrics(this, BSTATS_PLUGIN_ID);
    }

    public void reload() {
        ConfigUpdater.update(this, "config.yml");
        reloadConfig();
        language.reload();
        applyConfig();
    }

    private void applyConfig() {
        discordWebhook = new DiscordWebhook(this);
        killCooldown = new KillCooldown(getConfig().getLong("anti-farm.same-victim-cooldown-seconds", 30));
        if (autosaveTask != null) {
            autosaveTask.cancel();
        }
        var intervalSeconds = Math.max(1, getConfig().getLong("autosave-interval-seconds", 10));
        autosaveTask = getServer().getAsyncScheduler().runAtFixedRate(this, task -> cache.flush(), intervalSeconds, intervalSeconds, TimeUnit.SECONDS);
    }

    private <T extends CommandExecutor & TabCompleter> void registerCommand(String name, T handler) {
        var command = getCommand(name);
        if (command == null) {
            throw new IllegalStateException("Command '" + name + "' is not declared in plugin.yml");
        }
        command.setExecutor(handler);
        command.setTabCompleter(handler);
    }

    @Override
    public void onDisable() {
        if (expansion != null) {
            expansion.unregister();
        }
        if (cache != null) {
            cache.flush().join();
        }
        if (storage != null) {
            storage.close();
        }
    }

    public Language getLanguage() {
        return language;
    }

    public StatsStorage getStorage() {
        return storage;
    }

    public StatsCache getCache() {
        return cache;
    }

    public DiscordWebhook getDiscordWebhook() {
        return discordWebhook;
    }

    public KillCooldown getKillCooldown() {
        return killCooldown;
    }
}
