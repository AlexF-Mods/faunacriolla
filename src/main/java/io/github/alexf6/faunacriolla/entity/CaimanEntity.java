package io.github.alexf6.faunacriolla.entity;

import io.github.alexf6.faunacriolla.FaunaCriollaConfig;
import io.github.alexf6.faunacriolla.ModSounds;
import io.github.alexf6.faunacriolla.ModTags;
import io.github.alexf6.faunacriolla.entity.ai.HuntPreyGoal;
import io.github.alexf6.faunacriolla.logic.DeathRoll;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

/**
 * Caimán de ríos y ciénagas. En tierra toma el sol y no molesta; a quien nada cerca lo ataca, y en el agua
 * retiene a la presa girando sobre sí mismo.
 */
public class CaimanEntity extends Animal {

    private static final EntityDataAccessor<Boolean> DATA_ROLLING =
            SynchedEntityData.defineId(CaimanEntity.class, EntityDataSerializers.BOOLEAN);

    private static final double AMBUSH_DISTANCE_SQR = 10.0 * 10.0;
    private static final double GRIP_DISTANCE_SQR = 3.5 * 3.5;

    private LivingEntity rollVictim;
    private int rollCooldown;
    /** Ticks desde que empezó el giro. En el cliente solo sirve para la animación. */
    private int rollTicks;

    public CaimanEntity(EntityType<? extends Animal> type, Level level) {
        super(type, level);
        this.setPathfindingMalus(PathType.WATER, 0.0F);
        this.moveControl = new SmoothSwimmingMoveControl<>(this, 85, 10, 0.05F, 0.12F, true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 28.0)
                .add(Attributes.MOVEMENT_SPEED, 0.8)
                .add(Attributes.ATTACK_DAMAGE, 5.0)
                .add(Attributes.ARMOR, 4.0)
                .add(Attributes.FOLLOW_RANGE, 16.0)
                .add(Attributes.STEP_HEIGHT, 1.0)
                .add(Attributes.TEMPT_RANGE, 8.0);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new AmphibiousPathNavigation(this, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new PanicGoal(this, 1.3) {
            @Override
            public boolean canUse() {
                return CaimanEntity.this.isBaby() && super.canUse();
            }
        });
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.4, true));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.0, this::isFood, false));
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
        this.goalSelector.addGoal(5, new ReturnToWaterGoal(this));
        this.goalSelector.addGoal(6, new RandomSwimmingGoal(this, 0.8, 60) {
            @Override
            public boolean canUse() {
                return this.mob.isInWater() && super.canUse();
            }
        });
        this.goalSelector.addGoal(7, new RandomStrollGoal(this, 0.8, 200));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                (target, level) -> !this.isBaby() && canAmbush(target)));
        this.targetSelector.addGoal(3, new HuntPreyGoal(this, ModTags.CAIMAN_PREY));
    }

    private boolean canAmbush(LivingEntity target) {
        return FaunaCriollaConfig.get().caimanAmbushesSwimmers()
                && target.isInWater()
                && this.distanceToSqr(target) < AMBUSH_DISTANCE_SQR;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ROLLING, false);
    }

    public boolean isRolling() {
        return this.entityData.get(DATA_ROLLING);
    }

    /** Ángulo del giro en radianes, para el modelo. */
    public float rollAngle(float partialTick) {
        return isRolling() ? DeathRoll.angle(rollTicks + partialTick) : 0.0F;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            rollTicks = isRolling() ? rollTicks + 1 : 0;
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (rollCooldown > 0) {
            rollCooldown--;
        }
        if (isRolling()) {
            tickRoll(level);
        }
        // Quien solo pasaba nadando queda a salvo al salir del agua; quien lo hirió, no.
        LivingEntity target = this.getTarget();
        if (target instanceof Player && !target.isInWater() && this.getLastHurtByMob() != target) {
            this.setTarget(null);
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && rollCooldown <= 0 && !this.isBaby() && this.isInWater()
                && target instanceof LivingEntity victim && victim.isInWater()) {
            rollVictim = victim;
            rollTicks = 0;
            rollCooldown = DeathRoll.COOLDOWN_TICKS;
            this.entityData.set(DATA_ROLLING, true);
        }
        return hit;
    }

    /** Sujeta a la víctima y la hunde un poco. Se suelta si ella muere, se aleja o cualquiera sale del agua. */
    private void tickRoll(ServerLevel level) {
        rollTicks++;
        boolean holds = rollVictim != null && rollVictim.isAlive() && rollVictim.level() == level
                && this.isInWater() && rollVictim.isInWater()
                && this.distanceToSqr(rollVictim) < GRIP_DISTANCE_SQR;
        if (!holds || rollTicks >= DeathRoll.DURATION_TICKS) {
            rollVictim = null;
            this.entityData.set(DATA_ROLLING, false);
            return;
        }
        Vec3 pull = this.position().subtract(rollVictim.position()).scale(0.2);
        rollVictim.setDeltaMovement(pull.x, Math.min(pull.y, 0.0) - 0.05, pull.z);
        rollVictim.syncVelocity = true;
        if (DeathRoll.dealsDamageAt(rollTicks)) {
            rollVictim.hurtServer(level, level.damageSources().mobAttack(this), DeathRoll.DAMAGE);
        }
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
        return stack.is(ModTags.CAIMAN_FOOD);
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return ModEntities.CAIMAN.create(level, EntitySpawnReason.BREEDING);
    }

    @Override
    public int getAmbientSoundInterval() {
        return 200;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.CAIMAN.ambient();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.CAIMAN.hurt();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.CAIMAN.death();
    }

    /** Tras un rato tomando el sol vuelve al agua más cercana. */
    private static final class ReturnToWaterGoal extends MoveToBlockGoal {

        private static final int HORIZONTAL_RANGE = 16;
        private static final int VERTICAL_RANGE = 3;

        ReturnToWaterGoal(CaimanEntity caiman) {
            super(caiman, 0.9, HORIZONTAL_RANGE, VERTICAL_RANGE);
            this.verticalSearchStart = -1;
        }

        @Override
        protected int nextStartTick(PathfinderMob mob) {
            return 600 + mob.getRandom().nextInt(600);
        }

        @Override
        public boolean canUse() {
            return !this.mob.isInWater() && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return !this.mob.isInWater() && super.canContinueToUse();
        }

        @Override
        protected boolean isValidTarget(LevelReader level, BlockPos pos) {
            return level.getFluidState(pos).is(FluidTags.WATER);
        }
    }
}
