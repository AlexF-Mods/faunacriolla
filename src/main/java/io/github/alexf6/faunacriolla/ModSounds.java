package io.github.alexf6.faunacriolla;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

/** Sonidos propios de los animales. */
public final class ModSounds {

    /** Voces de un animal. */
    public record Voice(SoundEvent ambient, SoundEvent hurt, SoundEvent death) {
    }

    public static final Voice CHIGUIRO = voice("chiguiro");
    public static final Voice OSO_ANTEOJOS = voice("oso_anteojos");
    public static final Voice CONDOR = voice("condor");
    public static final Voice RANA_DARDO = voice("rana_dardo");
    public static final Voice JAGUAR = voice("jaguar");
    public static final Voice TUCAN = voice("tucan");
    public static final Voice CAIMAN = voice("caiman");
    public static final Voice MANATI = voice("manati");
    public static final Voice MONO_CAPUCHINO = voice("mono_capuchino");
    public static final Voice ANACONDA = voice("anaconda");
    public static final Voice OSO_HORMIGUERO = voice("oso_hormiguero");
    public static final Voice COLIBRI = voice("colibri");
    public static final SoundEvent PIRANA_AMBIENT = register("entity.pirana.ambient");
    public static final SoundEvent PIRANA_BITE = register("entity.pirana.bite");

    private ModSounds() {
    }

    /** Carga la clase: registra los sonidos en el momento correcto. */
    static void init() {
    }

    private static Voice voice(String animal) {
        String prefix = "entity." + animal + ".";
        return new Voice(register(prefix + "ambient"), register(prefix + "hurt"), register(prefix + "death"));
    }

    private static SoundEvent register(String path) {
        Identifier id = FaunaCriollaMod.id(path);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
    }
}
