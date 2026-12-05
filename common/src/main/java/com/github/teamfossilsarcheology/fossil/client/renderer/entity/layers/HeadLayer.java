package com.github.teamfossilsarcheology.fossil.client.renderer.entity.layers;

import com.github.teamfossilsarcheology.fossil.client.OptionalTextureLoader;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.ints.IntIntPair;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import software.bernie.geckolib.cache.object.*;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;
import software.bernie.geckolib.util.RenderUtils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A layer for rendering an eyes-closed texture on top of the regular texture.
 * Each texture variant should have a sleeping texture that has the uv coordinates of the head texture at (0,0).
 * The model needs a head bone with a single cube
 * <p>
 * The pose of the head bone is captured in {@link #renderForBone} and the head cube is rendered with the sleeping texture in {@link #render}
 */
public class HeadLayer<T extends Prehistoric> extends GeoRenderLayer<T> {
    private static final Map<ResourceLocation, Optional<IntIntPair>> TEXTURE_DIMENSIONS_CACHE = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, ResourceLocation> TEXTURES_CACHE = new ConcurrentHashMap<>();
    private static final Map<BakedGeoModel, Optional<HeadCube>> MODEL_HEAD_CACHE = new ConcurrentHashMap<>();

    static {
        OptionalTextureLoader.INSTANCE.listen(optionalTextureLoader -> {
            TEXTURE_DIMENSIONS_CACHE.clear();
            TEXTURES_CACHE.clear();
            MODEL_HEAD_CACHE.clear();
        });
    }

    /**
     * The head pose of the entity currently being rendered. Set in {@link #renderForBone}
     */
    private @Nullable PoseStack.Pose headPose;

    public HeadLayer(GeoRenderer<T> entityRendererIn) {
        super(entityRendererIn);
    }

    private static @Nullable IntIntPair getTextureSize(ResourceLocation texture) {
        return TEXTURE_DIMENSIONS_CACHE.computeIfAbsent(texture, HeadLayer::getTextureDimensions).orElse(null);
    }

    private static Optional<IntIntPair> getTextureDimensions(ResourceLocation texture) {
        Optional<Resource> resource = Minecraft.getInstance().getResourceManager().getResource(texture);
        if (resource.isEmpty()) {
            return Optional.empty();
        }
        try (InputStream stream = resource.get().open(); NativeImage image = NativeImage.read(stream)) {
            return Optional.of(IntIntPair.of(image.getWidth(), image.getHeight()));
        } catch (IOException e) {
            return Optional.empty();
        }
    }

    private static ResourceLocation getSleepingTexture(Prehistoric entity) {
        if (entity.textureLocation.getPath().contains("sleeping")) {
            return entity.textureLocation;
        }
        return TEXTURES_CACHE.computeIfAbsent(entity.textureLocation, location -> new ResourceLocation(location.getNamespace(), location.getPath().split(".png")[0] + "_sleeping.png"));
    }

    private static boolean isHeadBone(String name) {
        return name.equalsIgnoreCase("head") || name.toLowerCase().contains("eyes");
    }

    private static Optional<HeadCube> findHead(BakedGeoModel model) {
        return MODEL_HEAD_CACHE.computeIfAbsent(model, m -> {
            for (GeoBone bone : m.topLevelBones()) {
                HeadCube head = findHead(bone);
                if (head != null) {
                    return Optional.of(head);
                }
            }
            return Optional.empty();
        });
    }

    private static @Nullable HeadCube findHead(GeoBone bone) {
        //Find the bone with the eye texture
        if (isHeadBone(bone.getName()) && bone.getCubes().size() == 1) {
            GeoCube geoCube = bone.getCubes().get(0);
            //We need to map the uv coordinates of the vertices from the full texture to the smaller sleeping texture:
            //vertex.textureU in sleep_texture = (vertex.textureU - smallestU) * (full_texture.width/sleep_texture.width)
            float smallestU = 1;
            float smallestV = 1;
            for (GeoQuad quad : geoCube.quads()) {
                if (quad == null) continue;
                for (GeoVertex vertex : quad.vertices()) {
                    smallestU = Math.min(smallestU, vertex.texU());
                    smallestV = Math.min(smallestV, vertex.texV());
                }
            }
            return new HeadCube(bone, geoCube, smallestU, smallestV);
        }
        for (GeoBone childBone : bone.getChildBones()) {
            HeadCube head = findHead(childBone);
            if (head != null) {
                return head;
            }
        }
        return null;
    }

    @Override
    public void renderForBone(PoseStack poseStack, T animatable, GeoBone bone, RenderType renderType, MultiBufferSource bufferSource,
                              VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
        Optional<HeadCube> head = findHead(getDefaultBakedModel(animatable));
        if (head.isPresent() && head.get().bone == bone && !bone.isHidden()) {
            PoseStack.Pose last = poseStack.last();
            PoseStack copy = new PoseStack();
            copy.last().pose().set(last.pose());
            copy.last().normal().set(last.normal());
            headPose = copy.last();
        }
    }

    @Override
    public void render(PoseStack poseStack, T entity, BakedGeoModel bakedModel, RenderType renderType, MultiBufferSource bufferSource,
                       VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
        PoseStack.Pose pose = headPose;
        headPose = null;
        IntIntPair current = getTextureSize(entity.textureLocation);
        ResourceLocation sleepTexture = getSleepingTexture(entity);
        IntIntPair sleep = getTextureSize(sleepTexture);
        if (current == null || sleep == null) {
            return;
        }

        long gameTime = entity.level().getGameTime();
        if (gameTime > entity.blinkEnd) {
            entity.blinkStart = gameTime + entity.getRandom().nextInt(100) + 30;
            entity.blinkEnd = entity.blinkStart + entity.getRandom().nextInt(6) + 4;
        }

        float diffW = (float) current.firstInt() / sleep.firstInt();
        float diffH = (float) current.secondInt() / sleep.secondInt();
        boolean hasSmallSleepTexture = diffW != 1 || diffH != 1;
        if (entity.isSleeping() || entity.isWeak() || (entity.blinkStart <= gameTime && gameTime <= entity.blinkEnd)) {
            if (hasSmallSleepTexture) {
                Optional<HeadCube> head = findHead(bakedModel);
                if (pose != null && head.isPresent()) {
                    VertexConsumer sleepBuffer = bufferSource.getBuffer(RenderType.entityCutout(sleepTexture));
                    renderHead(head.get(), pose, sleepBuffer, packedLight, diffW, diffH);
                }
            } else {
                //Sleep texture is full size. Probably because the model has more than 1 cube with an eye texture
                entity.textureLocation = sleepTexture;
            }
        } else if (!hasSmallSleepTexture && sleepTexture.equals(entity.textureLocation)) {
            entity.refreshTexturePath();
        }
    }

    private static void renderHead(HeadCube head, PoseStack.Pose bonePose, VertexConsumer buffer, int packedLight, float texMulU, float texMulV) {
        PoseStack poseStack = new PoseStack();
        poseStack.last().pose().set(bonePose.pose());
        poseStack.last().normal().set(bonePose.normal());
        GeoCube cube = head.cube;
        RenderUtils.translateToPivotPoint(poseStack, cube);
        RenderUtils.rotateMatrixAroundCube(poseStack, cube);
        RenderUtils.translateAwayFromPivotPoint(poseStack, cube);
        Matrix3f normalisedPoseState = poseStack.last().normal();
        Matrix4f poseState = poseStack.last().pose();
        //texMulU is (full_texture.width/sleep_texture.width)
        //texOffsetU is the smallest textureU of all head vertices in full_texture
        float texOffsetU = head.smallestU * texMulU;
        float texOffsetV = head.smallestV * texMulV;
        for (GeoQuad quad : cube.quads()) {
            if (quad == null) continue;
            Vector3f normal = normalisedPoseState.transform(new Vector3f(quad.normal()));
            RenderUtils.fixInvertedFlatCube(cube, normal);
            for (GeoVertex vertex : quad.vertices()) {
                Vector3f position = vertex.position();
                Vector4f vector4f = poseState.transform(new Vector4f(position.x(), position.y(), position.z(), 1));
                float texU = vertex.texU() * texMulU - texOffsetU;
                float texV = vertex.texV() * texMulV - texOffsetV;
                buffer.vertex(vector4f.x(), vector4f.y(), vector4f.z(), 1, 1, 1, 1, texU, texV, OverlayTexture.NO_OVERLAY, packedLight, normal.x(), normal.y(), normal.z());
            }
        }
    }

    private record HeadCube(GeoBone bone, GeoCube cube, float smallestU, float smallestV) {
    }
}
