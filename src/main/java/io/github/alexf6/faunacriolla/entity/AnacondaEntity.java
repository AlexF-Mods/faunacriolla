package io.github.alexf6.faunacriolla.entity;

import io.github.alexf6.faunacriolla.ModSounds;
import io.github.alexf6.faunacriolla.ModTags;
import io.github.alexf6.faunacriolla.entity.ai.HuntPreyGoal;
import io.github.alexf6.faunacriolla.item.ModItems;
import io.github.alexf6.faunacriolla.logic.Constriction;
import io.github.alexf6.faunacriolla.logic.Smooth;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * Anaconda de ciénagas y selvas. Tranquila si no la golpean. Se enrosca en su presa y la aprieta hasta que recibe
 * suficiente daño. Bien alimentada muda la piel.
 */
public class AnacondaEntity extends Animal {

    private static final EntityDataAccessor<Boolean> DATA_SQUEEZING =
            SynchedEntityData.defineId(AnacondaEntity.class, EntityDataSerializers.BOOLEAN);

    private static final int SHED_COOLDOWN_TICKS = 6000;
    private static final String SHED_COOLDOWN_KEY = "ShedCooldown";
    private static final float HEAL_PER_MEAL = 8.0F;
    private static final float MAX_VICTIM_WIDTH = 1.4F;
    private static final double GRIP_DISTANCE_SQR = 3.0 * 3.0;
    private static final double RESTING_SPEED_SQR = 1.0E-4;

    private final Smooth coil = new Smooth(24);
    private final Smooth ring = new Smooth(10);
    private LivingEntity victim;
    private int squeezeTicks;
    private int squeezeCooldown;
    private float damageWhileSqueezing;
    private int shedCooldown;

