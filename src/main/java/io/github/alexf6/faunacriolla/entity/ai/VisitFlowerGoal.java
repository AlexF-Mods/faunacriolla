package io.github.alexf6.faunacriolla.entity.ai;

import io.github.alexf6.faunacriolla.ModTags;
import io.github.alexf6.faunacriolla.entity.ColibriEntity;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

/** El colibrí se queda suspendido frente a una flor y bebe. Si lo alimentaron, la poliniza al terminar. */
public class VisitFlowerGoal extends Goal {

    private static final int HORIZONTAL_RANGE = 8;
    private static final int VERTICAL_RANGE = 4;
    private static final int REST_TICKS = 100;
    private static final int DRINK_TICKS = 50;
    private static final int MAX_FLIGHT_TICKS = 160;
    private static final double HOVER_HEIGHT = 0.75;
    private static final double HOVER_DISTANCE = 0.55;
    private static final double ARRIVED_SQR = 0.45 * 0.45;

    private final ColibriEntity bird;
    private BlockPos flower;
    private Vec3 hover;
    private int nextVisitTick;
    private int flightTicks;
    private int drinkTicks;

    public VisitFlowerGoal(ColibriEntity bird) {
        this.bird = bird;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (bird.tickCount < nextVisitTick && !bird.hasPollen()) {
            return false;
        }
        nextVisitTick = bird.tickCount + REST_TICKS + bird.getRandom().nextInt(REST_TICKS);
        BlockPos origin = bird.blockPosition();
        // Con polen va a la más cercana, para que se elija cuál multiplicar; si no, a cualquiera.
        flower = bird.hasPollen()
                ? NearestBlock.find(origin, HORIZONTAL_RANGE, VERTICAL_RANGE, this::isFlower)
                : randomFlower(origin);
        return flower != null;
    }

    private BlockPos randomFlower(BlockPos origin) {
        for (BlockPos pos : BlockPos.randomBetweenClosed(bird.getRandom(), 60,
                origin.getX() - HORIZONTAL_RANGE, origin.getY() - VERTICAL_RANGE, origin.getZ() - HORIZONTAL_RANGE,
                origin.getX() + HORIZONTAL_RANGE, origin.getY() + 1, origin.getZ() + HORIZONTAL_RANGE)) {
            if (isFlower(pos)) {
                return pos.immutable();
            }
        }
        return NearestBlock.find(origin, HORIZONTAL_RANGE / 2, VERTICAL_RANGE, this::isFlower);
    }

    private boolean isFlower(BlockPos pos) {
        return bird.level().isLoaded(pos) && bird.level().getBlockState(pos).is(ModTags.COLIBRI_FLOWERS);
    }

    @Override
    public void start() {
        flightTicks = 0;
        drinkTicks = 0;
        Vec3 center = Vec3.atBottomCenterOf(flower);
        Vec3 away = bird.position().subtract(center).multiply(1.0, 0.0, 1.0);
        Vec3 side = away.lengthSqr() < 1.0E-4 ? new Vec3(1.0, 0.0, 0.0) : away.normalize();
        hover = center.add(side.scale(HOVER_DISTANCE)).add(0.0, HOVER_HEIGHT, 0.0);
    }

    @Override
    public boolean canContinueToUse() {
        return flower != null && isFlower(flower) && flightTicks < MAX_FLIGHT_TICKS && drinkTicks < DRINK_TICKS;
    }

    @Override
    public void stop() {
        flower = null;
        bird.setDrinking(false);
        bird.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        Vec3 center = Vec3.atCenterOf(flower);
        double distanceSqr = bird.position().distanceToSqr(hover);
        if (drinkTicks == 0 && distanceSqr > ARRIVED_SQR) {
            flightTicks++;
            if (distanceSqr < 4.0) {
                bird.getNavigation().stop();
                bird.getMoveControl().setWantedPosition(hover.x, hover.y, hover.z, 0.8);
            } else if (flightTicks % 10 == 1) {
                bird.getNavigation().moveTo(hover.x, hover.y, hover.z, 1.2);
            }
            return;
        }
        bird.getNavigation().stop();
        bird.setDrinking(true);
        // Suspendido: corrige la posición poco a poco en vez de moverse.
        bird.setDeltaMovement(hover.subtract(bird.position()).scale(0.15));
        bird.getLookControl().setLookAt(center.x, center.y - 0.1, center.z, 60.0F, 60.0F);
        bird.faceTowards(center);
        if (++drinkTicks >= DRINK_TICKS && bird.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.WAX_ON, center.x, center.y, center.z, 3, 0.15, 0.15, 0.15, 0.0);
            bird.pollinate(level, flower);
        }
    }
}
