/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.block.ServerRackBlock;
import dev.jstech.computers.block.ServerRackStructure;
import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.crafting.CraftPlanner;
import dev.jstech.computers.crafting.NetworkCraftOperation;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.CraftFiles;
import dev.jstech.tests.testkit.computers.CraftingFixtures.Network;
import dev.jstech.tests.testkit.computers.EraKit;
import dev.jstech.tests.testkit.computers.EraNetwork;
import dev.jstech.tests.testkit.computers.ServerStacks;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static dev.jstech.tests.testkit.computers.CraftingFixtures.buildCraftingNetwork;
import static dev.jstech.tests.testkit.computers.CraftingFixtures.planksPattern;
import static dev.jstech.tests.testkit.computers.CraftingFixtures.sticksPattern;
import static dev.jstech.tests.testkit.computers.CraftingFixtures.storageKey;

/**
 * GameTests for bench crafts over a real network: a single pattern end to end, recursion with surplus,
 * partial scale-down, ingredients drawn across servers, and a request with no pattern.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class BenchCraftGameTests {

    private static final String ARENA = "empty";
    /** Room for an era's whole network. */
    private static final String BENCH = "bench";
    private static final int SETTLE = 4;

    private BenchCraftGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void craft_executesSinglePatternEndToEnd(final GameTestHelper helper) {
        final Network net = buildCraftingNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE + 2, () -> {
                    net.seed(Items.OAK_LOG, 2);
                    net.cc().loadPattern(planksPattern(4));
                })
                .thenExecuteAfter(SETTLE + 2, () -> helper.assertTrue(net.mainframe().submitNetworkCraft(
                        storageKey(Items.OAK_PLANKS), 8, false, "test") != null, "a feasible CRAFT is accepted"))
                .thenExecuteAfter(40, () -> {
                    final NetworkStorage storage = net.storage(helper);
                    helper.assertTrue(storage.count(Items.OAK_PLANKS) == 8,
                            "the network holds the 8 crafted planks; got " + storage.count(Items.OAK_PLANKS));
                    helper.assertTrue(storage.count(Items.OAK_LOG) == 0,
                            "both logs are consumed; got " + storage.count(Items.OAK_LOG));
                    helper.assertFalse(net.cc().craftBusy(), "the computer frees up after the craft");
                })
                .thenSucceed();
    }

    /**
     * A craft planned on stock that is gone by the time it reserves it, other orders planned at the same time having
     * used it, has its network make what it lacks straight into its own pool and makes all it was asked for. Before,
     * it waited on what was gone until it timed out, and every order planned at once on the same stock with it.
     */
    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void craft_makesWhatWasGoneFromStockSinceItWasPlanned(final GameTestHelper helper) {
        final Network net = buildCraftingNetwork(helper);
        final AtomicReference<NetworkCraftOperation> craft = new AtomicReference<>();
        helper.startSequence()
                .thenExecuteAfter(SETTLE + 2, () -> {
                    net.seed(Items.OAK_LOG, 1);
                    net.cc().loadPattern(planksPattern(4));
                    net.cc().loadPattern(sticksPattern());
                })
                .thenExecuteAfter(SETTLE + 2, () -> {
                    // Planned while the network held 2 planks, which another order has used since.
                    final CraftPlanner.Plan plan = CraftPlanner.plan(storageKey(Items.STICK), 4,
                            List.of(sticksPattern()), Map.of(storageKey(Items.OAK_PLANKS), 2L));
                    helper.assertTrue(plan.feasible() && plan.steps().size() == 1, "planned on 2 planks in stock");
                    craft.set(net.mainframe().submitPlannedCraft(storageKey(Items.STICK), 4, plan, "test", null));
                })
                .thenWaitUntil(() -> helper.assertTrue(craft.get().isDone(), "the craft settles"))
                .thenExecute(() -> {
                    final NetworkStorage storage = net.storage(helper);
                    helper.assertTrue(craft.get().toRecord().status() == OperationRecord.STATUS_COMPLETED,
                            "it completed; " + craft.get().toRecord().cause());
                    helper.assertTrue(storage.count(Items.STICK) == 4,
                            "the 4 sticks; got " + storage.count(Items.STICK));
                    helper.assertTrue(storage.count(Items.OAK_LOG) == 0, "the log became the planks it lacked");
                    helper.assertTrue(storage.count(Items.OAK_PLANKS) == 2,
                            "the 2 planks over are back; got " + storage.count(Items.OAK_PLANKS));
                })
                .thenSucceed();
    }

    /**
     * A craft planned on stock that is gone, which nothing on its network makes, waits for it as ever rather than
     * failing at once, and makes all it was asked for once it is back: a tool lent to a machine comes back, and a
     * thing only a federated network makes comes from there.
     */
    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void craft_waitsForWhatIsGoneThatNothingHereMakes(final GameTestHelper helper) {
        final Network net = buildCraftingNetwork(helper);
        final AtomicReference<NetworkCraftOperation> craft = new AtomicReference<>();
        helper.startSequence()
                .thenExecuteAfter(SETTLE + 2, () -> net.cc().loadPattern(sticksPattern()))
                .thenExecuteAfter(SETTLE + 2, () -> {
                    final CraftPlanner.Plan plan = CraftPlanner.plan(storageKey(Items.STICK), 4,
                            List.of(sticksPattern()), Map.of(storageKey(Items.OAK_PLANKS), 2L));
                    craft.set(net.mainframe().submitPlannedCraft(storageKey(Items.STICK), 4, plan, "test", null));
                })
                .thenExecuteAfter(40, () -> {
                    helper.assertFalse(craft.get().isDone(), "it waits for the planks; "
                            + craft.get().toRecord().cause());
                    net.seed(Items.OAK_PLANKS, 2);
                })
                .thenWaitUntil(() -> helper.assertTrue(craft.get().isDone(), "it settles once they are back"))
                .thenExecute(() -> helper.assertTrue(
                        craft.get().toRecord().status() == OperationRecord.STATUS_COMPLETED
                                && net.storage(helper).count(Items.STICK) == 4,
                        "and makes the 4 sticks; " + net.storage(helper).count(Items.STICK)))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void craft_recursesAndReturnsSurplus(final GameTestHelper helper) {
        final Network net = buildCraftingNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE + 2, () -> {
                    net.seed(Items.OAK_LOG, 2);
                    net.cc().loadPattern(planksPattern(4));
                    net.cc().loadPattern(sticksPattern());
                })
                .thenExecuteAfter(SETTLE + 2, () -> helper.assertTrue(net.mainframe().submitNetworkCraft(
                        storageKey(Items.STICK), 4, false, "test") != null, "the recursive CRAFT is accepted"))
                .thenExecuteAfter(40, () -> {
                    final NetworkStorage storage = net.storage(helper);
                    helper.assertTrue(storage.count(Items.STICK) == 4,
                            "the network holds the 4 crafted sticks; got " + storage.count(Items.STICK));
                    helper.assertTrue(storage.count(Items.OAK_LOG) == 1,
                            "only one log is needed; got " + storage.count(Items.OAK_LOG));
                    helper.assertTrue(storage.count(Items.OAK_PLANKS) == 2,
                            "the 2 surplus planks return to storage; got " + storage.count(Items.OAK_PLANKS));
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void craft_partialScalesDownAndReportsIt(final GameTestHelper helper) {
        final Network net = buildCraftingNetwork(helper);
        final AtomicReference<NetworkCraftOperation> opHolder = new AtomicReference<>();
        helper.startSequence()
                .thenExecuteAfter(SETTLE + 2, () -> {
                    net.seed(Items.OAK_LOG, 1);
                    net.cc().loadPattern(planksPattern(4));
                })
                .thenExecuteAfter(SETTLE + 2, () -> {
                    helper.assertTrue(net.mainframe().submitNetworkCraft(
                                    storageKey(Items.OAK_PLANKS), 16, false, "test") == null,
                            "an infeasible strict CRAFT is rejected");
                    opHolder.set(net.mainframe().submitNetworkCraft(storageKey(Items.OAK_PLANKS), 16, true, "test"));
                    helper.assertTrue(opHolder.get() != null, "the partial CRAFT is accepted");
                })
                .thenExecuteAfter(40, () -> {
                    final NetworkCraftOperation op = opHolder.get();
                    helper.assertTrue(op.isDone(), "the partial CRAFT settles");
                    helper.assertTrue(op.craftStatus() == OperationRecord.STATUS_PARTIAL,
                            "a scaled-down craft settles as COMPLETED_PARTIAL");
                    helper.assertTrue(op.delivered() == 4, "one log yields 4 planks; got " + op.delivered());
                    helper.assertTrue(net.storage(helper).count(Items.OAK_PLANKS) == 4, "the 4 planks are stored");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void craft_drawsIngredientsAcrossTwoServersAndReleasesLocks(final GameTestHelper helper) {
        final Network net = buildCraftingNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE + 2, () -> {
                    TestWorldBuilder.mountDefaultServer(net.rack(), 1);
                    net.cc().loadPattern(planksPattern(4));
                })
                .thenExecuteAfter(SETTLE + 2, () -> {
                    /*
                     * One log on each server, so an 8-plank craft (2 logs) must draw from both, the case
                     * where the lock-order server and the drained server once diverged and left reservations.
                     */
                    net.rack().getServerStorage(0).insert(Items.OAK_LOG, 1);
                    net.rack().getServerStorage(1).insert(Items.OAK_LOG, 1);
                })
                .thenExecuteAfter(SETTLE + 2, () -> helper.assertTrue(
                        net.mainframe().submitNetworkCraft(storageKey(Items.OAK_PLANKS), 8, false, "test") != null,
                        "the two-server craft is accepted"))
                .thenExecuteAfter(40, () -> {
                    final NetworkStorage storage = net.storage(helper);
                    helper.assertTrue(storage.count(Items.OAK_PLANKS) == 8,
                            "8 planks crafted from logs on two servers; got " + storage.count(Items.OAK_PLANKS));
                    helper.assertTrue(storage.count(Items.OAK_LOG) == 0,
                            "both logs are consumed; got " + storage.count(Items.OAK_LOG));
                    helper.assertTrue(net.mainframe().networkIndex().activeLockCount() == 0,
                            "the craft releases every ingredient reservation");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void craft_withoutPatternIsRejected(final GameTestHelper helper) {
        final Network net = buildCraftingNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE + 2, () -> helper.assertTrue(
                        net.mainframe().submitNetworkCraft(storageKey(Items.PISTON), 1, true, "test") == null,
                        "no pattern on the network produces pistons"))
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void serverRack_faceReflectsInstalledServers(final GameTestHelper helper) {
        final BlockPos rack = new BlockPos(2, 2, 2);
        final Direction facing = Direction.NORTH;
        helper.setBlock(rack, ComputingModule.SERVER_RACK.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, facing));
        ((ServerRackBlock) ComputingModule.SERVER_RACK.get()).setPlacedBy(helper.getLevel(),
                helper.absolutePos(rack), helper.getBlockState(rack), null, ItemStack.EMPTY);
        if (!(helper.getBlockEntity(rack) instanceof ServerRackBlockEntity rackBe)) {
            throw new IllegalStateException("no server rack at " + rack);
        }
        final BlockPos second = new BlockPos(ServerRackStructure.bayBlockPos(rack, facing, 1, 0));
        final BlockPos upper = new BlockPos(ServerRackStructure.bayBlockPos(rack, facing, 0, 1));
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    /*
                     * Each visual bay block covers two rack-unit rows (bay b = rows 2b and 2b+1),
                     * so servers in U0, U2 and U4 light the origin, second column and upper bay.
                     */
                    rackBe.getServers().setStackInSlot(0, ServerStacks.defaultServer());
                    rackBe.getServers().setStackInSlot(2, ServerStacks.defaultServer());
                    rackBe.getServers().setStackInSlot(4, ServerStacks.defaultServer());
                })
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(helper.getBlockState(rack).getValue(ServerRackBlock.BAYS) == 3,
                            "the origin bay lights up for its server");
                    helper.assertTrue(helper.getBlockState(second).getValue(ServerRackBlock.BAYS) == 3,
                            "the second column lights up for its server");
                    helper.assertTrue(helper.getBlockState(upper).getValue(ServerRackBlock.BAYS) == 3,
                            "the upper bay lights up for its server");
                    rackBe.getServers().setStackInSlot(2, ItemStack.EMPTY);
                })
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(helper.getBlockState(second).getValue(ServerRackBlock.BAYS) == 0,
                            "pulling a Server empties its bay on the face");
                    helper.assertTrue(helper.getBlockState(rack).getValue(ServerRackBlock.BAYS) == 3,
                            "the origin bay keeps its own server");
                })
                .thenSucceed();
    }

    /**
     * A Vintage Crafting Computer with its ISA card does less bench work a tick than one run of planks costs, and still
     * makes every plank asked for, over as many ticks as the work takes.
     */
    @GameTest(template = BENCH, timeoutTicks = 1_200)
    public static void craft_aComputerSlowerThanARunATickStillMakesEveryRun(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final EraNetwork network = EraNetwork.lay(world, EraKit.VINTAGE);
        final CraftingComputerBlockEntity crafter = EraNetwork.craftingComputer(world, EraKit.VINTAGE);
        crafter.loadPattern(CraftFiles.oakPlanks());
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(crafter.canCraft() && network.mainframe().networkUuid() != null
                        && network.mainframe().craftingComputerPositions().size() == 1, "the Crafting Computer is up"))
                .thenExecute(() -> {
                    helper.assertTrue(crafter.craftingRate() > 0.0 && crafter.craftingRate() < 1.0,
                            "the Vintage computer does less than a run of planks a tick: " + crafter.craftingRate());
                    storageOf(helper, network).insert(StorageKey.of(Items.OAK_LOG), 2);
                })
                .thenExecuteAfter(SETTLE + 2, () -> helper.assertTrue(network.mainframe().submitNetworkCraft(
                        storageKey(Items.OAK_PLANKS), 8, false, "test") != null, "the CRAFT is accepted"))
                .thenWaitUntil(() -> helper.assertTrue(storageOf(helper, network)
                        .count(StorageKey.of(Items.OAK_PLANKS)) == 8, "the 8 planks to be made; there are "
                        + storageOf(helper, network).count(StorageKey.of(Items.OAK_PLANKS))))
                .thenSucceed();
    }

    private static NetworkStorage storageOf(final GameTestHelper helper, final EraNetwork network) {
        return NetworkStorage.of(helper.getLevel(), network.mainframe().networkUuid());
    }
}
