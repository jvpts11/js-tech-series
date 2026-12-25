/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.HardwareItems;
import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.blockentity.HbwInterfaceBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.crafting.CraftingPattern;
import dev.jstech.computers.crafting.CraftingWork;
import dev.jstech.computers.crafting.NetworkCraftOperation;
import dev.jstech.computers.crafting.ProcessingPattern;
import dev.jstech.computers.engine.CraftRequest;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.TestMachines;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.CraftingFixtures.Network;
import dev.jstech.tests.testkit.computers.CraftingRig;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static dev.jstech.tests.testkit.computers.CraftingFixtures.buildCraftingNetwork;
import static dev.jstech.tests.testkit.computers.CraftingFixtures.cobblePattern;
import static dev.jstech.tests.testkit.computers.CraftingFixtures.emptyGrid;
import static dev.jstech.tests.testkit.computers.CraftingFixtures.nuggetsToIngot;
import static dev.jstech.tests.testkit.computers.CraftingFixtures.placeCluster;
import static dev.jstech.tests.testkit.computers.CraftingFixtures.placeSecondCraftingComputer;
import static dev.jstech.tests.testkit.computers.CraftingFixtures.planksPattern;
import static dev.jstech.tests.testkit.computers.CraftingFixtures.storageKey;

/**
 * The work crafting is to a Crafting Computer (computers/docs/design/autocrafting.md): a recipe weighs as the parts of
 * its era do, whatever a computer works for shares its speed, and a supercomputer puts every Crafting Computer of the
 * network at an order, each on a branch of it, the recipe in one of them enough.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class CraftingWorkGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 4;
    private static final int WATCHED = 20;
    private static final BlockPos HUB = new BlockPos(2, 2, 3);
    private static final BlockPos SECOND = new BlockPos(4, 2, 1);
    /* Where the network's own Crafting Computer stands. */
    private static final BlockPos CRAFTER = new BlockPos(5, 2, 2);
    /* How long the kiln's recipe waits for something to move: less than the slow computer takes over an item. */
    private static final int PATIENCE = 40;

    private CraftingWorkGameTests() {
    }

    /** What a recipe weighs is by the era of what it makes, and by its ingredients' where that has none. */
    @GameTest(template = ARENA)
    public static void work_weighsARecipeByItsEra(final GameTestHelper helper) {
        final long vintage = CraftingWork.weightOf(HardwareEra.VINTAGE);
        final long standard = CraftingWork.weightOf(HardwareEra.STANDARD);
        final long exa = CraftingWork.weightOf(HardwareEra.EXA);
        helper.assertTrue(vintage < standard && standard < exa, "each era weighs more: " + vintage + ", " + standard
                + ", " + exa);
        final Item board = HardwareItems.MOTHERBOARD_ATX_STANDARD_LGA1150.get();
        helper.assertTrue(CraftingWork.weightOf(planksPattern(4)) == vintage, "planks weigh the least");
        helper.assertTrue(CraftingWork.weightOf(assembling(Items.IRON_INGOT, board)) == standard,
                "a Standard motherboard weighs as the Standard's parts, whatever it is made of");
        helper.assertTrue(CraftingWork.weightOf(assembling(board, Items.STONE)) == standard,
                "a thing of no era made of a Standard part weighs as that part");
        final List<ItemStack> grid = emptyGrid();
        grid.set(0, new ItemStack(ComputingModule.CRAFTING_CARD_T4.get()));
        helper.assertTrue(CraftingWork.weightOf(new CraftingPattern(grid, new ItemStack(Items.STONE)))
                == CraftingWork.weightOf(HardwareEra.ADVANCED), "at a bench as on a machine");
        helper.succeed();
    }

    /**
     * Two orders on one Crafting Computer get half its speed each, and together no more than one alone: with a
     * supercomputer each of them had the whole of it, so one computer did for any number of orders.
     */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void orders_shareTheSpeedOfTheComputerTheyAreOn(final GameTestHelper helper) {
        final Network net = buildCraftingNetwork(helper);
        final NetworkCraftOperation[] orders = new NetworkCraftOperation[2];
        final long[] before = new long[2];
        helper.startSequence()
                .thenExecuteAfter(SETTLE + 2, () -> {
                    net.seed(Items.IRON_NUGGET, 8_100);
                    // A graphics card's queue beside the processors', so both orders are worked at once.
                    net.mainframe().getInventory().setStackInSlot(MainframeBlockEntity.GPU_SLOTS_START,
                            new ItemStack(ComputingModule.GPU_HD_7970.get()));
                    net.cc().loadPattern(nuggetsToIngot());
                    placeCluster(helper, HUB, 1);
                })
                .thenWaitUntil(() -> helper.assertTrue(helper.getBlockEntity(HUB) instanceof HbwInterfaceBlockEntity hub
                        && hub.clusterOnline(), "the supercomputer is ready"))
                .thenExecuteAfter(SETTLE, () -> {
                    for (int i = 0; i < orders.length; i++) {
                        orders[i] = net.mainframe().submitNetworkCraft(storageKey(Items.IRON_INGOT), 450, false,
                                "test");
                        helper.assertTrue(orders[i] != null, "order " + i + " is taken");
                    }
                })
                .thenExecuteAfter(SETTLE, () -> {
                    for (int i = 0; i < orders.length; i++) {
                        helper.assertFalse(orders[i].isWaiting(), "order " + i + " is at work");
                        before[i] = orders[i].stepRunsDone(0);
                    }
                })
                .thenExecuteAfter(WATCHED, () -> {
                    final long first = orders[0].stepRunsDone(0) - before[0];
                    final long second = orders[1].stepRunsDone(0) - before[1];
                    final double alone = net.cc().craftingRate() * WATCHED / nuggetsToIngot().filledCells();
                    helper.assertTrue(first > 0 && Math.abs(first - second) <= 2, "both go on at the same pace: "
                            + first + " and " + second);
                    helper.assertTrue(first + second <= alone + 3, "together they make no more than the computer does: "
                            + (first + second) + " of " + alone);
                    orders[0].abandon();
                    orders[1].abandon();
                })
                .thenSucceed();
    }

    /** With a supercomputer, a Crafting Computer that does not hold the recipe works at the order all the same. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void supercomputer_putsComputersWithoutTheRecipeToWork(final GameTestHelper helper) {
        final Network net = buildCraftingNetwork(helper);
        final NetworkCraftOperation[] order = new NetworkCraftOperation[1];
        helper.startSequence()
                .thenExecuteAfter(SETTLE + 2, () -> {
                    net.seed(Items.OAK_LOG, 8_000);
                    net.cc().loadPattern(planksPattern(4));
                    placeSecondCraftingComputer(helper, SECOND);
                    placeCluster(helper, HUB, 1);
                })
                .thenWaitUntil(() -> helper.assertTrue(net.mainframe().craftingComputerPositions().size() >= 2
                        && helper.getBlockEntity(HUB) instanceof HbwInterfaceBlockEntity hub && hub.clusterOnline(),
                        "both computers and the supercomputer are ready"))
                .thenExecuteAfter(SETTLE, () -> order[0] = net.mainframe().submitNetworkCraft(
                        storageKey(Items.OAK_PLANKS), 24_000, false, "test"))
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(order[0].executorCount() == 2, "both computers are at it; "
                            + order[0].executorCount());
                    order[0].abandon();
                })
                .thenSucceed();
    }

    /** With a supercomputer, the branches of an order's tree are made at the same time, a computer on each. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void supercomputer_makesTheBranchesOfAnOrderAtOnce(final GameTestHelper helper) {
        final Network net = buildCraftingNetwork(helper);
        final NetworkCraftOperation[] order = new NetworkCraftOperation[1];
        helper.startSequence()
                .thenExecuteAfter(SETTLE + 2, () -> {
                    net.seed(Items.OAK_LOG, 1_000);
                    net.seed(Items.IRON_NUGGET, 5_400);
                    net.cc().loadPattern(planksPattern(4));
                    net.cc().loadPattern(nuggetsToIngot());
                    net.cc().loadPattern(shield());
                    placeSecondCraftingComputer(helper, SECOND);
                    placeCluster(helper, HUB, 1);
                })
                .thenWaitUntil(() -> helper.assertTrue(net.mainframe().craftingComputerPositions().size() >= 2
                        && helper.getBlockEntity(HUB) instanceof HbwInterfaceBlockEntity hub && hub.clusterOnline(),
                        "both computers and the supercomputer are ready"))
                .thenExecuteAfter(SETTLE, () -> {
                    order[0] = net.mainframe().submitNetworkCraft(storageKey(Items.SHIELD), 600, false, "test");
                    helper.assertTrue(order[0] != null, "the order is taken");
                })
                .thenWaitUntil(() -> {
                    final List<String> atWork = new ArrayList<>();
                    for (final OperationRecord.SubRow row : order[0].liveRecord().subs()) {
                        if (row.state() == OperationRecord.SubRow.SUB_STREAMING) {
                            atWork.add(row.toString());
                        }
                    }
                    helper.assertTrue(atWork.size() >= 2, "two branches or more are worked at once; " + atWork);
                })
                .thenExecute(() -> order[0].abandon())
                .thenSucceed();
    }

    /**
     * A Vintage computer too slow for one item a tick feeds its machine all the same, an item as often as it does the
     * work of one: counted in whole items a tick, it had none to give and its machine stood still for good.
     */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void slowComputer_feedsItsMachineAnItemAtATime(final GameTestHelper helper) {
        final Network net = buildCraftingNetwork(helper);
        helper.setBlock(CRAFTER, ComputingModule.VINTAGE_CRAFTING_COMPUTER.get());
        // A cable no newer than the computer is: a later era's does not plug into its back.
        helper.setBlock(CRAFTER.west(), Blocks.AIR);
        TestCables.lay(helper, CRAFTER.west(), ComputingModule.THIN_COAX_CABLE);
        TestWorldBuilder.forGameTest(helper).faceRearTowardCable(CRAFTER);
        if (!(helper.getBlockEntity(CRAFTER) instanceof CraftingComputerBlockEntity slow)) {
            throw new IllegalStateException("no crafting computer at " + CRAFTER);
        }
        slow.getHardware().setStackInSlot(CraftingComputerBlockEntity.MOTHERBOARD_SLOT,
                new ItemStack(HardwareItems.MOTHERBOARD_BABYAT_VINTAGE.get()));
        slow.getHardware().setStackInSlot(CraftingComputerBlockEntity.CPU_SLOT,
                new ItemStack(HardwareItems.CPU_INTEGRA_486SX.get()));
        slow.getHardware().setStackInSlot(CraftingComputerBlockEntity.RAM_SLOTS_START,
                new ItemStack(HardwareItems.RAM_SIMM_4.get()));
        slow.getHardware().setStackInSlot(CraftingComputerBlockEntity.PCIE_SLOTS_START,
                new ItemStack(ComputingModule.CRAFTING_CARD_ISA.get()));
        slow.getHardware().setStackInSlot(CraftingComputerBlockEntity.PSU_SLOT,
                new ItemStack(HardwareItems.PSU_300.get()));
        slow.togglePower();
        final CraftingRig rig = CraftingRig.direct(TestWorldBuilder.forGameTest(helper), slow, TestMachines.KILN.get());
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(slow.canCraft() && slow.networkUuid() != null,
                        "the Vintage computer is on, on the network"))
                .thenExecute(() -> {
                    helper.assertTrue(slow.craftingRate() < 1.0, "it does less than an item's work a tick: "
                            + slow.craftingRate());
                    net.seed(Items.COBBLESTONE, 4);
                    helper.assertTrue(rig.hold(cobblePattern(PATIENCE)), "its interface holds the kiln's recipe");
                })
                .thenExecuteAfter(SETTLE, () -> helper.assertTrue(net.mainframe().networkOperations().craft(
                        CraftRequest.of(storageKey(Items.STONE), 2, false, "test", null)) != null,
                        "the order is taken"))
                .thenWaitUntil(() -> helper.assertTrue(net.storage(helper).count(storageKey(Items.STONE)) >= 2,
                        "two stones come out of the kiln; "
                                + net.storage(helper).count(storageKey(Items.STONE))))
                .thenSucceed();
    }

    /* Six planks and an ingot, two branches of a tree that share nothing. */
    private static CraftingPattern shield() {
        final List<ItemStack> grid = emptyGrid();
        for (final int cell : new int[] {0, 2, 3, 4, 5, 7}) {
            grid.set(cell, new ItemStack(Items.OAK_PLANKS));
        }
        grid.set(1, new ItemStack(Items.IRON_INGOT));
        return new CraftingPattern(grid, new ItemStack(Items.SHIELD));
    }

    private static ProcessingPattern assembling(final Item from, final Item made) {
        return new ProcessingPattern(List.of(new ProcessingPattern.ProcessingInput(StorageKey.of(from), 1L)),
                List.of(new ProcessingPattern.ProcessingOutput(StorageKey.of(made), 1L,
                        ProcessingPattern.FULL_CHANCE)), ProcessingPattern.DEFAULT_TIMEOUT_TICKS);
    }
}
