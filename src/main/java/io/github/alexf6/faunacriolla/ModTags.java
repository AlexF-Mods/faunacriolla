package io.github.alexf6.faunacriolla;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;

/** Etiquetas del mod: qué come y qué caza cada animal. Se cambian con un datapack. */
public final class ModTags {

    public static final TagKey<Item> JAGUAR_FOOD = item("jaguar_food");
    public static final TagKey<Item> TUCAN_FOOD = item("tucan_food");
    public static final TagKey<Item> CAIMAN_FOOD = item("caiman_food");
    public static final TagKey<Item> MANATI_FOOD = item("manati_food");
    public static final TagKey<Item> REPAIRS_CAIMAN_ARMOR = item("repairs_caiman_armor");

    public static final TagKey<EntityType<?>> JAGUAR_PREY = entity("jaguar_prey");
    public static final TagKey<EntityType<?>> CAIMAN_PREY = entity("caiman_prey");

    private ModTags() {
    }

    private static TagKey<Item> item(String path) {
        return TagKey.create(Registries.ITEM, FaunaCriollaMod.id(path));
    }

    private static TagKey<EntityType<?>> entity(String path) {
        return TagKey.create(Registries.ENTITY_TYPE, FaunaCriollaMod.id(path));
    }
}
