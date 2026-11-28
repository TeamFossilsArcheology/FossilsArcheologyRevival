package com.github.teamfossilsarcheology.fossil.block.entity;

import com.github.teamfossilsarcheology.fossil.inventory.SifterMenu;
import com.github.teamfossilsarcheology.fossil.recipe.ModRecipes;
import com.github.teamfossilsarcheology.fossil.recipe.SifterRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class SifterBlockEntity extends MachineContainerBlockEntity {
    private static final int FIRST_OUTPUT_SLOT = 1;
    private static final int CONTAINER_SIZE = 6;
    private static final int[] SLOTS_FOR_UP = {SifterMenu.INPUT_SLOT_ID}; //Input
    private static final int[] SLOTS_FOR_DOWN = {1, 2, 3, 4, 5}; //Output

    public SifterBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(ModBlockEntities.SIFTER.get(), blockPos, blockState, CONTAINER_SIZE);
    }

    public static BlockEntity get(BlockPos pos, BlockState state) {
        return new SifterBlockEntity(pos, state);
    }

    private SifterRecipe getRecipe(ItemStack input) {
        return findRecipe(ModRecipes.SIFTER_TYPE.get(), new SimpleContainer(input));
    }

    public int timeToSmelt(ItemStack input) {
        var recipe = getRecipe(input);
        return recipe != null ? recipe.getDuration() : SifterMenu.DEFAULT_DURATION;
    }

    public boolean isSiftable(ItemStack stack) {
        return ModRecipes.getSifterRecipeForItem(new SimpleContainer(stack), level) != null;
    }

    @Override
    protected int getProcessingTime() {
        return timeToSmelt(items.get(SifterMenu.INPUT_SLOT_ID));
    }

    @Override
    protected boolean canProcess(ItemStack fuel) {
        ItemStack input = items.get(SifterMenu.INPUT_SLOT_ID);
        return !input.isEmpty() && getRecipe(input) != null && hasAnyEmptySlot(FIRST_OUTPUT_SLOT, CONTAINER_SIZE);
    }

    @Override
    protected void createItem() {
        if (canProcess(ItemStack.EMPTY)) {
            ItemStack input = items.get(SifterMenu.INPUT_SLOT_ID);
            SifterRecipe recipe = getRecipe(input);
            if (recipe == null) {
                return;
            }
            ItemStack result = recipe.assemble(this).copy();
            if (insertIntoOutputs(result, FIRST_OUTPUT_SLOT, CONTAINER_SIZE)) {
                input.shrink(1);
            }
        }
    }

    @Override
    protected @NotNull Component getDefaultName() {
        return new TranslatableComponent("container.fossil.sifter");
    }

    @Override
    protected @NotNull AbstractContainerMenu createMenu(int containerId, @NotNull Inventory inventory) {
        return new SifterMenu(containerId, inventory, this, getDataAccess());
    }

    @Override
    public boolean canPlaceItem(int slot, @NotNull ItemStack stack) {
        return slot == SifterMenu.INPUT_SLOT_ID && isSiftable(stack);
    }

    @Override
    public int @NotNull [] getSlotsForFace(@NotNull Direction side) {
        return side == Direction.DOWN ? SLOTS_FOR_DOWN : SLOTS_FOR_UP;
    }
}
