package com.github.teamfossilsarcheology.fossil.forge.tests;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.block.entity.AnalyzerBlockEntity;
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

/**
 * Run with /fossil batch_test analyzer
 */
@PrefixGameTestTemplate(value = false)
@GameTestHolder(FossilMod.MOD_ID)
public class AnalyzerTests extends MachineTests {
    private static final int[] INPUT_SLOT_IDS = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8};
    private static final int[] OUTPUT_SLOT_IDS = new int[]{9, 10, 11, 12};

    private static Item inputItem() {
        return Blocks.WHITE_WOOL.asItem();
    }

    /**
     * Tests that the input item gets added correctly and only gets removed at the end
     */
    @GameTest(batch = "analyzer", template = "analyzer", timeoutTicks = 20)
    public static void analyzerInput(GameTestHelper helper) {
        AnalyzerBlockEntity be = analyzer(helper);
        Item inputItem = inputItem();
        be.setItem(INPUT_SLOT_IDS[0], new ItemStack(inputItem));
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
    @GameTest(batch = "analyzer", template = "analyzer", timeoutTicks = 5)
    public static void analyzerData(GameTestHelper helper) {
        AnalyzerBlockEntity be = analyzer(helper);
        Item inputItem = inputItem();
        ContainerData dataAccess = be.getDataAccess();
        helper.runAtTickTime(0, () -> {
            if (dataAccess.get(COOKING_PROGRESS) != 0) {
                throw new GameTestAssertException("CookingProgress should be 0 but is " + dataAccess.get(COOKING_PROGRESS));
            }
            be.setItem(INPUT_SLOT_IDS[0], new ItemStack(inputItem));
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
    @GameTest(batch = "analyzer", template = "analyzer", timeoutTicks = 2000)
    public static void analyzerRecipes(GameTestHelper helper) {
        AnalyzerBlockEntity be = analyzer(helper);
        var list = helper.getLevel().getRecipeManager().getAllRecipesFor(ModRecipes.ANALYZER_TYPE.get());
        ContainerData dataAccess = be.getDataAccess();
        for (int i = 0; i < list.size(); i++) {
            var recipe = list.get(i);
            Item inputItem = recipe.getInput().getItems()[0].getItem();
            long startTick = i * 3L;
            helper.runAtTickTime(startTick, () -> be.setItem(INPUT_SLOT_IDS[0], new ItemStack(inputItem)));
            int smeltTime = be.timeToSmelt(new ItemStack(inputItem));
            helper.runAtTickTime(startTick + 1, () -> dataAccess.set(COOKING_PROGRESS, smeltTime - 1));
            helper.runAtTickTime(startTick + 2, () -> {
                if (recipe.getWeightedOutputs().values().stream().anyMatch(ItemStack::isEmpty)) {
                    FossilMod.LOGGER.warn("Analyzer recipe {} has air in its results. This could be an error", recipe.getId());
                } else if (recipe.getWeightedOutputs().values().stream().noneMatch(itemStack -> ItemStack.isSameItem(itemStack, be.getItem(OUTPUT_SLOT_IDS[0])))) {
                    throw new GameTestAssertException("Output does not contain any results from " + recipe.getId() + " but instead " + be.getItem(9));
                }
                be.setItem(9, ItemStack.EMPTY);
            });
        }
        helper.runAtTickTime(list.size() * 3L, helper::succeed);
    }

    /**
     * Tests that each face is mapped to the correct slot
     */
    @GameTest(batch = "analyzer", template = "analyzer", timeoutTicks = 5)
    public static void analyzerSlotsForFace(GameTestHelper helper) {
        AnalyzerBlockEntity be = analyzer(helper);
        check(Arrays.equals(be.getSlotsForFace(Direction.UP), INPUT_SLOT_IDS), "Top should only expose the input slot");
        check(Arrays.equals(be.getSlotsForFace(Direction.DOWN), OUTPUT_SLOT_IDS), "Bottom should only expose the output slots");
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            check(Arrays.equals(be.getSlotsForFace(direction), INPUT_SLOT_IDS), "Side " + direction + " should only expose the input slots");
        }
        helper.succeed();
    }

    @GameTest(batch = "analyzer", template = "analyzer", timeoutTicks = 5)
    public static void analyzerCanPlaceItem(GameTestHelper helper) {
        AnalyzerBlockEntity be = analyzer(helper);
        ItemStack any = new ItemStack(Items.BARRIER);
        ItemStack input = new ItemStack(inputItem());
        for (int outputSlotId : OUTPUT_SLOT_IDS) {
            check(!be.canPlaceItem(outputSlotId, input), "Output slot " + outputSlotId + " should reject all items");
        }
        for (int inputSlotId : INPUT_SLOT_IDS) {
            check(!be.canPlaceItem(inputSlotId, any), "Input slot " + inputSlotId + " should reject all items without a recipe");
            check(be.canPlaceItem(inputSlotId, input), "Input slot " + inputSlotId + " should accept all items with a recipe");
        }
        helper.succeed();
    }

    @GameTest(batch = "analyzer", template = "analyzer", timeoutTicks = 5)
    public static void analyzerCanPlaceItemThroughFace(GameTestHelper helper) {
        AnalyzerBlockEntity be = analyzer(helper);
        ItemStack any = new ItemStack(Items.BARRIER);
        ItemStack input = new ItemStack(inputItem());
        for (Direction direction : Direction.values()) {
            for (int outputSlotId : OUTPUT_SLOT_IDS) {
                check(!be.canPlaceItemThroughFace(outputSlotId, any, direction), "Output slot " + outputSlotId + " should not accept items from side: " + direction);
            }
            for (int inputSlotId : INPUT_SLOT_IDS) {
                check(be.canPlaceItemThroughFace(inputSlotId, input, direction), "Input slot " + inputSlotId + " should accept items from side: " + direction);
            }
        }
        helper.succeed();
    }

    @GameTest(batch = "analyzer", template = "analyzer", timeoutTicks = 5)
    public static void analyzerCanTakeItemThroughFace(GameTestHelper helper) {
        AnalyzerBlockEntity be = analyzer(helper);
        ItemStack any = new ItemStack(Items.BARRIER);
        for (int outputSlotId : OUTPUT_SLOT_IDS) {
            check(!be.canTakeItemThroughFace(outputSlotId, any, Direction.UP), "Should not be able to take from output slot from side: " + Direction.UP);
            check(be.canTakeItemThroughFace(outputSlotId, any, Direction.DOWN), "Should be able to take from output slot from side: " + Direction.DOWN);
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                check(be.canTakeItemThroughFace(outputSlotId, any, direction), "Should be able to take from output slot from side: " + direction);
            }
        }
        for (Direction direction : Direction.values()) {
            for (int inputSlotId : INPUT_SLOT_IDS) {
                check(!be.canTakeItemThroughFace(inputSlotId, any, direction), "Should not be able to take from input slot from side: " + direction);
            }
        }
        helper.succeed();
    }
}
