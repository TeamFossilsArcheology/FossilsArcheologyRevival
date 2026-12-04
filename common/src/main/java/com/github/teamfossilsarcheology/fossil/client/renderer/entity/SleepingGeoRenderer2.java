package com.github.teamfossilsarcheology.fossil.client.renderer.entity;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.client.renderer.entity.layers.HeadLayer;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix3f;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import com.mojang.math.Vector4f;
import it.unimi.dsi.fastutil.ints.IntIntPair;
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
import java.util.function.UnaryOperator;

public class SleepingGeoRenderer2<T extends Prehistoric> extends PrehistoricGeoRenderer<T> {
    private static final Map<GeoModel, Triple<List<GeoBone>, Float, Float>> MODEL_HEAD_CACHE = new Object2ObjectOpenHashMap<>();

    /**
     * @param model     the file model name (including extension)
     * @param animation the animation model name (including extension)
     */
    public SleepingGeoRenderer2(EntityRendererProvider.Context renderManager, String model, String animation, Function<ResourceLocation, RenderType> renderType) {
        super(renderManager, model, animation, renderType);
        addLayer(new HeadLayer<>(this, model));
    }

    private Triple<List<GeoBone>, Float, Float> computeStack(GeoModel model) {
        return MODEL_HEAD_CACHE.computeIfAbsent(model, location -> {
            MutableTriple<List<GeoBone>, Float, Float> triple = new MutableTriple<>(new ObjectArrayList<>(), 1f, 1f);
            for (GeoBone topLevelBone : model.topLevelBones) {
                if (findHead(topLevelBone, triple)) {
                    return triple;
                }
            }
            return null;
        });
    }

    private static final ResourceLocation LAYER3 = new ResourceLocation(FossilMod.MOD_ID, "textures/entity/tyrannosaurus/tyrannosaurus_male_sleeping.png");
    private static final Map<ResourceLocation, IntIntPair> TEXTURE_DIMENSIONS_CACHE = new Object2ObjectOpenHashMap<>();
    private ResourceLocation getSleepingTexture(T entity) {
        return LAYER3;
    }

    private static IntIntPair computeTextureSize(ResourceLocation texture) {
        return TEXTURE_DIMENSIONS_CACHE.computeIfAbsent(texture, RenderUtils::getTextureDimensions);
    }

    private boolean findHead(GeoBone bone, MutableTriple<List<GeoBone>, Float, Float> triple) {
        if (bone.name.equals("head") && bone.childCubes.size() == 1) {
            triple.getLeft().add(bone);
            GeoCube geoCube = bone.childCubes.get(0);
            float smallestU = 1;
            float smallestV = 1;
            for (GeoQuad quad : geoCube.quads) {
                for (GeoVertex vertex : quad.vertices) {
                    if (vertex.textureU < smallestU) smallestU = vertex.textureU;
                    if (vertex.textureV < smallestV) smallestV = vertex.textureV;
                }
            }
            IntIntPair original = computeTextureSize(animatable.textureLocation);
            IntIntPair sleep = computeTextureSize(getSleepingTexture(animatable));
            final float mulU = (float) original.firstInt() / sleep.firstInt();
            final float mulV = (float) original.secondInt() / sleep.secondInt();
            final float texU = mulU * smallestU;
            final float texV = mulV * smallestV;
            UnaryOperator<Float> mapU = aFloat -> aFloat * mulU - texU;
            UnaryOperator<Float> mapV = aFloat -> aFloat * mulV - texV;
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

    public void renderHead(GeoModel model, PoseStack poseStack, @Nullable VertexConsumer buffer, int packedLight, float texU, float texV) {
        // Render all top level bones
        Triple<List<GeoBone>, Float, Float> triple = computeStack(model);
        List<GeoBone> stack = triple.getLeft();
        if (!stack.isEmpty()) {
            renderRecursivelyHead(stack, stack.size() - 1, poseStack, buffer, packedLight, texU, texV, triple.getMiddle() * texU, triple.getRight() * texV);
        }
    }

    private void renderRecursivelyHead(List<GeoBone> stack, int index, PoseStack poseStack, VertexConsumer buffer, int packedLight, float texMulU, float texMulV, float texOffsetU, float texOffsetV) {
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
            //Head
            if (!bone.cubesAreHidden()) {
                for (GeoCube geoCube : bone.childCubes) {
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
            float texU = vertex.textureU * texMulU - texOffsetU;
            float texV = vertex.textureV * texMulV - texOffsetV;
            buffer.vertex(vector4f.x(), vector4f.y(), vector4f.z(), 1, 1, 1, 1, texU, texV, OverlayTexture.NO_OVERLAY, packedLight, normal.x(), normal.y(), normal.z());
        }

    }
}
