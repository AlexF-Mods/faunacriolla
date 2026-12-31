package io.github.alexf6.faunacriolla.entity;

import io.github.alexf6.faunacriolla.ModSounds;
import io.github.alexf6.faunacriolla.ModTags;
import io.github.alexf6.faunacriolla.entity.ai.ShakeTreeGoal;
import io.github.alexf6.faunacriolla.logic.Smooth;
import io.github.alexf6.faunacriolla.logic.TreeShake;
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
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Oso de anteojos andino, habitante neutral de los páramos y laderas altas.
 * Se alimenta de bayas dulces, miel y bambú; es pacífico salvo que sea atacado
 * o detecte a un jugador demasiado cerca de una cría. Si lo alimentan junto a un
 * árbol, lo sacude y tira brotes, palos, fruta y miel.
 */
public class OsoAnteojosEntity extends Animal {

    private static final EntityDataAccessor<Boolean> DATA_SHAKING =
            SynchedEntityData.defineId(OsoAnteojosEntity.class, EntityDataSerializers.BOOLEAN);

    private static final int SHAKE_COOLDOWN_TICKS = 1200;
    private static final String SHAKE_COOLDOWN_KEY = "ShakeCooldown";
    private static final float HEAL_PER_MEAL = 4.0F;

    private final Smooth rear = new Smooth(TreeShake.RISE_TICKS);
    private ShakeTreeGoal shakeTree;
    private int shakeCooldown;

    public OsoAnteojosEntity(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.ATTACK_DAMAGE, 6.0)
                .add(Attributes.FOLLOW_RANGE, 20.0)
                .add(Attributes.TEMPT_RANGE, 10.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.25, true));
        this.goalSelector.addGoal(2, new PanicGoal(this, 1.2) {
            @Override
            public boolean canUse() {
                return OsoAnteojosEntity.this.isBaby() && super.canUse();
            }
        });
        this.shakeTree = new ShakeTreeGoal(this);
        this.goalSelector.addGoal(3, this.shakeTree);
        this.goalSelector.addGoal(4, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(5, new TemptGoal(this, 1.05, this::isFood, false));
        this.goalSelector.addGoal(6, new FollowParentGoal(this, 1.15));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.9));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(
                this,
                Player.class,
                10,
                true,
                false,
                (target, level) -> !this.isBaby() && hasPlayerNearCub(target, level)
        ));
    }

    private boolean hasPlayerNearCub(net.minecraft.world.entity.LivingEntity target, ServerLevel level) {
        List<OsoAnteojosEntity> cubs = level.getEntitiesOfClass(
                OsoAnteojosEntity.class,
                this.getBoundingBox().inflate(10.0),
                OsoAnteojosEntity::isBaby
        );
        for (OsoAnteojosEntity cub : cubs) {
            if (cub.distanceToSqr(target) < 20.0) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ModTags.OSO_ANTEOJOS_FOOD);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SHAKING, false);
    }

    public void setShaking(boolean shaking) {
        this.entityData.set(DATA_SHAKING, shaking);
    }

    /** Cuánto está parado en dos patas, de 0 a 1. Solo en el cliente. */
    public float rearAmount(float partialTick) {
        return rear.at(partialTick);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            rear.tick(this.entityData.get(DATA_SHAKING));
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        shakeCooldown = Math.max(0, shakeCooldown - 1);
    }

    public void faceTowards(Vec3 point) {
        float yaw = (float) (Mth.atan2(point.z - this.getZ(), point.x - this.getX()) * Mth.RAD_TO_DEG) - 90.0F;
        this.setYRot(Mth.approachDegrees(this.getYRot(), yaw, 20.0F));
        this.yBodyRot = this.getYRot();
    }

    public void finishShaking() {
        shakeCooldown = SHAKE_COOLDOWN_TICKS;
    }

    /** Con un árbol cerca, la comida paga una sacudida. Si no lo hay o acaba de sacudir uno, se cría como siempre. */
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (this.isFood(stack) && !this.isBaby() && this.level() instanceof ServerLevel && this.getTarget() == null) {
            if (shakeTree.isBusy()) {
                return InteractionResult.PASS;
            }
            if (shakeCooldown <= 0 && !this.isInLove() && shakeTree.findTree()) {
                stack.consume(1, player);
                this.heal(HEAL_PER_MEAL);
                this.playSound(SoundEvents.GENERIC_EAT.value(), 0.8F, 0.8F);
                return InteractionResult.SUCCESS_SERVER;
            }
        }
        return super.mobInteract(player, hand);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt(SHAKE_COOLDOWN_KEY, shakeCooldown);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        shakeCooldown = Math.clamp(input.getIntOr(SHAKE_COOLDOWN_KEY, 0), 0, SHAKE_COOLDOWN_TICKS);
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return ModEntities.OSO_ANTEOJOS.create(level, EntitySpawnReason.BREEDING);
    }

    @Override
    public int getAmbientSoundInterval() {
        return 240;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.OSO_ANTEOJOS.ambient();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.OSO_ANTEOJOS.hurt();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.OSO_ANTEOJOS.death();
    }
}
