package com.dysh.wintertale.client.renderer;

import com.dysh.wintertale.WinterTaleMod;
import com.dysh.wintertale.client.model.FrostSpiritModel;
import com.dysh.wintertale.entity.FrostSpiritEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

@Environment(EnvType.CLIENT)
public class FrostSpiritRenderer extends MobRenderer<FrostSpiritEntity, FrostSpiritModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(WinterTaleMod.MOD_ID, "textures/entity/frost_spirit.png");

    public FrostSpiritRenderer(EntityRendererProvider.Context context) {
        super(context, new FrostSpiritModel(context.bakeLayer(FrostSpiritModel.LAYER_LOCATION)), 0.45F);
    }

    @Override
    public ResourceLocation getTextureLocation(FrostSpiritEntity entity) {
        return TEXTURE;
    }

    @Override
    protected int getBlockLightLevel(FrostSpiritEntity entity, BlockPos pos) {
        return 10;
    }
}
