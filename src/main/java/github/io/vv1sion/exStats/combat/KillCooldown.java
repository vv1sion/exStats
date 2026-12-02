package github.io.vv1sion.exStats.combat;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class KillCooldown {

    private static final int PURGE_THRESHOLD = 1024;

    private record Pair(UUID killer, UUID victim) {
    }

    private final long cooldownMillis;
    private final Map<Pair, Long> lastCreditedAt = new ConcurrentHashMap<>();

    public KillCooldown(long cooldownSeconds) {
        this.cooldownMillis = Math.max(0, cooldownSeconds) * 1000;
    }

    public boolean tryRegister(UUID killer, UUID victim) {
        if (cooldownMillis == 0) {
            return true;
        }
        var now = System.currentTimeMillis();
        if (lastCreditedAt.size() > PURGE_THRESHOLD) {
            lastCreditedAt.values().removeIf(timestamp -> now - timestamp >= cooldownMillis);
        }
        var allowed = new boolean[1];
        lastCreditedAt.compute(new Pair(killer, victim), (key, previous) -> {
            allowed[0] = previous == null || now - previous >= cooldownMillis;
            return allowed[0] ? now : previous;
        });
        return allowed[0];
    }
}
