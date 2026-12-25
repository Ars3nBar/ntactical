package com.ntactical.block.entity;

import com.ntactical.NTacticalMod;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.ArrayList;
import java.util.List;

public class RadarBlockEntity extends BlockEntity implements GeoBlockEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private static final RawAnimation SPIN_ANIM = RawAnimation.begin().thenLoop("animation.radar.spin");

    private final List<TargetData> detectedTargets = new ArrayList<>();
    private float sweepAngle = 0f;

    public record TargetData(double relX, double relZ, boolean isPlayer) {}

    public RadarBlockEntity(BlockPos pos, BlockState state) {
        super(NTacticalMod.RADAR_BLOCK_ENTITY, pos, state);
    }

    public static void tick(World world, BlockPos pos, BlockState state, RadarBlockEntity radar) {
        // Плавное вращение луча сканера (3.6 градуса за тик = 1 оборот за 5 секунд)
        radar.sweepAngle = (radar.sweepAngle + 3.6f) % 360f;

        // Каждые 10 тиков (0.5 сек) обновляем список целей в радиусе 100 блоков
        if (world.getTime() % 10 == 0) {
            radar.scanArea(world, pos);
        }
    }

    private void scanArea(World world, BlockPos pos) {
        detectedTargets.clear();
        double range = 100.0;
        Vec3d center = Vec3d.ofCenter(pos);
        Box scanBox = new Box(
                pos.getX() - range, pos.getY() - 40, pos.getZ() - range,
                pos.getX() + range, pos.getY() + 80, pos.getZ() + range
        );

        List<LivingEntity> entities = world.getEntitiesByClass(LivingEntity.class, scanBox,
                e -> e.isAlive() && (e instanceof PlayerEntity || e instanceof HostileEntity));

        for (LivingEntity entity : entities) {
            double dx = (entity.getX() - center.x) / range;
            double dz = (entity.getZ() - center.z) / range;
            if (dx * dx + dz * dz  getDetectedTargets() {
        return detectedTargets;
    }

    public float getSweepAngle() {
        return sweepAngle;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "spin_controller", 0, state -> state.setAndContinue(SPIN_ANIM)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
