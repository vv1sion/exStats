package github.io.vv1sion.exStats.model;

public record PlayerStats(int kills, int deaths, int killstreak) {

    public static final PlayerStats EMPTY = new PlayerStats(0, 0, 0);

    public PlayerStats withKill() {
        return new PlayerStats(kills + 1, deaths, killstreak + 1);
    }

    public PlayerStats withDeath() {
        return new PlayerStats(kills, deaths + 1, 0);
    }

    public double kdRatio() {
        return deaths == 0 ? kills : (double) kills / deaths;
    }
}
