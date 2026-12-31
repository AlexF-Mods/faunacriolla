package io.github.alexf6.faunacriolla.entity.ai;

import io.github.alexf6.faunacriolla.entity.OsoAnteojosEntity;
import io.github.alexf6.faunacriolla.logic.TreeShake;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

/**
 * El oso bien alimentado va al árbol más cercano, se para en dos patas y lo sacude. Cada hoja suelta lo mismo que daría
 * al romperla a mano, así que sirve con árboles de otros mods. No rompe ningún bloque.
 */
public class ShakeTreeGoal extends Goal {

    private static final int HORIZONTAL_RANGE = 12;
    private static final int VERTICAL_RANGE = 5;
    private static final int MAX_WALK_TICKS = 240;
    private static final int REPATH_TICKS = 10;
    private static final double WALK_SPEED = 1.2;
    private static final double REACH_SQR = 1.55 * 1.55;
    /** Con ramas hasta el suelo no se llega al tronco: se sacude desde el borde de la copa. */
    private static final double BRANCH_REACH_SQR = 4.5 * 4.5;
    private static final double REACH_HEIGHT = 2.5;
    private static final int HONEYCOMBS = 3;

    private final OsoAnteojosEntity bear;
    private WildTree tree;
    private List<BlockPos> leaves = List.of();
    private int walkTicks;
    private int shakeTicks;

    public ShakeTreeGoal(OsoAnteojosEntity bear) {
        this.bear = bear;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    /** Busca un árbol cerca. Solo se llama cuando alguien alimenta al oso. */
    public boolean findTree() {
        WildTree found = WildTree.nearest(bear.level(), bear.blockPosition(), HORIZONTAL_RANGE, VERTICAL_RANGE);
        tree = found != null && canWalkTo(found) ? found : null;
        return tree != null;
    }

    private boolean canWalkTo(WildTree found) {
        Vec3 trunk = Vec3.atBottomCenterOf(found.base());
        if (isWithin(bear.position(), trunk, REACH_SQR)) {
            return true;
        }
        Path path = bear.getNavigation().createPath(found.base(), 1);
        return path != null && path.getEndNode() != null
                && isWithin(Vec3.atBottomCenterOf(path.getEndNode().asBlockPos()), trunk, BRANCH_REACH_SQR);
    }

    /** Ya comió y va hacia un árbol o lo está sacudiendo. */
    public boolean isBusy() {
        return tree != null;
    }

    @Override
    public boolean canUse() {
        if (!canContinueToUse()) {
            tree = null;
        }
        return tree != null;
    }

    @Override
    public boolean canContinueToUse() {
        return tree != null && bear.getTarget() == null && !bear.isInWater() && tree.stands(bear.level())
                && walkTicks < MAX_WALK_TICKS && shakeTicks < TreeShake.DURATION_TICKS;
    }

    @Override
    public void start() {
        leaves = new ArrayList<>(tree.leaves());
        // La mezcla decide qué hojas sueltan algo cuando la copa pasa del máximo.
        for (int i = leaves.size(); i > 1; i--) {
            Collections.swap(leaves, i - 1, bear.getRandom().nextInt(i));
        }
    }

    @Override
    public void stop() {
        tree = null;
        leaves = List.of();
        walkTicks = 0;
        shakeTicks = 0;
        bear.setShaking(false);
        bear.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        Vec3 trunk = Vec3.atBottomCenterOf(tree.base());
        if (shakeTicks == 0 && !hasArrived(trunk)) {
            if (walkTicks++ % REPATH_TICKS == 0) {
                bear.getNavigation().moveTo(trunk.x, trunk.y, trunk.z, 1, WALK_SPEED);
            }
            return;
        }
        bear.getNavigation().stop();
        bear.setShaking(true);
        bear.faceTowards(trunk);
        bear.getLookControl().setLookAt(trunk.x, bear.getEyeY() + 1.0, trunk.z);
        int shed = TreeShake.shedUntil(shakeTicks, leaves.size());
        shakeTicks++;
        if (TreeShake.isPulse(shakeTicks) && bear.level() instanceof ServerLevel level) {
            shake(level, trunk, shed, TreeShake.shedUntil(shakeTicks, leaves.size()));
        }
        if (shakeTicks >= TreeShake.DURATION_TICKS && bear.level() instanceof ServerLevel level) {
            takeHoney(level, trunk);
            bear.finishShaking();
        }
    }

    private boolean hasArrived(Vec3 trunk) {
        return isWithin(bear.position(), trunk, REACH_SQR)
                || walkTicks > 0 && bear.getNavigation().isDone() && isWithin(bear.position(), trunk, BRANCH_REACH_SQR);
    }

    private static boolean isWithin(Vec3 from, Vec3 trunk, double distanceSqr) {
        return trunk.subtract(from).horizontalDistanceSqr() < distanceSqr && Math.abs(trunk.y - from.y) < REACH_HEIGHT;
    }

    private void shake(ServerLevel level, Vec3 trunk, int from, int to) {
        for (int i = from; i < to; i++) {
            BlockPos pos = leaves.get(i);
            BlockState state = level.getBlockState(pos);
            if (!WildTree.isWildLeaf(state)) {
                continue;
            }
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state),
                    pos.getX() + 0.5, pos.getY() - 0.1, pos.getZ() + 0.5, 3, 0.3, 0.05, 0.3, 0.0);
            Block.getDrops(state, level, pos, null).forEach(stack -> drop(level, trunk, stack));
            if (i == from) {
                level.playSound(null, pos, state.getSoundType().getBreakSound(), SoundSource.NEUTRAL, 0.7F,
                        0.8F + level.getRandom().nextFloat() * 0.3F);
            }
        }
    }

    /** Baja el panal sin enojar a las abejas. */
    private void takeHoney(ServerLevel level, Vec3 trunk) {
        BlockPos nest = tree.nest();
        if (nest == null) {
            return;
        }
        BlockState state = level.getBlockState(nest);
        if (WildTree.isFullNest(state) && state.getBlock() instanceof BeehiveBlock hive) {
            hive.resetHoneyLevel(level, state, nest);
            drop(level, trunk, new ItemStack(Items.HONEYCOMB, HONEYCOMBS));
        }
    }

    /** Cae detrás del oso, lejos del tronco, donde se puede recoger. */
    private void drop(ServerLevel level, Vec3 trunk, ItemStack stack) {
        Vec3 away = bear.position().subtract(trunk).multiply(1.0, 0.0, 1.0).normalize();
        float side = (level.getRandom().nextFloat() - 0.5F) * Mth.HALF_PI;
        Vec3 spot = bear.position().add(away.yRot(side).scale(0.4));
        Block.popResource(level, BlockPos.containing(spot.x, bear.getY() + 0.5, spot.z), stack);
    }
}
