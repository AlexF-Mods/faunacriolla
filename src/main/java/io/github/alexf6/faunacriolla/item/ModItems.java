package io.github.alexf6.faunacriolla.item;

import io.github.alexf6.faunacriolla.FaunaCriollaMod;
import io.github.alexf6.faunacriolla.entity.ModEntities;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.food.Foods;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.material.Fluids;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

/** Registro de los materiales de la fauna y sus huevos generadores. */
public final class ModItems {

    // Materiales de fauna
    public static final Item CONDOR_FEATHER = register("condor_feather",
            p -> new FolkLoreItem(p, "item.faunacriolla.condor_feather.desc", ItemAbilities::useCondorFeather));
    public static final Item DART_TOXIN = registerSimple("dart_toxin");
    public static final Item POISON_DART = register("poison_dart",
            p -> new FolkLoreItem(p.stacksTo(16), "item.faunacriolla.poison_dart.desc", ItemAbilities::usePoisonDart));
    public static final Item CAIMAN_SCALE = registerSimple("caiman_scale");
    public static final Item CAIMAN_BOOTS = register("caiman_boots", p -> new FolkLoreItem(
            p.humanoidArmor(CaimanArmor.MATERIAL, ArmorType.BOOTS).attributes(CaimanArmor.bootsAttributes()),
            "item.faunacriolla.caiman_boots.desc"));
    public static final Item ANACONDA_SKIN = registerSimple("anaconda_skin");
    public static final Item ANACONDA_LEGGINGS = register("anaconda_leggings", p -> new FolkLoreItem(
            p.humanoidArmor(AnacondaArmor.MATERIAL, ArmorType.LEGGINGS).attributes(AnacondaArmor.leggingsAttributes()),
            "item.faunacriolla.anaconda_leggings.desc"));
    public static final Item PIRANA = register("pirana", p -> new Item(p.food(Foods.COD)));
    public static final Item PIRANA_FRITA = register("pirana_frita", p -> new Item(p.food(Foods.COOKED_SALMON)));
    public static final Item PIRANA_BUCKET = register("pirana_bucket", p -> new MobBucketItem(
            ModEntities.PIRANA, Fluids.WATER, SoundEvents.BUCKET_EMPTY_FISH,
            p.stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)));

    // Huevos generadores
    public static final Item CHIGUIRO_SPAWN_EGG = registerSpawnEgg("chiguiro_spawn_egg", ModEntities.CHIGUIRO);
    public static final Item OSO_ANTEOJOS_SPAWN_EGG = registerSpawnEgg("oso_anteojos_spawn_egg", ModEntities.OSO_ANTEOJOS);
    public static final Item CONDOR_SPAWN_EGG = registerSpawnEgg("condor_spawn_egg", ModEntities.CONDOR);
    public static final Item RANA_DARDO_SPAWN_EGG = registerSpawnEgg("rana_dardo_spawn_egg", ModEntities.RANA_DARDO);
    public static final Item JAGUAR_SPAWN_EGG = registerSpawnEgg("jaguar_spawn_egg", ModEntities.JAGUAR);
    public static final Item TUCAN_SPAWN_EGG = registerSpawnEgg("tucan_spawn_egg", ModEntities.TUCAN);
    public static final Item CAIMAN_SPAWN_EGG = registerSpawnEgg("caiman_spawn_egg", ModEntities.CAIMAN);
    public static final Item MANATI_SPAWN_EGG = registerSpawnEgg("manati_spawn_egg", ModEntities.MANATI);
    public static final Item MONO_CAPUCHINO_SPAWN_EGG = registerSpawnEgg("mono_capuchino_spawn_egg", ModEntities.MONO_CAPUCHINO);
    public static final Item PIRANA_SPAWN_EGG = registerSpawnEgg("pirana_spawn_egg", ModEntities.PIRANA);
    public static final Item ANACONDA_SPAWN_EGG = registerSpawnEgg("anaconda_spawn_egg", ModEntities.ANACONDA);
    public static final Item OSO_HORMIGUERO_SPAWN_EGG = registerSpawnEgg("oso_hormiguero_spawn_egg", ModEntities.OSO_HORMIGUERO);
    public static final Item COLIBRI_SPAWN_EGG = registerSpawnEgg("colibri_spawn_egg", ModEntities.COLIBRI);

    public static final ResourceKey<CreativeModeTab> TAB_KEY = ResourceKey.create(
            Registries.CREATIVE_MODE_TAB,
            FaunaCriollaMod.id("faunacriolla")
    );

    private static final List<Item> MATERIAL_ITEMS = List.of(
            CONDOR_FEATHER,
            DART_TOXIN,
            POISON_DART,
            CAIMAN_SCALE,
            ANACONDA_SKIN
    );
    private static final List<Item> ARMOR_ITEMS = List.of(CAIMAN_BOOTS, ANACONDA_LEGGINGS);
    private static final List<Item> FOOD_ITEMS = List.of(PIRANA, PIRANA_FRITA);
    private static final List<Item> SPAWN_EGG_ITEMS = List.of(
            CHIGUIRO_SPAWN_EGG,
            OSO_ANTEOJOS_SPAWN_EGG,
            CONDOR_SPAWN_EGG,
            RANA_DARDO_SPAWN_EGG,
            JAGUAR_SPAWN_EGG,
            TUCAN_SPAWN_EGG,
            CAIMAN_SPAWN_EGG,
            MANATI_SPAWN_EGG,
            MONO_CAPUCHINO_SPAWN_EGG,
            PIRANA_SPAWN_EGG,
            ANACONDA_SPAWN_EGG,
            OSO_HORMIGUERO_SPAWN_EGG,
            COLIBRI_SPAWN_EGG
    );
    private static final List<Item> ALL_ITEMS = Stream.of(
                    MATERIAL_ITEMS, ARMOR_ITEMS, FOOD_ITEMS, List.of(PIRANA_BUCKET), SPAWN_EGG_ITEMS)
            .flatMap(List::stream)
            .toList();

    private ModItems() {
    }

    private static Item registerSimple(String name) {
        return register(name, p -> new FolkLoreItem(p, "item.faunacriolla." + name + ".desc"));
    }

    private static Item registerSpawnEgg(String name, EntityType<? extends Mob> entityType) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, FaunaCriollaMod.id(name));
        return Registry.register(
                BuiltInRegistries.ITEM,
                key,
                new SpawnEggItem(new Item.Properties().spawnEgg(entityType).setId(key))
        );
    }

    private static Item register(String name, Function<Item.Properties, Item> factory) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, FaunaCriollaMod.id(name));
        return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(new Item.Properties().setId(key)));
    }

    public static void init() {
        Registry.register(
                BuiltInRegistries.CREATIVE_MODE_TAB,
                TAB_KEY,
                FabricCreativeModeTab.builder()
                        .icon(() -> new ItemStack(CONDOR_FEATHER))
                        .title(Component.translatable("itemGroup.faunacriolla.faunacriolla"))
                        .displayItems((params, output) -> ALL_ITEMS.forEach(output::accept))
                        .build()
        );

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS)
                .register(tab -> MATERIAL_ITEMS.forEach(tab::accept));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS)
                .register(tab -> SPAWN_EGG_ITEMS.forEach(tab::accept));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT)
                .register(tab -> {
                    tab.accept(POISON_DART);
                    ARMOR_ITEMS.forEach(tab::accept);
                });
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
                .register(tab -> FOOD_ITEMS.forEach(tab::accept));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register(tab -> tab.accept(PIRANA_BUCKET));
    }
}
