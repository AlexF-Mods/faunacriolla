package io.github.alexf6.faunacriolla.entity.ai;

import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;

/**
 * Busca presas de una etiqueta y, tras cazar, descansa: así un depredador no vacía una granja ni un río.
 */
public class HuntPreyGoal extends NearestAttackableTargetGoal<LivingEntity> {

    private static final int DIGESTION_TICKS = 6000;
    private static final int SEARCH_INTERVAL_TICKS = 40;

    private int nextHuntTick;

    public HuntPreyGoal(Mob mob, TagKey<EntityType<?>> prey) {
        super(mob, LivingEntity.class, SEARCH_INTERVAL_TICKS, true, false,
                (target, level) -> target.is(prey) && !hasOwner(target));
    }

    private static boolean hasOwner(LivingEntity target) {
        return target instanceof TamableAnimal pet && pet.isTame();
    }

    @Override
    public boolean canUse() {
        return !this.mob.isBaby() && this.mob.tickCount >= nextHuntTick && super.canUse();
    }

    @Override
    public void stop() {
        if (this.target != null && !this.target.isAlive()) {
            nextHuntTick = this.mob.tickCount + DIGESTION_TICKS;
        }
        super.stop();
    }
}
