package com.github.teamfossilsarcheology.fossil.client.renderer.entity;

import com.github.teamfossilsarcheology.fossil.entity.LaserPointEntity;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class LaserPointRenderer extends EntityRenderer<LaserPointEntity> {
    public LaserPointRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(LaserPointEntity entity) {
        // doesn't matter, but we need to return some texture
        return new ResourceLocation("minecraft", "textures/particle/glitter_0.png");
    }
}
