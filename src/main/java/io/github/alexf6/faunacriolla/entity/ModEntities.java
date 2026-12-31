package io.github.alexf6.faunacriolla.entity;

import io.github.alexf6.faunacriolla.FaunaCriollaMod;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

/**
 * Registro centralizado de la fauna y del dardo tóxico.
 */
public final class ModEntities {

    // Fauna nativa
    public static final EntityType<ChiguiroEntity> CHIGUIRO = register(
            "chiguiro",
            EntityType.Builder.of(ChiguiroEntity::new, MobCategory.CREATURE)
                    .sized(0.85F, 0.75F)
                    .clientTrackingRange(8)
    );

    public static final EntityType<OsoAnteojosEntity> OSO_ANTEOJOS = register(
            "oso_anteojos",
            EntityType.Builder.of(OsoAnteojosEntity::new, MobCategory.CREATURE)
                    .sized(1.25F, 1.35F)
                    .clientTrackingRange(8)
    );

    public static final EntityType<CondorEntity> CONDOR = register(
            "condor",
            EntityType.Builder.of(CondorEntity::new, MobCategory.CREATURE)
                    .sized(0.9F, 0.85F)
                    .clientTrackingRange(10)
    );

    public static final EntityType<RanaDardoEntity> RANA_DARDO = register(
            "rana_dardo",
            EntityType.Builder.of(RanaDardoEntity::new, MobCategory.CREATURE)
                    .sized(0.45F, 0.4F)
                    .clientTrackingRange(8)
    );

    public static final EntityType<JaguarEntity> JAGUAR = register(
            "jaguar",
            EntityType.Builder.of(JaguarEntity::new, MobCategory.CREATURE)
                    .sized(0.95F, 0.95F)
                    .eyeHeight(0.8F)
                    .clientTrackingRange(10)
    );

    public static final EntityType<TucanEntity> TUCAN = register(
            "tucan",
            EntityType.Builder.of(TucanEntity::new, MobCategory.CREATURE)
                    .sized(0.5F, 0.65F)
                    .eyeHeight(0.5F)
                    .clientTrackingRange(8)
    );

    public static final EntityType<CaimanEntity> CAIMAN = register(
            "caiman",
            EntityType.Builder.of(CaimanEntity::new, MobCategory.CREATURE)
                    .sized(1.2F, 0.55F)
                    .eyeHeight(0.4F)
                    .clientTrackingRange(8)
    );

    public static final EntityType<ManatiEntity> MANATI = register(
            "manati",
            EntityType.Builder.of(ManatiEntity::new, MobCategory.WATER_CREATURE)
                    .sized(1.4F, 1.0F)
                    .eyeHeight(0.5F)
                    .clientTrackingRange(8)
    );

    public static final EntityType<MonoCapuchinoEntity> MONO_CAPUCHINO = register(
            "mono_capuchino",
            EntityType.Builder.of(MonoCapuchinoEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 0.75F)
                    .eyeHeight(0.6F)
                    .clientTrackingRange(8)
    );

    public static final EntityType<PiranaEntity> PIRANA = register(
            "pirana",
            EntityType.Builder.of(PiranaEntity::new, MobCategory.WATER_AMBIENT)
                    .sized(0.45F, 0.4F)
                    .eyeHeight(0.25F)
                    .clientTrackingRange(6)
    );

    public static final EntityType<AnacondaEntity> ANACONDA = register(
            "anaconda",
            EntityType.Builder.of(AnacondaEntity::new, MobCategory.CREATURE)
                    .sized(1.6F, 0.65F)
                    .eyeHeight(0.45F)
                    .clientTrackingRange(8)
    );

    public static final EntityType<OsoHormigueroEntity> OSO_HORMIGUERO = register(
            "oso_hormiguero",
            EntityType.Builder.of(OsoHormigueroEntity::new, MobCategory.CREATURE)
                    .sized(1.1F, 1.15F)
                    .eyeHeight(0.9F)
                    .passengerAttachments(1.0F)
                    .clientTrackingRange(8)
    );

    public static final EntityType<ColibriEntity> COLIBRI = register(
            "colibri",
            EntityType.Builder.of(ColibriEntity::new, MobCategory.CREATURE)
                    .sized(0.4F, 0.4F)
                    .eyeHeight(0.25F)
                    .clientTrackingRange(6)
    );

    // Dardo tóxico lanzado
    public static final EntityType<PoisonDartEntity> POISON_DART = register(
            "poison_dart",
            EntityType.Builder.<PoisonDartEntity>of(PoisonDartEntity::new, MobCategory.MISC)
                    .sized(0.35F, 0.35F)
                    .clientTrackingRange(8)
                    .updateInterval(10)
    );

    private ModEntities() {
    }

    private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, FaunaCriollaMod.id(name));
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
    }

    public static void init() {
        FabricDefaultAttributeRegistry.register(CHIGUIRO, ChiguiroEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(OSO_ANTEOJOS, OsoAnteojosEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(CONDOR, CondorEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(RANA_DARDO, RanaDardoEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(JAGUAR, JaguarEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(TUCAN, TucanEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(CAIMAN, CaimanEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(MANATI, ManatiEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(MONO_CAPUCHINO, MonoCapuchinoEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(PIRANA, PiranaEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ANACONDA, AnacondaEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(OSO_HORMIGUERO, OsoHormigueroEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(COLIBRI, ColibriEntity.createAttributes());
    }
}
