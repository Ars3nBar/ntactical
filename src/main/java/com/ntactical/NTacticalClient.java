package com.ntactical;

import com.ntactical.client.render.RadarBlockRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.minecraft.client.render.entity.EmptyEntityRenderer;

public class NTacticalClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Регистрация 3D-рендера РЛС + парящего голографического экрана
        BlockEntityRendererFactories.register(NTacticalMod.RADAR_BLOCK_ENTITY, RadarBlockRenderer::new);

        // Пуля отрисовывается через трассирующий поток частиц
        EntityRendererRegistry.register(NTacticalMod.BULLET_ENTITY, EmptyEntityRenderer::new);
    }
}
