/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import static dev.jstech.tests.testkit.computers.WanFixtures.FAR_PORT;
import static dev.jstech.tests.testkit.computers.WanFixtures.farCraftingComputer;
import static dev.jstech.tests.testkit.computers.WanFixtures.farGateway;
import static dev.jstech.tests.testkit.computers.WanFixtures.farMainframe;
import static dev.jstech.tests.testkit.computers.WanFixtures.farRack;
import static dev.jstech.tests.testkit.computers.WanFixtures.line;
import static dev.jstech.tests.testkit.computers.WanFixtures.middleOfLine;
import static dev.jstech.tests.testkit.computers.WanFixtures.nearGateway;
import static dev.jstech.tests.testkit.computers.WanFixtures.nearMainframe;

import dev.jstech.computers.block.part.CraftingInterfacePart;
import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.crafting.CraftingFloor;
import dev.jstech.computers.crafting.NetworkRecipe;
import dev.jstech.computers.crafting.ProcessingPattern;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.blockentity.WanGatewayBlockEntity;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.NetworkInsertOperation;
import dev.jstech.computers.operation.payload.NetworkItemEntry;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.operation.payload.crafting.CraftingPayloads;
import dev.jstech.computers.operation.payload.wan.FederationPayloads;
import dev.jstech.computers.operation.payload.wan.FederationStatePayload;
import dev.jstech.computers.storage.IDataSink;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.wan.FederatedOperation;
import dev.jstech.computers.wan.FederatedSupply;
import dev.jstech.computers.wan.FederationPath;
import dev.jstech.computers.wan.PortSettings;
import dev.jstech.computers.wan.WanFederation;
import dev.jstech.computers.wan.WanRight;
import dev.jstech.computers.wan.WanTexts;
import dev.jstech.core.jstechseries.operation.OperationFailure;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.jstechseries.operation.OperationStatus;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.TestMachines;
import dev.jstech.tests.testkit.computers.CraftFiles;
import dev.jstech.tests.testkit.computers.CraftingRig;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.jetbrains.annotations.Nullable;

