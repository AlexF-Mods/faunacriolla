package io.github.alexf6.faunacriolla.entity;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Dardo tóxico lanzado: envenena al impactar.
 */
public class PoisonDartEntity extends ThrowableProjectile {

    private static final double GRAVITY = 0.02;
    private static final float DAMAGE = 4.0F;
    private static final ParticleOptions PARTICLE = ParticleTypes.ITEM_SLIME;

    public PoisonDartEntity(EntityType<? extends ThrowableProjectile> entityType, Level level) {
        super(entityType, level);
    }

    public PoisonDartEntity(EntityType<? extends ThrowableProjectile> entityType, LivingEntity shooter, Level level) {
        super(entityType, shooter.getX(), shooter.getEyeY() - 0.1, shooter.getZ(), level);
        this.setOwner(shooter);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.level().addParticle(PARTICLE, getX(), getY(), getZ(), 0.0, 0.01, 0.0);
        }
    }

    @Override
    protected double getDefaultGravity() {
        return GRAVITY;
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        Entity target = result.getEntity();
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        DamageSource source = this.damageSources().thrown(this, this.getOwner());
        target.hurtServer(serverLevel, source, DAMAGE);
        if (target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1));
        }
        serverLevel.playSound(null, getX(), getY(), getZ(), SoundEvents.ARROW_HIT, getSoundSource(), 0.9F, 1.35F);
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(PARTICLE, getX(), getY(), getZ(), 10, 0.15, 0.15, 0.15, 0.08);
            this.discard();
        }
    }
}
