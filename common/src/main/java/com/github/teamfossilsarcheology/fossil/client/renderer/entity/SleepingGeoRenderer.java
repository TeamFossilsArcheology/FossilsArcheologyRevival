package com.github.teamfossilsarcheology.fossil.client.renderer.entity;

import com.github.teamfossilsarcheology.fossil.client.OptionalTextureLoader;
import com.github.teamfossilsarcheology.fossil.client.renderer.entity.layers.HeadLayer;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix3f;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import com.mojang.math.Vector4f;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.apache.commons.lang3.tuple.MutableTriple;
import org.apache.commons.lang3.tuple.Triple;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib3.geo.render.built.*;
import software.bernie.geckolib3.util.RenderUtils;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * A renderer for rendering an eyes-closed texture on top of the regular texture.
 * The entity model needs a bone with a single cube
 * <p>
 * Based on {@link software.bernie.geckolib3.renderers.geo.ExtendedGeoEntityRenderer}
 * @see HeadLayer
 */
public class SleepingGeoRenderer<T extends Prehistoric> extends PrehistoricGeoRenderer<T> {
    private static final Map<GeoModel, Triple<List<GeoBone>, Float, Float>> MODEL_HEAD_CACHE = new Object2ObjectOpenHashMap<>();

    static {
        OptionalTextureLoader.INSTANCE.listen(loader -> MODEL_HEAD_CACHE.clear());
    }

    /**
     * @param model     the file model name (including extension)
     * @param animation the animation model name (including extension)
     */
    public SleepingGeoRenderer(EntityRendererProvider.Context renderManager, String model, String animation, Function<ResourceLocation, RenderType> renderType) {
        super(renderManager, model, animation, renderType);
        addLayer(new HeadLayer<>(this, model));
    }

    private static boolean isHeadBone(String name) {
        return name.equalsIgnoreCase("head") || name.toLowerCase().contains("eyes");
    }

    private static boolean findHead(GeoBone bone, MutableTriple<List<GeoBone>, Float, Float> triple) {
        //Find the bone with the eye texture and remember its parents
        if (isHeadBone(bone.name) && bone.childCubes.size() == 1) {
            triple.getLeft().add(bone);
            GeoCube geoCube = bone.childCubes.get(0);
            //We need to map the uv coordinates of the vertices from the full texture to the smaller sleeping texture:
            //vertex.textureU in sleep_texture = (vertex.textureU - smallestU) * (full_texture.width/sleep_texture.width)
            float smallestU = 1;
            float smallestV = 1;
            for (GeoQuad quad : geoCube.quads) {
                for (GeoVertex vertex : quad.vertices) {
                    if (vertex.textureU < smallestU) smallestU = vertex.textureU;
                    if (vertex.textureV < smallestV) smallestV = vertex.textureV;
                }
            }
            triple.setMiddle(smallestU);
            triple.setRight(smallestV);
            return true;
        }
        for (GeoBone childBone : bone.childBones) {
            if (findHead(childBone, triple)) {
                triple.getLeft().add(bone);
                return true;
            }
        }
        return false;
    }

    private static Triple<List<GeoBone>, Float, Float> computeHeadTriple(GeoModel model) {
        return MODEL_HEAD_CACHE.computeIfAbsent(model, location -> {
            MutableTriple<List<GeoBone>, Float, Float> triple = new MutableTriple<>(new ObjectArrayList<>(), 1f, 1f);
            for (GeoBone topLevelBone : model.topLevelBones) {
                if (findHead(topLevelBone, triple)) {
                    return triple;
                }
            }
            return triple;
        });
    }

    public void renderHead(GeoModel model, PoseStack poseStack, @Nullable VertexConsumer buffer, int packedLight, float texU, float texV) {
        //Simplified version of render where we only render the head cube relative to its parents
        Triple<List<GeoBone>, Float, Float> triple = computeHeadTriple(model);
        List<GeoBone> stack = triple.getLeft();
        if (!stack.isEmpty()) {
            renderRecursivelyHead(stack, stack.size() - 1, poseStack, buffer, packedLight, texU, texV, triple.getMiddle() * texU, triple.getRight() * texV);
        }
    }

    private void renderRecursivelyHead(List<GeoBone> stack, int index, PoseStack poseStack, VertexConsumer buffer, int packedLight, float texMulU, float texMulV, float texOffsetU, float texOffsetV) {
        //Simplified version of renderRecursively where we only render the head cube relative to its parents
        GeoBone bone = stack.get(index);
        if (bone.isHidden) {
            return;
        }
        poseStack.pushPose();
        RenderUtils.translateMatrixToBone(poseStack, bone);
        RenderUtils.translateToPivotPoint(poseStack, bone);

        boolean rotOverride = bone.rotMat != null;
        if (rotOverride) {
            poseStack.last().pose().multiply(bone.rotMat);
            poseStack.last().normal().mul(new Matrix3f(bone.rotMat));
        } else {
            RenderUtils.rotateMatrixAroundBone(poseStack, bone);
        }
        RenderUtils.scaleMatrixForBone(poseStack, bone);
        RenderUtils.translateAwayFromPivotPoint(poseStack, bone);

        if (index == 0) {
            //Head bone
            if (!bone.cubesAreHidden()) {
                GeoCube geoCube = bone.childCubes.get(0);
                poseStack.pushPose();
                RenderUtils.translateToPivotPoint(poseStack, geoCube);
                RenderUtils.rotateMatrixAroundCube(poseStack, geoCube);
                RenderUtils.translateAwayFromPivotPoint(poseStack, geoCube);
                Matrix3f normalisedPoseState = poseStack.last().normal();
                Matrix4f poseState = poseStack.last().pose();

                for (GeoQuad quad : geoCube.quads) {
                    if (quad != null) {
                        Vector3f normal = quad.normal.copy();
                        normal.transform(normalisedPoseState);
                        createVerticesOfQuadHead(quad, poseState, normal, buffer, packedLight, texMulU, texMulV, texOffsetU, texOffsetV);
                    }
                }
                poseStack.popPose();
            }
        } else {
            renderRecursivelyHead(stack, index - 1, poseStack, buffer, packedLight, texMulU, texMulV, texOffsetU, texOffsetV);
        }
        poseStack.popPose();
    }

    private void createVerticesOfQuadHead(GeoQuad quad, Matrix4f poseState, Vector3f normal, VertexConsumer buffer, int packedLight, float texMulU, float texMulV, float texOffsetU, float texOffsetV) {
        for (GeoVertex vertex : quad.vertices) {
            Vector4f vector4f = new Vector4f(vertex.position.x(), vertex.position.y(), vertex.position.z(), 1);
            vector4f.transform(poseState);
            //texMulU is (full_texture.width/sleep_texture.width)
            //texOffsetU is the smallest textureV of all "head" vertices in full_texture
            float texU = vertex.textureU * texMulU - texOffsetU;
            float texV = vertex.textureV * texMulV - texOffsetV;
            buffer.vertex(vector4f.x(), vector4f.y(), vector4f.z(), 1, 1, 1, 1, texU, texV, OverlayTexture.NO_OVERLAY, packedLight, normal.x(), normal.y(), normal.z());
        }

    }
}
