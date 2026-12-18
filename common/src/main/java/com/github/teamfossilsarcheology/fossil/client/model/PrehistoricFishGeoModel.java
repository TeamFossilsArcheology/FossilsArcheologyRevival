package com.github.teamfossilsarcheology.fossil.client.model;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.compat.geckolib.EmptyAnimation;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricFish;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.core.animation.Animation;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;

public class PrehistoricFishGeoModel<T extends PrehistoricFish> extends DefaultedEntityGeoModel<T> implements AdditiveAnimationModel {

    public PrehistoricFishGeoModel(String assetName) {
        super(FossilMod.location(assetName), false);
    }

    @Override
    public Animation getAnimation(T animatable, String name) {
        if (EmptyAnimation.NAME.equals(name)) {
            return EmptyAnimation.ANIMATION;
        }
        return super.getAnimation(animatable, name);
    }

    @Override
    public ResourceLocation getTextureResource(T object) {
        if (object.textureLocation == null) {
            object.refreshTexturePath();
        }
        return object.textureLocation;
    }
}
