package io.github.alexf6.faunacriolla.logic;

/** Tiempos y daño del abrazo de la anaconda. Sin tipos de Minecraft. O(1). */
public final class Constriction {

    public static final int DURATION_TICKS = 90;
    public static final int COOLDOWN_TICKS = 200;
    public static final float DAMAGE = 2.0F;
    /** Daño que la presa (o quien la ayude) debe hacerle para que suelte. */
    public static final float ESCAPE_DAMAGE = 6.0F;

    private static final int DAMAGE_INTERVAL_TICKS = 20;

    private Constriction() {
    }

    /** @param elapsed ticks desde que atrapó a la presa */
    public static boolean dealsDamageAt(int elapsed) {
        return elapsed > 0 && elapsed < DURATION_TICKS && elapsed % DAMAGE_INTERVAL_TICKS == 0;
    }

    /** @param damageTaken daño recibido por la anaconda desde que aprieta */
    public static boolean releases(int elapsed, float damageTaken) {
        return elapsed >= DURATION_TICKS || damageTaken >= ESCAPE_DAMAGE;
    }
}
