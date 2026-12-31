package io.github.alexf6.faunacriolla.entity.ai;

import io.github.alexf6.faunacriolla.FaunaCriollaConfig;
import io.github.alexf6.faunacriolla.ModTags;
import io.github.alexf6.faunacriolla.entity.MonoCapuchinoEntity;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Cosecha del mono domesticado: va a la planta madura más cercana, la recoge dejándola sembrada y, al llenar las
 * manos o quedarse sin plantas, le lleva todo a su dueño. Busca en O(radio²) una vez cada pocos segundos.
 */
public class HarvestForOwnerGoal extends Goal {

    private static final int SEARCH_INTERVAL_TICKS = 60;
    private static final int VERTICAL_RANGE = 4;
    private static final int MAX_WALK_TICKS = 140;
    private static final int PLANTS_PER_TRIP = 6;
    private static final double OWNER_RANGE_SQR = 24.0 * 24.0;
    private static final double HAND_OVER_SQR = 2.5 * 2.5;
    private static final double REACH_SQR = 1.8 * 1.8;
    private static final double SPEED = 1.15;

    private final MonoCapuchinoEntity monkey;
    private BlockPos plant;
    private BlockPos unreachable;
    private int picked;
    private int walkTicks;
    private int nextSearchTick;

    public HarvestForOwnerGoal(MonoCapuchinoEntity monkey) {
        this.monkey = monkey;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        if (monkey.tickCount < nextSearchTick) {
            return false;
        }
        nextSearchTick = monkey.tickCount + SEARCH_INTERVAL_TICKS + monkey.getRandom().nextInt(20);
        if (!canWork()) {
            return false;
        }
        findPlant();
        return plant != null || !monkey.getInventory().isEmpty();
    }

    private boolean canWork() {
        return monkey.isTame() && !monkey.isBaby() && !monkey.isOrderedToSit() && !monkey.isPassenger()
                && monkey.getOwner() instanceof Player owner && !owner.isSpectator()
                && monkey.distanceToSqr(owner) < OWNER_RANGE_SQR;
    }

    @Override
    public boolean canContinueToUse() {
        return canWork() && (plant != null || !monkey.getInventory().isEmpty()) && walkTicks < MAX_WALK_TICKS;
    }

    @Override
    public void start() {
        picked = 0;
        walkTicks = 0;
    }

    @Override
    public void stop() {
        if (plant != null) {
            unreachable = plant;
            plant = null;
        }
        monkey.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (!(monkey.level() instanceof ServerLevel level) || !(monkey.getOwner() instanceof Player owner)) {
            return;
        }
        walkTicks++;
        if (plant != null) {
            tickPlant(level, owner);
        } else {
            tickDelivery(owner);
        }
    }

    private void tickPlant(ServerLevel level, Player owner) {
        Vec3 center = Vec3.atCenterOf(plant);
        monkey.getLookControl().setLookAt(center);
        double dx = center.x - monkey.getX();
        double dz = center.z - monkey.getZ();
        // Trepa y salta: alcanza cacao y mangos que estén por encima de su cabeza.
        if (dx * dx + dz * dz < REACH_SQR && Math.abs(center.y - monkey.getY()) <= VERTICAL_RANGE) {
            harvest(level, owner);
            picked++;
            walkTicks = 0;
            plant = null;
            if (picked < PLANTS_PER_TRIP) {
                findPlant();
            }
        } else if (walkTicks % 10 == 1) {
            monkey.getNavigation().moveTo(center.x, center.y, center.z, SPEED);
        } else if (walkTicks >= MAX_WALK_TICKS / 2) {
            unreachable = plant;
            plant = null;
            walkTicks = 0;
        }
    }

    private void tickDelivery(Player owner) {
        monkey.getLookControl().setLookAt(owner);
        if (monkey.distanceToSqr(owner) < HAND_OVER_SQR) {
            for (ItemStack stack : monkey.getInventory().removeAllItems()) {
                BehaviorUtils.throwItem(monkey, stack, owner.position());
            }
            monkey.playAmbientSound();
        } else if (walkTicks % 10 == 1) {
            monkey.getNavigation().moveTo(owner, SPEED);
        }
    }

    private void findPlant() {
        plant = null;
        int radius = FaunaCriollaConfig.get().monoHarvestRadius();
        if (radius == 0 || !(monkey.level() instanceof ServerLevel level)
                || !level.getGameRules().get(GameRules.MOB_GRIEFING)) {
            return;
        }
        plant = NearestBlock.find(monkey.blockPosition(), radius, VERTICAL_RANGE,
                pos -> !pos.equals(unreachable) && level.isLoaded(pos) && isRipe(level.getBlockState(pos)));
        if (plant == null) {
            unreachable = null;
        }
    }

    private static boolean isRipe(BlockState state) {
        if (state.getBlock() instanceof CropBlock crop) {
            return crop.isMaxAge(state);
        }
        if (state.getBlock() instanceof CocoaBlock) {
            return state.getValue(CocoaBlock.AGE) == CocoaBlock.MAX_AGE;
        }
        return state.is(ModTags.MONO_PICKS) && hasFruit(state);
    }

    /** Bayas y frutales de cualquier mod: el fruto está en su propiedad {@code age}, {@code fruit} o {@code berries}. */
    private static boolean hasFruit(BlockState state) {
        for (Property<?> property : state.getProperties()) {
            if (property instanceof BooleanProperty berries && property.getName().equals("berries")) {
                return state.getValue(berries);
            }
            if (property instanceof IntegerProperty age && (age.getName().equals("age") || age.getName().equals("fruit"))) {
                return state.getValue(age).equals(age.getPossibleValues().getLast());
            }
        }
        return false;
    }

    private void harvest(ServerLevel level, Player owner) {
        BlockState state = level.getBlockState(plant);
        if (!isRipe(state)) {
            return;
        }
        if (state.getBlock() instanceof CropBlock crop) {
            keep(level, replanted(state, level), crop.getStateForAge(0));
        } else if (state.getBlock() instanceof CocoaBlock) {
            keep(level, replanted(state, level), state.setValue(CocoaBlock.AGE, 0));
        } else {
            state.useWithoutItem(level, owner, new BlockHitResult(Vec3.atCenterOf(plant), Direction.UP, plant, false));
            for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, new AABB(plant).inflate(0.5),
                    item -> item.tickCount == 0)) {
                ItemStack rest = monkey.getInventory().addItem(item.getItem());
                if (rest.isEmpty()) {
                    item.discard();
                } else {
                    item.setItem(rest);
                }
            }
        }
        monkey.playSound(SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, 0.8F, 1.1F);
    }

    /** Lo que da la planta menos la semilla con la que se vuelve a sembrar. */
    private List<ItemStack> replanted(BlockState state, ServerLevel level) {
        List<ItemStack> drops = Block.getDrops(state, level, plant, null, monkey, ItemStack.EMPTY);
        ItemStack seed = state.getCloneItemStack(level, plant, false);
        drops.stream().filter(drop -> drop.is(seed.getItem())).findFirst().ifPresent(drop -> drop.shrink(1));
        return drops;
    }

    private void keep(ServerLevel level, List<ItemStack> drops, BlockState sown) {
        level.levelEvent(2001, plant, Block.getId(level.getBlockState(plant)));
        level.setBlock(plant, sown, Block.UPDATE_ALL);
        for (ItemStack drop : drops) {
            if (!drop.isEmpty()) {
                Block.popResource(level, plant, monkey.getInventory().addItem(drop));
            }
        }
    }
}
