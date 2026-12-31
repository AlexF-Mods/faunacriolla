package io.github.alexf6.faunacriolla.entity;

import io.github.alexf6.faunacriolla.ModSounds;
import io.github.alexf6.faunacriolla.ModTags;
import io.github.alexf6.faunacriolla.entity.ai.RideParentGoal;
import io.github.alexf6.faunacriolla.logic.Smooth;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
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
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Oso hormiguero gigante de los llanos. Caza arañas, lepismas y endermitas; frente al enemigo se para en dos patas con
 * los brazos abiertos. La cría viaja en su lomo.
 */
public class OsoHormigueroEntity extends CompanionAnimal {

    private static final EntityDataAccessor<Boolean> DATA_REARING =
            SynchedEntityData.defineId(OsoHormigueroEntity.class, EntityDataSerializers.BOOLEAN);

    private static final double REAR_DISTANCE_SQR = 5.0 * 5.0;
    private static final float HEAL_PER_INSECT = 6.0F;

    private final Smooth rear = new Smooth(8);

    public OsoHormigueroEntity(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level, 3);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.MOVEMENT_SPEED, 0.23)
                .add(Attributes.ATTACK_DAMAGE, 7.0)
                .add(Attributes.ARMOR, 3.0)
                .add(Attributes.FOLLOW_RANGE, 18.0)
                .add(Attributes.STEP_HEIGHT, 1.0)
                .add(Attributes.TEMPT_RANGE, 10.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.5) {
            @Override
            public boolean canUse() {
                return OsoHormigueroEntity.this.isBaby() && super.canUse();
            }
        });
        this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.5, true));
        this.goalSelector.addGoal(4, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(5, new TemptGoal(this, 1.1, this::isFood, false));
        this.goalSelector.addGoal(6, new RideParentGoal(this));
        this.goalSelector.addGoal(7, new FollowOwnerGoal(this, 1.3, 8.0F, 2.5F));
        this.goalSelector.addGoal(8, new FollowParentGoal(this, 1.2));
        this.goalSelector.addGoal(9, new WaterAvoidingRandomStrollGoal(this, 0.9));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(11, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 20, true, false,
                (target, level) -> !this.isBaby() && !this.isOrderedToSit() && target.is(ModTags.OSO_HORMIGUERO_PREY)));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_REARING, false);
    }

    /** Cuánto está parado en dos patas, de 0 a 1. Solo en el cliente. */
    public float rearAmount(float partialTick) {
        return rear.at(partialTick);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            rear.tick(this.entityData.get(DATA_REARING));
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        LivingEntity target = this.getTarget();
        this.entityData.set(DATA_REARING, target != null && !this.isBaby() && !this.isVehicle()
                && !this.isInWater() && this.distanceToSqr(target) < REAR_DISTANCE_SQR);
        if (!this.isBaby() && this.isPassenger()) {
            this.stopRiding();
        }
    }

    @Override
    public boolean killedEntity(ServerLevel level, LivingEntity entity, DamageSource source) {
        if (entity.is(ModTags.OSO_HORMIGUERO_PREY)) {
            this.heal(HEAL_PER_INSECT);
            this.playSound(SoundEvents.GENERIC_EAT.value(), 0.8F, 0.8F);
        }
        return super.killedEntity(level, entity, source);
    }

    /** El veneno de las arañas de cueva no le hace nada. */
    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return !effect.is(MobEffects.POISON) && super.canBeAffected(effect);
    }

    @Override
    public void makeStuckInBlock(BlockState state, Vec3 speedMultiplier) {
        if (!state.is(Blocks.COBWEB)) {
            super.makeStuckInBlock(state, speedMultiplier);
        }
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ModTags.OSO_HORMIGUERO_FOOD);
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return createTamedBaby(ModEntities.OSO_HORMIGUERO, level);
    }

    @Override
    public int getAmbientSoundInterval() {
        return 240;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.OSO_HORMIGUERO.ambient();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.OSO_HORMIGUERO.hurt();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.OSO_HORMIGUERO.death();
    }
}
