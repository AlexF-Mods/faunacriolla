package io.github.alexf6.faunacriolla.entity;

import io.github.alexf6.faunacriolla.FaunaCriollaConfig;
import io.github.alexf6.faunacriolla.ModSounds;
import io.github.alexf6.faunacriolla.ModTags;
import io.github.alexf6.faunacriolla.entity.ai.HuntPreyGoal;
import io.github.alexf6.faunacriolla.entity.ai.JaguarHuntGoal;
import java.util.List;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Jaguar de la selva. Salvaje, caza al acecho y solo ataca a quien lo hiere. Domesticado, defiende a su dueño
 * y olfatea a los monstruos cercanos, que se ven a través de las paredes.
 */
public class JaguarEntity extends CompanionAnimal {

    private static final EntityDataAccessor<Boolean> DATA_CROUCHING =
            SynchedEntityData.defineId(JaguarEntity.class, EntityDataSerializers.BOOLEAN);

    private static final int SENSE_INTERVAL_TICKS = 100;
    /** Algo más que el intervalo, para que el brillo no parpadee. */
    private static final int SENSE_GLOW_TICKS = 120;
    private static final double OWNER_RANGE_SQR = 24.0 * 24.0;
    private static final float POUNCE_BONUS_DAMAGE = 3.0F;

    private boolean smelledDanger;

    public JaguarEntity(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level, 5);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.MOVEMENT_SPEED, 0.29)
                .add(Attributes.ATTACK_DAMAGE, 6.0)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.SAFE_FALL_DISTANCE, 8.0)
                .add(Attributes.TEMPT_RANGE, 8.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.4) {
            @Override
            public boolean canUse() {
                return JaguarEntity.this.isBaby() && super.canUse();
            }
        });
        this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(3, new JaguarHuntGoal(this));
        this.goalSelector.addGoal(4, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(5, new TemptGoal(this, 0.9, this::isFood, false));
        this.goalSelector.addGoal(6, new FollowOwnerGoal(this, 1.3, 7.0F, 2.5F));
        this.goalSelector.addGoal(7, new FollowParentGoal(this, 1.2));
        this.goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(4, new HuntPreyGoal(this, ModTags.JAGUAR_PREY) {
            @Override
            public boolean canUse() {
                return !JaguarEntity.this.isTame() && super.canUse();
            }
        });
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_CROUCHING, false);
    }

    /** Agazapado para acechar o a punto de saltar. */
    public boolean isCrouchingToPounce() {
        return this.entityData.get(DATA_CROUCHING);
    }

    public void setCrouchingToPounce(boolean crouching) {
        this.entityData.set(DATA_CROUCHING, crouching);
    }

    public void playPounceSound() {
        this.playSound(ModSounds.JAGUAR.hurt(), 1.0F, 0.85F);
    }

    /** Golpe al caer sobre la presa: el normal más un extra, y la frena un momento. */
    public void pounceOn(ServerLevel level, LivingEntity target) {
        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) + POUNCE_BONUS_DAMAGE;
        if (target.hurtServer(level, level.damageSources().mobAttack(this), damage)) {
            this.setLastHurtMob(target);
            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 1), this);
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (this.isTame() && !this.isBaby() && (this.tickCount + this.getId()) % SENSE_INTERVAL_TICKS == 0) {
            smellMonsters(level);
        }
    }

    /** O(entidades en el radio), una vez cada {@link #SENSE_INTERVAL_TICKS}. */
    private void smellMonsters(ServerLevel level) {
        LivingEntity owner = this.getOwner();
        if (owner == null || this.distanceToSqr(owner) > OWNER_RANGE_SQR) {
            smelledDanger = false;
            return;
        }
        double radius = FaunaCriollaConfig.get().jaguarSenseRadius();
        List<LivingEntity> monsters = level.getEntitiesOfClass(LivingEntity.class,
                this.getBoundingBox().inflate(radius), e -> e instanceof Enemy && e.isAlive());
        for (LivingEntity monster : monsters) {
            monster.addEffect(new MobEffectInstance(MobEffects.GLOWING, SENSE_GLOW_TICKS, 0, true, false), this);
        }
        if (!monsters.isEmpty() && !smelledDanger) {
            this.playSound(ModSounds.JAGUAR.ambient(), 0.7F, 0.8F);
        }
        smelledDanger = !monsters.isEmpty();
    }

    @Override
    public boolean wantsToAttack(LivingEntity target, LivingEntity owner) {
        if (target instanceof Creeper) {
            return false;
        }
        if (target instanceof TamableAnimal pet && pet.isTame() && pet.getOwner() == owner) {
            return false;
        }
        return !(target instanceof Player other && owner instanceof Player player && !player.canHarmPlayer(other));
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ModTags.JAGUAR_FOOD);
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return createTamedBaby(ModEntities.JAGUAR, level);
    }

    @Override
    public int getAmbientSoundInterval() {
        return 240;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.JAGUAR.ambient();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.JAGUAR.hurt();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.JAGUAR.death();
    }
}
