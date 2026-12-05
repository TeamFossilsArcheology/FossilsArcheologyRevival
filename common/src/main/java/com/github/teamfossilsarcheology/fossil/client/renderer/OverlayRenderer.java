package com.github.teamfossilsarcheology.fossil.client.renderer;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.config.FossilConfig;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.github.teamfossilsarcheology.fossil.item.ModItems;
import com.github.teamfossilsarcheology.fossil.material.ModFluids;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public class OverlayRenderer {
    private static final ResourceLocation ANCIENT_HELMET = FossilMod.location("textures/gui/ancient_helmet_blur.png");
    private static final ResourceLocation BONE_HELMET = FossilMod.location("textures/gui/bone_helmet_blur.png");
    private static final ResourceLocation TAR = FossilMod.location("textures/block/tar_still.png");
    private static final ResourceLocation GUI_ICONS_LOCATION = new ResourceLocation("textures/gui/icons.png");
    private static final int HUNGER_ICON_EMPTY = 16;
    private static final int HUNGER_ICON_FULL = 52;
    private static final int HUNGER_ICON_HALF = 61;

    public static void renderHelmet(int screenWidth, int screenHeight) {
        Minecraft mc = Minecraft.getInstance();
        if (FossilConfig.isEnabled(FossilConfig.HELMET_OVERLAYS) && mc.options.getCameraType().isFirstPerson()) {
            ItemStack helmet = mc.player.getItemBySlot(EquipmentSlot.HEAD);
            boolean ancient = helmet.is(ModItems.ANCIENT_HELMET.get());
            if (ancient || helmet.is(ModItems.BONE_HELMET.get())) {
                RenderSystem.defaultBlendFunc();
                RenderSystem.enableBlend();
                RenderSystem.setShader(GameRenderer::getPositionTexShader);
                RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1);
                RenderSystem.setShaderTexture(0, ancient ? ANCIENT_HELMET : BONE_HELMET);
                Tesselator tesselator = Tesselator.getInstance();
                BufferBuilder bufferbuilder = tesselator.getBuilder();
                bufferbuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
                bufferbuilder.vertex(0.0, screenHeight, -90.0).uv(0.0f, 1.0f).endVertex();
                bufferbuilder.vertex(screenWidth, screenHeight, -90.0).uv(1.0f, 1.0f).endVertex();
                bufferbuilder.vertex(screenWidth, 0.0, -90.0).uv(1.0f, 0.0f).endVertex();
                bufferbuilder.vertex(0.0, 0.0, -90.0).uv(0.0f, 0.0f).endVertex();
                tesselator.end();
                RenderSystem.disableBlend();
            }
        }
    }

    public static void renderTar(PoseStack poseStack) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player.isEyeInFluid(ModFluids.TAR_FLUID)) {
            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.setShaderTexture(0, TAR);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 0.8f);
            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder bufferbuilder = tesselator.getBuilder();
            bufferbuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
            Matrix4f matrix4f = poseStack.last().pose();
            vertex(bufferbuilder, matrix4f, -1, -1, -0.5f).uv(0, 1).endVertex();
            vertex(bufferbuilder, matrix4f, 1, -1, -0.5f).uv(1, 1).endVertex();
            vertex(bufferbuilder, matrix4f, 1, 1, -0.5f).uv(1, 0).endVertex();
            vertex(bufferbuilder, matrix4f, -1, 1, -0.5f).uv(0, 0).endVertex();
            tesselator.end();
            RenderSystem.disableBlend();
            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        }
    }

    private static VertexConsumer vertex(BufferBuilder bufferBuilder, Matrix4f matrix4f, float x, float y, float z) {
        Vector4f vector4f = new Vector4f(x, y, z, 1);
        matrix4f.transform(vector4f);
        return bufferBuilder.vertex(vector4f.x(), vector4f.y(), vector4f.z());
    }

    public static void renderVehicleHungerBar(GuiGraphics guiGraphics, LivingEntity livingEntity, int screenWidth, int screenHeight) {
        //Place the bar above the vehicle heart rows (each row is 10px high)
        int heartRows = (int) Math.ceil(getVehicleMaxHearts(livingEntity) / 10.0);
        int yPos = screenHeight - 39 - heartRows * 10;
        Player player = Minecraft.getInstance().player;
        if (player != null && (player.isEyeInFluid(FluidTags.WATER) || player.getAirSupply() < player.getMaxAirSupply())) {
            //Vanilla renders the air bar directly above the vehicle hearts, so move the hunger bar one row further up
            yPos -= 10;
        }
        renderVehicleHungerBarAt(guiGraphics, livingEntity, screenWidth, yPos);
    }

    public static boolean renderVehicleHungerBarAt(GuiGraphics guiGraphics, LivingEntity livingEntity, int screenWidth, int yPos) {
        if (livingEntity instanceof Prehistoric dino) {
            int maxHunger = dino.getMaxHunger();
            if (maxHunger != 0) {
                int hunger = dino.getHunger();
                int xPos = screenWidth / 2 + 91;
                int x = xPos - 9;

                float halfCount = hunger / (float) maxHunger * 10;
                int count = (int) Math.floor(halfCount);

                for (int i = 0; i < 10; i++) {
                    guiGraphics.blit(GUI_ICONS_LOCATION, x, yPos, HUNGER_ICON_EMPTY, 27, 9, 9, 256, 256);
                    if (i < count) {
                        guiGraphics.blit(GUI_ICONS_LOCATION, x, yPos, HUNGER_ICON_FULL, 27, 9, 9, 256, 256);
                    } else if (i == count && halfCount - count > 0.5) {
                        guiGraphics.blit(GUI_ICONS_LOCATION, x, yPos, HUNGER_ICON_HALF, 27, 9, 9, 256, 256);
                    }
                    x -= 8;
                }
                return true;
            }
        }
        return false;
    }

    private static int getVehicleMaxHearts(LivingEntity mountEntity) {
        if (mountEntity != null && mountEntity.showVehicleHealth()) {
            float f = mountEntity.getMaxHealth();
            int i = (int) (f + 0.5F) / 2;
            if (i > 30) {
                i = 30;
            }

            return i;
        } else {
            return 0;
        }
    }
}
