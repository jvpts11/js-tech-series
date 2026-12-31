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
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.remote.ServerControllers;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A server's management controller (computers/docs/design/programs.md): it answers at {@code <server>-mgmt} on the
 * server's network, says how the server stands, and powers it off and on, the server off or not.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ServerControllerGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;

    private ServerControllerGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void controller_answersForItsServerAndPowersIt(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe =
                TestWorldBuilder.forGameTest(helper).placeRunningMainframe(new BlockPos(1, 2, 2));
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        final ServerRackBlockEntity rack = TestWorldBuilder.forGameTest(helper)
                .placeSeededRack(new BlockPos(3, 2, 2), Direction.EAST);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final String hostname = rack.hostnameOf(0);
                    helper.assertTrue(!hostname.isBlank(), "the rack's server has a hostname");
                    helper.assertTrue(ServerControllers.find(helper.getLevel(), mainframe, "nobody-mgmt").isEmpty(),
                            "no controller answers for a server that is not there");
                    final Optional<ServerControllers.Found> found = ServerControllers.find(helper.getLevel(),
                            mainframe, hostname + ServerControllers.SUFFIX);
                    helper.assertTrue(found.isPresent(), "the server's controller answers at " + hostname + "-mgmt");
                    helper.assertTrue(ServerControllers.stateOf(helper.getLevel(), found.get()).powered(),
                            "and says the server's power is on");
                    final ServerControllers.State state = ServerControllers.stateOf(helper.getLevel(), found.get());
                    helper.assertValueEqual((long) state.disks(), rack.unitHost(0).diskStacks().stream()
                            .filter(disk -> !disk.isEmpty()).count(), "the disks it counts, its empty bays left out");
                    helper.assertFalse(state.readings().processor().isEmpty(), "it names the processor");
                    helper.assertTrue(state.readings().watts() > 0, "and what the server draws");
                    ServerControllers.act(found.get(), ServerControllers.Action.POWER_OFF);
                    helper.assertTrue(!rack.bayPowerOn(0), "Power off turns the server off");
                    helper.assertTrue(!ServerControllers.stateOf(helper.getLevel(), found.get()).powered(),
                            "the controller still answers with it off, and says so");
                    helper.assertValueEqual(screenOf(helper, found.get()), ServerControllers.Screen.DARK,
                            "the console of a server that is off");
                    ServerControllers.act(found.get(), ServerControllers.Action.POWER_ON);
                    helper.assertTrue(rack.bayPowerOn(0), "Power on turns it on again");
                    helper.assertValueEqual(screenOf(helper, found.get()), ServerControllers.Screen.SELF_TEST,
                            "the console of a server just switched on, whose system is not up yet");
                })
                .thenSucceed();
    }

    /** A server long switched off is no computer of the network any more, and its controller still answers for it. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void controller_isFoundByItsNameWithItsServerLongOff(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe =
                TestWorldBuilder.forGameTest(helper).placeRunningMainframe(new BlockPos(1, 2, 2));
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        final ServerRackBlockEntity rack = TestWorldBuilder.forGameTest(helper)
                .placeSeededRack(new BlockPos(3, 2, 2), Direction.EAST);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> rack.setBayPower(0, false))
                .thenExecuteAfter(SETTLE, () -> {
                    final String hostname = rack.hostnameOf(0);
                    helper.assertTrue(HostIndex.hostnameOf(helper.getLevel(), mainframe.networkUuid(), hostname)
                            .isEmpty(), "a server that is off left the network");
                    final Optional<ServerControllers.Found> found = ServerControllers.find(helper.getLevel(),
                            mainframe, hostname + ServerControllers.SUFFIX);
                    helper.assertTrue(found.isPresent(), "its controller answers all the same");
                    ServerControllers.act(found.get(), ServerControllers.Action.POWER_ON);
                    helper.assertTrue(rack.bayPowerOn(0), "and switches it on again");
                })
                .thenSucceed();
    }

    private static ServerControllers.Screen screenOf(final GameTestHelper helper,
                                                     final ServerControllers.Found found) {
        return ServerControllers.stateOf(helper.getLevel(), found).screen();
    }
}
