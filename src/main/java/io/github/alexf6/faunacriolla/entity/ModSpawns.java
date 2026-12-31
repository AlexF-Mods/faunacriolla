package io.github.alexf6.faunacriolla.entity;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.AgeableWaterCreature;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Registra las reglas de colocación ({@link SpawnPlacements}) y distribución por biomas
 * para la fauna nativa.
 */
public final class ModSpawns {

    private ModSpawns() {
    }

    public static void init() {
        registerPlacements();
        registerBiomes();
    }

    private static void registerPlacements() {
        SpawnPlacements.register(ModEntities.CHIGUIRO, SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModSpawns::checkRiverFaunaSpawnRules);
        SpawnPlacements.register(ModEntities.OSO_ANTEOJOS, SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Animal::checkAnimalSpawnRules);
        SpawnPlacements.register(ModEntities.CONDOR, SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModSpawns::checkHighlandBirdSpawnRules);
        SpawnPlacements.register(ModEntities.RANA_DARDO, SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Animal::checkAnimalSpawnRules);
        SpawnPlacements.register(ModEntities.JAGUAR, SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Animal::checkAnimalSpawnRules);
        SpawnPlacements.register(ModEntities.TUCAN, SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING, ModSpawns::checkCanopySpawnRules);
        SpawnPlacements.register(ModEntities.CAIMAN, SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModSpawns::checkRiverFaunaSpawnRules);
        SpawnPlacements.register(ModEntities.MANATI, SpawnPlacementTypes.IN_WATER,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, AgeableWaterCreature::checkSurfaceAgeableWaterCreatureSpawnRules);
        SpawnPlacements.register(ModEntities.MONO_CAPUCHINO, SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING, ModSpawns::checkCanopySpawnRules);
        SpawnPlacements.register(ModEntities.PIRANA, SpawnPlacementTypes.IN_WATER,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WaterAnimal::checkSurfaceWaterAnimalSpawnRules);
        SpawnPlacements.register(ModEntities.ANACONDA, SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModSpawns::checkRiverFaunaSpawnRules);
        SpawnPlacements.register(ModEntities.OSO_HORMIGUERO, SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Animal::checkAnimalSpawnRules);
        SpawnPlacements.register(ModEntities.COLIBRI, SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Animal::checkAnimalSpawnRules);
    }

