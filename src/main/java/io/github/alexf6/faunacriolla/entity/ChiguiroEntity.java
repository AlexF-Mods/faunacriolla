package io.github.alexf6.faunacriolla.entity;

import io.github.alexf6.faunacriolla.FaunaCriollaConfig;
import io.github.alexf6.faunacriolla.FaunaCriollaMod;
import io.github.alexf6.faunacriolla.ModSounds;
import io.github.alexf6.faunacriolla.logic.Smooth;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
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
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * Chigüiro (capibara) nativo de los ríos y humedales. Es pacífico, se domestica con caña de azúcar,
 * sandía o manzana, puede sentarse o seguir a su dueño e irradia un aura calmante de regeneración leve.
 */
public class ChiguiroEntity extends CompanionAnimal {

    private static final EntityDataAccessor<Boolean> DATA_DANCING =
            SynchedEntityData.defineId(ChiguiroEntity.class, EntityDataSerializers.BOOLEAN);
    private static final double PARTY_RANGE = 12.0;
    private static final String PARTY_ADVANCEMENT = "dance_chiguiro";

    private int auraTickCounter = 0;
    /** Cuánto se ha levantado a bailar; solo para dibujarlo. */
    private final Smooth dance = new Smooth(10);

    public ChiguiroEntity(EntityType<? extends TamableAnimal> entityType, Level level) {
        super(entityType, level, 3);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 16.0)
                .add(Attributes.MOVEMENT_SPEED, 0.23)
                .add(Attributes.TEMPT_RANGE, 10.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.35));
        this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(3, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(4, new TemptGoal(this, 1.15, this::isFood, false));
        this.goalSelector.addGoal(5, new FollowOwnerGoal(this, 1.1, 6.0F, 2.0F));
        this.goalSelector.addGoal(6, new FollowParentGoal(this, 1.05));
        this.goalSelector.addGoal(6, new DanceGoal(this));
        this.goalSelector.addGoal(7, new RandomStrollGoal(this, 0.9));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 7.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_DANCING, false);
    }

    public boolean isDancing() {
        return entityData.get(DATA_DANCING);
    }

    void setDancing(boolean dancing) {
        if (dancing == isDancing()) {
            return;
        }
        entityData.set(DATA_DANCING, dancing);
        if (dancing && level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.NOTE, getX(), getY() + 1.4, getZ(), 3, 0.4, 0.2, 0.4, 1.0);
            for (ServerPlayer player : level.getPlayers(near -> distanceToSqr(near) < PARTY_RANGE * PARTY_RANGE)) {
                AdvancementHolder party = level.getServer().getAdvancements()
                        .get(FaunaCriollaMod.id(PARTY_ADVANCEMENT));
                if (party != null) {
                    player.getAdvancements().award(party, "done");
                }
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            dance.tick(isDancing());
        }
    }

    /** Paso de cuatro patas (0) a bailar de pie (1). */
    public float danceAmount(float partialTick) {
        return dance.at(partialTick);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.SUGAR_CANE) || stack.is(Items.MELON_SLICE) || stack.is(Items.APPLE);
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (!this.isTame() || !this.isAlive()) {
            return;
        }
        auraTickCounter++;
        if (auraTickCounter < 80) {
            return;
        }
        auraTickCounter = 0;
        double radius = FaunaCriollaConfig.get().chiguiroAuraRadius();
        AABB box = this.getBoundingBox().inflate(radius);
        List<Player> players = level.getEntitiesOfClass(Player.class, box, Player::isAlive);
        for (Player player : players) {
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0, true, false, true));
        }
        if (!players.isEmpty()) {
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 0.7, getZ(), 2, 0.3, 0.2, 0.3, 0.01);
        }
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return createTamedBaby(ModEntities.CHIGUIRO, level);
    }

    @Override
    public int getAmbientSoundInterval() {
        return 200;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.CHIGUIRO.ambient();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.CHIGUIRO.hurt();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.CHIGUIRO.death();
    }
}