/**
 * What a network's orders and writes do with the networks it is federated with (computers/docs/design/network.md):
 * an order fills what it lacks from a far network's stock, or has it made there, only where a port lets it; a network
 * with no room keeps what comes in on a network that lets it; and the Federated tab shows every network together.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class FederatedOrdersGameTests {

    private static final String ARENA = "empty";
    /* Room past the far Mainframe for a Crafting Computer of its own. */
    private static final String WAN_ARENA = "wan";
    private static final StorageKey COBBLE = StorageKey.of(Items.COBBLESTONE);
    private static final StorageKey LOG = StorageKey.of(Items.OAK_LOG);
    private static final StorageKey PLANKS = StorageKey.of(Items.OAK_PLANKS);
    private static final StorageKey IRON = StorageKey.of(Items.IRON_INGOT);
    private static final StorageKey GOLD = StorageKey.of(Items.GOLD_INGOT);

    private FederatedOrdersGameTests() {
    }

    /** An Operation run across a federation line reads as the item it moves, as the network's own Operations do. */
    @GameTest(template = ARENA)
    public static void federatedRecord_isNamedByTheItemItMoves(final GameTestHelper helper) {
        final OperationRecord record = new OperationRecord(UUID.randomUUID(), OperationRecord.TYPE_SELECT, GOLD, 8L,
                8L, OperationRecord.STATUS_COMPLETED, OperationPriority.DEFAULT, List.of(), List.of(), 0L, 0L,
                OperationFailure.NONE, FederatedOperation.KIND, "net2_wan_gateway", "");
        final String named = record.name().getString();
        helper.assertTrue(named.equals(GOLD.displayName().getString()), "it is named by its item; got " + named);
        helper.succeed();
    }

    /** A fill for an order takes from the far network's stock under the right to fill its orders, as a FETCH. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void fill_takesForAnOrderWhereThePortLetsIt(final GameTestHelper helper) {
        final MainframeBlockEntity near = nearMainframe(helper);
        nearGateway(helper);
        final MainframeBlockEntity far = farMainframe(helper);
        final WanGatewayBlockEntity farGateway = farGateway(helper);
        farGateway.setPortSettings(FAR_PORT, farGateway.portSettings(FAR_PORT).with(WanRight.FILL, true));
        final ServerRackBlockEntity rack = farRack(helper);
        line(helper);
        final Map<StorageKey, Long> got = new HashMap<>();
        final FederatedOperation[] op = new FederatedOperation[1];
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(path(helper, near, far) != null, "federated"))
                .thenExecute(() -> rack.getServerStorage(0).insert(Items.COBBLESTONE, 64))
                .thenWaitUntil(() -> helper.assertTrue(far.networkIndex().available(COBBLE) == 64, "stocked"))
                .thenExecute(() -> op[0] = near.submitFederated(FederatedOperation.fill(helper.getLevel(),
                        path(helper, near, far), COBBLE, 64, collecting(got)), OperationPriority.DEFAULT))
                .thenWaitUntil(() -> helper.assertTrue(op[0].isDone(), "the fill settles"))
                .thenExecute(() -> {
                    final OperationRecord record = op[0].toRecord();
                    helper.assertTrue(record.status() == OperationStatus.COMPLETED.id(), "completed; "
                            + op[0].note());
                    helper.assertTrue(got.getOrDefault(COBBLE, 0L) == 64L, "all 64 came; got " + got);
                    helper.assertTrue(record.type() == OperationRecord.TYPE_FETCH, "listed as a FETCH");
                })
                .thenSucceed();
    }

    /** Without the right to fill its orders, the right to take alone does not let an order's fill through. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void fill_isRefusedWhereThePortOnlyLetsItTake(final GameTestHelper helper) {
        final MainframeBlockEntity near = nearMainframe(helper);
        nearGateway(helper);
        final MainframeBlockEntity far = farMainframe(helper);
        final WanGatewayBlockEntity farGateway = farGateway(helper);
        farGateway.setPortSettings(FAR_PORT, farGateway.portSettings(FAR_PORT).with(WanRight.TAKE, true));
        farRack(helper);
        line(helper);
        final FederatedOperation[] op = new FederatedOperation[1];
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(path(helper, near, far) != null, "federated"))
                .thenExecute(() -> op[0] = near.submitFederated(FederatedOperation.fill(helper.getLevel(),
                        path(helper, near, far), COBBLE, 8, collecting(new HashMap<>())), OperationPriority.DEFAULT))
                .thenWaitUntil(() -> helper.assertTrue(op[0].isDone(), "settles at once"))
                .thenExecute(() -> helper.assertTrue(op[0].toRecord().status() == OperationStatus.FAILED.id(),
                        "refused; " + op[0].note()))
                .thenSucceed();
    }

    /** A network with no storage keeps what it is given on a network that lets it keep its overflow there. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void overflow_isKeptOnANetworkThatLetsIt(final GameTestHelper helper) {
        final MainframeBlockEntity near = nearMainframe(helper);
        nearGateway(helper);
        final MainframeBlockEntity far = farMainframe(helper);
        final WanGatewayBlockEntity farGateway = farGateway(helper);
        farGateway.setPortSettings(FAR_PORT, farGateway.portSettings(FAR_PORT).with(WanRight.STORE, true));
        farRack(helper);
        line(helper);
        final NetworkInsertOperation[] op = new NetworkInsertOperation[1];
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(path(helper, near, far) != null, "federated"))
                .thenExecute(() -> op[0] = near.submitNetworkInsert(COBBLE, 16, "test"))
                .thenWaitUntil(() -> helper.assertTrue(op[0] != null && op[0].isDone(), "the write settles"))
                .thenExecute(() -> helper.assertTrue(op[0].leftover() == 0L,
                        "nothing comes back: it was kept far; left over " + op[0].leftover()))
                .thenWaitUntil(() -> helper.assertTrue(far.networkIndex().available(COBBLE) == 16,
                        "the far network keeps the 16"))
                .thenSucceed();
    }

    /** Without the right to keep its overflow there, what finds no room comes back, as it always did. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void overflow_comesBackWhereNoPortLetsItBeKept(final GameTestHelper helper) {
        final MainframeBlockEntity near = nearMainframe(helper);
        nearGateway(helper);
        final MainframeBlockEntity far = farMainframe(helper);
        farGateway(helper);
        farRack(helper);
        line(helper);
        final NetworkInsertOperation[] op = new NetworkInsertOperation[1];
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(path(helper, near, far) != null, "federated"))
                .thenExecute(() -> op[0] = near.submitNetworkInsert(COBBLE, 16, "test"))
                .thenWaitUntil(() -> helper.assertTrue(op[0] != null && op[0].isDone(), "the write settles"))
                .thenExecute(() -> {
                    helper.assertTrue(op[0].leftover() == 16L, "all 16 come back; " + op[0].leftover());
                    helper.assertTrue(far.networkIndex().available(COBBLE) == 0L, "and none went far");
                })
                .thenSucceed();
    }

    /**
     * An order short of a log plans to take it from a far network's stock that lets it fill its orders, and, where none
     * holds one, to have it made on one that crafts for its orders.
     */
    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void supply_plansWhatTheOrderLacksFromStockOrMadeThere(final GameTestHelper helper) {
        final MainframeBlockEntity near = nearMainframe(helper);
        nearGateway(helper);
        final MainframeBlockEntity far = farMainframe(helper);
        farGateway(helper);
        line(helper);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(path(helper, near, far) != null, "federated"))
                .thenExecute(() -> {
                    final FederationPath way = path(helper, near, far);
                    final FederatedSupply.Offer held = new FederatedSupply.Offer(List.of(
                            new FederatedSupply.Source(way, "far", Map.of(LOG, 8L), Set.of())));
                    final FederatedSupply.Supplied fetched = FederatedSupply.plan(PLANKS, 4,
                            List.of(CraftFiles.oakPlanks()), List.of(), Map.of(), held);
                    helper.assertTrue(fetched != null && fetched.imports().size() == 1
                                    && fetched.imports().getFirst().key().equals(LOG)
                                    && fetched.imports().getFirst().amount() == 1L
                                    && !fetched.imports().getFirst().made(),
                            "one log fetched from the far stock; got " + (fetched == null ? null : fetched.imports()));
                    final FederatedSupply.Offer makes = new FederatedSupply.Offer(List.of(
                            new FederatedSupply.Source(way, "far", Map.of(), Set.of(LOG))));
                    final FederatedSupply.Supplied made = FederatedSupply.plan(PLANKS, 4,
                            List.of(CraftFiles.oakPlanks()), List.of(), Map.of(), makes);
                    helper.assertTrue(made != null && made.imports().size() == 1
                                    && made.imports().getFirst().made(),
                            "one log made there; got " + (made == null ? null : made.imports()));
                    helper.assertTrue(FederatedSupply.plan(PLANKS, 4, List.of(CraftFiles.oakPlanks()), List.of(),
                            Map.of(LOG, 1L), held) == null, "nothing is planned far when the order is not short");
                })
                .thenSucceed();
    }

    /**
     * What a far network offers to make for an order counts all a machine of it gives each run, not only its result:
     * a Packaging Line gives a chip's plain dies as its result and each class of them beside, and an order asking for
     * one class found nobody to make it.
     */
    @GameTest(template = WAN_ARENA, timeoutTicks = 400)
    public static void supply_offersWhatAFarMachineGivesBesideItsResult(final GameTestHelper helper) {
        final MainframeBlockEntity near = nearMainframe(helper);
        nearGateway(helper);
        final MainframeBlockEntity far = farMainframe(helper);
        final WanGatewayBlockEntity farGateway = farGateway(helper);
        farGateway.setPortSettings(FAR_PORT, farGateway.portSettings(FAR_PORT).with(WanRight.CRAFT_FOR, true));
        final CraftingComputerBlockEntity cc = farCraftingComputer(helper);
        line(helper);
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        CraftingRig.addCards(cc, 1);
        CraftingRig.lay(world, new BlockPos(12, 2, 8), new BlockPos(12, 2, 9));
        world.setBlock(new BlockPos(12, 2, 10), TestMachines.KILN.get());
        final CraftingInterfacePart part = CraftingRig.addPart(world,
                new CraftingFloor.Site(new BlockPos(12, 2, 9), Direction.SOUTH),
                new CraftingInterfacePart(HardwareEra.STANDARD));
        part.place(NetworkRecipe.ofProcessing(new ProcessingPattern(
                List.of(new ProcessingPattern.ProcessingInput(StorageKey.of(Items.RAW_IRON), 1L)),
                List.of(new ProcessingPattern.ProcessingOutput(IRON, 8L, ProcessingPattern.FULL_CHANCE),
                        new ProcessingPattern.ProcessingOutput(GOLD, 8L, ProcessingPattern.FULL_CHANCE)),
                ProcessingPattern.DEFAULT_TIMEOUT_TICKS)));
        cc.forgetFloor();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(path(helper, near, far) != null, "federated"))
                .thenWaitUntil(() -> helper.assertTrue(!far.networkMachineRecipes().isEmpty(),
                        "the far network holds the machine's recipe"))
                .thenExecute(() -> {
                    final Set<StorageKey> makes = new HashSet<>();
                    FederatedSupply.offer(near).sources().forEach(source -> makes.addAll(source.makes()));
                    helper.assertTrue(makes.contains(IRON), "the result is offered; got " + makes);
                    helper.assertTrue(makes.contains(GOLD), "and what the machine gives beside it; got " + makes);
                })
                .thenSucceed();
    }

    /**
     * A craft had made on a far network is followed to its end: to the craft the far plan becomes, and not to the
     * request that stood for it while it was planned, which steps aside a few ticks in. It settles once all is made.
     */
    @GameTest(template = WAN_ARENA, timeoutTicks = 600)
    public static void craftThere_followsTheFarCraftToItsEnd(final GameTestHelper helper) {
        final MainframeBlockEntity near = nearMainframe(helper);
        nearGateway(helper);
        final MainframeBlockEntity far = farMainframe(helper);
        final WanGatewayBlockEntity farGateway = farGateway(helper);
        farGateway.setPortSettings(FAR_PORT, farGateway.portSettings(FAR_PORT).with(WanRight.CRAFT, true));
        final ServerRackBlockEntity rack = farRack(helper);
        final CraftingComputerBlockEntity cc = farCraftingComputer(helper);
        line(helper);
        final FederatedOperation[] op = new FederatedOperation[1];
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(path(helper, near, far) != null, "federated"))
                .thenExecute(() -> {
                    rack.getServerStorage(0).insert(Items.OAK_LOG, 1);
                    cc.loadPattern(CraftFiles.oakPlanks());
                })
                .thenWaitUntil(() -> helper.assertTrue(far.networkIndex().available(LOG) == 1L
                        && !far.networkPatterns().isEmpty(), "the far network holds a log and knows the planks"))
                .thenExecute(() -> op[0] = near.submitFederated(FederatedOperation.craft(helper.getLevel(),
                        path(helper, near, far), PLANKS, 4), OperationPriority.DEFAULT))
                .thenWaitUntil(() -> helper.assertTrue(op[0].isDone(), "the craft there settles"))
                .thenExecute(() -> {
                    final OperationRecord record = op[0].toRecord();
                    helper.assertTrue(record.status() == OperationStatus.COMPLETED.id() && record.moved() == 4L,
                            "settled once all 4 were made there; moved " + record.moved() + ", " + op[0].note());
                    helper.assertTrue(far.networkIndex().available(PLANKS) == 4L, "and the 4 stay there");
                })
                .thenSucceed();
    }

    /**
     * An import planned from a far network's stock that is gone by the time it is fetched, another order having taken
     * it, is made there instead, and what is made comes straight to the order, never into the far network's storage:
     * there, and in this network's storage, other orders took what an order had brought in for itself.
     */
    @GameTest(template = WAN_ARENA, timeoutTicks = 600)
    public static void supply_makesThereWhatIsGoneAndBringsItStraightToTheOrder(final GameTestHelper helper) {
        final MainframeBlockEntity near = nearMainframe(helper);
        nearGateway(helper);
        final MainframeBlockEntity far = farMainframe(helper);
        final WanGatewayBlockEntity farGateway = farGateway(helper);
        farGateway.setPortSettings(FAR_PORT, farGateway.portSettings(FAR_PORT).with(WanRight.FILL, true)
                .with(WanRight.CRAFT_FOR, true));
        final ServerRackBlockEntity rack = farRack(helper);
        final CraftingComputerBlockEntity cc = farCraftingComputer(helper);
        line(helper);
        final Map<StorageKey, Long> got = new HashMap<>();
        final FederatedSupply.Run[] run = new FederatedSupply.Run[1];
        final boolean[] storedThere = new boolean[1];
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(path(helper, near, far) != null, "federated"))
                .thenExecute(() -> {
                    rack.getServerStorage(0).insert(Items.OAK_LOG, 1);
                    cc.loadPattern(CraftFiles.oakPlanks());
                })
                .thenWaitUntil(() -> helper.assertTrue(far.networkIndex().available(LOG) == 1L
                        && !far.networkPatterns().isEmpty(), "the far network holds a log and knows the planks"))
                .thenExecute(() -> {
                    final FederatedSupply.Source there = new FederatedSupply.Source(path(helper, near, far), "far",
                            Map.of(PLANKS, 4L), Set.of(PLANKS));
                    run[0] = new FederatedSupply.Run(near, List.of(new FederatedSupply.Import(there, PLANKS, 4L,
                            false)), collecting(got));
                })
                .thenWaitUntil(() -> {
                    run[0].tick();
                    storedThere[0] |= rack.getServerStorage(0).view().getOrDefault(PLANKS, 0L) > 0L;
                    helper.assertTrue(run[0].over() || run[0].failure() != null, "the import settles");
                })
                .thenExecute(() -> {
                    helper.assertTrue(run[0].failure() == null, "it came; " + run[0].failure());
                    helper.assertTrue(got.getOrDefault(PLANKS, 0L) == 4L, "all 4 came to the order; got " + got);
                    helper.assertFalse(storedThere[0], "and none was ever put in the far storage");
                })
                .thenSucceed();
    }

    /**
     * An order of something nothing on this network makes is made on the first federated network that crafts for its
     * orders and makes it, and brought over; what this network has no room for goes back to the far network's storage
     * rather than staying on the line for ever. Nothing is asked of a network that makes none of it.
     */
    @GameTest(template = WAN_ARENA, timeoutTicks = 600)
    public static void craftThere_makesOnAFederatedNetworkWhatNothingHereMakes(final GameTestHelper helper) {
        final MainframeBlockEntity near = nearMainframe(helper);
        nearGateway(helper);
        final MainframeBlockEntity far = farMainframe(helper);
        final WanGatewayBlockEntity farGateway = farGateway(helper);
        farGateway.setPortSettings(FAR_PORT, farGateway.portSettings(FAR_PORT).with(WanRight.CRAFT_FOR, true));
        final ServerRackBlockEntity rack = farRack(helper);
        final CraftingComputerBlockEntity cc = farCraftingComputer(helper);
        line(helper);
        final FederatedOperation[] op = new FederatedOperation[1];
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(path(helper, near, far) != null, "federated"))
                .thenExecute(() -> {
                    rack.getServerStorage(0).insert(Items.OAK_LOG, 1);
                    cc.loadPattern(CraftFiles.oakPlanks());
                })
                .thenWaitUntil(() -> helper.assertTrue(far.networkIndex().available(LOG) == 1L
                        && !far.networkPatterns().isEmpty(), "the far network holds a log and knows the planks"))
                .thenExecute(() -> {
                    helper.assertTrue(FederatedSupply.craftThere(near, COBBLE, 1) == null,
                            "nothing is asked of a network that makes none of it");
                    op[0] = FederatedSupply.craftThere(near, PLANKS, 4);
                    helper.assertTrue(op[0] != null, "the far network that makes planks is asked");
                })
                .thenWaitUntil(() -> helper.assertTrue(op[0].isDone(), "it settles, never held on the line"))
                .thenWaitUntil(() -> helper.assertTrue(far.networkIndex().available(PLANKS) == 4L,
                        "the 4 made there went back to its storage, this network having none; "
                                + far.networkIndex().available(PLANKS)))
                .thenSucceed();
    }

    /**
     * What a federated network makes for this one's orders is in this one's Crafting tab, and what one holds for them
     * counts as in stock when an order is planned: before, the tab listed only this network's own recipes, so a craft
     * only another network could make was never offered, and its plan showed every ingredient missing.
     */
    @GameTest(template = WAN_ARENA, timeoutTicks = 600)
    public static void catalog_offersWhatAFederatedNetworkMakesAndCountsWhatItHolds(final GameTestHelper helper) {
        final MainframeBlockEntity near = nearMainframe(helper);
        nearGateway(helper);
        final MainframeBlockEntity far = farMainframe(helper);
        final WanGatewayBlockEntity farGateway = farGateway(helper);
        farGateway.setPortSettings(FAR_PORT, farGateway.portSettings(FAR_PORT)
                .with(WanRight.CRAFT_FOR, true).with(WanRight.FILL, true));
        final ServerRackBlockEntity rack = farRack(helper);
        final CraftingComputerBlockEntity cc = farCraftingComputer(helper);
        line(helper);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(path(helper, near, far) != null, "federated"))
                .thenExecute(() -> {
                    rack.getServerStorage(0).insert(Items.OAK_LOG, 3);
                    cc.loadPattern(CraftFiles.oakPlanks());
                })
                .thenWaitUntil(() -> helper.assertTrue(far.networkIndex().available(LOG) == 3L
                        && !far.networkPatterns().isEmpty(), "the far network holds logs and knows the planks"))
                .thenWaitUntil(() -> helper.assertTrue(near.networkOperations().planner() != null,
                        "this network has an engine to plan with"))
                .thenExecute(() -> {
                    final var catalog = CraftingPayloads.buildCraftCatalog(helper.getLevel(), near.networkUuid());
                    helper.assertTrue(catalog.stream().anyMatch(entry -> entry.result().equals(PLANKS)),
                            "the planks the far network makes are offered here; got " + catalog);
                    final Map<StorageKey, Long> reach = FederatedSupply.withHoldings(Map.of(),
                            FederatedSupply.offer(near));
                    helper.assertTrue(reach.getOrDefault(LOG, 0L) == 3L,
                            "the far logs count toward an order planned here; got " + reach);
                })
                .thenSucceed();
    }

    /**
     * A craft had made on a far network holds none of this network's queues while it is made there: more of them than
     * the Mainframe has queues are all followed at once, none left pending. Held, they kept the fetches a far craft
     * itself waited on from ever starting, and two networks stood still waiting on each other.
     */
    @GameTest(template = WAN_ARENA, timeoutTicks = 400)
    public static void craftThere_holdsNoQueueOfThisNetwork(final GameTestHelper helper) {
        final MainframeBlockEntity near = nearMainframe(helper);
        nearGateway(helper);
        final MainframeBlockEntity far = farMainframe(helper);
        final WanGatewayBlockEntity farGateway = farGateway(helper);
        farGateway.setPortSettings(FAR_PORT, farGateway.portSettings(FAR_PORT).with(WanRight.CRAFT, true));
        final ServerRackBlockEntity rack = farRack(helper);
        final CraftingComputerBlockEntity cc = farCraftingComputer(helper);
        line(helper);
        final List<FederatedOperation> crafts = new ArrayList<>();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(path(helper, near, far) != null, "federated"))
                .thenExecute(() -> {
                    rack.getServerStorage(0).insert(Items.OAK_LOG, 1);
                    cc.loadPattern(CraftFiles.oakPlanks());
                })
                .thenWaitUntil(() -> helper.assertTrue(!far.networkPatterns().isEmpty(),
                        "the far network knows planks"))
                .thenExecute(() -> {
                    for (int i = 0; i <= Math.max(1, near.pooledQueues()); i++) {
                        crafts.add(near.submitFederated(FederatedOperation.craft(helper.getLevel(),
                                path(helper, near, far), PLANKS, 4), OperationPriority.DEFAULT));
                    }
                })
                .thenExecuteAfter(2, () -> {
                    helper.assertTrue(crafts.stream().noneMatch(FederatedOperation::isDone),
                            "the crafts there are still being made");
                    helper.assertTrue(crafts.stream().allMatch(FederatedOperation::followsFarWork),
                            "each only follows a craft made there");
                    helper.assertTrue(near.runningOps() == 0, "none runs on a queue here; " + near.runningOps());
                    helper.assertTrue(near.activeOperationRecords().stream().noneMatch(record ->
                                    record.status() == OperationRecord.STATUS_PENDING),
                            "and none is left pending for a queue");
                })
                .thenSucceed();
    }

    /**
     * A take waiting on its far end, the far network's stock held by another Operation there, holds none of this
     * network's queues: more of them than the Mainframe has queues all wait at once, none left pending, and each
     * brings its log in once the far network lets go. Held, a fetch whose far end waited kept every queue of a small
     * Mainframe, and what the far network had asked of this one never ran.
     */
    @GameTest(template = WAN_ARENA, timeoutTicks = 600)
    public static void take_waitingOnItsFarEndHoldsNoQueueOfThisNetwork(final GameTestHelper helper) {
        final MainframeBlockEntity near = nearMainframe(helper);
        nearGateway(helper);
        final MainframeBlockEntity far = farMainframe(helper);
        final WanGatewayBlockEntity farGateway = farGateway(helper);
        farGateway.setPortSettings(FAR_PORT, farGateway.portSettings(FAR_PORT).with(WanRight.TAKE, true));
        final ServerRackBlockEntity rack = farRack(helper);
        line(helper);
        final UUID holder = UUID.randomUUID();
        final List<FederatedOperation> takes = new ArrayList<>();
        final Map<StorageKey, Long> got = new HashMap<>();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(path(helper, near, far) != null, "federated"))
                .thenExecute(() -> rack.getServerStorage(0).insert(Items.OAK_LOG, 8))
                .thenWaitUntil(() -> helper.assertTrue(far.networkIndex().available(LOG) == 8L,
                        "the far network holds 8 logs"))
                .thenExecute(() -> {
                    far.networkIndex().lock(holder, LOG, 8L);
                    for (int i = 0; i <= Math.max(1, near.pooledQueues()); i++) {
                        takes.add(near.submitFederated(FederatedOperation.take(helper.getLevel(),
                                path(helper, near, far), LOG, 1, collecting(got)), OperationPriority.DEFAULT));
                    }
                })
                .thenExecuteAfter(4, () -> {
                    helper.assertTrue(takes.stream().noneMatch(FederatedOperation::isDone),
                            "the takes wait on their far end");
                    helper.assertTrue(near.runningOps() == 0, "none holds a queue here; " + near.runningOps());
                    helper.assertTrue(near.activeOperationRecords().stream().noneMatch(record ->
                                    record.status() == OperationRecord.STATUS_PENDING),
                            "and none is left pending for a queue");
                    far.networkIndex().unlock(holder);
                })
                .thenWaitUntil(() -> helper.assertTrue(takes.stream().allMatch(FederatedOperation::isDone),
                        "each settles once the far network lets go"))
                .thenExecute(() -> helper.assertTrue(got.getOrDefault(LOG, 0L) == takes.size(),
                        "each brought its log in; got " + got))
                .thenSucceed();
    }

    /** A line that goes down interrupts what would cross it, and nothing leaves the far network for it. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void lineDown_interruptsWhatWouldCrossIt(final GameTestHelper helper) {
        final MainframeBlockEntity near = nearMainframe(helper);
        nearGateway(helper);
        final MainframeBlockEntity far = farMainframe(helper);
        final WanGatewayBlockEntity farGateway = farGateway(helper);
        farGateway.setPortSettings(FAR_PORT, farGateway.portSettings(FAR_PORT).with(WanRight.TAKE, true));
        final ServerRackBlockEntity rack = farRack(helper);
        line(helper);
        final Map<StorageKey, Long> got = new HashMap<>();
        final FederationPath[] way = new FederationPath[1];
        final FederatedOperation[] op = new FederatedOperation[1];
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(path(helper, near, far) != null, "federated"))
                .thenExecute(() -> rack.getServerStorage(0).insert(Items.COBBLESTONE, 64))
                .thenWaitUntil(() -> helper.assertTrue(far.networkIndex().available(COBBLE) == 64, "stocked"))
                .thenExecute(() -> {
                    way[0] = path(helper, near, far);
                    helper.setBlock(middleOfLine(), Blocks.AIR);
                })
                .thenWaitUntil(() -> helper.assertTrue(path(helper, near, far) == null, "the line is down"))
                .thenExecute(() -> op[0] = near.submitFederated(FederatedOperation.take(helper.getLevel(), way[0],
                        COBBLE, 32, collecting(got)), OperationPriority.DEFAULT))
                .thenWaitUntil(() -> helper.assertTrue(op[0].isDone(), "interrupted, not left waiting"))
                .thenExecute(() -> {
                    helper.assertTrue(op[0].toRecord().status() == OperationStatus.FAILED.id(), "failed");
                    helper.assertTrue(op[0].note().key().equals(WanTexts.LINE_DOWN.key()), "the line went down; "
                            + op[0].note());
                    helper.assertTrue(got.isEmpty(), "nothing came; got " + got);
                })
                .thenWaitUntil(() -> helper.assertTrue(far.networkIndex().available(COBBLE) == 64,
                        "and the far network keeps all 64"))
                .thenSucceed();
    }

    /** The rights over a network's orders save with the gateway, and one saved before them loads with them off. */
    @GameTest(template = ARENA)
    public static void rights_saveWithTheGatewayAndOldOnesLoadWithoutTheOrderRights(final GameTestHelper helper) {
        final WanGatewayBlockEntity gateway = farGateway(helper);
        final HolderLookup.Provider registries = helper.getLevel().registryAccess();
        final PortSettings set = gateway.portSettings(FAR_PORT).with(WanRight.TAKE, true).with(WanRight.FILL, true)
                .with(WanRight.CRAFT_FOR, true).with(WanRight.STORE, true);
        gateway.setPortSettings(FAR_PORT, set);
        final CompoundTag saved = gateway.saveWithFullMetadata(registries);
        final CompoundTag old = saved.copy();
        old.remove("PortOrders");
        // Each loaded as its chunk would load it: a new gateway, with nothing kept from the one standing.
        final PortSettings before = reloaded(gateway, old, registries).portSettings(FAR_PORT);
        helper.assertTrue(before.allows(WanRight.TAKE) && !before.allows(WanRight.FILL)
                && !before.allows(WanRight.CRAFT_FOR) && !before.allows(WanRight.STORE),
                "an old gateway keeps its rights and gets none over the orders; got " + before);
        final PortSettings after = reloaded(gateway, saved, registries).portSettings(FAR_PORT);
        helper.assertTrue(after.equals(set), "all of them load back; got " + after);
        helper.succeed();
    }

    /** All together, the Federated tab sums what the networks let be seen, each item saying which holds how much. */
    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void federatedTab_showsEveryNetworkTogether(final GameTestHelper helper) {
        final MainframeBlockEntity near = nearMainframe(helper);
        nearGateway(helper);
        final MainframeBlockEntity far = farMainframe(helper);
        farGateway(helper);
        final ServerRackBlockEntity rack = farRack(helper);
        line(helper);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(path(helper, near, far) != null, "federated"))
                .thenExecute(() -> rack.getServerStorage(0).insert(Items.COBBLESTONE, 64))
                .thenWaitUntil(() -> helper.assertTrue(far.networkIndex().available(COBBLE) == 64, "stocked"))
                .thenExecute(() -> {
                    final FederationStatePayload state = FederationPayloads.state(helper.getLevel(), near,
                            IHostAddress.of(near.getBlockPos()), FederationStatePayload.ALL);
                    helper.assertTrue(state.all() && state.shownPeer() == null, "every network together");
                    final NetworkItemEntry cobble = state.items().stream().filter(e -> e.key().equals(COBBLE))
                            .findFirst().orElse(null);
                    helper.assertTrue(cobble != null && cobble.total() == 64L && cobble.shares().size() == 1
                            && cobble.shares().getFirst().qty() == 64L, "the 64, held by the one network");
                })
                .thenSucceed();
    }

    /* A new gateway read from {@code tag} where {@code gateway} stands, as a chunk loads one. */
    private static WanGatewayBlockEntity reloaded(final WanGatewayBlockEntity gateway, final CompoundTag tag,
                                                  final HolderLookup.Provider registries) {
        if (BlockEntity.loadStatic(gateway.getBlockPos(), gateway.getBlockState(), tag, registries)
                instanceof WanGatewayBlockEntity fresh) {
            return fresh;
        }
        throw new GameTestAssertException("the saved gateway does not load as a gateway");
    }

    /* The way from {@code from}'s network to {@code to}'s as the federations stand now; null before both have one. */
    @Nullable
    private static FederationPath path(final GameTestHelper helper, final MainframeBlockEntity from,
                                       final MainframeBlockEntity to) {
        final NetworkUuid a = from.networkUuid();
        final NetworkUuid b = to.networkUuid();
        return a == null || b == null ? null : WanFederation.of(helper.getLevel())
                .path(a, b, helper.getLevel().getGameTime()).orElse(null);
    }

    /* A sink that keeps all it is given, counted by key. */
    private static IDataSink collecting(final Map<StorageKey, Long> got) {
        return (key, amount, simulate) -> {
            if (!simulate) {
                got.merge(key, amount, Long::sum);
            }
            return amount;
        };
    }
}
