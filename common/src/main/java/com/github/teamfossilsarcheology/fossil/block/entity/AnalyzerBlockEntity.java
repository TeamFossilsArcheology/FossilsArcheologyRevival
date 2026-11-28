package com.github.teamfossilsarcheology.fossil.block.entity;

import com.github.teamfossilsarcheology.fossil.inventory.AnalyzerMenu;
import com.github.teamfossilsarcheology.fossil.recipe.AnalyzerRecipe;
import com.github.teamfossilsarcheology.fossil.recipe.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class AnalyzerBlockEntity extends EnergyContainerBlockEntity {
    private static final int FIRST_OUTPUT_SLOT = 9;
    private static final int CONTAINER_SIZE = 13;
    private static final int[] SLOTS_FOR_UP = {0, 1, 2, 3, 4, 5, 6, 7, 8}; //Input
    private static final int[] SLOTS_FOR_DOWN = {9, 10, 11, 12}; //Output
    private int rawIndex = -1;

    public AnalyzerBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(ModBlockEntities.ANALYZER.get(), blockPos, blockState, CONTAINER_SIZE);
    }

    private boolean isAnalyzable(ItemStack itemStack) {
        return ModRecipes.getAnalyzerRecipeForItem(new SimpleContainer(itemStack), level) != null;
    }

    private AnalyzerRecipe getRecipe(ItemStack input) {
        return findRecipe(ModRecipes.ANALYZER_TYPE.get(), new SimpleContainer(input));
    }

    public int timeToSmelt(ItemStack input) {
        var recipe = getRecipe(input);
        return recipe != null ? recipe.getDuration() : AnalyzerMenu.DEFAULT_DURATION;
    }

    @Override
    protected int getProcessingTime() {
        return timeToSmelt(items.get(rawIndex));
    }

    @Override
    protected boolean canProcess(ItemStack fuel) {
        rawIndex = -1;
        for (int slot = 0; slot < FIRST_OUTPUT_SLOT; ++slot) {
            if (!items.get(slot).isEmpty() && getRecipe(items.get(slot)) != null) {
                rawIndex = slot;
                break;
            }
        }
        return rawIndex != -1 && hasAnyEmptySlot(FIRST_OUTPUT_SLOT, CONTAINER_SIZE);
    }

    @Override
    protected void createItem() {
        if (canProcess(ItemStack.EMPTY)) {
            ItemStack input = items.get(rawIndex);
            AnalyzerRecipe recipe = getRecipe(input);
            if (recipe == null) {
                return;
            }
            ItemStack output = recipe.assemble(this).copy();
            if (output.getCount() > 1) {
                output.setCount(1 + level.random.nextInt(output.getCount()));
            }
            if (!output.isEmpty() && insertIntoOutputs(output, FIRST_OUTPUT_SLOT, CONTAINER_SIZE)) {
                input.shrink(1);
            }
        }
    }

    @Override
    protected @NotNull Component getDefaultName() {
        return new TranslatableComponent("container.fossil.analyzer");
    }

    @Override
    protected @NotNull AbstractContainerMenu createMenu(int containerId, @NotNull Inventory inventory) {
        return new AnalyzerMenu(containerId, inventory, this, getDataAccess());
    }

    @Override
    public boolean canPlaceItem(int slot, @NotNull ItemStack stack) {
        return slot < FIRST_OUTPUT_SLOT && isAnalyzable(stack);
    }

    @Override
    public int @NotNull [] getSlotsForFace(@NotNull Direction side) {
        return side == Direction.DOWN ? SLOTS_FOR_DOWN : SLOTS_FOR_UP;
    }
}
