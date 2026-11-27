package com.github.teamfossilsarcheology.fossil.block.entity;

import com.github.teamfossilsarcheology.fossil.inventory.WorktableMenu;
import com.github.teamfossilsarcheology.fossil.recipe.ModRecipes;
import com.github.teamfossilsarcheology.fossil.recipe.WithFuelRecipe;
import com.github.teamfossilsarcheology.fossil.recipe.WorktableRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class WorktableBlockEntity extends MachineContainerBlockEntity {
    private static final int[] SLOTS_FOR_UP = {WorktableMenu.INPUT_SLOT_ID}; //Input
    private static final int[] SLOTS_FOR_SIDES = {WorktableMenu.INPUT_SLOT_ID, WorktableMenu.FUEL_SLOT_ID}; //Input, Fuel
    private static final int[] SLOTS_FOR_DOWN = {WorktableMenu.OUTPUT_SLOT_ID}; //Output

    public WorktableBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(ModBlockEntities.WORKTABLE.get(), blockPos, blockState, 3);
    }

    public static int getItemFuelTime(ItemStack stack) {
        return ModRecipes.getWorktableFuelValue(stack.getItem());
    }

    @Override
    protected int getFuelSlot() {
        return WorktableMenu.FUEL_SLOT_ID;
    }

    @Override
    protected int getFuelTime(ItemStack fuel) {
        return getItemFuelTime(fuel);
    }

    private ItemStack checkSmelt(ItemStack input, ItemStack fuel) {
        WorktableRecipe recipeWorktable = ModRecipes.getWorktableRecipeForItem(new WithFuelRecipe.ContainerWithAnyFuel(input, fuel), level);
        if (recipeWorktable != null) {
            return recipeWorktable.getResultItem();
        }
        return ItemStack.EMPTY;
    }

    @Override
    protected boolean canProcess(ItemStack fuelStack) {
        ItemStack input = items.get(WorktableMenu.INPUT_SLOT_ID);
        if (input.isEmpty()) {
            return false;
        }
        ItemStack result = checkSmelt(input, fuelStack);
        return !result.isEmpty() && canOutputAccept(items.get(WorktableMenu.OUTPUT_SLOT_ID), result);
    }

    @Override
    protected void createItem() {
        if (canProcess(fuel)) {
            ItemStack result = checkSmelt(items.get(WorktableMenu.INPUT_SLOT_ID), fuel);

            ItemStack input = items.get(WorktableMenu.INPUT_SLOT_ID);
            if (items.get(WorktableMenu.OUTPUT_SLOT_ID).isEmpty()) {
                items.set(WorktableMenu.OUTPUT_SLOT_ID, result.copy());
                EnchantmentHelper.setEnchantments(EnchantmentHelper.getEnchantments(input), items.get(WorktableMenu.OUTPUT_SLOT_ID));
            } else if (items.get(WorktableMenu.OUTPUT_SLOT_ID).getItem() == result.getItem()) {
                items.get(WorktableMenu.OUTPUT_SLOT_ID).grow(result.getCount());
            }

            if (input.getItem().hasCraftingRemainingItem()) {
                items.set(WorktableMenu.INPUT_SLOT_ID, new ItemStack(input.getItem().getCraftingRemainingItem()));
            } else {
                input.shrink(1);
            }

            if (input.getCount() <= 0) {
                items.set(WorktableMenu.INPUT_SLOT_ID, ItemStack.EMPTY);
            }
        }
    }

    public int timeToSmelt(ItemStack input, ItemStack fuel) {
        var recipe = ModRecipes.getWorktableRecipeForItem(new WithFuelRecipe.ContainerWithAnyFuel(input, fuel), level);
        return recipe != null ? recipe.getDuration() : WorktableMenu.DEFAULT_DURATION;
    }

    @Override
    protected int getProcessingTime() {
        return timeToSmelt(items.get(WorktableMenu.INPUT_SLOT_ID), fuel);
    }

    @Override
    protected void onItemReplaced(int slot) {
        if (slot == WorktableMenu.INPUT_SLOT_ID) {
            resetProgress();
        }
    }

    @Override
    protected @NotNull Component getDefaultName() {
        return new TranslatableComponent("container.fossil.worktable");
    }

    @Override
    protected @NotNull AbstractContainerMenu createMenu(int containerId, @NotNull Inventory inventory) {
        return new WorktableMenu(containerId, inventory, this, getDataAccess());
    }

    @Override
    public boolean canPlaceItem(int slot, @NotNull ItemStack stack) {
        if (slot == WorktableMenu.OUTPUT_SLOT_ID) {
            return false;
        }
        if (slot == WorktableMenu.FUEL_SLOT_ID) {
            return ModRecipes.isWorktableFuel(stack.getItem());
        }
        return ModRecipes.getWorktableRecipeForItem(new WithFuelRecipe.ContainerWithAnyFuel(true, stack), getLevel()) != null;
    }

    @Override
    public int @NotNull [] getSlotsForFace(@NotNull Direction side) {
        return side == Direction.DOWN ? SLOTS_FOR_DOWN : (side == Direction.UP ? SLOTS_FOR_UP : SLOTS_FOR_SIDES);
    }
}
