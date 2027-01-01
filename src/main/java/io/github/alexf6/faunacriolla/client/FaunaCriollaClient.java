package io.github.alexf6.faunacriolla.client;

import io.github.alexf6.faunacriolla.FaunaCriollaMod;
import io.github.alexf6.faunacriolla.client.model.AnacondaModel;
import io.github.alexf6.faunacriolla.client.model.CaimanModel;
import io.github.alexf6.faunacriolla.client.model.ChiguiroModel;
import io.github.alexf6.faunacriolla.client.model.ColibriModel;
import io.github.alexf6.faunacriolla.client.model.CondorModel;
import io.github.alexf6.faunacriolla.client.model.JaguarModel;
import io.github.alexf6.faunacriolla.client.model.ManatiModel;
import io.github.alexf6.faunacriolla.client.model.MonoCapuchinoModel;
import io.github.alexf6.faunacriolla.client.model.OsoAnteojosModel;
import io.github.alexf6.faunacriolla.client.model.OsoHormigueroModel;
import io.github.alexf6.faunacriolla.client.model.PiranaModel;
import io.github.alexf6.faunacriolla.client.model.RanaDardoModel;
import io.github.alexf6.faunacriolla.client.model.TucanModel;
import io.github.alexf6.faunacriolla.client.renderer.AnacondaRenderer;
import io.github.alexf6.faunacriolla.client.renderer.FolkMobRenderer;
import io.github.alexf6.faunacriolla.client.renderer.PoisonDartRenderer;
import io.github.alexf6.faunacriolla.entity.ColibriEntity;
import io.github.alexf6.faunacriolla.entity.ModEntities;
import io.github.alexf6.faunacriolla.entity.RanaDardoEntity;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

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

    private static final Identifier JAGUAR_TEX = FaunaCriollaMod.id("textures/entity/jaguar.png");
    private static final Identifier TUCAN_TEX = FaunaCriollaMod.id("textures/entity/tucan.png");
    private static final Identifier CAIMAN_TEX = FaunaCriollaMod.id("textures/entity/caiman.png");
    private static final Identifier MANATI_TEX = FaunaCriollaMod.id("textures/entity/manati.png");
    private static final Identifier MONO_CAPUCHINO_TEX = FaunaCriollaMod.id("textures/entity/mono_capuchino.png");
    private static final Identifier PIRANA_TEX = FaunaCriollaMod.id("textures/entity/pirana.png");
    private static final Identifier OSO_HORMIGUERO_TEX = FaunaCriollaMod.id("textures/entity/oso_hormiguero.png");
    private static final Identifier COLIBRI_TEX = FaunaCriollaMod.id("textures/entity/colibri.png");

    @Override
    public void onInitializeClient() {
        ModelLayerRegistry.registerModelLayer(ChiguiroModel.LAYER, ChiguiroModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(OsoAnteojosModel.LAYER, OsoAnteojosModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(CondorModel.LAYER, CondorModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(RanaDardoModel.LAYER, RanaDardoModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(JaguarModel.LAYER, JaguarModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(TucanModel.LAYER, TucanModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(CaimanModel.LAYER, CaimanModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(ManatiModel.LAYER, ManatiModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(MonoCapuchinoModel.LAYER, MonoCapuchinoModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(PiranaModel.LAYER, PiranaModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(AnacondaModel.LAYER, AnacondaModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(OsoHormigueroModel.LAYER, OsoHormigueroModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(ColibriModel.LAYER, ColibriModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(PoisonDartRenderer.LAYER, PoisonDartRenderer::createLayer);

        EntityRendererRegistry.register(ModEntities.CHIGUIRO, ctx -> new FolkMobRenderer<>(
                ctx, new ChiguiroModel(ctx.bakeLayer(ChiguiroModel.LAYER)), 0.55F,
                state -> CHIGUIRO_TEX,
                (entity, state) -> {
                    state.sitting = entity.isInSittingPose();
                    state.pose = entity.danceAmount(Mth.frac(state.ageInTicks));
                }
        ));
        EntityRendererRegistry.register(ModEntities.OSO_ANTEOJOS, ctx -> new FolkMobRenderer<>(
                ctx, new OsoAnteojosModel(ctx.bakeLayer(OsoAnteojosModel.LAYER)), 0.8F,
                state -> OSO_TEX,
                (entity, state) -> state.pose = entity.rearAmount(Mth.frac(state.ageInTicks))
        ));
        EntityRendererRegistry.register(ModEntities.CONDOR, ctx -> new FolkMobRenderer<>(
                ctx, new CondorModel(ctx.bakeLayer(CondorModel.LAYER)), 0.55F,
                state -> CONDOR_TEX,
                (entity, state) -> state.pose = entity.wingSpread(Mth.frac(state.ageInTicks))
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

        EntityRendererRegistry.register(ModEntities.JAGUAR, ctx -> new FolkMobRenderer<>(
                ctx, new JaguarModel(ctx.bakeLayer(JaguarModel.LAYER)), 0.6F,
                state -> JAGUAR_TEX,
                (entity, state) -> {
                    state.sitting = entity.isInSittingPose();
                    state.crouching = entity.isCrouchingToPounce();
                }
        ));
        EntityRendererRegistry.register(ModEntities.TUCAN, ctx -> new FolkMobRenderer<>(
                ctx, new TucanModel(ctx.bakeLayer(TucanModel.LAYER)), 0.25F,
                state -> TUCAN_TEX,
                (entity, state) -> state.sitting = entity.isInSittingPose()
        ));
        EntityRendererRegistry.register(ModEntities.CAIMAN, ctx -> new FolkMobRenderer<>(
                ctx, new CaimanModel(ctx.bakeLayer(CaimanModel.LAYER)), 0.7F,
                state -> CAIMAN_TEX,
                (entity, state) -> state.rollAngle = entity.rollAngle(Mth.frac(state.ageInTicks))
        ));
        EntityRendererRegistry.register(ModEntities.MANATI, ctx -> new FolkMobRenderer<>(
                ctx, new ManatiModel(ctx.bakeLayer(ManatiModel.LAYER)), 0.8F, MANATI_TEX
        ));

        EntityRendererRegistry.register(ModEntities.MONO_CAPUCHINO, ctx -> new FolkMobRenderer<>(
                ctx, new MonoCapuchinoModel(ctx.bakeLayer(MonoCapuchinoModel.LAYER)), 0.35F,
                state -> MONO_CAPUCHINO_TEX,
                (entity, state) -> state.sitting = entity.isInSittingPose()
        ));
        EntityRendererRegistry.register(ModEntities.PIRANA, ctx -> new FolkMobRenderer<>(
                ctx, new PiranaModel(ctx.bakeLayer(PiranaModel.LAYER)), 0.2F, PIRANA_TEX
        ));
        EntityRendererRegistry.register(ModEntities.ANACONDA, AnacondaRenderer::new);
        EntityRendererRegistry.register(ModEntities.OSO_HORMIGUERO, ctx -> new FolkMobRenderer<>(
                ctx, new OsoHormigueroModel(ctx.bakeLayer(OsoHormigueroModel.LAYER)), 0.7F,
                state -> OSO_HORMIGUERO_TEX,
                (entity, state) -> {
                    state.sitting = entity.isInSittingPose();
                    state.pose = entity.rearAmount(Mth.frac(state.ageInTicks));
                }
        ));
        EntityRendererRegistry.register(ModEntities.COLIBRI, ctx -> new FolkMobRenderer<ColibriEntity, ColibriModel>(
                ctx, new ColibriModel(ctx.bakeLayer(ColibriModel.LAYER)), 0.15F,
                state -> COLIBRI_TEX,
                (entity, state) -> state.drinking = entity.isDrinking()
        ).scaledBy(0.5F));

        EntityRendererRegistry.register(ModEntities.POISON_DART, PoisonDartRenderer::new);
    }
}
