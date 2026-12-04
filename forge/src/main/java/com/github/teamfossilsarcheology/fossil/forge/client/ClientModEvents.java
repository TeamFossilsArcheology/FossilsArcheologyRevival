package com.github.teamfossilsarcheology.fossil.forge.client;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.block.ModBlocks;
import com.github.teamfossilsarcheology.fossil.client.renderer.OverlayRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderBlockOverlayEvent;
import net.minecraftforge.client.gui.ForgeIngameGui;
import net.minecraftforge.client.gui.OverlayRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = FossilMod.MOD_ID, value = Dist.CLIENT)
public class ClientModEvents {

    @SubscribeEvent
    public static void tarOverlay(RenderBlockOverlayEvent event) {
        if (event.getOverlayType() == RenderBlockOverlayEvent.OverlayType.BLOCK && event.getBlockState().is(ModBlocks.TAR.get())) {
            event.setCanceled(true);
            OverlayRenderer.renderTar(event.getPoseStack());
        }
    }

    public static void registerOverlays() {
        OverlayRegistry.registerOverlayAbove(ForgeIngameGui.HELMET_ELEMENT, "fossil_helmets",
                (gui, poseStack, partialTick, screenWidth, screenHeight) -> OverlayRenderer.renderHelmet(screenWidth, screenHeight));
        OverlayRegistry.registerOverlayAbove(ForgeIngameGui.AIR_LEVEL_ELEMENT, "fossil_mount_hunger", (gui, poseStack, partialTick, screenWidth, screenHeight) -> {
            Minecraft mc = Minecraft.getInstance();
            if (!mc.options.hideGui && gui.shouldDrawSurvivalElements() && mc.player != null && mc.player.getVehicle() instanceof LivingEntity vehicle) {
                gui.setupOverlayRenderState(true, false);
                if (OverlayRenderer.renderVehicleHungerBarAt(poseStack, vehicle, screenWidth, screenHeight - gui.right_height, gui.getBlitOffset())) {
                    gui.right_height += 10;
                }
            }
        });
    }
}
