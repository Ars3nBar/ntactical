package com.ntactical.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.ThrownEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.world.World;
import org.joml.Vector3f;

public class BulletEntity extends ThrownEntity {
    private static final DustParticleEffect TRACER_COLOR = new DustParticleEffect(new Vector3f(0.0f, 0.95f, 0.85f), 0.65f);
    private int lifeTicks = 0;

    public BulletEntity(EntityType<? extends ThrownEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initDataTracker(net.minecraft.entity.data.DataTracker.Builder builder) {
        // Дополнительные трекеры не требуются
    }

    @Override
    protected double getGravity() {
        return 0.008; // Минимальное падение пули для реалистичной настильной баллистики
    }

    @Override
    public void tick() {
        super.tick();
        lifeTicks++;

        // Красивый неоново-бирюзовый трассирующий след
        if (getWorld().isClient) {
            getWorld().addParticle(TRACER_COLOR, getX(), getY(), getZ(), 0, 0, 0);
        }

        // Удаляем пулю через 3 секунды полета
        if (lifeTicks > 60) {
            discard();
        }
    }

    @Override
    protected void onEntityHit(EntityHitResult entityHitResult) {
        super.onEntityHit(entityHitResult);
        Entity target = entityHitResult.getEntity();

        if (!getWorld().isClient) {
            // 9.5 урона (4.75 сердца) + сброс кадров неуязвимости для высокой скорострельности
            target.timeUntilRegen = 0;
            target.damage(getDamageSources().thrown(this, getOwner()), 9.5f);
            if (target instanceof LivingEntity living) {
                living.hurtTime = 0;
            }
            discard();
        }
    }

    @Override
    protected void onBlockHit(BlockHitResult blockHitResult) {
        super.onBlockHit(blockHitResult);
        if (getWorld().isClient) {
            getWorld().addParticle(ParticleTypes.SMOKE, getX(), getY(), getZ(), 0, 0.03, 0);
        } else {
            discard();
        }
    }
}
