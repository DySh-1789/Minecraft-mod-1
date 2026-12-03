package com.dysh.wintertale.client.model;

import com.dysh.wintertale.WinterTaleMod;
import com.dysh.wintertale.entity.FrostSpiritEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public class FrostSpiritModel extends EntityModel<FrostSpiritEntity> {
    public static final int TEXTURE_WIDTH = 64;
    public static final int TEXTURE_HEIGHT = 64;

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(WinterTaleMod.MOD_ID, "frost_spirit"),
            "main"
    );

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart crown;
    private final ModelPart torso;
    private final ModelPart leftArm;
    private final ModelPart rightArm;

    public FrostSpiritModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.crown = this.head.getChild("crown");
        this.torso = root.getChild("torso");
        this.leftArm = root.getChild("left_arm");
        this.rightArm = root.getChild("right_arm");
    }

    /**
     * UV-развёртка 64x64 без пересечений и выхода за границы:
     * - head  (8x8x8)   @ (0, 0)   -> 32x16 (u: 0..32,  v: 0..16)
     * - arms  (3x11x3)  @ (36, 0)  -> 12x14 (u: 36..48, v: 0..14)
     * - crown (9x3x9)   @ (0, 16)  -> 36x12 (u: 0..36,  v: 16..28)
     * - torso (9x13x6)  @ (0, 28)  -> 30x19 (u: 0..30,  v: 28..47)
     * - tail  (6x5x4)   @ (32, 28) -> 20x9  (u: 32..52, v: 28..37)
     */
    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition partDef = mesh.getRoot();

        PartDefinition head = partDef.addOrReplaceChild(
                "head",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 2.0F, 0.0F)
        );

        head.addOrReplaceChild(
                "crown",
                CubeListBuilder.create()
                        .texOffs(0, 16)
                        .addBox(-4.5F, -10.5F, -4.5F, 9.0F, 3.0F, 9.0F, CubeDeformation.NONE),
                PartPose.ZERO
        );

        partDef.addOrReplaceChild(
                "torso",
                CubeListBuilder.create()
                        .texOffs(0, 28)
                        .addBox(-4.5F, 0.0F, -3.0F, 9.0F, 13.0F, 6.0F, CubeDeformation.NONE)
                        .texOffs(32, 28)
                        .addBox(-3.0F, 13.0F, -2.0F, 6.0F, 5.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 2.0F, 0.0F)
        );

        partDef.addOrReplaceChild(
                "left_arm",
                CubeListBuilder.create()
                        .texOffs(36, 0)
                        .addBox(0.0F, -1.0F, -1.5F, 3.0F, 11.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offset(4.5F, 3.5F, 0.0F)
        );

        partDef.addOrReplaceChild(
                "right_arm",
                CubeListBuilder.create()
                        .texOffs(36, 0)
                        .mirror()
                        .addBox(-3.0F, -1.0F, -1.5F, 3.0F, 11.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offset(-4.5F, 3.5F, 0.0F)
        );

        return LayerDefinition.create(mesh, TEXTURE_WIDTH, TEXTURE_HEIGHT);
    }

    @Override
    public void setupAnim(FrostSpiritEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root.y = Mth.sin(ageInTicks * 0.12F) * 1.4F;
        this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        this.head.xRot = headPitch * Mth.DEG_TO_RAD;
        this.crown.y = Mth.cos(ageInTicks * 0.18F) * 0.6F;

        float armSwing = Mth.cos(ageInTicks * 0.15F) * 0.25F;
        this.leftArm.xRot = -0.35F + armSwing;
        this.rightArm.xRot = -0.35F - armSwing;
        this.leftArm.zRot = -0.15F;
        this.rightArm.zRot = 0.15F;
        this.torso.yRot = Mth.sin(ageInTicks * 0.08F) * 0.06F;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
