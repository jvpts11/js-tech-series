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
import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.rack.NeverstopFacts;
import dev.jstech.computers.sigma.SigmaCompiler;
import dev.jstech.computers.sigma.SourceFile;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.EraParts;
import dev.jstech.tests.testkit.computers.ServerStacks;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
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
    /* A process that keeps running, a transaction at a time, until its server is switched off. */
    private static final String KEEPER = """
            using System.*;
            using System.Threading.*;
            namespace Programs;
            class Keeper {
                static void Main() {
                    int done = 0;
                    while (true) {
                        done++;
                        Thread.Sleep(5);
                    }
                }
            }
            """;

    private NeverstopGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void neverstop_pairRunsInStepAndFailsOverWithNoLoss(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = pairedRack(helper);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(rack.neverstopFacts(FIRST).orElseThrow().state()
                        == NeverstopFacts.State.IN_STEP, "the two run in step once NonStop OS is up on both"))
                .thenExecuteAfter(SETTLE, () -> {
                    final NeverstopFacts first = rack.neverstopFacts(FIRST).orElseThrow();
                    helper.assertTrue(first.partnerU() == SECOND + 1,
                            "the NS16200 at 3U pairs with the one at 5U: " + first);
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
                    helper.assertTrue(rack.neverstopFacts(SECOND).orElseThrow().state() == NeverstopFacts.State.DOWN,
                            "and the one that fell says its partner runs");
                })
                .thenSucceed();
    }

    /** Two of them switched on with no system, or both off, are a pair of which neither runs. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void neverstop_withNoSystemOrOffNeitherRuns(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = rackOfTwo(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(rack.unitRunning(FIRST) && rack.unitRunning(SECOND), "both are switched on");
                    helper.assertTrue(rack.neverstopFacts(FIRST).orElseThrow().state()
                            == NeverstopFacts.State.NEITHER_RUNS, "with no system, neither runs");
                    rack.setBayPower(FIRST, false);
                    rack.setBayPower(SECOND, false);
                })
                .thenExecuteAfter(SETTLE, () -> helper.assertTrue(rack.neverstopFacts(FIRST).orElseThrow().state()
                        == NeverstopFacts.State.NEITHER_RUNS, "nor off"))
                .thenSucceed();
    }

    /** Each server checkpoints its processes onto its partner; when one falls, the partner runs them on. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void neverstop_partnerTakesOverTheFallenServersProcesses(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = pairedRack(helper);
        final int[] before = {0};
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(rack.neverstopFacts(FIRST).orElseThrow().state()
                        == NeverstopFacts.State.IN_STEP, "the two run in step"))
                .thenExecuteAfter(SETTLE, () -> {
                    final SigmaCompiler.Result built = SigmaCompiler.compile(List.of(new SourceFile("Keeper.sgs",
                            KEEPER)));
                    helper.assertTrue(built.ok(), "the keeper compiles: " + String.join("\n", built.lines()));
                    helper.assertTrue(rack.unitHost(SECOND).programs().start("keeper.asm", built.assembly(), 1, rack)
                            .ok(), "the keeper runs on the second NS16200");
                })
                .thenWaitUntil(() -> helper.assertTrue(rack.neverstopFacts(SECOND).orElseThrow().checkpoints() > 0
                                && rack.neverstopFacts(FIRST).orElseThrow().checkpoints() > 0,
                        "both have sent checkpoints to their partner"))
                .thenExecute(() -> {
                    helper.assertTrue(rack.unitHost(SECOND).programs().view().size() == 1,
                            "the keeper still runs on the second NS16200");
                    // What a checkpoint catches of it reads back as a program, as the partner will read it.
                    final CompoundTag caught = new CompoundTag();
                    rack.unitHost(SECOND).programs().save(caught);
                    final MachinePrograms probe = new MachinePrograms();
                    probe.load(caught, rack);
                    helper.assertTrue(probe.view().size() == 1, "a checkpoint of the keeper reads back; "
                            + caught.getList("Programs", Tag.TAG_COMPOUND).size() + " saved, " + probe.view().size()
                            + " read");
                })
                // Three checkpoints more: a process only has a copy on the partner once a checkpoint has caught it.
                .thenIdle(30)
                .thenExecute(() -> {
                    before[0] = rack.unitHost(FIRST).programs().view().size();
                    rack.setBayPower(SECOND, false);
                })
                .thenWaitUntil(() -> helper.assertTrue(rack.unitHost(FIRST).programs().view().size() == before[0] + 1,
                        "the partner runs the keeper on from its last checkpoint; it runs "
                                + rack.unitHost(FIRST).programs().view().size() + " programs; "
                                + rack.neverstopFacts(FIRST).orElseThrow()))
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

    /* The same rack with NonStop OS on both of the pair, each on a disk of its own. */
    private static ServerRackBlockEntity pairedRack(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = rackOfTwo(helper);
        for (final int row : new int[] {FIRST, SECOND}) {
            helper.assertTrue(rack.insertDrive(row, new ItemStack(EraParts.smallestDiskFor(HardwareEra.TRANSITION)))
                    && rack.unitHost(row).installOs(id("nonstop_os")), "NonStop OS goes on the server at row " + row);
        }
        return rack;
    }

    /* A running Mainframe, a cable, and a rack with its seeded server and two NS16200 under it. */
    private static ServerRackBlockEntity rackOfTwo(final GameTestHelper helper) {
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