    public AnacondaEntity(EntityType<? extends Animal> type, Level level) {
        super(type, level);
        this.setPathfindingMalus(PathType.WATER, 0.0F);
        this.moveControl = new SmoothSwimmingMoveControl<>(this, 85, 10, 0.04F, 0.12F, true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 34.0)
                .add(Attributes.MOVEMENT_SPEED, 0.7)
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.FOLLOW_RANGE, 16.0)
                .add(Attributes.STEP_HEIGHT, 1.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6)
                .add(Attributes.TEMPT_RANGE, 8.0);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new AmphibiousPathNavigation(this, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.3, true));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.0, this::isFood, false));
        this.goalSelector.addGoal(4, new RandomSwimmingGoal(this, 0.8, 60) {
            @Override
            public boolean canUse() {
                return this.mob.isInWater() && super.canUse();
            }
        });
        this.goalSelector.addGoal(5, new RandomStrollGoal(this, 0.8, 240));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new HuntPreyGoal(this, ModTags.ANACONDA_PREY));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SQUEEZING, false);
    }

    public boolean isSqueezing() {
        return this.entityData.get(DATA_SQUEEZING);
    }

    /** Cuánto está enroscada descansando, de 0 a 1. Solo en el cliente. */
    public float coilAmount(float partialTick) {
        return coil.at(partialTick);
    }

    /** Cuánto rodea a una presa, de 0 a 1. Solo en el cliente. */
    public float ringAmount(float partialTick) {
        return ring.at(partialTick);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            double dx = this.getX() - this.xo;
            double dz = this.getZ() - this.zo;
            boolean still = dx * dx + dz * dz < RESTING_SPEED_SQR;
            coil.tick(still && !this.isInWater() && !this.isAggressive() && !isSqueezing());
            ring.tick(isSqueezing());
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        squeezeCooldown = Math.max(0, squeezeCooldown - 1);
        shedCooldown = Math.max(0, shedCooldown - 1);
        if (isSqueezing()) {
            tickSqueeze(level);
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        if (isSqueezing()) {
            return false;
        }
        boolean hit = super.doHurtTarget(level, target);
        if (hit && squeezeCooldown <= 0 && !this.isBaby() && target instanceof LivingEntity prey
                && prey.isAlive() && prey.getBbWidth() < MAX_VICTIM_WIDTH) {
            victim = prey;
            squeezeTicks = 0;
            damageWhileSqueezing = 0.0F;
            this.entityData.set(DATA_SQUEEZING, true);
            this.playSound(ModSounds.ANACONDA.ambient(), 1.0F, 0.8F);
        }
        return hit;
    }

    /** Se queda sobre la presa y la inmoviliza. Suelta si pasa el tiempo, si le duele o si la presa se escapa. */
    private void tickSqueeze(ServerLevel level) {
        squeezeTicks++;
        boolean holds = victim != null && victim.isAlive() && victim.level() == level && !victim.isPassenger()
                && this.distanceToSqr(victim) < GRIP_DISTANCE_SQR
                && !(victim instanceof Player player && (player.isCreative() || player.isSpectator()));
        if (!holds || Constriction.releases(squeezeTicks, damageWhileSqueezing)) {
            release();
            return;
        }
        this.navigation.stop();
        this.setPos(victim.position());
        this.setDeltaMovement(Vec3.ZERO);
        victim.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 10, 5, false, false), this);
        if (Constriction.dealsDamageAt(squeezeTicks)) {
            victim.hurtServer(level, level.damageSources().mobAttack(this), Constriction.DAMAGE);
        }
    }

    private void release() {
        victim = null;
        squeezeCooldown = Constriction.COOLDOWN_TICKS;
        this.entityData.set(DATA_SQUEEZING, false);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        boolean hurt = super.hurtServer(level, source, damage);
        if (hurt && isSqueezing()) {
            damageWhileSqueezing += damage;
        }
        return hurt;
    }

    @Override
    public boolean isPushable() {
        return !isSqueezing() && super.isPushable();
    }

    @Override
    public boolean killedEntity(ServerLevel level, LivingEntity entity, DamageSource source) {
        boolean result = super.killedEntity(level, entity, source);
        if (entity.is(ModTags.ANACONDA_PREY)) {
            shed(level);
        }
        return result;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (this.isFood(stack) && !this.isBaby()) {
            if (!(this.level() instanceof ServerLevel level)) {
                return InteractionResult.CONSUME;
            }
            if (shedCooldown <= 0) {
                stack.consume(1, player);
                this.heal(HEAL_PER_MEAL);
                this.setLastHurtByMob(null);
                this.setTarget(null);
                shed(level);
                return InteractionResult.SUCCESS;
            }
        }
        return super.mobInteract(player, hand);
    }

    /** Muda la piel, como mucho una vez cada 5 minutos. */
    private void shed(ServerLevel level) {
        if (shedCooldown > 0 || this.isBaby()) {
            return;
        }
        shedCooldown = SHED_COOLDOWN_TICKS;
        this.spawnAtLocation(level, ModItems.ANACONDA_SKIN);
        this.playSound(SoundEvents.ARMADILLO_SCUTE_DROP, 0.8F, 0.8F);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 0.4, getZ(), 8, 0.8, 0.2, 0.8, 0.0);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt(SHED_COOLDOWN_KEY, shedCooldown);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        shedCooldown = Math.clamp(input.getIntOr(SHED_COOLDOWN_KEY, 0), 0, SHED_COOLDOWN_TICKS);
    }

    @Override
    protected void travelInWater(Vec3 input, double gravity, boolean falling, double previousY) {
        this.moveRelative(this.getSpeed(), input);
        this.move(MoverType.SELF, this.getDeltaMovement());
        this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ModTags.ANACONDA_FOOD);
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return ModEntities.ANACONDA.create(level, EntitySpawnReason.BREEDING);
    }

    @Override
    public int getAmbientSoundInterval() {
        return 280;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.ANACONDA.ambient();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.ANACONDA.hurt();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.ANACONDA.death();
    }
}
