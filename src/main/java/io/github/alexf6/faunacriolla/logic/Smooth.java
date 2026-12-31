package io.github.alexf6.faunacriolla.logic;

/** Paso suave entre dos posturas (0 y 1), un tick a la vez. Solo para animar. Sin tipos de Minecraft. O(1). */
public final class Smooth {

    private final float step;
    private float previous;
    private float current;

    /** @param ticks lo que tarda en pasar de una postura a la otra; al menos 1 */
    public Smooth(int ticks) {
        this.step = 1.0F / Math.max(1, ticks);
    }

    public void tick(boolean active) {
        previous = current;
        current = Math.clamp(current + (active ? step : -step), 0.0F, 1.0F);
    }

    /** Valor entre ticks, con arranque y frenada suaves. */
    public float at(float partialTick) {
        float t = previous + (current - previous) * partialTick;
        return t * t * (3.0F - 2.0F * t);
    }
}
