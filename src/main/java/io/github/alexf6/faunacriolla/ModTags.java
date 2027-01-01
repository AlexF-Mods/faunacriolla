package io.github.alexf6.faunacriolla;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/** Etiquetas del mod: qué come, qué caza y qué recoge cada animal. Se cambian con un datapack. */
public final class ModTags {

    public static final TagKey<Item> JAGUAR_FOOD = item("jaguar_food");
    public static final TagKey<Item> TUCAN_FOOD = item("tucan_food");
    public static final TagKey<Item> CAIMAN_FOOD = item("caiman_food");
    public static final TagKey<Item> MANATI_FOOD = item("manati_food");
    public static final TagKey<Item> MONO_FOOD = item("mono_food");
    public static final TagKey<Item> PIRANA_BAIT = item("pirana_bait");
    public static final TagKey<Item> ANACONDA_FOOD = item("anaconda_food");
    public static final TagKey<Item> OSO_HORMIGUERO_FOOD = item("oso_hormiguero_food");
    public static final TagKey<Item> COLIBRI_FOOD = item("colibri_food");
    public static final TagKey<Item> OSO_ANTEOJOS_FOOD = item("oso_anteojos_food");
    public static final TagKey<Item> REPAIRS_CAIMAN_ARMOR = item("repairs_caiman_armor");
    public static final TagKey<Item> REPAIRS_ANACONDA_ARMOR = item("repairs_anaconda_armor");

    public static final TagKey<EntityType<?>> JAGUAR_PREY = entity("jaguar_prey");
    public static final TagKey<EntityType<?>> CAIMAN_PREY = entity("caiman_prey");
    public static final TagKey<EntityType<?>> ANACONDA_PREY = entity("anaconda_prey");
    public static final TagKey<EntityType<?>> OSO_HORMIGUERO_PREY = entity("oso_hormiguero_prey");

    /** Plantas cuyo fruto maduro se recoge con clic derecho sin romperlas. Los cultivos y el cacao no hacen falta aquí. */
    public static final TagKey<Block> MONO_PICKS = block("mono_picks");
    public static final TagKey<Block> COLIBRI_FLOWERS = block("colibri_flowers");
    /** Lo que pone a bailar al chigüiro cuando suena. */
    public static final TagKey<Block> MUSIC_PLAYERS = block("music_players");

    private ModTags() {
    }

    private static TagKey<Item> item(String path) {
        return TagKey.create(Registries.ITEM, FaunaCriollaMod.id(path));
    }

    private static TagKey<Block> block(String path) {
        return TagKey.create(Registries.BLOCK, FaunaCriollaMod.id(path));
    }

    private static TagKey<EntityType<?>> entity(String path) {
        return TagKey.create(Registries.ENTITY_TYPE, FaunaCriollaMod.id(path));
    }
}
