package io.github.alexf6.faunacriolla;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** Referencias rotas entre modelos, texturas y traducciones: se detectan aquí, no jugando. */
class ResourcesTest {

    private static final String ID = "faunacriolla";
    private static final Path ROOT = Path.of("src/main/resources");
    private static final Path ASSETS = ROOT.resolve("assets/" + ID);
    private static final Pattern REFERENCE = Pattern.compile("\"" + ID + ":((?:block|item)/[a-z0-9_/]+)\"");

    @Test
    void everyModelAndTextureReferenceExists() throws IOException {
        List<String> missing = new ArrayList<>();
        for (String folder : List.of("items", "blockstates", "models")) {
            for (Path file : jsonFiles(ASSETS.resolve(folder))) {
                Matcher m = REFERENCE.matcher(Files.readString(file));
                while (m.find()) {
                    if (!Files.exists(ASSETS.resolve("models/" + m.group(1) + ".json"))
                            && !Files.exists(ASSETS.resolve("textures/" + m.group(1) + ".png"))) {
                        missing.add(file + " -> " + m.group(1));
                    }
                }
            }
        }
        assertEquals(List.of(), missing);
    }

    @Test
    void everyItemHasANameAndAllLanguagesShareTheSameKeys() throws IOException {
        Set<String> base = keys(ASSETS.resolve("lang/en_us.json"));
        for (Path file : jsonFiles(ASSETS.resolve("lang"))) {
            assertEquals(base, keys(file), file.toString());
        }
        for (Path file : jsonFiles(ASSETS.resolve("items"))) {
            String name = file.getFileName().toString().replace(".json", "");
            assertTrue(base.contains("item." + ID + "." + name) || base.contains("block." + ID + "." + name), name);
        }
    }

    @Test
    void everyBlockDropsSomething() throws IOException {
        for (Path file : jsonFiles(ASSETS.resolve("blockstates"))) {
            assertTrue(Files.exists(ROOT.resolve("data/" + ID + "/loot_table/blocks/" + file.getFileName())), file.toString());
        }
    }

    @Test
    void everySoundHasItsFileAndSubtitle() throws IOException {
        JsonObject sounds = JsonParser.parseString(Files.readString(ASSETS.resolve("sounds.json"))).getAsJsonObject();
        Set<String> texts = keys(ASSETS.resolve("lang/en_us.json"));
        for (String event : sounds.keySet()) {
            JsonObject sound = sounds.getAsJsonObject(event);
            assertTrue(texts.contains(sound.get("subtitle").getAsString()), event);
            for (JsonElement file : sound.getAsJsonArray("sounds")) {
                String path = file.getAsString().replace(ID + ":", "");
                assertTrue(Files.exists(ASSETS.resolve("sounds/" + path + ".ogg")), path);
            }
        }
    }

    @Test
    void everyAdvancementHasTextsAndAnExistingParent() throws IOException {
        Path folder = ROOT.resolve("data/" + ID + "/advancement");
        Set<String> texts = keys(ASSETS.resolve("lang/en_us.json"));
        for (Path file : jsonFiles(folder)) {
            JsonObject advancement = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
            JsonObject display = advancement.getAsJsonObject("display");
            for (String text : List.of("title", "description")) {
                assertTrue(texts.contains(display.getAsJsonObject(text).get("translate").getAsString()), file.toString());
            }
            if (advancement.has("parent")) {
                String parent = advancement.get("parent").getAsString().replace(ID + ":", "");
                assertTrue(Files.exists(folder.resolve(parent + ".json")), file + " -> " + parent);
            }
        }
    }

    private static Set<String> keys(Path file) throws IOException {
        return JsonParser.parseString(Files.readString(file)).getAsJsonObject().keySet();
    }

    private static List<Path> jsonFiles(Path folder) throws IOException {
        if (!Files.exists(folder)) {
            return List.of();
        }
        try (Stream<Path> files = Files.walk(folder)) {
            return files.filter(f -> f.toString().endsWith(".json")).toList();
        }
    }
}
