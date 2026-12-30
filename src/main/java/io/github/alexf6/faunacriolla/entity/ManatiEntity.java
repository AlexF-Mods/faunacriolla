package io.github.alexf6.faunacriolla.entity;

import io.github.alexf6.faunacriolla.ModSounds;
import io.github.alexf6.faunacriolla.ModTags;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.animal.AgeableWaterCreature;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * Manatí de ríos y aguas cálidas. A cambio de plantas acuáticas ayuda a todos los que nadan cerca:
 * respiran bajo el agua y avanzan más rápido.
 */
public class ManatiEntity extends AgeableWaterCreature {

    private static final double GRACE_RADIUS = 8.0;
    private static final int BREATHING_TICKS = 1200;
    private static final int SPEED_TICKS = 600;
    private static final int GRACE_COOLDOWN_TICKS = 1200;
    private static final float HEAL_PER_MEAL = 6.0F;
    private static final String GRACE_COOLDOWN_KEY = "GraceCooldown";

    private int graceCooldown;

    public ManatiEntity(EntityType<? extends AgeableWaterCreature> type, Level level) {
        super(type, level);
        this.moveControl = new SmoothSwimmingMoveControl<>(this, 60, 6, 0.02F, 0.1F, true);
        this.lookControl = new SmoothSwimmingLookControl(this, 10);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 36.0)
                .add(Attributes.MOVEMENT_SPEED, 0.6)
                .add(Attributes.TEMPT_RANGE, 10.0);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WaterBoundPathNavigation(this, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new PanicGoal(this, 1.6));
        this.goalSelector.addGoal(1, new TemptGoal(this, 1.1, stack -> stack.is(ModTags.MANATI_FOOD), false));
        this.goalSelector.addGoal(2, new RandomSwimmingGoal(this, 0.8, 30));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (graceCooldown > 0) {
            graceCooldown--;
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.is(ModTags.MANATI_FOOD)) {
            return super.mobInteract(player, hand);
        }
        if (!(this.level() instanceof ServerLevel level)) {
            return InteractionResult.CONSUME;
        }
        if (this.isBaby()) {
            stack.consume(1, player);
            this.ageUp(AgeableMob.getSpeedUpSecondsWhenFeeding(-this.getAge()), true);
        } else if (graceCooldown <= 0) {
            stack.consume(1, player);
            graceCooldown = GRACE_COOLDOWN_TICKS;
            helpSwimmers(level, player);
        } else if (this.getHealth() < this.getMaxHealth()) {
            stack.consume(1, player);
        } else {
            return InteractionResult.PASS;
        }
        this.heal(HEAL_PER_MEAL);
        this.setPersistenceRequired();
        this.playSound(ModSounds.MANATI.ambient(), 1.0F, 1.1F);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 0.8, getZ(), 8, 0.7, 0.4, 0.7, 0.0);
        return InteractionResult.SUCCESS;
    }

    /** Ayuda a quien lo alimentó y a los demás jugadores que estén en el agua cerca. */
    private void helpSwimmers(ServerLevel level, Player feeder) {
        for (Player player : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(GRACE_RADIUS),
                p -> p.isAlive() && (p == feeder || p.isInWater()))) {
            player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, BREATHING_TICKS), this);
            player.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, SPEED_TICKS), this);
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt(GRACE_COOLDOWN_KEY, graceCooldown);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        graceCooldown = Math.clamp(input.getIntOr(GRACE_COOLDOWN_KEY, 0), 0, GRACE_COOLDOWN_TICKS);
    }

    @Override
    protected void travelInWater(Vec3 input, double gravity, boolean falling, double previousY) {
        this.moveRelative(this.getSpeed(), input);
        this.move(MoverType.SELF, this.getDeltaMovement());
        this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return ModEntities.MANATI.create(level, EntitySpawnReason.BREEDING);
    }

    @Override
    public int getAmbientSoundInterval() {
        return 260;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.MANATI.ambient();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.MANATI.hurt();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.MANATI.death();
    }
}
