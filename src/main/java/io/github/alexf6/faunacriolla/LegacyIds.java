package io.github.alexf6.faunacriolla;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

/**
 * Ids que este contenido tenía cuando vivía en otro mod. Los alias hacen que los mundos guardados con el id viejo
 * carguen el nuevo; al volver a guardar queda escrito el nuevo. No se deben quitar.
 */
final class LegacyIds {

    private LegacyIds() {
    }

    /** Llamar después de registrar todo el contenido. */
    static void init() {
        alias(BuiltInRegistries.ENTITY_TYPE, "mitosyfauna",
                "chiguiro",
                "oso_anteojos",
                "condor",
                "rana_dardo");
        alias(BuiltInRegistries.ITEM, "mitosyfauna",
                "condor_feather",
                "dart_toxin",
                "poison_dart",
                "chiguiro_spawn_egg",
                "oso_anteojos_spawn_egg",
                "condor_spawn_egg",
                "rana_dardo_spawn_egg");
    }

    private static void alias(Registry<?> registry, String oldNamespace, String... paths) {
        for (String path : paths) {
            registry.addAlias(
                    Identifier.fromNamespaceAndPath(oldNamespace, path),
                    Identifier.fromNamespaceAndPath(FaunaCriollaMod.MOD_ID, path));
        }
    }
}
