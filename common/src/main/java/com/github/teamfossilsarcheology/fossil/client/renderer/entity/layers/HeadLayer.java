package com.github.teamfossilsarcheology.fossil.client.renderer.entity.layers;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.client.renderer.entity.SleepingGeoRenderer;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.ints.IntIntPair;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib3.renderers.geo.GeoLayerRenderer;
import software.bernie.geckolib3.renderers.geo.IGeoRenderer;
import software.bernie.geckolib3.util.RenderUtils;

import java.util.Map;

/**
 * A layer for rendering an eyes-closed texture on top of the regular texture.
 * Each texture variant should have a sleeping texture that has the uv coordinates of the head texture at (0,0)
 * <p>
 * Based on {@link software.bernie.geckolib3.renderers.geo.ExtendedGeoEntityRenderer}
 */
public class HeadLayer<T extends Prehistoric> extends GeoLayerRenderer<T> {
    private static final Map<ResourceLocation, IntIntPair> TEXTURE_DIMENSIONS_CACHE = new Object2ObjectOpenHashMap<>();
    private static final Map<ResourceLocation, ResourceLocation> TEXTURES_CACHE = new Object2ObjectOpenHashMap<>();
    private final ResourceLocation modelLocation;

    public HeadLayer(IGeoRenderer<T> entityRendererIn, String modelName) {
        super(entityRendererIn);
        this.modelLocation = FossilMod.location("geo/entity/" + modelName);
    }

    private static IntIntPair computeTextureSize(ResourceLocation texture) {
        return TEXTURE_DIMENSIONS_CACHE.computeIfAbsent(texture, RenderUtils::getTextureDimensions);
    }

    private ResourceLocation getSleepingTexture(T entity) {
        return TEXTURES_CACHE.computeIfAbsent(entity.textureLocation, location -> new ResourceLocation(location.getNamespace(),  location.getPath().split(".png")[0] + "_sleeping.png"));
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferIn, int packedLightIn, T entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        long gameTime = entity.level.getGameTime();
        if (gameTime > entity.blinkEnd) {
            entity.blinkStart = gameTime + entity.getRandom().nextInt(100) + 30;
            entity.blinkEnd = entity.blinkStart + entity.getRandom().nextInt(6) + 4;
        }
        if (entity.isSleeping() || entity.isWeak() || (entity.blinkStart <= gameTime && gameTime <= entity.blinkEnd)) {
            poseStack.pushPose();
            if (getRenderer() instanceof SleepingGeoRenderer<T> renderer) {
                RenderType cameo = RenderType.entityCutout(getSleepingTexture(entity));
                IntIntPair original = computeTextureSize(entity.textureLocation);
                IntIntPair sleep = computeTextureSize(getSleepingTexture(entity));
                if (original != null && sleep != null) {
                    renderer.renderHead(getEntityModel().getModel(modelLocation), poseStack, bufferIn.getBuffer(cameo), packedLightIn,
                            (float) original.firstInt() / sleep.firstInt(), (float) original.secondInt() / sleep.secondInt());
                }
            }
            poseStack.popPose();
        }
    }
}
