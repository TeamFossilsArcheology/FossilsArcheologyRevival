package com.github.teamfossilsarcheology.fossil.client.renderer.entity;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.client.VariantRenderTypes;
import com.github.teamfossilsarcheology.fossil.client.model.QuaggaModel;
import com.github.teamfossilsarcheology.fossil.client.renderer.RendererFabricFix;
import com.github.teamfossilsarcheology.fossil.entity.Quagga;
import com.github.teamfossilsarcheology.fossil.entity.variant.Variant;
import net.minecraft.client.model.HorseModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.AbstractHorseRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class QuaggaRenderer extends AbstractHorseRenderer<Quagga, HorseModel<Quagga>> implements RendererFabricFix {
    private static final ResourceLocation TEXTURE = FossilMod.location("textures/entity/quagga/quagga_saddled.png");

    public QuaggaRenderer(EntityRendererProvider.Context context) {
        super(context, new QuaggaModel<>(context.bakeLayer(QuaggaModel.LAYER)), 1.1f);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(Quagga entity) {
        return entity.getActiveVariant().map(variant -> {
            String suffix = variant.hasBabyTexture() && entity.isBaby() ? "_baby" : "";
            return FossilMod.location("textures/entity/quagga/quagga_" + variant.textureName() + suffix + ".png");
        }).orElse(TEXTURE);
    }

    @Nullable
    @Override
    protected RenderType getRenderType(Quagga entity, boolean bodyVisible, boolean translucent, boolean glowing) {
        RenderType renderType = super.getRenderType(entity, bodyVisible, translucent, glowing);
        if (!bodyVisible) {
            return renderType;
        }
        Optional<Variant> variant = entity.getActiveVariant();
        if (variant.isPresent()) {
            return VariantRenderTypes.resolve(variant.get(), getTextureLocation(entity), renderType);
        }
        return renderType;
    }

    @Override
    public ResourceLocation _getTextureLocation(Entity entity) {
        return getTextureLocation((Quagga) entity);
    }
}
