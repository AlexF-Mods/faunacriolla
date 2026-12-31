package io.github.alexf6.faunacriolla.entity;

import io.github.alexf6.faunacriolla.FaunaCriollaConfig;
import io.github.alexf6.faunacriolla.ModSounds;
import io.github.alexf6.faunacriolla.entity.ai.StripBaitGoal;
import io.github.alexf6.faunacriolla.item.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.animal.fish.AbstractSchoolingFish;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Piraña de río, en cardumen. A quien está sano no lo toca; a quien entra al agua herido lo atacan todas. La carne
 * que cae al agua las distrae.
 */
public class PiranaEntity extends AbstractSchoolingFish {

    private static final int SCHOOL_SIZE = 7;
    private static final double SMELL_DISTANCE_SQR = 12.0 * 12.0;

    public PiranaEntity(EntityType<? extends PiranaEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return AbstractFish.createAttributes()
                .add(Attributes.MAX_HEALTH, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.9)
                .add(Attributes.FOLLOW_RANGE, 16.0)
                .add(Attributes.ATTACK_DAMAGE, 1.5);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // Las demás especies de peces huyen; esta no.
        this.goalSelector.removeAllGoals(goal -> goal instanceof PanicGoal || goal instanceof AvoidEntityGoal<?>);
        this.goalSelector.addGoal(0, new StripBaitGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.8, true));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false,
                (target, level) -> smellsBlood(target)));
    }

    private boolean smellsBlood(LivingEntity target) {
        if (!target.isInWater() || target.getHealth() >= target.getMaxHealth() || this.distanceToSqr(target) > SMELL_DISTANCE_SQR) {
            return false;
        }
        if (target instanceof Player) {
            return FaunaCriollaConfig.get().piranasAttackWounded();
        }
        boolean pet = target instanceof TamableAnimal animal && animal.isTame();
        return !pet && !(target instanceof PiranaEntity) && !(target instanceof AbstractVillager);
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (this.getTarget() != null && !this.getTarget().isInWater()) {
            this.setTarget(null);
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit) {
            this.playSound(ModSounds.PIRANA_BITE, 0.7F, 0.9F + this.random.nextFloat() * 0.3F);
        }
        return hit;
    }

    @Override
    public int getMaxSchoolSize() {
        return SCHOOL_SIZE;
    }

    @Override
    public ItemStack getBucketItemStack() {
        return new ItemStack(ModItems.PIRANA_BUCKET);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.PIRANA_AMBIENT;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 300;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.COD_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.COD_DEATH;
    }

    @Override
    protected SoundEvent getFlopSound() {
        return SoundEvents.COD_FLOP;
    }
}
