/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.blockentity.HbwInterfaceBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.blockentity.ServerRouterBlockEntity;
import dev.jstech.computers.supercomputer.SupercomputerNumbers;
import dev.jstech.core.uuid.NodeUuid;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.ServerStacks;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What a cluster is made of: the racks of a supercomputer count for one HBW Interface however many stand on their
 * cable, and for the next once that one goes; each supercomputer goes by a number no other of its network has, one out
 * of reach or copied included; and a Server Router manages as many racks as its era allows and none past them.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ClusterReachGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 8;
    private static final BlockPos MAINFRAME = new BlockPos(1, 2, 2);
    private static final BlockPos HUB = new BlockPos(3, 2, 3);
    private static final BlockPos OTHER_HUB = new BlockPos(5, 2, 3);
    private static final BlockPos NODE_RACK = new BlockPos(4, 3, 4);
    private static final BlockPos ROUTER = new BlockPos(3, 2, 2);
    /* The crafts one rated node gives. */
    private static final long ONE_NODE = 8L;

    private ClusterReachGameTests() {
    }

    /** Two interfaces on one fabric are one supercomputer, not two; the second takes over once the first is gone. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void fabric_countsItsNodesForOneInterface(final GameTestHelper helper) {
        backbone(helper);
        fabric(helper);
        helper.setBlock(HUB, ComputingModule.HBW_INTERFACE.get());
        helper.setBlock(OTHER_HUB, ComputingModule.HBW_INTERFACE.get());
        final BlockPos[] owner = new BlockPos[1];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final long first = hub(helper, HUB).parallelCrafts();
                    final long second = hub(helper, OTHER_HUB).parallelCrafts();
                    helper.assertTrue(first + second == ONE_NODE, "one node gives its crafts once, to one of them;"
                            + " got " + first + " and " + second);
                    owner[0] = first > 0L ? HUB : OTHER_HUB;
                    helper.assertTrue(hub(helper, other(owner[0])).clusterNodes().isEmpty(),
                            "and the other has no node of its own");
                    helper.setBlock(owner[0], Blocks.AIR);
                })
                .thenWaitUntil(() -> helper.assertTrue(hub(helper, other(owner[0])).parallelCrafts() == ONE_NODE,
                        "the one left takes the node over"))
                .thenSucceed();
    }

    /** A supercomputer joining a network with one out of reach is not given that one's number. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void number_passesOverOneThatIsOutOfReach(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = backbone(helper);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(mainframe.networkUuid() != null, "the network is up"))
                .thenExecute(() -> {
                    SupercomputerNumbers.note(helper.getLevel().getServer(), mainframe.networkUuid(),
                            NodeUuid.random(), 7);
                    helper.setBlock(HUB, ComputingModule.HBW_INTERFACE.get());
                })
                .thenWaitUntil(() -> helper.assertTrue(hub(helper, HUB).number() > 0, "it joins and is numbered"))
                .thenExecute(() -> helper.assertTrue(hub(helper, HUB).number() == 8,
                        "past the seventh, which is not loaded; got " + hub(helper, HUB).number()))
                .thenSucceed();
    }

    /** An interface copied with its data is another supercomputer: a node and a number of its own. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void copiedInterface_isASupercomputerOfItsOwn(final GameTestHelper helper) {
        backbone(helper);
        helper.setBlock(HUB, ComputingModule.HBW_INTERFACE.get());
        final NodeUuid[] first = new NodeUuid[1];
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(hub(helper, HUB).number() > 0, "the first joins"))
                .thenExecute(() -> {
                    first[0] = hub(helper, HUB).nodeUuid();
                    final CompoundTag copied = hub(helper, HUB)
                            .saveWithoutMetadata(helper.getLevel().registryAccess());
                    helper.setBlock(OTHER_HUB, ComputingModule.HBW_INTERFACE.get());
                    hub(helper, OTHER_HUB).loadWithComponents(copied, helper.getLevel().registryAccess());
                    helper.assertTrue(hub(helper, OTHER_HUB).nodeUuid().equals(first[0]), "copied, node and all");
                })
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(hub(helper, HUB).nodeUuid().equals(first[0]), "the first keeps its node");
                    helper.assertFalse(hub(helper, OTHER_HUB).nodeUuid().equals(first[0]),
                            "the copy takes one of its own");
                    helper.assertTrue(hub(helper, OTHER_HUB).number() > 0
                                    && hub(helper, OTHER_HUB).number() != hub(helper, HUB).number(),
                            "and a number of its own; got " + hub(helper, HUB).number() + " and "
                                    + hub(helper, OTHER_HUB).number());
                })
                .thenSucceed();
    }

    /** Six racks behind a Legacy router, which manages four: the other two are in none of its sections. */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void router_leavesRacksPastItsBudgetOutOfItsSections(final GameTestHelper helper) {
        TestWorldBuilder.forGameTest(helper).placeRunningMainframe(MAINFRAME);
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        helper.setBlock(ROUTER, ComputingModule.LEGACY_SERVER_ROUTER.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.WEST));
        for (int x = 4; x <= 5; x++) {
            final BlockPos cable = new BlockPos(x, 2, 2);
            TestCables.lay(helper, cable, ComputingModule.HBW_CABLE);
            for (final BlockPos rack : List.of(cable.north(), cable.south(), cable.above())) {
                helper.setBlock(rack, ComputingModule.SERVER_RACK.get());
            }
        }
        if (!(helper.getBlockEntity(ROUTER) instanceof ServerRouterBlockEntity router)) {
            throw new IllegalStateException("no Server Router at " + ROUTER.toShortString());
        }
        helper.startSequence()
                .thenExecuteAfter(SETTLE, router::recomputeNow)
                .thenExecute(() -> {
                    helper.assertTrue(router.sections().size() == 1, "one section; got " + router.sections().size());
                    helper.assertTrue(router.managedRackCount() == router.maxRacks()
                                    && router.sections().getFirst().rackCount() == 4,
                            "it holds the four racks a Legacy router manages; got " + router.managedRackCount());
                    helper.assertTrue(router.isOverCapacity() && router.unmanagedRacks().size() == 2,
                            "two are left unmanaged; got " + router.unmanagedRacks().size());
                    final Set<Long> managed = router.sections().getFirst().rackPositions();
                    helper.assertTrue(router.unmanagedRacks().stream().noneMatch(managed::contains),
                            "and are in no section");
                    router.recomputeNow();
                    helper.assertTrue(router.sections().getFirst().rackPositions().equals(managed),
                            "the same four at every look");
                })
                .thenSucceed();
    }

    /* A running Mainframe and a row of backbone cable east of it, that both interfaces stand on. */
    private static MainframeBlockEntity backbone(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = TestWorldBuilder.forGameTest(helper).placeRunningMainframe(MAINFRAME);
        for (int x = 2; x <= 5; x++) {
            TestCables.lay(helper, new BlockPos(x, 2, 2), ComputingModule.HBW_CABLE);
        }
        return mainframe;
    }

    /* A row of high-compute cable along both interfaces' other side, and a rack with one node on it. */
    private static void fabric(final GameTestHelper helper) {
        for (int x = 3; x <= 5; x++) {
            TestCables.lay(helper, new BlockPos(x, 2, 4), ComputingModule.HPC_CABLE);
        }
        helper.setBlock(NODE_RACK, ComputingModule.SUPERCOMPUTER_RACK.get());
        if (!(helper.getBlockEntity(NODE_RACK) instanceof ServerRackBlockEntity rack)) {
            throw new IllegalStateException("no rack at " + NODE_RACK.toShortString());
        }
        rack.getServers().setStackInSlot(0, ServerStacks.defaultSupercomputerNode());
    }

    private static BlockPos other(final BlockPos hub) {
        return hub.equals(HUB) ? OTHER_HUB : HUB;
    }

    private static HbwInterfaceBlockEntity hub(final GameTestHelper helper, final BlockPos at) {
        if (!(helper.getBlockEntity(at) instanceof HbwInterfaceBlockEntity hub)) {
            throw new IllegalStateException("no HBW Interface at " + at.toShortString());
        }
        return hub;
    }
}
