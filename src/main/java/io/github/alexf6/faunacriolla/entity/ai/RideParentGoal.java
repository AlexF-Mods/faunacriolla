package io.github.alexf6.faunacriolla.entity.ai;

import java.util.Comparator;
import java.util.EnumSet;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.Goal;

/** La cría busca a un adulto de su especie sin pasajero y se le sube al lomo. */
public class RideParentGoal extends Goal {

    private static final double SEARCH_RANGE = 8.0;
    private static final double MOUNT_DISTANCE_SQR = 1.8 * 1.8;
    private static final int MAX_WALK_TICKS = 100;

    private final TamableAnimal baby;
    private TamableAnimal parent;
    private int walkTicks;

    public RideParentGoal(TamableAnimal baby) {
        this.baby = baby;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (!baby.isBaby() || baby.isPassenger() || baby.isInWater() || baby.isOrderedToSit()
                || baby.getRandom().nextInt(reducedTickDelay(40)) != 0) {
            return false;
        }
        parent = baby.level().getEntitiesOfClass(TamableAnimal.class, baby.getBoundingBox().inflate(SEARCH_RANGE), this::canCarry)
                .stream().min(Comparator.comparingDouble(baby::distanceToSqr)).orElse(null);
        return parent != null;
    }

    private boolean canCarry(TamableAnimal adult) {
        return adult.getType() == baby.getType() && !adult.isBaby() && adult.isAlive() && !adult.isVehicle() && !adult.isInWater();
    }

    @Override
    public boolean canContinueToUse() {
        return parent != null && canCarry(parent) && !baby.isPassenger() && walkTicks < MAX_WALK_TICKS;
    }

    @Override
    public void start() {
        walkTicks = 0;
    }

    @Override
    public void stop() {
        parent = null;
        baby.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (walkTicks++ % 10 == 0) {
            baby.getNavigation().moveTo(parent, 1.2);
        }
        if (baby.distanceToSqr(parent) < MOUNT_DISTANCE_SQR) {
            baby.startRiding(parent);
        }
    }
}
