package com.github.teamfossilsarcheology.fossil.client.model;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.entity.animation.ProceduralTurnAnimation;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricFlying;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricSwimming;
import com.github.teamfossilsarcheology.fossil.entity.util.Util;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.molang.MolangParser;
import software.bernie.geckolib3.core.processor.IBone;
import software.bernie.geckolib3.resource.GeckoLibCache;

public class PrehistoricGeoModel<T extends Prehistoric> extends PrehistoricAnimatableModel<T> {
    private final ResourceLocation modelLocation;
    private final ResourceLocation animationLocation;

    /**
     * @param modelName     the file model name (including extension)
     * @param animationName the animation model name (including extension)
     */
    public PrehistoricGeoModel(String modelName, String animationName) {
        this.modelLocation = FossilMod.location("geo/entity/" + modelName);
        this.animationLocation = FossilMod.location("animations/" + animationName);
    }

    @Override
    public void setCustomAnimations(T animatable, int instanceId, AnimationEvent animationEvent) {
        final float partial = animationEvent.getPartialTick();
        MolangParser molangParser = GeckoLibCache.getInstance().parser;
        molangParser.setValue("rider_rot_x", () -> 0);
        molangParser.setValue("rider_rot_z", () -> 0);
        molangParser.setValue("head_delta_y", () -> 0);
        molangParser.setValue("tail_delta_y", () -> 0);
        molangParser.setValue("rotation_slowdown", () -> 1);
        if (animatable instanceof PrehistoricSwimming && animatable.isInWater()) {
            IBone root = getAnimationProcessor().getBone("pitch_root");
            if (root != null) {
                molangParser.setValue("rider_rot_x", () -> -Mth.lerp(animationEvent.getPartialTick(), animatable.xRotO, animatable.getXRot()));
            }
        } else if (animatable instanceof PrehistoricFlying flying && flying.getControllingPassenger() instanceof Player) {
            IBone root = getAnimationProcessor().getBone("pitch_root");
            if (root != null) {
                //TODO: In 1.21.1 https://github.com/bernie-g/geckolib/blob/1.21.1/common/src/main/java/software/bernie/geckolib/loading/math/MolangQueries.java
                molangParser.setValue("rider_rot_x", () -> Mth.lerp(partial, flying.prevPitch, flying.currentPitch));
                molangParser.setValue("rider_rot_z", () -> Mth.lerp(partial, flying.prevYaw, flying.currentYaw));
            }
        }

        if (animatable.getControllingPassenger() instanceof Player) {
            //ProceduralTurnAnimation handles y rotation of head, neck, tail and body bones. These are for the remaining bones and z/x axes in the rotation animation
            ProceduralTurnAnimation turnAnimation = animatable.proceduralTurnAnimation;
            float maxRotation = 45;
            //TODO: Remove most stuff from the ride_rotation, rename the rotations and add new ones to the other mobs
            float delta = -Util.clampedMap(turnAnimation.getHeadYRot(partial), maxRotation, 1);
            molangParser.setValue("head_delta_y", () -> delta);
            float deltaTail = -Util.clampedMap(turnAnimation.getTailYRot(1, partial), maxRotation, 1);
            molangParser.setValue("tail_delta_y", () -> deltaTail);
            molangParser.setValue("rotation_slowdown", () -> 1 - Math.abs(delta));
        }
        super.setCustomAnimations(animatable, instanceId, animationEvent);
    }

    @Override
    public ResourceLocation getModelLocation(T object) {
        return modelLocation;
    }

    @Override
    public ResourceLocation getTextureLocation(T object) {
        if (object.textureLocation == null) {
            //Fix for mods that call render on entities not placed in the world
            object.refreshTexturePath();
        }
        return object.textureLocation;
    }

    @Override
    public ResourceLocation getAnimationFileLocation(T animatable) {
        return animationLocation;
    }
}
