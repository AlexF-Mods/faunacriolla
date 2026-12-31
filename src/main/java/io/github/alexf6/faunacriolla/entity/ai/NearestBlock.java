package io.github.alexf6.faunacriolla.entity.ai;

import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import org.jspecify.annotations.Nullable;

/** Búsqueda de un bloque alrededor de un animal, del más cercano al más lejano. */
final class NearestBlock {

    private NearestBlock() {
    }

    /** O(horizontal² · vertical) si no hay ninguno; se detiene en el primero. */
    static @Nullable BlockPos find(BlockPos origin, int horizontal, int vertical, Predicate<BlockPos> wanted) {
        for (BlockPos pos : BlockPos.withinBoxByManhattanDistance(origin, horizontal, vertical, horizontal)) {
            if (wanted.test(pos)) {
                return pos.immutable();
            }
        }
        return null;
    }
}
