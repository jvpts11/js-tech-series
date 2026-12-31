/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.CelerProcessors;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.blockentity.HbwInterfaceBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.blockentity.WanGatewayBlockEntity;
import dev.jstech.computers.crafting.CraftPlanner;
import dev.jstech.computers.crafting.NetworkCraftOperation;
import dev.jstech.computers.crafting.PendingCraftOperation;
import dev.jstech.computers.engine.CraftRequest;
import dev.jstech.computers.operation.INetworkOperation;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.wan.BranchPlanner;
import dev.jstech.computers.wan.FederatedSends;
import dev.jstech.computers.wan.FederatedSupply;
import dev.jstech.computers.wan.FederationPath;
import dev.jstech.computers.wan.PortSettings;
import dev.jstech.computers.wan.WanFederation;
import dev.jstech.computers.wan.WanRight;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.tests.JsTests;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static dev.jstech.tests.testkit.computers.CraftingFixtures.nuggetsToIngot;
import static dev.jstech.tests.testkit.computers.CraftingFixtures.placeCluster;
import static dev.jstech.tests.testkit.computers.WanFixtures.FAR_PORT;
import static dev.jstech.tests.testkit.computers.WanFixtures.NEAR_MAINFRAME;
import static dev.jstech.tests.testkit.computers.WanFixtures.farCraftingComputer;
import static dev.jstech.tests.testkit.computers.WanFixtures.farGateway;
import static dev.jstech.tests.testkit.computers.WanFixtures.farMainframe;
import static dev.jstech.tests.testkit.computers.WanFixtures.farRack;
import static dev.jstech.tests.testkit.computers.WanFixtures.line;
import static dev.jstech.tests.testkit.computers.WanFixtures.nearCraftingComputer;
import static dev.jstech.tests.testkit.computers.WanFixtures.nearGateway;
import static dev.jstech.tests.testkit.computers.WanFixtures.nearMainframe;
import static dev.jstech.tests.testkit.computers.WanFixtures.nearRack;

