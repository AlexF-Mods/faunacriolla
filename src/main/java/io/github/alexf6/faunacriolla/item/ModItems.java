package io.github.alexf6.faunacriolla.item;

import io.github.alexf6.faunacriolla.FaunaCriollaMod;
import io.github.alexf6.faunacriolla.entity.ModEntities;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;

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

    // Huevos generadores
    public static final Item CHIGUIRO_SPAWN_EGG = registerSpawnEgg("chiguiro_spawn_egg", ModEntities.CHIGUIRO);
    public static final Item OSO_ANTEOJOS_SPAWN_EGG = registerSpawnEgg("oso_anteojos_spawn_egg", ModEntities.OSO_ANTEOJOS);
    public static final Item CONDOR_SPAWN_EGG = registerSpawnEgg("condor_spawn_egg", ModEntities.CONDOR);
    public static final Item RANA_DARDO_SPAWN_EGG = registerSpawnEgg("rana_dardo_spawn_egg", ModEntities.RANA_DARDO);

    public static final ResourceKey<CreativeModeTab> TAB_KEY = ResourceKey.create(
            Registries.CREATIVE_MODE_TAB,
            FaunaCriollaMod.id("faunacriolla")
    );

    private static final List<Item> MATERIAL_ITEMS = List.of(
            CONDOR_FEATHER,
            DART_TOXIN,
            POISON_DART
    );
    private static final List<Item> SPAWN_EGG_ITEMS = List.of(
            CHIGUIRO_SPAWN_EGG,
            OSO_ANTEOJOS_SPAWN_EGG,
            CONDOR_SPAWN_EGG,
            RANA_DARDO_SPAWN_EGG
    );
    private static final List<Item> ALL_ITEMS = Stream.of(MATERIAL_ITEMS, SPAWN_EGG_ITEMS)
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
                .register(tab -> tab.accept(POISON_DART));
    }
}
