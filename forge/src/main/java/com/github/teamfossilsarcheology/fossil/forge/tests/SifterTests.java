package com.github.teamfossilsarcheology.fossil.forge.tests;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.block.entity.SifterBlockEntity;
import com.github.teamfossilsarcheology.fossil.inventory.SifterMenu;
import com.github.teamfossilsarcheology.fossil.recipe.ModRecipes;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.Arrays;

import static com.github.teamfossilsarcheology.fossil.block.entity.MachineContainerBlockEntity.COOKING_PROGRESS;

@PrefixGameTestTemplate(value = false)
@GameTestHolder(FossilMod.MOD_ID)
public class SifterTests extends MachineTests {
    private static final int[] OUTPUT_SLOT_IDS = new int[]{1, 2, 3, 4, 5};

    private static Item inputItem() {
        return Blocks.SAND.asItem();
    }

    /**
     * Tests that the input item gets added correctly and only gets removed at the end
     */
    @GameTest(batch = "sifter", template = "sifter", timeoutTicks = 20)
    public static void sifterInput(GameTestHelper helper) {
        SifterBlockEntity be = sifter(helper);
        Item inputItem = inputItem();
        be.setItem(SifterMenu.INPUT_SLOT_ID, new ItemStack(inputItem));
        helper.assertContainerContains(MACHINE_POS, inputItem);
        int smeltTime = be.timeToSmelt(new ItemStack(inputItem));
        helper.runAtTickTime(1, () -> {
            be.getDataAccess().set(COOKING_PROGRESS, smeltTime - 1);
            helper.assertContainerContains(MACHINE_POS, inputItem);
        });
        helper.runAtTickTime(2, () -> helper.succeedIf(() -> assertContainerDoesNotContain(helper, MACHINE_POS, inputItem)));
    }

    /**
     * Tests if the correct container data is set
     */
    @GameTest(batch = "sifter", template = "sifter", timeoutTicks = 5)
    public static void sifterData(GameTestHelper helper) {
        SifterBlockEntity be = sifter(helper);
        Item inputItem = inputItem();
        ContainerData dataAccess = be.getDataAccess();
        helper.runAtTickTime(0, () -> {
            if (dataAccess.get(COOKING_PROGRESS) != 0) {
                throw new GameTestAssertException("CookingProgress should be 0 but is " + dataAccess.get(COOKING_PROGRESS));
            }
            be.setItem(SifterMenu.INPUT_SLOT_ID, new ItemStack(inputItem));
        });
        helper.runAtTickTime(1, () -> {
            if (dataAccess.get(COOKING_PROGRESS) != 1) {
                throw new GameTestAssertException("CookingProgress should be 1 but is " + dataAccess.get(COOKING_PROGRESS));
            }
        });
        helper.runAtTickTime(2, helper::succeed);
    }

    /**
     * Tests that all recipes return the correct output
     */
    @GameTest(batch = "sifter", template = "sifter", timeoutTicks = 2000)
    public static void sifterRecipes(GameTestHelper helper) {
        SifterBlockEntity be = sifter(helper);
        var list = helper.getLevel().getRecipeManager().getAllRecipesFor(ModRecipes.SIFTER_TYPE.get());
        ContainerData dataAccess = be.getDataAccess();
        for (int i = 0; i < list.size(); i++) {
            var recipe = list.get(i);
            Item inputItem = recipe.getInput().getItems()[0].getItem();
            long startTick = i * 3L;
            int smeltTime = be.timeToSmelt(new ItemStack(inputItem));
            helper.runAtTickTime(startTick, () -> be.setItem(SifterMenu.INPUT_SLOT_ID, new ItemStack(inputItem)));
            helper.runAtTickTime(startTick + 1, () -> dataAccess.set(COOKING_PROGRESS, smeltTime - 1));
            helper.runAtTickTime(startTick + 2, () -> {
                if (recipe.getWeightedOutputs().values().stream().anyMatch(ItemStack::isEmpty)) {
                    FossilMod.LOGGER.warn("Sifter recipe {} has air in its results. This could be an error", recipe.getId());
                } else if (recipe.getWeightedOutputs().values().stream().noneMatch(itemStack -> ItemStack.isSameItem(itemStack, be.getItem(1)))) {
                    throw new GameTestAssertException("Output does not contain any results from " + recipe.getId() + " but instead " + be.getItem(1));
                }
                be.setItem(1, ItemStack.EMPTY);
            });
        }
        helper.runAtTickTime(list.size() * 3L, helper::succeed);
    }

