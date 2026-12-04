package com.github.teamfossilsarcheology.fossil.client.renderer.blockentity;

import com.github.teamfossilsarcheology.fossil.block.custom_blocks.CultureVatBlock;
import com.github.teamfossilsarcheology.fossil.block.entity.CultureVatBlockEntity;
import com.github.teamfossilsarcheology.fossil.client.model.EmbryoGenericModel;
import com.github.teamfossilsarcheology.fossil.client.model.EmbryoPlantModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class CultureVatRenderer implements BlockEntityRenderer<CultureVatBlockEntity> {
    private final ModelPart modelGeneric;
    private final ModelPart modelPlant;

    public CultureVatRenderer(BlockEntityRendererProvider.Context context) {
        modelGeneric = context.bakeLayer(EmbryoGenericModel.LAYER);
        modelPlant = context.bakeLayer(EmbryoPlantModel.LAYER);
    }

    @Override
    public void render(CultureVatBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
                       int packedOverlay) {
        if (blockEntity.getBlockState().getValue(CultureVatBlock.ACTIVE) && blockEntity.getLevel() != null) {
            CultureVatBlock.EmbryoType embryoType = blockEntity.getBlockState().getValue(CultureVatBlock.EMBRYO);
            ModelPart model = switch (embryoType) {
                case GENERIC, INSECT, LIMBLESS -> modelGeneric;
                case PLANT, TREE -> modelPlant;
                case NONE -> null;
            };
            ResourceLocation texture = switch (embryoType) {
                case GENERIC -> EmbryoGenericModel.TEXTURE_GENERIC;
                case INSECT -> EmbryoGenericModel.TEXTURE_INSECT;
                case LIMBLESS -> EmbryoGenericModel.TEXTURE_LIMBLESS;
                case PLANT, TREE -> EmbryoPlantModel.TEXTURE;
                case NONE -> null;
            };
            if (model == null) {
                return;
            }
            float time = blockEntity.getLevel().getGameTime() % 24000L;
            float rot = time + partialTick;
            float bob = (float) (Math.sin(rot * 0.03F) * 0.05F - 1 * 0.05F);
            poseStack.pushPose();
            poseStack.translate(0.5, 1.5, 0.5);
            poseStack.mulPose(Vector3f.ZP.rotationDegrees(180));
            poseStack.translate(0, 0.5F + bob, 0);
            poseStack.scale(0.5F, 0.5F, 0.5F);
            poseStack.mulPose(Vector3f.YP.rotationDegrees(rot));
            if (model == modelPlant) {
                poseStack.translate(0, 0.3, 0);
            }
            model.render(poseStack, bufferSource.getBuffer(RenderType.entityCutout(texture)), packedLight, packedOverlay);
            poseStack.popPose();
        }
    }
}
