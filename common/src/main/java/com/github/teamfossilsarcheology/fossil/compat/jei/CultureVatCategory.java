package com.github.teamfossilsarcheology.fossil.compat.jei;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.block.ModBlocks;
import com.github.teamfossilsarcheology.fossil.client.gui.CultureVatScreen;
import com.github.teamfossilsarcheology.fossil.recipe.CultureVatRecipe;
import com.mojang.blaze3d.vertex.PoseStack;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.RecipeType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class CultureVatCategory extends WithFuelCategory<CultureVatRecipe> {
    private static final ResourceLocation TEXTURE = FossilMod.location("textures/gui/culture_vat.png");
    protected final IDrawableStatic staticFuel;
    protected final IDrawableAnimated animatedFuel;
    protected final IDrawableStatic staticProgress;
    protected final IDrawableAnimated animatedProgress;
    public CultureVatCategory(IGuiHelper guiHelper) {
        super(guiHelper, ModBlocks.CULTURE_VAT.get(), TEXTURE);
        staticFuel = guiHelper.createDrawable(TEXTURE, 176, 0, CultureVatScreen.FUEL_WIDTH, CultureVatScreen.FUEL_HEIGHT);
        animatedFuel = guiHelper.createAnimatedDrawable(staticFuel, 1000, IDrawableAnimated.StartDirection.TOP, true);
        staticProgress = guiHelper.createDrawable(TEXTURE, 176, CultureVatScreen.FUEL_HEIGHT, CultureVatScreen.PROGRESS_WIDTH, CultureVatScreen.PROGRESS_HEIGHT);
        animatedProgress = guiHelper.createAnimatedDrawable(staticProgress, 300, IDrawableAnimated.StartDirection.LEFT, false);
    }

    @Override
    public void draw(@NotNull CultureVatRecipe recipe, @NotNull IRecipeSlotsView recipeSlotsView, @NotNull PoseStack poseStack, double mouseX, double mouseY) {
        animatedFuel.draw(poseStack, 42, 21);
        animatedProgress.draw(poseStack, 38, 6);
        super.draw(recipe, recipeSlotsView, poseStack, mouseX, mouseY);
    }

    @Override
    public @NotNull Component getTitle() {
        return new TranslatableComponent("emi.category.fossil.culture_vat");
    }

    @Override
    public @NotNull RecipeType<CultureVatRecipe> getRecipeType() {
        return FossilJEIPlugin.CULTURE_VAT;
    }

    @Override
    public Class<? extends CultureVatRecipe> getRecipeClass() {
        return CultureVatRecipe.class;
    }
}
