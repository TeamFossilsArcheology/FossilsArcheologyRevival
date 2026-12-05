package com.github.teamfossilsarcheology.fossil.client.model;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.client.VariantRenderTypes;
import com.github.teamfossilsarcheology.fossil.compat.geckolib.EmptyAnimation;
import com.github.teamfossilsarcheology.fossil.entity.animation.ProceduralTurnAnimation;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricFlying;
import com.github.teamfossilsarcheology.fossil.entity.util.Util;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.Animation;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.molang.MolangParser;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;

import java.util.function.Function;

public class PrehistoricGeoModel<T extends Prehistoric> extends DefaultedEntityGeoModel<T> implements AdditiveAnimationModel {
    private final Function<ResourceLocation, RenderType> renderType;
    /**
     * @param assetName the asset files name (excluding extension)
     */
    public PrehistoricGeoModel(String assetName, Function<ResourceLocation, RenderType> renderType) {
        super(FossilMod.location(assetName), false);
        this.renderType = renderType;
    }

    @Override
    public void setCustomAnimations(T animatable, long instanceId, AnimationState<T> animationState) {
        final float partial = animationState.getPartialTick();
        MolangParser molangParser = MolangParser.INSTANCE;
        molangParser.setValue("rider_rot_x", () -> 0);
        molangParser.setValue("rider_rot_z", () -> 0);
        molangParser.setValue("head_delta_y", () -> 0);
        molangParser.setValue("tail_delta_y", () -> 0);
        molangParser.setValue("rotation_slowdown", () -> 1);
        if (animatable instanceof PrehistoricFlying flying && flying.getControllingPassenger() instanceof Player) {
            CoreGeoBone root = getAnimationProcessor().getBone("pitch_root");
            if (root != null) {
                //TODO: In 1.21.1 https://github.com/bernie-g/geckolib/blob/1.21.1/common/src/main/java/software/bernie/geckolib/loading/math/MolangQueries.java
                molangParser.setValue("rider_rot_x", () -> Mth.lerp(partial, flying.prevPitch, flying.currentPitch));
                molangParser.setValue("rider_rot_z", () -> Mth.lerp(partial, flying.prevYaw, flying.currentYaw));
            }
        }

        //ProceduralTurnAnimation handles y rotation of head, neck, tail and body bones. These are for the remaining bones and z/x axes in the rotation animation
        ProceduralTurnAnimation turnAnimation = animatable.proceduralTurnAnimation;
        float maxRotation = 45;
        float delta = -Util.clampedMap(turnAnimation.getHeadYRot(partial), maxRotation, 1);
        molangParser.setValue("head_delta_y", () -> delta);
        float deltaTail = -Util.clampedMap(turnAnimation.getTailYRot(1, partial), maxRotation, 1);
        molangParser.setValue("tail_delta_y", () -> deltaTail);
        molangParser.setValue("rotation_slowdown", () -> 1 - Math.abs(delta));
        super.setCustomAnimations(animatable, instanceId, animationState);
    }

    @Override
    public ResourceLocation getTextureResource(T object) {
        if (object.textureLocation == null) {
            //Fix for mods that call render on entities not placed in the world
            object.refreshTexturePath();
        }
        return object.textureLocation;
    }

    @Override
    public RenderType getRenderType(T animatable, ResourceLocation texture) {
        String variantId = animatable.getVariantId();
        if (!variantId.isBlank() && animatable.variants().containsKey(variantId)) {
            return VariantRenderTypes.resolve(animatable.variants().get(variantId), texture, renderType.apply(texture));
        }
        return renderType.apply(texture);
    }

    @Override
    public Animation getAnimation(T animatable, String name) {
        if (EmptyAnimation.NAME.equals(name)) {
            return EmptyAnimation.ANIMATION;
        }
        return super.getAnimation(animatable, name);
    }
}
