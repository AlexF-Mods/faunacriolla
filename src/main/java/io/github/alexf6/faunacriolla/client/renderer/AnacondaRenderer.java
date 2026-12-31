package io.github.alexf6.faunacriolla.client.renderer;

import io.github.alexf6.faunacriolla.FaunaCriollaMod;
import io.github.alexf6.faunacriolla.client.model.AnacondaModel;
import io.github.alexf6.faunacriolla.entity.AnacondaEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** Anaconda: el cuerpo sobresale mucho de su caja de colisión, así que se descarta de la vista con una mayor. */
public class AnacondaRenderer extends FolkMobRenderer<AnacondaEntity, AnacondaModel> {

    private static final Identifier TEXTURE = FaunaCriollaMod.id("textures/entity/anaconda.png");
    private static final double HALF_LENGTH = 3.6;
    private static final float MODEL_SCALE = 1.6F;

    public AnacondaRenderer(EntityRendererProvider.Context context) {
        super(context, new AnacondaModel(context.bakeLayer(AnacondaModel.LAYER)), 1.0F,
                state -> TEXTURE,
                (entity, state) -> {
                    float partialTick = Mth.frac(state.ageInTicks);
                    state.pose = entity.coilAmount(partialTick);
                    state.ring = entity.ringAmount(partialTick);
                });
        scaledBy(MODEL_SCALE);
    }

    @Override
    protected AABB getBoundingBoxForCulling(AnacondaEntity entity, float partialTicks) {
        return super.getBoundingBoxForCulling(entity, partialTicks).inflate(HALF_LENGTH, 0.5, HALF_LENGTH);
    }
}
