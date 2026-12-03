package com.dysh.wintertale.client;

import com.dysh.wintertale.WinterTaleMod;
import com.dysh.wintertale.client.model.FrostSpiritModel;
import com.dysh.wintertale.client.renderer.FrostSpiritRenderer;
import com.dysh.wintertale.registry.ModEntities;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = WinterTaleMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.FROST_BOLT.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.FROST_SPIRIT.get(), FrostSpiritRenderer::new);
    }

    @SubscribeEvent
    public static void onRegisterLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(FrostSpiritModel.LAYER_LOCATION, FrostSpiritModel::createBodyLayer);
    }

    private ClientSetup() {
    }
}
