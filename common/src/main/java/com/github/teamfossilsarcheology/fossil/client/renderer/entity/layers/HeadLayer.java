package com.github.teamfossilsarcheology.fossil.client.renderer.entity.layers;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.client.OptionalTextureLoader;
import com.github.teamfossilsarcheology.fossil.client.renderer.entity.SleepingGeoRenderer;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.ints.IntIntPair;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import software.bernie.geckolib3.renderers.geo.GeoLayerRenderer;
import software.bernie.geckolib3.renderers.geo.IGeoRenderer;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Optional;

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

    static {
        OptionalTextureLoader.INSTANCE.listen(optionalTextureLoader -> {
            TEXTURE_DIMENSIONS_CACHE.clear();
            TEXTURES_CACHE.clear();
        });
    }

    public HeadLayer(IGeoRenderer<T> entityRendererIn, String modelName) {
        super(entityRendererIn);
        this.modelLocation = FossilMod.location("geo/entity/" + modelName);
    }

    private static IntIntPair getTextureSize(ResourceLocation texture) {
        if (!TEXTURE_DIMENSIONS_CACHE.containsKey(texture)) {
            TEXTURE_DIMENSIONS_CACHE.put(texture, getTextureDimensions(texture));
        }
        return TEXTURE_DIMENSIONS_CACHE.get(texture);
    }

    private static IntIntPair getTextureDimensions(ResourceLocation texture) {
        Optional<Resource> resource = Minecraft.getInstance().getResourceManager().getResource(texture);
        if (resource.isEmpty()) {
            return null;
        }
        try (InputStream stream = resource.get().open(); NativeImage image = NativeImage.read(stream)) {
            return IntIntPair.of(image.getWidth(), image.getHeight());
        } catch (IOException e) {
            return null;
        }
    }

    private ResourceLocation getSleepingTexture(T entity) {
        if (entity.textureLocation.getPath().contains("sleeping")) {
            return entity.textureLocation;
        }
        return TEXTURES_CACHE.computeIfAbsent(entity.textureLocation, location -> new ResourceLocation(location.getNamespace(),  location.getPath().split(".png")[0] + "_sleeping.png"));
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferIn, int packedLightIn, T entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!(getRenderer() instanceof SleepingGeoRenderer<T> renderer)) {
            return;
        }
        IntIntPair current = getTextureSize(entity.textureLocation);
        ResourceLocation sleepTexture = getSleepingTexture(entity);
        IntIntPair sleep = getTextureSize(sleepTexture);
        if (current == null || sleep == null) {
            return;
        }

        long gameTime = entity.level.getGameTime();
        if (gameTime > entity.blinkEnd) {
            entity.blinkStart = gameTime + entity.getRandom().nextInt(100) + 30;
            entity.blinkEnd = entity.blinkStart + entity.getRandom().nextInt(6) + 4;
        }

        float diffW = (float) current.firstInt() / sleep.firstInt();
        float diffH = (float) current.secondInt() / sleep.secondInt();
        boolean hasSmallSleepTexture = diffW != 1 || diffH != 1;
        if (entity.isSleeping() || entity.isWeak() || (entity.blinkStart <= gameTime && gameTime <= entity.blinkEnd)) {
            if (hasSmallSleepTexture) {
                poseStack.pushPose();
                RenderType cameo = RenderType.entityCutout(sleepTexture);
                renderer.renderHead(getEntityModel().getModel(modelLocation), poseStack, bufferIn.getBuffer(cameo), packedLightIn, diffW, diffH);
                poseStack.popPose();
            } else {
                //Sleep texture is full size. Probably because the model has more than 1 cube with an eye texture
                entity.textureLocation = sleepTexture;
            }
        } else if (!hasSmallSleepTexture && sleepTexture.equals(entity.textureLocation)) {
            entity.refreshTexturePath();
        }
    }
}
