package com.dysh.wintertale.client;

import com.dysh.wintertale.client.model.FrostSpiritModel;
import com.dysh.wintertale.client.renderer.FrostSpiritRenderer;
import com.dysh.wintertale.registry.ModBlocks;
import com.dysh.wintertale.registry.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

@Environment(EnvType.CLIENT)
public class WinterTaleClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ModEntities.FROST_BOLT, ThrownItemRenderer::new);
        EntityRendererRegistry.register(ModEntities.FROST_SPIRIT, FrostSpiritRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(FrostSpiritModel.LAYER_LOCATION, FrostSpiritModel::createBodyLayer);

        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.FESTIVE_SPRUCE_LEAVES, RenderType.cutoutMipped());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.FESTIVE_SPRUCE_SAPLING, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.FESTIVE_GARLAND, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.FESTIVE_STAR, RenderType.cutout());
    }
}
