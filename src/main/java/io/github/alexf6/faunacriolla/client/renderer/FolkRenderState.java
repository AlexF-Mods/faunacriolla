package io.github.alexf6.faunacriolla.client.renderer;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/**
 * Estado de renderizado compartido para los mobs del mod con propiedades semánticas explícitas.
 */
public class FolkRenderState extends LivingEntityRenderState {
    public int variant = 0;
    public boolean sitting = false;
    /** Persiguiendo o atacando. */
    public boolean angry = false;
    public boolean airborne = false;
    public boolean swimming = false;
    public boolean crouching = false;
    /** Giro sobre el eje del cuerpo, en radianes. */
    public float rollAngle = 0.0F;
}
