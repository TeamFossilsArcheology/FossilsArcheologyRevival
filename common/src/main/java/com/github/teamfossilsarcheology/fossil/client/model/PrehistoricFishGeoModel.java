package com.github.teamfossilsarcheology.fossil.client.model;

import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricFish;
import net.minecraft.resources.ResourceLocation;

public class PrehistoricFishGeoModel<T extends PrehistoricFish> extends PrehistoricAnimatableModel<T> {
    private final ResourceLocation modelLocation;
    private final ResourceLocation animationLocation;

    public PrehistoricFishGeoModel(ResourceLocation modelLocation, ResourceLocation animationLocation) {
        this.modelLocation = modelLocation;
        this.animationLocation = animationLocation;
    }

    @Override
    public ResourceLocation getModelLocation(T object) {
        return modelLocation;
    }

    @Override
    public ResourceLocation getTextureLocation(T object) {
        if (object.textureLocation == null) {
            object.refreshTexturePath();
        }
        return object.textureLocation;
    }

    @Override
    public ResourceLocation getAnimationFileLocation(T animatable) {
        return animationLocation;
    }
}