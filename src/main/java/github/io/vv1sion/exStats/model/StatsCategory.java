package github.io.vv1sion.exStats.model;

import java.util.Locale;
import java.util.Optional;

public enum StatsCategory {
    KILLS("kills"),
    DEATHS("deaths"),
    KILLSTREAK("killstreak"),
    KD("kills * 1.0 / CASE WHEN deaths = 0 THEN 1 ELSE deaths END");

    private final String orderExpression;

    StatsCategory(String orderExpression) {
        this.orderExpression = orderExpression;
    }

    public String orderExpression() {
        return orderExpression;
    }

    public String displayName() {
        return name().toLowerCase(Locale.ROOT);
    }

    public String format(PlayerStats stats) {
        return switch (this) {
            case KILLS -> String.valueOf(stats.kills());
            case DEATHS -> String.valueOf(stats.deaths());
            case KILLSTREAK -> String.valueOf(stats.killstreak());
            case KD -> String.format(Locale.ROOT, "%.2f", stats.kdRatio());
        };
    }

    public static Optional<StatsCategory> parse(String value) {
        for (var category : values()) {
            if (category.displayName().equalsIgnoreCase(value)) {
                return Optional.of(category);
            }
        }
        return Optional.empty();
    }
}