    /**
     * Tests that each face is mapped to the correct slot
     */
    @GameTest(batch = "sifter", template = "sifter", timeoutTicks = 5)
    public static void sifterSlotsForFace(GameTestHelper helper) {
        SifterBlockEntity be = sifter(helper);
        check(Arrays.equals(be.getSlotsForFace(Direction.UP), new int[]{SifterMenu.INPUT_SLOT_ID}), "Top should only expose the input slot");
        check(Arrays.equals(be.getSlotsForFace(Direction.DOWN), OUTPUT_SLOT_IDS), "Bottom should only expose the output slots");
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            check(Arrays.equals(be.getSlotsForFace(direction), new int[]{SifterMenu.INPUT_SLOT_ID}), "Side " + direction + " should only expose the input slots");
        }
        helper.succeed();
    }

    @GameTest(batch = "sifter", template = "sifter", timeoutTicks = 5)
    public static void sifterCanPlaceItem(GameTestHelper helper) {
        SifterBlockEntity be = sifter(helper);
        ItemStack any = new ItemStack(Items.BARRIER);
        ItemStack input = new ItemStack(inputItem());
        for (int outputSlotId : OUTPUT_SLOT_IDS) {
            check(!be.canPlaceItem(outputSlotId, input), "Output slot " + outputSlotId + " should reject all items");
        }
        check(!be.canPlaceItem(SifterMenu.INPUT_SLOT_ID, any), "Input slot should reject all items without a recipe");

        check(be.canPlaceItem(SifterMenu.INPUT_SLOT_ID, input), "Input slot should accept all items with a recipe");
        helper.succeed();
    }

    @GameTest(batch = "sifter", template = "sifter", timeoutTicks = 5)
    public static void sifterCanPlaceItemThroughFace(GameTestHelper helper) {
        SifterBlockEntity be = sifter(helper);
        ItemStack any = new ItemStack(Items.BARRIER);
        ItemStack input = new ItemStack(inputItem());
        for (Direction direction : Direction.values()) {
            for (int outputSlotId : OUTPUT_SLOT_IDS) {
                check(!be.canPlaceItemThroughFace(outputSlotId, any, direction), "Output slot " + outputSlotId + " should not accept items from side: " + direction);
            }
            check(be.canPlaceItemThroughFace(SifterMenu.INPUT_SLOT_ID, input, direction), "Input slot should accept items from side: " + direction);
        }
        helper.succeed();
    }

    @GameTest(batch = "sifter", template = "sifter", timeoutTicks = 5)
    public static void sifterCanTakeItemThroughFace(GameTestHelper helper) {
        SifterBlockEntity be = sifter(helper);
        ItemStack any = new ItemStack(Items.BARRIER);
        for (int outputSlotId : OUTPUT_SLOT_IDS) {
            check(!be.canTakeItemThroughFace(outputSlotId, any, Direction.UP), "Should not be able to take from output slot from side: " + Direction.UP);
            check(be.canTakeItemThroughFace(outputSlotId, any, Direction.DOWN), "Should be able to take from output slot from side: " + Direction.DOWN);
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                check(be.canTakeItemThroughFace(outputSlotId, any, direction), "Should be able to take from output slot from side: " + direction);
            }
        }
        for (Direction direction : Direction.values()) {
            check(!be.canTakeItemThroughFace(SifterMenu.INPUT_SLOT_ID, any, direction), "Should not be able to take from input slot from side: " + direction);
        }
        helper.succeed();
    }
}
