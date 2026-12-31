package io.github.alexf6.faunacriolla;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Configuración de {@code faunacriolla} ({@code config/faunacriolla.json}). Los valores fuera de rango se corrigen al construirla.
 * <p>
 * Estas opciones vivían en {@code config/mitosyfauna.json}: una clave que falte aquí toma el valor que tuviera allí.
 */
public record FaunaCriollaConfig(
        double chiguiroAuraRadius,
        int jaguarSenseRadius,
        boolean caimanAmbushesSwimmers,
        boolean piranasAttackWounded,
        int monoHarvestRadius
) {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = "faunacriolla.json";
    private static final String LEGACY_FILE_NAME = "mitosyfauna.json";

    public FaunaCriollaConfig {
        chiguiroAuraRadius = Double.isFinite(chiguiroAuraRadius) ? Math.clamp(chiguiroAuraRadius, 2.0, 24.0) : 6.0;
        jaguarSenseRadius = Math.clamp(jaguarSenseRadius, 4, 32);
        monoHarvestRadius = Math.clamp(monoHarvestRadius, 0, 16);
    }

    public static FaunaCriollaConfig defaults() {
        return new FaunaCriollaConfig(6.0, 16, true, true, 8);
    }

    public static FaunaCriollaConfig get() {
        return Holder.instance;
    }

    public static void load() {
        Path dir = FabricLoader.getInstance().getConfigDir();
        Holder.instance = loadOrCreate(dir.resolve(FILE_NAME), dir.resolve(LEGACY_FILE_NAME));
    }

    /** Lee {@code path} y lo reescribe saneado. Si está dañado, lo guarda como {@code .bak} y lo regenera. */
    static FaunaCriollaConfig loadOrCreate(Path path, Path legacyPath) {
        FaunaCriollaConfig config = defaults();
        try {
            config = read(legacyPath, config);
        } catch (IOException | JsonParseException e) {
            FaunaCriollaMod.LOGGER.warn("No se pudo leer {}; no se migran sus valores.", legacyPath, e);
        }
        try {
            config = read(path, config);
        } catch (IOException | JsonParseException e) {
            FaunaCriollaMod.LOGGER.warn("Configuración dañada en {}; se guarda como .bak y se regenera.", path, e);
            backup(path);
        }
        write(path, config);
        return config;
    }

    private static FaunaCriollaConfig read(Path path, FaunaCriollaConfig fallback) throws IOException {
        if (!Files.exists(path)) {
            return fallback;
        }
        try (Reader reader = Files.newBufferedReader(path)) {
            Raw raw = GSON.fromJson(reader, Raw.class);
            return raw == null ? fallback : raw.over(fallback);
        }
    }

    private static void backup(Path path) {
        try {
            Files.copy(path, path.resolveSibling(path.getFileName() + ".bak"), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            FaunaCriollaMod.LOGGER.warn("No se pudo respaldar {}", path, e);
        }
    }

    private static void write(Path path, FaunaCriollaConfig config) {
        try {
            Files.createDirectories(path.toAbsolutePath().getParent());
            try (Writer writer = Files.newBufferedWriter(path)) {
                GSON.toJson(config, writer);
            }
        } catch (IOException e) {
            FaunaCriollaMod.LOGGER.warn("No se pudo guardar {}", path, e);
        }
    }

    private static final class Holder {
        private static volatile FaunaCriollaConfig instance = defaults();
    }

    /** Claves tal como vienen en el JSON; {@code null} si faltan. */
    private static final class Raw {
        Double chiguiroAuraRadius;
        Integer jaguarSenseRadius;
        Boolean caimanAmbushesSwimmers;
        Boolean piranasAttackWounded;
        Integer monoHarvestRadius;

        FaunaCriollaConfig over(FaunaCriollaConfig base) {
            return new FaunaCriollaConfig(
                    chiguiroAuraRadius != null ? chiguiroAuraRadius : base.chiguiroAuraRadius,
                    jaguarSenseRadius != null ? jaguarSenseRadius : base.jaguarSenseRadius,
                    caimanAmbushesSwimmers != null ? caimanAmbushesSwimmers : base.caimanAmbushesSwimmers,
                    piranasAttackWounded != null ? piranasAttackWounded : base.piranasAttackWounded,
                    monoHarvestRadius != null ? monoHarvestRadius : base.monoHarvestRadius);
        }
    }
}
