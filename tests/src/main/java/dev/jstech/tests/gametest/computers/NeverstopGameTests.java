/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.rack.NeverstopFacts;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.ServerStacks;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Pakard's Neverstop server (computers/docs/design/servers-and-racks.md): two NS16200 in one rack pair and run in
 * step; when one goes down the other takes over and the failover is written down; NonStop OS runs on the NS16200
 * alone, and the NS16200 runs nothing else.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class NeverstopGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 40;
    /* The two servers' top rows: under the seeded 1U server, each 2U. */
    private static final int FIRST = 2;
    private static final int SECOND = 4;

    private NeverstopGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void neverstop_pairRunsInStepAndFailsOverWithNoLoss(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = pairedRack(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final NeverstopFacts first = rack.neverstopFacts(FIRST).orElseThrow();
                    helper.assertTrue(first.partnerU() == SECOND + 1,
                            "the NS16200 at 3U pairs with the one at 5U: " + first);
                    helper.assertTrue(first.state() == NeverstopFacts.State.IN_STEP, "and the two run in step");
                    helper.assertTrue(!first.failedOver(), "with no failover yet");
                    helper.assertTrue(rack.neverstopFacts(0).isEmpty(), "the ordinary server has no pair");
                    rack.setBayPower(SECOND, false);
                })
                .thenExecuteAfter(SETTLE, () -> {
                    final NeverstopFacts first = rack.neverstopFacts(FIRST).orElseThrow();
                    helper.assertTrue(rack.unitRunning(FIRST), "the partner goes on running");
                    helper.assertTrue(first.state() == NeverstopFacts.State.RUNNING_ALONE,
                            "and runs alone: " + first);
                    helper.assertTrue(first.failedOver() && first.downU() == SECOND + 1,
                            "the failover is written down, with the one that went down");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void nonStopOs_runsOnTheNs16200Alone(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = pairedRack(helper);
        helper.startSequence()
                .thenExecuteAfter(10, () -> {
                    final OsDef nonStop = OsRegistry.getOs(id("nonstop_os"));
                    final OsDef pkUx = OsRegistry.getOs(id("pk_ux_11i_v3"));
                    helper.assertTrue(nonStop != null && pkUx != null, "both systems are known");
                    helper.assertTrue(rack.unitHost(FIRST).runsSystem(nonStop), "NonStop OS runs on the NS16200");
                    helper.assertTrue(!rack.unitHost(FIRST).runsSystem(pkUx), "and nothing else does there");
                    helper.assertTrue(!rack.unitHost(0).runsSystem(nonStop), "nor does it run on another server");
                })
                .thenSucceed();
    }

    /* A running Mainframe, a cable, and a rack with its seeded server and two NS16200 under it. */
    private static ServerRackBlockEntity pairedRack(final GameTestHelper helper) {
        TestWorldBuilder.forGameTest(helper).placeRunningMainframe(new BlockPos(1, 2, 2));
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        final ServerRackBlockEntity rack = TestWorldBuilder.forGameTest(helper)
                .placeSeededRack(new BlockPos(3, 2, 2), Direction.EAST);
        rack.getServers().setStackInSlot(FIRST, ServerStacks.ns16200());
        rack.getServers().setStackInSlot(SECOND, ServerStacks.ns16200());
        return rack;
    }

    private static ResourceLocation id(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }
}
