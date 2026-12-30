package io.github.alexf6.faunacriolla.entity.ai;

import io.github.alexf6.faunacriolla.entity.JaguarEntity;
import io.github.alexf6.faunacriolla.logic.PounceMath;
import java.util.EnumSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

/**
 * Caza del jaguar: se acerca agazapado, se detiene un instante y salta. Si falla o la presa huye, la persigue.
 */
public class JaguarHuntGoal extends Goal {

    private enum Phase { APPROACH, CROUCH, LEAP }

    private static final double STALK_SPEED = 0.75;
    private static final double CHASE_SPEED = 1.45;
    private static final double STALK_DISTANCE_SQR = 16.0 * 16.0;
    /** Si en este tiempo no llega a distancia de salto, deja de acechar y corre. */
    private static final int MAX_STALK_TICKS = 100;
    private static final int CROUCH_TICKS = 14;
    private static final int LEAP_TICKS = 24;
    private static final int POUNCE_COOLDOWN_TICKS = 70;
    private static final int BITE_INTERVAL_TICKS = 20;

    private final JaguarEntity jaguar;
    private Phase phase = Phase.APPROACH;
    private int phaseTicks;
    private int pounceCooldown;
    private int biteCooldown;
    private int repathTicks;

    public JaguarHuntGoal(JaguarEntity jaguar) {
        this.jaguar = jaguar;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = jaguar.getTarget();
        return !jaguar.isBaby() && target != null && target.isAlive();
    }

    @Override
    public void start() {
        enter(Phase.APPROACH);
        pounceCooldown = 0;
        repathTicks = 0;
        jaguar.setAggressive(true);
    }

    @Override
    public void stop() {
        jaguar.setCrouchingToPounce(false);
        jaguar.setAggressive(false);
        jaguar.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity target = jaguar.getTarget();
        if (target == null || !(jaguar.level() instanceof ServerLevel level)) {
            return;
        }
        jaguar.getLookControl().setLookAt(target, 30.0F, 30.0F);
        phaseTicks++;
        pounceCooldown--;
        biteCooldown--;
        switch (phase) {
            case APPROACH -> approach(level, target);
            case CROUCH -> {
                if (phaseTicks >= CROUCH_TICKS) {
                    leap(target);
                }
            }
            case LEAP -> {
                if (jaguar.isWithinMeleeAttackRange(target)) {
                    jaguar.pounceOn(level, target);
                    land();
                } else if (phaseTicks >= LEAP_TICKS || phaseTicks > 3 && jaguar.onGround()) {
                    land();
                }
            }
        }
    }

    private void approach(ServerLevel level, LivingEntity target) {
        double dx = target.getX() - jaguar.getX();
        double dy = target.getY() - jaguar.getY();
        double dz = target.getZ() - jaguar.getZ();
        if (pounceCooldown <= 0 && jaguar.onGround() && PounceMath.inRange(dx, dy, dz)
                && jaguar.getSensing().hasLineOfSight(target)) {
            jaguar.getNavigation().stop();
            jaguar.setCrouchingToPounce(true);
            enter(Phase.CROUCH);
            return;
        }
        boolean stalking = pounceCooldown <= 0 && phaseTicks < MAX_STALK_TICKS && !jaguar.isTame() && jaguar.getLastHurtByMob() != target
                && jaguar.distanceToSqr(target) < STALK_DISTANCE_SQR;
        jaguar.setCrouchingToPounce(stalking);
        if (--repathTicks <= 0) {
            repathTicks = 8;
            jaguar.getNavigation().moveTo(target, stalking ? STALK_SPEED : CHASE_SPEED);
        }
        if (biteCooldown <= 0 && jaguar.isWithinMeleeAttackRange(target)) {
            biteCooldown = BITE_INTERVAL_TICKS;
            jaguar.swingForAttack(InteractionHand.MAIN_HAND);
            jaguar.doHurtTarget(level, target);
        }
    }

    private void leap(LivingEntity target) {
        jaguar.setCrouchingToPounce(false);
        PounceMath.Launch launch = PounceMath.launch(
                target.getX() - jaguar.getX(), target.getY() - jaguar.getY(), target.getZ() - jaguar.getZ());
        jaguar.setDeltaMovement(launch.x(), launch.y(), launch.z());
        jaguar.playPounceSound();
        enter(Phase.LEAP);
    }

    private void land() {
        pounceCooldown = POUNCE_COOLDOWN_TICKS;
        biteCooldown = BITE_INTERVAL_TICKS / 2;
        enter(Phase.APPROACH);
    }

    private void enter(Phase next) {
        phase = next;
        phaseTicks = 0;
    }
}
