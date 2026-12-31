package io.github.alexf6.faunacriolla.client.renderer;

import io.github.alexf6.faunacriolla.logic.IdleMotion;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;

import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * Renderizador genérico reutilizable para los mobs de Fauna Criolla.
 * Evita duplicar clases boilerplate manteniendo la extracción segura hacia {@link FolkRenderState}.
 */
public class FolkMobRenderer<T extends Mob, M extends EntityModel<FolkRenderState>>
        extends MobRenderer<T, FolkRenderState, M> {

    private final Function<FolkRenderState, Identifier> textureResolver;
    private final BiConsumer<T, FolkRenderState> extraExtractor;
    private float modelScale = 1.0F;

    public FolkMobRenderer(
            EntityRendererProvider.Context context,
            M model,
            float shadowRadius,
            Identifier singleTexture
    ) {
        this(context, model, shadowRadius, state -> singleTexture, null);
    }

    public FolkMobRenderer(
            EntityRendererProvider.Context context,
            M model,
            float shadowRadius,
            Function<FolkRenderState, Identifier> textureResolver,
            BiConsumer<T, FolkRenderState> extraExtractor
    ) {
        super(context, model, shadowRadius);
        this.textureResolver = textureResolver;
        this.extraExtractor = extraExtractor;
    }

    /** Tamaño del modelo respecto a un bloque de 16 píxeles, para animales muy pequeños o muy grandes. */
    public FolkMobRenderer<T, M> scaledBy(float scale) {
        this.modelScale = scale;
        return this;
    }

    /** Los modelos no tienen versión de cría: la cría es el adulto a menor tamaño. */
    @Override
    protected void scale(FolkRenderState state, PoseStack poseStack) {
        float size = modelScale * state.ageScale;
        poseStack.scale(size, size, size);
    }

    @Override
    public FolkRenderState createRenderState() {
        return new FolkRenderState();
    }

    @Override
    public void extractRenderState(T entity, FolkRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.idleTicks = IdleMotion.desync(state.ageInTicks, entity.getId());
        state.variant = 0;
        state.sitting = false;
        state.angry = entity.isAggressive();
        state.airborne = !entity.onGround() && !entity.isInWater();
        state.swimming = entity.isInWater();
        state.crouching = false;
        state.rollAngle = 0.0F;
        state.pose = 0.0F;
        state.ring = 0.0F;
        state.drinking = false;
        if (extraExtractor != null) {
            extraExtractor.accept(entity, state);
        }
    }

    @Override
    public Identifier getTextureLocation(FolkRenderState state) {
        return textureResolver.apply(state);
    }
}