    private static void registerBiomes() {
        // Fauna nativa
        BiomeModifications.addSpawn(
                BiomeSelectors.tag(BiomeTags.IS_RIVER)
                        .or(BiomeSelectors.tag(BiomeTags.IS_BEACH))
                        .or(BiomeSelectors.includeByKey(Biomes.SWAMP, Biomes.MANGROVE_SWAMP)),
                MobCategory.CREATURE, ModEntities.CHIGUIRO, 10, 2, 4
        );
        BiomeModifications.addSpawn(
                BiomeSelectors.tag(BiomeTags.IS_MOUNTAIN)
                        .or(BiomeSelectors.tag(BiomeTags.IS_HILL))
                        .or(BiomeSelectors.includeByKey(Biomes.MEADOW, Biomes.GROVE)),
                MobCategory.CREATURE, ModEntities.OSO_ANTEOJOS, 8, 1, 2
        );
        BiomeModifications.addSpawn(
                BiomeSelectors.tag(BiomeTags.IS_MOUNTAIN),
                MobCategory.CREATURE, ModEntities.CONDOR, 6, 1, 2
        );
        BiomeModifications.addSpawn(
                BiomeSelectors.tag(BiomeTags.IS_JUNGLE),
                MobCategory.CREATURE, ModEntities.RANA_DARDO, 12, 2, 4
        );
        BiomeModifications.addSpawn(
                BiomeSelectors.tag(BiomeTags.IS_JUNGLE),
                MobCategory.CREATURE, ModEntities.JAGUAR, 6, 1, 1
        );
        BiomeModifications.addSpawn(
                BiomeSelectors.tag(BiomeTags.IS_JUNGLE),
                MobCategory.CREATURE, ModEntities.TUCAN, 20, 1, 3
        );
        BiomeModifications.addSpawn(
                BiomeSelectors.tag(BiomeTags.IS_RIVER)
                        .or(BiomeSelectors.includeByKey(Biomes.SWAMP, Biomes.MANGROVE_SWAMP)),
                MobCategory.CREATURE, ModEntities.CAIMAN, 8, 1, 2
        );
        BiomeModifications.addSpawn(
                BiomeSelectors.tag(BiomeTags.IS_RIVER)
                        .or(BiomeSelectors.includeByKey(
                                Biomes.MANGROVE_SWAMP, Biomes.WARM_OCEAN, Biomes.LUKEWARM_OCEAN)),
                MobCategory.WATER_CREATURE, ModEntities.MANATI, 2, 1, 2
        );
        BiomeModifications.addSpawn(
                BiomeSelectors.tag(BiomeTags.IS_JUNGLE),
                MobCategory.CREATURE, ModEntities.MONO_CAPUCHINO, 16, 2, 4
        );
        BiomeModifications.addSpawn(
                BiomeSelectors.tag(BiomeTags.IS_RIVER)
                        .or(BiomeSelectors.tag(BiomeTags.IS_JUNGLE))
                        .or(BiomeSelectors.includeByKey(Biomes.MANGROVE_SWAMP)),
                MobCategory.WATER_AMBIENT, ModEntities.PIRANA, 4, 4, 7
        );
        BiomeModifications.addSpawn(
                BiomeSelectors.tag(BiomeTags.IS_JUNGLE)
                        .or(BiomeSelectors.includeByKey(Biomes.SWAMP, Biomes.MANGROVE_SWAMP)),
                MobCategory.CREATURE, ModEntities.ANACONDA, 5, 1, 1
        );
        BiomeModifications.addSpawn(
                BiomeSelectors.tag(BiomeTags.IS_SAVANNA)
                        .or(BiomeSelectors.includeByKey(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS)),
                MobCategory.CREATURE, ModEntities.OSO_HORMIGUERO, 5, 1, 2
        );
        BiomeModifications.addSpawn(
                BiomeSelectors.tag(BiomeTags.IS_JUNGLE)
                        .or(BiomeSelectors.includeByKey(Biomes.FLOWER_FOREST, Biomes.MEADOW, Biomes.CHERRY_GROVE)),
                MobCategory.CREATURE, ModEntities.COLIBRI, 8, 1, 3
        );
    }

    private static boolean checkRiverFaunaSpawnRules(
            EntityType<? extends Mob> type,
            ServerLevelAccessor level,
            EntitySpawnReason reason,
            BlockPos pos,
            RandomSource random
    ) {
        BlockState below = level.getBlockState(pos.below());
        boolean validGround = below.is(Blocks.GRASS_BLOCK) || below.is(Blocks.SAND)
                || below.is(Blocks.MUD) || below.is(Blocks.CLAY) || below.is(Blocks.DIRT);
        return validGround && level.getRawBrightness(pos, 0) > 8 && Mob.checkMobSpawnRules(type, level, reason, pos, random);
    }

    /** Como los loros: también sobre hojas y troncos. */
    private static boolean checkCanopySpawnRules(
            EntityType<? extends Mob> type,
            ServerLevelAccessor level,
            EntitySpawnReason reason,
            BlockPos pos,
            RandomSource random
    ) {
        return level.getBlockState(pos.below()).is(BlockTags.PARROTS_SPAWNABLE_ON) && level.getRawBrightness(pos, 0) > 8;
    }

    private static boolean checkHighlandBirdSpawnRules(
            EntityType<? extends Mob> type,
            ServerLevelAccessor level,
            EntitySpawnReason reason,
            BlockPos pos,
            RandomSource random
    ) {
        return pos.getY() >= 86 && level.canSeeSky(pos) && Mob.checkMobSpawnRules(type, level, reason, pos, random);
    }
}
