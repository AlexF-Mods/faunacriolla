package io.github.alexf6.faunacriolla;

import io.github.alexf6.faunacriolla.entity.ModEntities;
import io.github.alexf6.faunacriolla.entity.ModSpawns;
import io.github.alexf6.faunacriolla.item.ModItems;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Punto de entrada: fauna nativa colombiana. */
public class FaunaCriollaMod implements ModInitializer {

    public static final String MOD_ID = "faunacriolla";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        FaunaCriollaConfig.load();
        ModSounds.init();
        ModEntities.init();
        ModItems.init();
        ModSpawns.init();
        LegacyIds.init();
        LOGGER.info("Fauna Criolla inicializado correctamente.");
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
