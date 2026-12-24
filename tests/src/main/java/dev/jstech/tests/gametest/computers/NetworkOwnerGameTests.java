/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.engine.EngineRole;
import dev.jstech.core.jstechseries.network.FailoverRole;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NetworkUuidState;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static dev.jstech.tests.testkit.computers.NetworkFixtures.networkOf;
import static dev.jstech.tests.testkit.computers.NetworkFixtures.placeRunningMainframe;
import static dev.jstech.tests.testkit.computers.NetworkFixtures.registryState;

/**
 * Whose a network is (computers/docs/design/computers.md): it keeps its id, and with it its name, its addresses and
 * its domains, whatever is cut, taken over, copied or broken, for as long as a Mainframe stands to run it.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class NetworkOwnerGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 8;
    /* Past the promotion delay of 60 ticks, with room for the takeover to settle. */
    private static final int PAST_THE_DELAY = 75;
    private static final BlockPos FIRST = new BlockPos(1, 2, 2);
    private static final BlockPos SECOND = new BlockPos(7, 2, 2);

    private NetworkOwnerGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void cableCut_afterATakeover_leavesTheNetworkItsOwn(final GameTestHelper helper) {
        final MainframeBlockEntity first = placeRunningMainframe(helper, FIRST);
        final MainframeBlockEntity standby = placeRunningMainframe(helper, SECOND);
        standby.toggleFailover();
        cables(helper);
        final NetworkUuid[] network = new NetworkUuid[1];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> network[0] = first.networkUuid())
                .thenExecute(() -> first.setPowered(false))
                .thenExecuteAfter(PAST_THE_DELAY, () -> helper.assertTrue(standby.failoverRole() == FailoverRole.ACTIVE
                        && network[0].equals(standby.networkUuid()), "the standby runs the network"))
                .thenExecute(() -> helper.setBlock(new BlockPos(4, 2, 2), Blocks.AIR))
                .thenExecuteAfter(SETTLE, () -> helper.assertTrue(network[0].equals(standby.networkUuid())
                        && network[0].equals(networkOf(helper, new BlockPos(6, 2, 2)).orElse(null)),
                        "with a cable cut it goes on running the same one, not one of its own nor none"))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void cableCut_afterASubframeTookOver_leavesTheNetworkItsOwn(final GameTestHelper helper) {
        final MainframeBlockEntity first = placeRunningMainframe(helper, FIRST);
        final MainframeBlockEntity subframe = placeRunningMainframe(helper, SECOND);
        subframe.setEngineRole(EngineRole.SUBFRAME);
        cables(helper);
        final NetworkUuid[] network = new NetworkUuid[1];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> network[0] = first.networkUuid())
                .thenExecute(() -> first.setPowered(false))
                .thenExecuteAfter(PAST_THE_DELAY, () -> helper.assertTrue(subframe.engineRole()
                        == EngineRole.ORCHESTRATOR && network[0].equals(subframe.nativeNetworkUuid()),
                        "the network is the one that took it over's"))
                .thenExecute(() -> helper.setBlock(new BlockPos(4, 2, 2), Blocks.AIR))
                .thenExecuteAfter(SETTLE, () -> helper.assertTrue(network[0].equals(subframe.networkUuid()),
                        "and stays so with a cable cut"))
                .thenExecute(() -> {
                    TestCables.lay(helper, new BlockPos(4, 2, 2), ComputingModule.HBW_CABLE);
                    first.setPowered(true);
                })
                .thenWaitUntil(() -> helper.assertTrue(first.engineRole() == EngineRole.SUBFRAME
                        && network[0].equals(first.networkUuid()) && !first.hasNetworkConflict()
                        && !network[0].equals(first.nativeNetworkUuid()),
                        "the one it was taken from comes back as its Subframe"))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void breakingASpareWhileTheOwnerIsOff_keepsTheNetwork(final GameTestHelper helper) {
        final MainframeBlockEntity owner = placeRunningMainframe(helper, FIRST);
        final MainframeBlockEntity spare = placeRunningMainframe(helper, SECOND);
        spare.setPowered(false);
        cables(helper);
        final MinecraftServer server = helper.getLevel().getServer();
        final String name = "Owner " + UUID.randomUUID().toString().substring(0, 6);
        final NetworkUuid[] network = new NetworkUuid[1];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    network[0] = owner.networkUuid();
                    NetworkNames.name(server, network[0], name);
                })
                .thenExecute(() -> owner.setPowered(false))
                .thenExecuteAfter(SETTLE, () -> helper.setBlock(SECOND, Blocks.AIR))
                .thenExecuteAfter(SETTLE, () -> helper.assertTrue(name.equals(NetworkNames.of(server, network[0])
                        .orElse("")) && registryState(helper, network[0]) != null,
                        "the network keeps its name while its Mainframe stands, off"))
                .thenExecute(() -> owner.setPowered(true))
                .thenWaitUntil(() -> helper.assertTrue(network[0].equals(owner.networkUuid()),
                        "which runs it again once it is on"))
                .thenExecute(() -> helper.setBlock(FIRST, Blocks.AIR))
                .thenExecuteAfter(SETTLE, () -> helper.assertTrue(registryState(helper, network[0]) == null
                        && NetworkNames.of(server, network[0]).isEmpty(), "with the last one broken it is gone"))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void failoverSwitchOfASubframe_leavesItsOrchestratorsNetwork(final GameTestHelper helper) {
        final MainframeBlockEntity owner = placeRunningMainframe(helper, FIRST);
        final MainframeBlockEntity subframe = placeRunningMainframe(helper, SECOND);
        subframe.setEngineRole(EngineRole.SUBFRAME);
        cables(helper);
        final MinecraftServer server = helper.getLevel().getServer();
        final String name = "Lent " + UUID.randomUUID().toString().substring(0, 6);
        final NetworkUuid[] network = new NetworkUuid[1];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    network[0] = owner.networkUuid();
                    helper.assertTrue(network[0].equals(subframe.networkUuid()), "the Subframe lends on it");
                    NetworkNames.name(server, network[0], name);
                })
                .thenExecute(subframe::toggleFailover)
                .thenExecuteAfter(SETTLE, () -> helper.assertTrue(network[0].equals(owner.networkUuid())
                        && name.equals(NetworkNames.of(server, network[0]).orElse(""))
                        && registryState(helper, network[0]) == NetworkUuidState.ACTIVE,
                        "the network and its name are the orchestrator's still"))
                .thenSucceed();
    }

    /** A base copied with its cables says the other's network: the copy lets it go, and breaking it frees nothing. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void copiedBase_runsAndEndsANetworkOfItsOwn(final GameTestHelper helper) {
        final MainframeBlockEntity first = placeRunningMainframe(helper, FIRST);
        final BlockPos firstCable = new BlockPos(1, 2, 3);
        TestCables.lay(helper, firstCable, ComputingModule.HBW_CABLE);
        final MainframeBlockEntity copy = TestWorldBuilder.forGameTest(helper).placeRunningMainframe(SECOND);
        final BlockPos copysCable = new BlockPos(7, 2, 3);
        final MinecraftServer server = helper.getLevel().getServer();
        final String name = "Copied " + UUID.randomUUID().toString().substring(0, 6);
        final NetworkUuid[] network = new NetworkUuid[1];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    network[0] = first.networkUuid();
                    NetworkNames.name(server, network[0], name);
                    copy.setPowered(false);
                    TestCables.lay(helper, copysCable, ComputingModule.HBW_CABLE);
                })
                .thenExecuteAfter(SETTLE, () -> {
                    final CompoundTag saved = first.saveWithFullMetadata(helper.getLevel().registryAccess());
                    copy.loadWithComponents(saved, helper.getLevel().registryAccess());
                    final long wire = TestCables.dataNumber(helper, copysCable).orElseThrow();
                    NetworkSystem.get(helper.getLevel()).connectivity().assignUuid(wire, network[0]);
                })
                .thenWaitUntil(() -> helper.assertTrue(copy.networkUuid() != null
                        && !network[0].equals(copy.networkUuid())
                        && !network[0].equals(networkOf(helper, copysCable).orElse(null)),
                        "the copy runs a network of its own, on its cables too"))
                .thenExecute(() -> helper.assertTrue(network[0].equals(first.networkUuid()),
                        "and the first the one it had"))
                .thenExecute(() -> helper.setBlock(SECOND, Blocks.AIR))
                .thenExecuteAfter(SETTLE, () -> helper.assertTrue(name.equals(NetworkNames.of(server, network[0])
                        .orElse("")) && network[0].equals(first.networkUuid()),
                        "with the copy broken, the first's name is its own still"))
                .thenSucceed();
    }

    private static void cables(final GameTestHelper helper) {
        for (int x = FIRST.getX() + 1; x < SECOND.getX(); x++) {
            TestCables.lay(helper, new BlockPos(x, 2, 2), ComputingModule.HBW_CABLE);
        }
    }
}