/**
 * An order shared out among federated networks by a supercomputer (computers/docs/design/autocrafting.md): a part of
 * it goes to the networks that craft for its orders, as much as has them all done at about the same time; what is not
 * worth sending stays, and what a network fails to make is made at home, so sharing an order never loses it.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class SharedBranchesGameTests {

    private static final String ARENA = "empty";
    private static final String WAN_ARENA = "wan";
    private static final StorageKey NUGGET = StorageKey.of(Items.IRON_NUGGET);
    private static final StorageKey INGOT = StorageKey.of(Items.IRON_INGOT);
    /* The interface of the near network's supercomputer, on its backbone behind the Mainframe. */
    private static final BlockPos HUB = NEAR_MAINFRAME.offset(1, 0, 1);
    /* As many ingots as the nuggets a rack holds make, which a slow computer takes over twenty seconds for. */
    private static final int ORDER = 850;
    private static final int NUGGETS = 7_900;
    private static final double SPEED = 90.0;

    private SharedBranchesGameTests() {
    }

    /** Between two networks as fast as each other, an order is shared about in half, the sent part a bit the less. */
    @GameTest(template = ARENA)
    public static void split_hasBothNetworksDoneAtAboutTheSameTime(final GameTestHelper helper) {
        final BranchPlanner.Shared shared = planner(Map.of(NUGGET, 90_000L), SPEED).split(INGOT, 10_000L, whole(10_000L));
        helper.assertTrue(shared != null && shared.branches().size() == 1, "it is shared out: " + shared);
        final long sent = shared.branches().getFirst().amount();
        helper.assertTrue(sent > 4_000L && sent < 5_000L, "a little less than half goes, for the way back; " + sent);
        helper.assertTrue(shared.planned().target() == 10_000L - sent, "and the rest is made here; "
                + shared.planned().target());
        helper.succeed();
    }

    /** An order done in a moment stays whole: sending a part of it would take longer. */
    @GameTest(template = ARENA)
    public static void split_keepsASmallOrderHere(final GameTestHelper helper) {
        helper.assertTrue(planner(Map.of(NUGGET, 90_000L), SPEED).split(INGOT, 100L, whole(100L)) == null,
                "a hundred ingots are made here");
        helper.succeed();
    }

    /** A network is asked for no more than it can make of what it holds, and for nothing when it holds nothing. */
    @GameTest(template = ARENA)
    public static void split_asksForNoMoreThanANetworkCanMake(final GameTestHelper helper) {
        final BranchPlanner.Shared some = planner(Map.of(NUGGET, 18_000L), SPEED).split(INGOT, 10_000L, whole(10_000L));
        helper.assertTrue(some != null && some.branches().getFirst().amount() == 2_000L,
                "its nuggets make 2,000: " + some);
        helper.assertTrue(planner(Map.of(), SPEED).split(INGOT, 10_000L, whole(10_000L)) == null,
                "with none it is asked for nothing");
        helper.succeed();
    }

    /** A faster network takes the larger part. */
    @GameTest(template = ARENA)
    public static void split_givesAFasterNetworkMore(final GameTestHelper helper) {
        final BranchPlanner.Shared shared = planner(Map.of(NUGGET, 90_000L), 4.0 * SPEED)
                .split(INGOT, 10_000L, whole(10_000L));
        helper.assertTrue(shared != null && shared.branches().getFirst().amount() > 6_000L,
                "four times as fast, it makes most of it: " + shared);
        helper.succeed();
    }

    /** In the world: the order's window lists the part made there, and the order ends whole, here. */
    @GameTest(template = WAN_ARENA, timeoutTicks = 1_600)
    public static void order_isMadeByBothNetworksAndEndsWhole(final GameTestHelper helper) {
        final World world = world(helper);
        final INetworkOperation[] order = new INetworkOperation[1];
        helper.startSequence()
                .thenWaitUntil(() -> world.assertReady(helper))
                .thenExecute(() -> order[0] = world.near.networkOperations().craft(CraftRequest.of(INGOT, ORDER, false,
                        "test", null)))
                .thenWaitUntil(() -> helper.assertTrue(order[0] != null
                        && PendingCraftOperation.following(order[0]) instanceof NetworkCraftOperation craft
                        && craft.sharedOut(), "the order is shared out"))
                .thenWaitUntil(() -> helper.assertTrue(PendingCraftOperation.following(order[0]).isDone(),
                        "the order ends"))
                .thenExecute(() -> {
                    final OperationRecord record = PendingCraftOperation.following(order[0]).toRecord();
                    helper.assertTrue(record.status() == OperationRecord.STATUS_COMPLETED && record.moved() == ORDER,
                            "whole: " + record.moved() + ", " + record.cause());
                    helper.assertTrue(record.subs().size() >= 2, "with the part made there among its rows: "
                            + record.subs());
                    final String there = FederatedSends.nameOf(helper.getLevel(), world.far.networkUuid());
                    helper.assertTrue(record.subs().stream().anyMatch(row -> row.server().endsWith(" at " + there)),
                            "named by its network, not by its gateway: " + record.subs());
                    final String part = FederatedSupply.partOf(order[0].operationId());
                    helper.assertTrue(world.near.recentOperations().stream().anyMatch(row -> row.by().equals(part)),
                            "and the far craft's own row says which order it was a part of: "
                                    + world.near.recentOperations());
                })
                .thenWaitUntil(() -> {
                    helper.assertTrue(world.near.networkIndex().available(INGOT) == ORDER, "all of it is here; "
                            + world.near.networkIndex().available(INGOT));
                    helper.assertTrue(world.far.networkIndex().available(NUGGET) < NUGGETS,
                            "the far network used nuggets of its own");
                    helper.assertTrue(world.far.networkIndex().available(INGOT) == 0L, "and kept none of it");
                    helper.assertTrue(world.hub(helper).craftSlotsInUse() == 0, "no slot is held any more");
                })
                .thenSucceed();
    }

    /** The far network's computer switched off half way, what it had not made is made here, and the order ends whole. */
    @GameTest(template = WAN_ARENA, timeoutTicks = 3_000)
    public static void order_isFinishedHereWhenTheOtherNetworkStops(final GameTestHelper helper) {
        final World world = world(helper);
        final INetworkOperation[] order = new INetworkOperation[1];
        helper.startSequence()
                .thenWaitUntil(() -> world.assertReady(helper))
                .thenExecute(() -> order[0] = world.near.networkOperations().craft(CraftRequest.of(INGOT, ORDER, false,
                        "test", null)))
                .thenWaitUntil(() -> helper.assertTrue(world.far.networkIndex().available(NUGGET) < NUGGETS,
                        "the far network is at its part"))
                .thenExecute(world.farComputer::togglePower)
                .thenWaitUntil(() -> helper.assertTrue(PendingCraftOperation.following(order[0]).isDone(),
                        "the order ends"))
                .thenExecute(() -> {
                    final OperationRecord record = PendingCraftOperation.following(order[0]).toRecord();
                    helper.assertTrue(record.status() == OperationRecord.STATUS_COMPLETED && record.moved() == ORDER,
                            "whole all the same: " + record.moved() + ", " + record.cause() + ", " + record.subs());
                })
                .thenSucceed();
    }

    /** Without a supercomputer an order stays on its own network, as it does where no port crafts for its orders. */
    @GameTest(template = WAN_ARENA, timeoutTicks = 600)
    public static void order_staysHereWithoutASupercomputer(final GameTestHelper helper) {
        final World world = world(helper);
        helper.startSequence()
                .thenWaitUntil(() -> world.assertReady(helper))
                .thenExecute(() -> {
                    helper.assertTrue(world.planner() != null, "with it, the far network may take a part");
                    helper.setBlock(HUB, Blocks.AIR);
                })
                .thenWaitUntil(() -> helper.assertTrue(world.planner() == null, "without it, none may"))
                .thenSucceed();
    }

    /* Two federated networks with a Crafting Computer, a recipe and nuggets each, the near one with a supercomputer. */
    private static World world(final GameTestHelper helper) {
        final MainframeBlockEntity near = nearMainframe(helper);
        nearGateway(helper);
        final MainframeBlockEntity far = farMainframe(helper);
        final WanGatewayBlockEntity farGateway = farGateway(helper);
        farGateway.setPortSettings(FAR_PORT, farGateway.portSettings(FAR_PORT).with(WanRight.CRAFT_FOR, true));
        final ServerRackBlockEntity nearRack = nearRack(helper);
        final ServerRackBlockEntity farRack = farRack(helper);
        final CraftingComputerBlockEntity nearComputer = nearCraftingComputer(helper);
        final CraftingComputerBlockEntity farComputer = farCraftingComputer(helper);
        line(helper);
        placeCluster(helper, HUB, 1);
        slow(nearComputer);
        slow(farComputer);
        nearComputer.loadPattern(nuggetsToIngot());
        farComputer.loadPattern(nuggetsToIngot());
        nearRack.getServerStorage(0).insert(Items.IRON_NUGGET, NUGGETS);
        farRack.getServerStorage(0).insert(Items.IRON_NUGGET, NUGGETS);
        return new World(near, far, farComputer);
    }

    /* Two cores and an old Crafting Card, so an order is long enough to be worth sharing. */
    private static void slow(final CraftingComputerBlockEntity computer) {
        computer.getHardware().setStackInSlot(CraftingComputerBlockEntity.CPU_SLOT,
                CelerProcessors.CPU_INTEGRA_CELER_G1820.get().getDefaultInstance());
        computer.getHardware().setStackInSlot(CraftingComputerBlockEntity.PCIE_SLOTS_START,
                ComputingModule.CRAFTING_CARD_PCI.get().getDefaultInstance());
    }

    private static CraftPlanner.Plan whole(final long ingots) {
        return CraftPlanner.plan(INGOT, ingots, List.of(nuggetsToIngot()), List.of(), Map.of(NUGGET, 90_000L));
    }

    /* A network of {@link #SPEED} with 90,000 nuggets, and one it may share with, of {@code speed} with {@code held}. */
    private static BranchPlanner planner(final Map<StorageKey, Long> held, final double speed) {
        final FederationPath path = new FederationPath(List.of(new NetworkUuid(new UUID(0L, 1L)),
                new NetworkUuid(new UUID(0L, 2L))), List.of(), PortSettings.NEW, 64L, 1, 0);
        return new BranchPlanner(List.of(nuggetsToIngot()), List.of(), Map.of(NUGGET, 90_000L), SPEED, 8,
                List.of(new BranchPlanner.Site(path, "far", List.of(nuggetsToIngot()), List.of(), held, speed, 64.0)));
    }

    private record World(MainframeBlockEntity near, MainframeBlockEntity far, CraftingComputerBlockEntity farComputer) {

        private void assertReady(final GameTestHelper helper) {
            final NetworkUuid a = near.networkUuid();
            final NetworkUuid b = far.networkUuid();
            helper.assertTrue(a != null && b != null && WanFederation.of(helper.getLevel())
                    .path(a, b, helper.getLevel().getGameTime()).isPresent(), "federated");
            helper.assertTrue(near.networkIndex().available(NUGGET) == NUGGETS
                    && far.networkIndex().available(NUGGET) == NUGGETS, "both networks hold their nuggets: "
                    + near.networkIndex().available(NUGGET) + " and " + far.networkIndex().available(NUGGET));
            helper.assertTrue(!near.networkPatterns().isEmpty() && !far.networkPatterns().isEmpty(),
                    "both know the recipe");
            helper.assertTrue(hub(helper).clusterOnline(), "the near network's supercomputer is ready");
        }

        private HbwInterfaceBlockEntity hub(final GameTestHelper helper) {
            if (helper.getBlockEntity(HUB) instanceof HbwInterfaceBlockEntity hub) {
                return hub;
            }
            throw new IllegalStateException("no HBW Interface at " + HUB);
        }

        private BranchPlanner planner() {
            final Map<StorageKey, Long> stock = near.networkIndex().snapshot();
            return BranchPlanner.of(near, near.resolvedNetworkPatterns(stock), near.networkProcessingPatterns(), stock);
        }
    }
}
