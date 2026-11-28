package com.github.teamfossilsarcheology.fossil.compat.rei;

import com.github.teamfossilsarcheology.fossil.block.ModBlocks;
import com.github.teamfossilsarcheology.fossil.client.gui.AnalyzerScreen;
import com.github.teamfossilsarcheology.fossil.client.gui.CultureVatScreen;
import com.github.teamfossilsarcheology.fossil.client.gui.SifterScreen;
import com.github.teamfossilsarcheology.fossil.client.gui.WorktableScreen;
import com.github.teamfossilsarcheology.fossil.item.ModTabs;
import com.github.teamfossilsarcheology.fossil.recipe.*;
import com.github.teamfossilsarcheology.fossil.tags.ModItemTags;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.client.registry.screen.ExclusionZones;
import me.shedaniel.rei.api.client.registry.screen.ScreenRegistry;
import me.shedaniel.rei.api.common.util.EntryStacks;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeManager;

import java.util.ArrayList;
import java.util.List;

public class FossilREIClientPlugin implements REIClientPlugin {

    @Override
    public void registerCategories(CategoryRegistry registry) {
        registry.add(new WorktableCategory());
        registry.addWorkstations(WorktableDisplay.ID, EntryStacks.of(ModBlocks.WORKTABLE.get()));
        registry.add(new CultureVatCategory());
        registry.addWorkstations(CultureVatDisplay.ID, EntryStacks.of(ModBlocks.CULTURE_VAT.get()));
        registry.add(new AnalyzerCategory());
        registry.addWorkstations(AnalyzerDisplay.ID, EntryStacks.of(ModBlocks.ANALYZER.get()));
        registry.add(new SifterCategory());
        registry.addWorkstations(SifterDisplay.ID, EntryStacks.of(ModBlocks.SIFTER.get()));
    }

    @Override
    public void registerScreens(ScreenRegistry registry) {
        registry.registerContainerClickArea(new Rectangle(80, 21, 23, 11), AnalyzerScreen.class, AnalyzerDisplay.ID);
        registry.registerContainerClickArea(new Rectangle(78, 22, 21, 9), CultureVatScreen.class, CultureVatDisplay.ID);
        registry.registerContainerClickArea(new Rectangle(75, 19, 26, 16), WorktableScreen.class, WorktableDisplay.ID);
        registry.registerContainerClickArea(new Rectangle(75, 33, 26, 26), SifterScreen.class, SifterDisplay.ID);
    }

    @Override
    public void registerExclusionZones(ExclusionZones zones) {
        zones.register(CreativeModeInventoryScreen.class, screen -> {
            if (screen.getSelectedTab() == ModTabs.FA_MOB_ITEM_TAB.getId() || screen.getSelectedTab() == ModTabs.FA_BLOCK_TAB.getId()) {
                int leftPos = (screen.width - 195) / 2;
                int topPos = (screen.height - 136) / 2;
                return List.of(new Rectangle(leftPos - 30, topPos, 30, 120), new Rectangle(leftPos + 200, topPos, 15, 120));
            }
            return new ArrayList<>();
        });
    }

    @Override
    public void registerDisplays(DisplayRegistry registry) {
        RecipeManager recipeManager = registry.getRecipeManager();
        registry.registerRecipeFiller(WorktableRecipe.class, ModRecipes.WORKTABLE_TYPE.get(), recipe -> new WorktableDisplay(recipe, recipeManager));
        registry.registerRecipeFiller(CultureVatRecipe.class, ModRecipes.CULTURE_VAT_TYPE.get(), recipe -> new CultureVatDisplay(recipe, recipeManager));
        registry.registerRecipeFiller(AnalyzerRecipe.class, ModRecipes.ANALYZER_TYPE.get(), AnalyzerDisplay::new);
        registry.registerRecipeFiller(SifterRecipe.class, ModRecipes.SIFTER_TYPE.get(), SifterDisplay::new);
        registry.registerFiller(AnalyzerTagRecipe.class, AnalyzerDisplay::new);

        registry.add(new AnalyzerTagRecipe.Builder(ModItemTags.SKULL_BONES)
                .addOutput(Items.BONE_MEAL, 25)
                .addOutput(Items.BONE, 30)
                .addOutput(ModItemTags.BONES_DNA, 45).build());
        registry.add(new AnalyzerTagRecipe.Builder(ModItemTags.UNIQUE_BONES)
                .addOutput(Items.BONE_MEAL, 25)
                .addOutput(Items.BONE, 30)
                .addOutput(ModItemTags.BONES_DNA, 45).build());
        registry.add(new AnalyzerTagRecipe.Builder(ModItemTags.UNCOOKED_MEAT)
                .addOutput(ModItemTags.MEAT_DNA, 100).build());
        registry.add(new AnalyzerTagRecipe.Builder(ModItemTags.DINO_EGGS)
                .addOutput(ModItemTags.DINO_DNA, 100).build());
        registry.add(new AnalyzerTagRecipe.Builder(ModItemTags.FISH_EGGS)
                .addOutput(ModItemTags.FISH_DNA, 100).build());
        registry.add(new AnalyzerTagRecipe.Builder(ModItemTags.EMBRYOS)
                .addOutput(ModItemTags.EMBRYO_DNA, 100).build());
    }
}
