package com.ntactical.client.render;

import com.ntactical.NTacticalMod;
import com.ntactical.block.entity.RadarBlockEntity;
import net.minecraft.client.render.*;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;
import software.bernie.geckolib.model.DefaultedBlockGeoModel;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class RadarBlockRenderer extends GeoBlockRenderer<RadarBlockEntity> {

    public RadarBlockRenderer(BlockEntityRendererFactory.Context context) {
        super(new DefaultedBlockGeoModel<>(Identifier.of(NTacticalMod.MOD_ID, "radar_station")));
        // Включаем свечение неоновых индикаторов на модели (текстура radar_station_glowmask.png)
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }

    @Override
    public void render(RadarBlockEntity animatable, float partialTick, MatrixStack poseStack,
                       VertexConsumerProvider bufferSource, int packedLight, int packedOverlay) {
        // 1. Отрисовка самой 3D-модели РЛС из GeckoLib
        super.render(animatable, partialTick, poseStack, bufferSource, packedLight, packedOverlay);

        // 2. Отрисовка парящего голографического экрана над блоком
        renderHologramDisplay(animatable, partialTick, poseStack, bufferSource);
    }

    private void renderHologramDisplay(RadarBlockEntity radar, float partialTick, MatrixStack matrices, VertexConsumerProvider buffers) {
        matrices.push();
        // Поднимаем дисплей на 1.35 блока вверх и центрируем
        matrices.translate(0.5, 1.35, 0.5);

        VertexConsumer consumer = buffers.getBuffer(RenderLayer.getDebugQuads());
        Matrix4f mat = matrices.peek().getPositionMatrix();
        float radius = 0.55f;

        // Полупрозрачная бирюзово-черная подложка экрана (32 сегмента)
        int segments = 32;
        for (int i = 0; i < segments; i++) {
            double a1 = (2 * Math.PI * i) / segments;
            double a2 = (2 * Math.PI * (i + 1)) / segments;

            consumer.vertex(mat, 0f, 0f, 0f).color(0, 45, 55, 140);
            consumer.vertex(mat, (float) Math.cos(a1) * radius, 0f, (float) Math.sin(a1) * radius).color(0, 180, 170, 90);
            consumer.vertex(mat, (float) Math.cos(a2) * radius, 0f, (float) Math.sin(a2) * radius).color(0, 180, 170, 90);
            consumer.vertex(mat, 0f, 0f, 0f).color(0, 45, 55, 140);
        }

        // Бегущий луч сканера (ярко-бирюзовый сектор)
        matrices.push();
        float smoothAngle = radar.getSweepAngle() + (partialTick * 3.6f);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-smoothAngle));
        Matrix4f beamMat = matrices.peek().getPositionMatrix();

        consumer.vertex(beamMat, 0f, 0.005f, 0f).color(0, 255, 210, 220);
        consumer.vertex(beamMat, 0f, 0.005f, radius).color(0, 255, 210, 180);
        consumer.vertex(beamMat, 0.14f, 0.005f, radius * 0.96f).color(0, 255, 210, 0);
        consumer.vertex(beamMat, 0f, 0.005f, 0f).color(0, 255, 210, 0);
        matrices.pop();

        // Отрисовка точек обнаруженных целей (Красные = игроки, Желтые = мобы)
        for (RadarBlockEntity.TargetData target : radar.getDetectedTargets()) {
            float tx = (float) target.relX() * (radius * 0.9f);
            float tz = (float) target.relZ() * (radius * 0.9f);
            float dotSize = 0.025f;

            int r = target.isPlayer() ? 255 : 255;
            int g = target.isPlayer() ? 50 : 210;
            int b = target.isPlayer() ? 50 : 0;

            consumer.vertex(mat, tx - dotSize, 0.01f, tz - dotSize).color(r, g, b, 255);
            consumer.vertex(mat, tx - dotSize, 0.01f, tz + dotSize).color(r, g, b, 255);
            consumer.vertex(mat, tx + dotSize, 0.01f, tz + dotSize).color(r, g, b, 255);
            consumer.vertex(mat, tx + dotSize, 0.01f, tz - dotSize).color(r, g, b, 255);
        }

        matrices.pop();
    }
}
