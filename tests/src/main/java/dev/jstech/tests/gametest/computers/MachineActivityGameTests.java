/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.os.work.MachineActivity;
import dev.jstech.computers.os.work.MachineMeter;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What a machine's system monitors read of its disk, its line and its graphics card moves with what the machine does,
 * and is back at nothing once it does nothing more.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class MachineActivityGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos WHERE = new BlockPos(2, 2, 2);
    private static final ResourceLocation FRAMES_11 = ResourceLocation.fromNamespaceAndPath("jsc", "frames_11");
    private static final ResourceLocation PAINT = ResourceLocation.fromNamespaceAndPath("jsc", "paint");
    /* Long enough for the second something was done in to be the last whole one. */
    private static final int A_SECOND = 20;
    private static final long KB_PER_MB = 1_024L;

    private MachineActivityGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void meters_moveWithWhatTheMachineMovesAndRestWithIt(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(WHERE, FRAMES_11);
        helper.startSequence()
                .thenExecuteAfter(A_SECOND * 3, () -> {
                    MachineActivity.did(pc, MachineMeter.Work.DISK_WRITE, 8.0);
                    MachineActivity.did(pc, MachineMeter.Work.RECEIVED, 2.0);
                })
                .thenWaitUntil(() -> {
                    final MachineActivity.Moved moved = MachineActivity.lastSecond(pc);
                    helper.assertTrue(moved.written() == 8L * KB_PER_MB && moved.received() == 2L * KB_PER_MB,
                            "what was written and what came in; got " + moved);
                })
                .thenExecuteAfter(A_SECOND * 3, () -> helper.assertTrue(
                        MachineActivity.lastSecond(pc).equals(MachineActivity.Moved.NOTHING),
                        "a machine at rest moves nothing; got " + MachineActivity.lastSecond(pc)))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void startingAProgram_readsTheDiskAndCopiesToTheCard(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(WHERE, FRAMES_11);
        helper.startSequence()
                .thenExecuteAfter(A_SECOND * 3, () -> MachineActivity.started(pc, PAINT))
                .thenWaitUntil(() -> {
                    final MachineActivity.Moved moved = MachineActivity.lastSecond(pc);
                    helper.assertTrue(moved.read() > 0L && moved.copied() > 0L,
                            "its weight is read and its window copied to the card; got " + moved);
                })
                .thenExecute(() -> helper.assertTrue(MachineActivity.onItsCard(pc, 500) > 0,
                        "and what a program draws takes some of the card"))
                .thenSucceed();
    }
}
