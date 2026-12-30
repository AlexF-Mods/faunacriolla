package io.github.alexf6.faunacriolla.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Animal que se domestica dándole su comida, se cura con ella y se sienta o sigue a su dueño con clic derecho.
 */
public abstract class CompanionAnimal extends TamableAnimal {

    private static final byte EVENT_TAME_FAILED = 6;
    private static final byte EVENT_TAME_SUCCEEDED = 7;
    private static final float HEAL_PER_MEAL = 4.0F;

    private final int tameChance;

    /** @param tameChance se domestica, de media, una de cada {@code tameChance} comidas */
    protected CompanionAnimal(EntityType<? extends TamableAnimal> type, Level level, int tameChance) {
        super(type, level);
        this.tameChance = tameChance;
        this.setTame(false, false);
    }

    /** Efecto propio al comer estando domesticado y sano. Si devuelve {@code true} se gasta la comida. */
    protected boolean onFedWhenHealthy(ServerLevel level, Player player) {
        return false;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(this.level() instanceof ServerLevel level)) {
            boolean accepts = this.isTame() || this.isFood(stack);
            return accepts ? InteractionResult.CONSUME : InteractionResult.PASS;
        }
        if (!this.isTame()) {
            return this.isFood(stack) ? tryToTame(player, stack) : super.mobInteract(player, hand);
        }
        if (this.isFood(stack)) {
            if (this.getHealth() < this.getMaxHealth()) {
                stack.consume(1, player);
                this.heal(HEAL_PER_MEAL);
                level.broadcastEntityEvent(this, EVENT_TAME_SUCCEEDED);
                return InteractionResult.SUCCESS;
            }
            if (!this.isBaby() && onFedWhenHealthy(level, player)) {
                stack.consume(1, player);
                return InteractionResult.SUCCESS;
            }
        }
        InteractionResult result = super.mobInteract(player, hand);
        if (!result.consumesAction() && this.isOwnedBy(player)) {
            this.setOrderedToSit(!this.isOrderedToSit());
            this.jumping = false;
            this.navigation.stop();
            this.setTarget((LivingEntity) null);
            return InteractionResult.SUCCESS;
        }
        return result;
    }

    private InteractionResult tryToTame(Player player, ItemStack stack) {
        stack.consume(1, player);
        if (this.random.nextInt(tameChance) == 0) {
            this.tame(player);
            this.navigation.stop();
            this.setTarget((LivingEntity) null);
            this.setOrderedToSit(true);
            this.level().broadcastEntityEvent(this, EVENT_TAME_SUCCEEDED);
        } else {
            this.level().broadcastEntityEvent(this, EVENT_TAME_FAILED);
        }
        return InteractionResult.SUCCESS;
    }

    /** Cría del mismo tipo que hereda el dueño. */
    protected <T extends CompanionAnimal> T createTamedBaby(EntityType<T> type, ServerLevel level) {
        T baby = type.create(level, EntitySpawnReason.BREEDING);
        if (baby != null && this.getOwner() instanceof Player owner) {
            baby.tame(owner);
        }
        return baby;
    }

    @Override
    public abstract AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner);
}
