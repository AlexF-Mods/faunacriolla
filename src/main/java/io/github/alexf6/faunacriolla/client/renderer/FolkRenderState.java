package io.github.alexf6.faunacriolla.client.renderer;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/**
 * Estado de renderizado compartido para los mobs del mod con propiedades semánticas explícitas.
 */
public class FolkRenderState extends LivingEntityRenderState {
    /** Edad en ticks, desfasada en cada animal, para los gestos de reposo. */
    public float idleTicks;
    public int variant = 0;
    public boolean sitting = false;
    /** Persiguiendo o atacando. */
    public boolean angry = false;
    public boolean airborne = false;
    public boolean swimming = false;
    public boolean crouching = false;
    /** Giro sobre el eje del cuerpo, en radianes. */
    public float rollAngle = 0.0F;
    /** Paso a la postura propia del animal, de 0 a 1: enroscada (anaconda) o en dos patas (osos). */
    public float pose = 0.0F;
    /** Anaconda rodeando a su presa, de 0 a 1. */
    public float ring = 0.0F;
    /** Bebiendo de una flor. */
    public boolean drinking = false;
}
