package io.github.alexf6.faunacriolla.entity.ai;

import io.github.alexf6.faunacriolla.ModSounds;
import io.github.alexf6.faunacriolla.ModTags;
import java.util.Comparator;
import java.util.EnumSet;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;

/** Devora la carne que cae al agua y, de vez en cuando, deja el hueso. Con carne cerca no ataca a nadie. */
public class StripBaitGoal extends Goal {

    private static final double SEARCH_RANGE = 10.0;
    private static final double BITE_DISTANCE_SQR = 1.0;
    private static final int BITE_INTERVAL_TICKS = 8;
    private static final int BITES_PER_ITEM = 5;
    private static final int ITEMS_PER_BONE = 2;
    private static final double SPEED = 2.0;

    private final Mob fish;
    private ItemEntity bait;
    private int biteCooldown;
    private int bites;

    public StripBaitGoal(Mob fish) {
        this.fish = fish;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!fish.isInWater() || fish.getRandom().nextInt(reducedTickDelay(10)) != 0) {
            return false;
        }
        bait = fish.level().getEntitiesOfClass(ItemEntity.class, fish.getBoundingBox().inflate(SEARCH_RANGE), StripBaitGoal::isBait)
                .stream().min(Comparator.comparingDouble(fish::distanceToSqr)).orElse(null);
        return bait != null;
    }

    private static boolean isBait(ItemEntity item) {
        return item.isAlive() && item.isInWater() && item.getItem().is(ModTags.PIRANA_BAIT);
    }

    @Override
    public boolean canContinueToUse() {
        return bait != null && isBait(bait) && fish.isInWater() && fish.distanceToSqr(bait) < 4.0 * SEARCH_RANGE * SEARCH_RANGE;
    }

    @Override
    public void start() {
        fish.setTarget(null);
        fish.setAggressive(true);
        biteCooldown = 0;
    }

    @Override
    public void stop() {
        bait = null;
        fish.setAggressive(false);
        fish.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (!(fish.level() instanceof ServerLevel level)) {
            return;
        }
        fish.getLookControl().setLookAt(bait);
        biteCooldown--;
        if (fish.tickCount % 5 == 0) {
            fish.getNavigation().moveTo(bait, SPEED);
        }
        if (biteCooldown <= 0 && fish.distanceToSqr(bait) < BITE_DISTANCE_SQR) {
            biteCooldown = BITE_INTERVAL_TICKS;
            bite(level);
        }
    }

    private void bite(ServerLevel level) {
        ItemStack meat = bait.getItem();
        level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, ItemStackTemplate.fromNonEmptyStack(meat)),
                bait.getX(), bait.getY() + 0.2, bait.getZ(), 4, 0.1, 0.1, 0.1, 0.05);
        fish.playSound(ModSounds.PIRANA_BITE, 0.6F, 0.9F + fish.getRandom().nextFloat() * 0.3F);
        if (++bites < BITES_PER_ITEM) {
            return;
        }
        bites = 0;
        ItemStack rest = meat.copy();
        rest.shrink(1);
        if (fish.getRandom().nextInt(ITEMS_PER_BONE) == 0) {
            level.addFreshEntity(new ItemEntity(level, bait.getX(), bait.getY(), bait.getZ(), new ItemStack(Items.BONE)));
        }
        if (rest.isEmpty()) {
            bait.discard();
        } else {
            bait.setItem(rest);
        }
    }
}
