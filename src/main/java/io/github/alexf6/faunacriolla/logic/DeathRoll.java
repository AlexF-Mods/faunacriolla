package io.github.alexf6.faunacriolla.logic;

/** Tiempos del giro con el que el caimán retiene a su presa en el agua. Sin tipos de Minecraft. O(1). */
public final class DeathRoll {

    public static final int DURATION_TICKS = 26;
    public static final int COOLDOWN_TICKS = 200;
    /** Mayor que los 10 ticks de invulnerabilidad: así cada golpe cuenta. */
    public static final int DAMAGE_INTERVAL_TICKS = 12;
    public static final float DAMAGE = 2.0F;

    private static final int TURNS = 2;

    private DeathRoll() {
    }

    /** @param elapsed ticks desde que empezó el giro */
    public static boolean dealsDamageAt(int elapsed) {
        return elapsed > 0 && elapsed < DURATION_TICKS && elapsed % DAMAGE_INTERVAL_TICKS == 0;
    }

    /** Ángulo en radianes; empieza y acaba en una vuelta completa para no dar saltos. */
    public static float angle(float elapsed) {
        float progress = Math.clamp(elapsed / DURATION_TICKS, 0.0F, 1.0F);
        float eased = progress * progress * (3.0F - 2.0F * progress);
        return (float) (eased * TURNS * 2.0 * Math.PI);
    }
}
