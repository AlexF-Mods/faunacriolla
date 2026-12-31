package io.github.alexf6.faunacriolla.logic;

/** Ritmo de la sacudida del oso de anteojos a un árbol. Sin tipos de Minecraft. O(1). */
public final class TreeShake {

    public static final int DURATION_TICKS = 70;
    /** Hojas que sueltan su botín en una sacudida completa, como mucho. */
    public static final int MAX_LEAVES = 64;

    /** Lo que tarda en pararse antes de empezar a sacudir. */
    public static final int RISE_TICKS = 14;
    private static final int PULSE_TICKS = 8;
    private static final int PULSES = (DURATION_TICKS - RISE_TICKS) / PULSE_TICKS;

    private TreeShake() {
    }

    /** @param elapsed ticks desde que empezó a pararse */
    public static boolean isPulse(int elapsed) {
        int shaking = elapsed - RISE_TICKS;
        return shaking > 0 && shaking <= PULSES * PULSE_TICKS && shaking % PULSE_TICKS == 0;
    }

    /**
     * Cuántas hojas han soltado su botín hasta ahora. Llega a {@code leaves}, o al máximo, en el último empujón.
     *
     * @param leaves hojas del árbol
     */
    public static int shedUntil(int elapsed, int leaves) {
        int pulses = Math.clamp((elapsed - RISE_TICKS) / PULSE_TICKS, 0, PULSES);
        return Math.clamp(leaves, 0, MAX_LEAVES) * pulses / PULSES;
    }
}
