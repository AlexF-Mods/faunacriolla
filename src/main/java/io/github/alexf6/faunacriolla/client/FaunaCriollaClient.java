package io.github.alexf6.faunacriolla.client;

import io.github.alexf6.faunacriolla.FaunaCriollaMod;
import io.github.alexf6.faunacriolla.client.model.ChiguiroModel;
import io.github.alexf6.faunacriolla.client.model.CondorModel;
import io.github.alexf6.faunacriolla.client.model.OsoAnteojosModel;
import io.github.alexf6.faunacriolla.client.model.RanaDardoModel;
import io.github.alexf6.faunacriolla.client.renderer.FolkMobRenderer;
import io.github.alexf6.faunacriolla.client.renderer.PoisonDartRenderer;
import io.github.alexf6.faunacriolla.entity.ModEntities;
import io.github.alexf6.faunacriolla.entity.RanaDardoEntity;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.resources.Identifier;

/**
 * Inicializador cliente de Fauna Criolla: registra capas geométricas 3D y renderizadores de entidades.
 */
public class FaunaCriollaClient implements ClientModInitializer {

    private static final Identifier CHIGUIRO_TEX = FaunaCriollaMod.id("textures/entity/chiguiro.png");
    private static final Identifier OSO_TEX = FaunaCriollaMod.id("textures/entity/oso_anteojos.png");
    private static final Identifier CONDOR_TEX = FaunaCriollaMod.id("textures/entity/condor.png");
    private static final Identifier RANA_GOLD_TEX = FaunaCriollaMod.id("textures/entity/rana_dardo_gold.png");
    private static final Identifier RANA_BLUE_TEX = FaunaCriollaMod.id("textures/entity/rana_dardo_blue.png");
    private static final Identifier RANA_RED_TEX = FaunaCriollaMod.id("textures/entity/rana_dardo_red.png");

    @Override
    public void onInitializeClient() {
        ModelLayerRegistry.registerModelLayer(ChiguiroModel.LAYER, ChiguiroModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(OsoAnteojosModel.LAYER, OsoAnteojosModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(CondorModel.LAYER, CondorModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(RanaDardoModel.LAYER, RanaDardoModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(PoisonDartRenderer.LAYER, PoisonDartRenderer::createLayer);

        EntityRendererRegistry.register(ModEntities.CHIGUIRO, ctx -> new FolkMobRenderer<>(
                ctx, new ChiguiroModel(ctx.bakeLayer(ChiguiroModel.LAYER)), 0.55F,
                state -> CHIGUIRO_TEX,
                (entity, state) -> state.sitting = entity.isInSittingPose()
        ));
        EntityRendererRegistry.register(ModEntities.OSO_ANTEOJOS, ctx -> new FolkMobRenderer<>(
                ctx, new OsoAnteojosModel(ctx.bakeLayer(OsoAnteojosModel.LAYER)), 0.8F, OSO_TEX
        ));
        EntityRendererRegistry.register(ModEntities.CONDOR, ctx -> new FolkMobRenderer<>(
                ctx, new CondorModel(ctx.bakeLayer(CondorModel.LAYER)), 0.55F, CONDOR_TEX
        ));
        EntityRendererRegistry.register(ModEntities.RANA_DARDO, ctx -> new FolkMobRenderer<>(
                ctx, new RanaDardoModel(ctx.bakeLayer(RanaDardoModel.LAYER)), 0.25F,
                state -> switch (state.variant) {
                    case RanaDardoEntity.VARIANT_BLUE -> RANA_BLUE_TEX;
                    case RanaDardoEntity.VARIANT_RED -> RANA_RED_TEX;
                    default -> RANA_GOLD_TEX;
                },
                (entity, state) -> state.variant = entity.getVariant()
        ));

        EntityRendererRegistry.register(ModEntities.POISON_DART, PoisonDartRenderer::new);
    }
}
