package io.github.alexf6.faunacriolla.entity;

import io.github.alexf6.faunacriolla.FaunaCriollaMod;
import io.github.alexf6.faunacriolla.ModSounds;
import io.github.alexf6.faunacriolla.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.Vec3;

/**
 * Tucán de la selva. Se domestica con fruta y, cada cierto tiempo, a cambio de una fruta suelta las semillas
 * que ha tragado ({@code gameplay/tucan_seeds}).
 */
public class TucanEntity extends CompanionAnimal {

    public static final ResourceKey<LootTable> SEEDS =
            ResourceKey.create(Registries.LOOT_TABLE, FaunaCriollaMod.id("gameplay/tucan_seeds"));

    private static final int SEEDS_COOLDOWN_TICKS = 2400;
    private static final String SEEDS_COOLDOWN_KEY = "SeedsCooldown";

    private int seedsCooldown;

    public TucanEntity(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level, 4);
        this.moveControl = new FlyingMoveControl<>(this, 10, false);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 8.0)
                .add(Attributes.FLYING_SPEED, 0.4)
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.TEMPT_RANGE, 10.0);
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
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.3));
        this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(3, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(4, new TemptGoal(this, 1.1, this::isFood, false));
        this.goalSelector.addGoal(5, new FollowOwnerGoal(this, 1.1, 6.0F, 1.5F));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomFlyingGoal(this, 1.0));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        Vec3 velocity = this.getDeltaMovement();
        if (!this.onGround() && velocity.y < 0.0) {
            this.setDeltaMovement(velocity.multiply(1.0, 0.6, 1.0));
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (seedsCooldown > 0) {
            seedsCooldown--;
        }
    }

    @Override
    protected boolean onFedWhenHealthy(ServerLevel level, Player player) {
        if (seedsCooldown > 0) {
            return false;
        }
        seedsCooldown = SEEDS_COOLDOWN_TICKS;
        this.dropFromGiftLootTable(level, SEEDS, this::spawnAtLocation);
        this.playSound(SoundEvents.CHICKEN_EGG, 0.8F, 1.3F);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 0.5, getZ(), 5, 0.3, 0.3, 0.3, 0.0);
        return true;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt(SEEDS_COOLDOWN_KEY, seedsCooldown);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        seedsCooldown = Math.clamp(input.getIntOr(SEEDS_COOLDOWN_KEY, 0), 0, SEEDS_COOLDOWN_TICKS);
    }

    public boolean isFlying() {
        return !this.onGround();
    }

    @Override
    protected boolean omnidirectionalAirMover() {
        return true;
    }

    @Override
    protected boolean canFlyToOwner() {
        return true;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
        // Las aves no reciben daño por caída.
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ModTags.TUCAN_FOOD);
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return createTamedBaby(ModEntities.TUCAN, level);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.TUCAN.ambient();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.TUCAN.hurt();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.TUCAN.death();
    }
}
