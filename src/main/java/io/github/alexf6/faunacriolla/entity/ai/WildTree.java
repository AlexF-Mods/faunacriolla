package io.github.alexf6.faunacriolla.entity.ai;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * Un árbol que creció solo: tronco con hojas naturales. Las hojas puestas a mano no cuentan, así que una casa o un seto
 * nunca es un árbol.
 *
 * @param base   bloque más bajo del tronco
 * @param leaves hojas naturales alrededor de la copa
 * @param nest   panal de abejas silvestre lleno de miel, si lo hay
 */
record WildTree(BlockPos base, List<BlockPos> leaves, @Nullable BlockPos nest) {

    private static final int MAX_TRUNK = 32;
    private static final int CROWN_RADIUS = 3;
    private static final int CROWN_ABOVE_TRUNK = 2;

    /** O(horizontal² · vertical), más la copa de cada tronco que encuentre. */
    static @Nullable WildTree nearest(Level level, BlockPos origin, int horizontal, int vertical) {
        for (BlockPos pos : BlockPos.withinBoxByManhattanDistance(origin, horizontal, vertical, horizontal)) {
            if (level.isLoaded(pos) && isLog(level, pos) && !isLog(level, pos.below())) {
                WildTree tree = at(level, pos.immutable());
                if (tree != null) {
                    return tree;
                }
            }
        }
        return null;
    }

    private static @Nullable WildTree at(Level level, BlockPos base) {
        int height = 1;
        while (height < MAX_TRUNK && isLog(level, base.above(height))) {
            height++;
        }
        List<BlockPos> leaves = new ArrayList<>();
        BlockPos nest = null;
        for (BlockPos pos : BlockPos.betweenClosed(
                base.offset(-CROWN_RADIUS, 0, -CROWN_RADIUS),
                base.offset(CROWN_RADIUS, height + CROWN_ABOVE_TRUNK, CROWN_RADIUS))) {
            if (!level.isLoaded(pos)) {
                continue;
            }
            BlockState state = level.getBlockState(pos);
            if (isWildLeaf(state)) {
                leaves.add(pos.immutable());
            } else if (isFullNest(state)) {
                nest = pos.immutable();
            }
        }
        return leaves.isEmpty() ? null : new WildTree(base, leaves, nest);
    }

    boolean stands(Level level) {
        return isLog(level, base);
    }

    static boolean isWildLeaf(BlockState state) {
        return state.is(BlockTags.LEAVES) && state.hasProperty(LeavesBlock.PERSISTENT)
                && !state.getValue(LeavesBlock.PERSISTENT);
    }

    static boolean isFullNest(BlockState state) {
        return state.is(Blocks.BEE_NEST) && state.getValue(BeehiveBlock.HONEY_LEVEL) >= BeehiveBlock.MAX_HONEY_LEVELS;
    }

    private static boolean isLog(Level level, BlockPos pos) {
        return level.getBlockState(pos).is(BlockTags.LOGS);
    }
}
