package io.github.alexf6.faunacriolla;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FaunaCriollaConfigTest {

    @TempDir
    Path dir;

    private FaunaCriollaConfig load() {
        return FaunaCriollaConfig.loadOrCreate(dir.resolve("faunacriolla.json"), dir.resolve("mitosyfauna.json"));
    }

    @Test
    void createsTheFileWithDefaults() {
        assertEquals(FaunaCriollaConfig.defaults(), load());
        assertTrue(Files.exists(dir.resolve("faunacriolla.json")));
    }

    @Test
    void takesTheValuesFromTheOldModOnlyUntilItHasItsOwn() throws IOException {
        Files.writeString(dir.resolve("mitosyfauna.json"), "{\"chiguiroAuraRadius\": 10.0}");
        assertEquals(new FaunaCriollaConfig(10.0, 16, true, true, 8), load());
        Files.writeString(dir.resolve("mitosyfauna.json"), "{}");
        assertEquals(new FaunaCriollaConfig(10.0, 16, true, true, 8), load());
    }

    @Test
    void brokenFileIsBackedUpAndRegenerated() throws IOException {
        Path file = dir.resolve("faunacriolla.json");
        Files.writeString(file, "{no es json");
        assertEquals(FaunaCriollaConfig.defaults(), load());
        assertEquals("{no es json", Files.readString(dir.resolve("faunacriolla.json.bak")));
        assertEquals(FaunaCriollaConfig.defaults(), load());
    }

    @Test
    void outOfRangeValuesAreClamped() {
        assertEquals(24.0, new FaunaCriollaConfig(99.0, 16, true, true, 8).chiguiroAuraRadius());
        assertEquals(2.0, new FaunaCriollaConfig(-1.0, 16, true, true, 8).chiguiroAuraRadius());
        assertEquals(6.0, new FaunaCriollaConfig(Double.NaN, 16, true, true, 8).chiguiroAuraRadius());
        assertEquals(32, new FaunaCriollaConfig(6.0, Integer.MAX_VALUE, true, true, 8).jaguarSenseRadius());
        assertEquals(4, new FaunaCriollaConfig(6.0, -5, true, true, 8).jaguarSenseRadius());
        assertEquals(16, new FaunaCriollaConfig(6.0, 16, true, true, Integer.MAX_VALUE).monoHarvestRadius());
        assertEquals(0, new FaunaCriollaConfig(6.0, 16, true, true, -1).monoHarvestRadius());
    }

    @Test
    void filesFromBeforeTheNewAnimalsKeepTheirValues() throws IOException {
        Files.writeString(dir.resolve("faunacriolla.json"), "{\"chiguiroAuraRadius\": 9.0}");
        assertEquals(new FaunaCriollaConfig(9.0, 16, true, true, 8), load());
        Files.writeString(dir.resolve("faunacriolla.json"), "{\"caimanAmbushesSwimmers\": false}");
        assertEquals(new FaunaCriollaConfig(6.0, 16, false, true, 8), load());
    }

    @Test
    void theNewOptionsAreReadFromTheFile() throws IOException {
        Files.writeString(dir.resolve("faunacriolla.json"), "{\"piranasAttackWounded\": false, \"monoHarvestRadius\": 0}");
        assertEquals(new FaunaCriollaConfig(6.0, 16, true, false, 0), load());
    }
}
