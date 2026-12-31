package io.github.alexf6.faunacriolla.entity;

import io.github.alexf6.faunacriolla.ModSounds;
import io.github.alexf6.faunacriolla.ModTags;
import io.github.alexf6.faunacriolla.entity.ai.VisitFlowerGoal;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * Colibrí. Va de flor en flor y se queda suspendido en el aire. Con azúcar poliniza la flor más cercana y nace otra igual.
 */
public class ColibriEntity extends Animal {

    private static final EntityDataAccessor<Boolean> DATA_DRINKING =
            SynchedEntityData.defineId(ColibriEntity.class, EntityDataSerializers.BOOLEAN);

    private static final int POLLEN_COOLDOWN_TICKS = 600;
    private static final int SPREAD_RANGE = 2;
    private static final int SPREAD_ATTEMPTS = 24;
    private static final String POLLEN_KEY = "Pollen";
    private static final String POLLEN_COOLDOWN_KEY = "PollenCooldown";

    private boolean pollen;
    private int pollenCooldown;

    public ColibriEntity(EntityType<? extends Animal> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl<>(this, 20, true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 4.0)
                .add(Attributes.FLYING_SPEED, 0.7)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.TEMPT_RANGE, 8.0);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
        navigation.setCanOpenDoors(false);
        navigation.setCanFloat(true);
        return navigation;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.5));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(3, new VisitFlowerGoal(this) {
            @Override
            public boolean canUse() {
                return ColibriEntity.this.hasPollen() && super.canUse();
            }
        });
        this.goalSelector.addGoal(4, new TemptGoal(this, 0.8, this::isFood, false));
        this.goalSelector.addGoal(5, new VisitFlowerGoal(this));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomFlyingGoal(this, 0.8));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_DRINKING, false);
    }

    public boolean isDrinking() {
        return this.entityData.get(DATA_DRINKING);
    }

    public void setDrinking(boolean drinking) {
        this.entityData.set(DATA_DRINKING, drinking);
    }

    public boolean hasPollen() {
        return pollen;
    }

    public void faceTowards(Vec3 point) {
        float yaw = (float) (Mth.atan2(point.z - this.getZ(), point.x - this.getX()) * Mth.RAD_TO_DEG) - 90.0F;
        this.setYRot(Mth.approachDegrees(this.getYRot(), yaw, 20.0F));
        this.yBodyRot = this.getYRot();
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (pollenCooldown > 0) {
            pollenCooldown--;
        }
        if (pollen && this.tickCount % 10 == 0) {
            level.sendParticles(ParticleTypes.WAX_ON, getX(), getY() + 0.2, getZ(), 1, 0.1, 0.1, 0.1, 0.0);
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (this.isFood(stack) && !this.isBaby()) {
            if (!(this.level() instanceof ServerLevel)) {
                return InteractionResult.CONSUME;
            }
            if (!pollen && pollenCooldown <= 0) {
                stack.consume(1, player);
                pollen = true;
                this.playSound(ModSounds.COLIBRI.ambient(), 0.8F, 1.2F);
                return InteractionResult.SUCCESS;
            }
        }
        return super.mobInteract(player, hand);
    }

    /** Siembra otra flor igual cerca de {@code flower}. Si no hay sitio conserva el polen para la siguiente visita. */
    public void pollinate(ServerLevel level, BlockPos flower) {
        if (!pollen) {
            return;
        }
        BlockState state = level.getBlockState(flower);
        for (int i = 0; i < SPREAD_ATTEMPTS; i++) {
            BlockPos pos = flower.offset(
                    this.random.nextInt(SPREAD_RANGE * 2 + 1) - SPREAD_RANGE,
                    this.random.nextInt(3) - 1,
                    this.random.nextInt(SPREAD_RANGE * 2 + 1) - SPREAD_RANGE);
            if (level.isLoaded(pos) && level.isEmptyBlock(pos) && state.canSurvive(level, pos)) {
                level.setBlock(pos, state.getBlock().defaultBlockState(), Block.UPDATE_ALL);
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 8, 0.3, 0.3, 0.3, 0.0);
                level.playSound(null, pos, SoundEvents.BONE_MEAL_USE, this.getSoundSource(), 0.8F, 1.2F);
                pollen = false;
                pollenCooldown = POLLEN_COOLDOWN_TICKS;
                return;
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean(POLLEN_KEY, pollen);
        output.putInt(POLLEN_COOLDOWN_KEY, pollenCooldown);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        pollen = input.getBooleanOr(POLLEN_KEY, false);
        pollenCooldown = Math.clamp(input.getIntOr(POLLEN_COOLDOWN_KEY, 0), 0, POLLEN_COOLDOWN_TICKS);
    }

    @Override
    protected boolean omnidirectionalAirMover() {
        return true;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
        // Las aves no reciben daño por caída.
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ModTags.COLIBRI_FOOD);
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return ModEntities.COLIBRI.create(level, EntitySpawnReason.BREEDING);
    }

    @Override
    public int getAmbientSoundInterval() {
        return 160;
    }

    @Override
    protected float getSoundVolume() {
        return 0.5F;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.COLIBRI.ambient();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.COLIBRI.hurt();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.COLIBRI.death();
    }
}
