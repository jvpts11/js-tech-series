/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.framer.Framer;
import dev.jstech.computers.os.install.SetupGate;
import dev.jstech.core.text.Text;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Framer (computers/docs/design/programs.md) runs on Linux the Frames programs its machine has: the ones every Frames
 * comes with, and the ones installed there, whose setups run through it. A Linux without it takes no Frames setup.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class FramerGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    private static final ResourceLocation DEBIAN = jsc("debian");
    private static final ResourceLocation FRAMES_ONLY = jsc("pc_elsewhere");

    private FramerGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void framer_runsOnlyTheFramesProgramsItsMachineHas(final GameTestHelper helper) {
        final PersonalComputerBlockEntity machine = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(new BlockPos(2, 2, 2), DEBIAN);
        final ProgramSpec elsewhere = OsRegistry.getProgram(FRAMES_ONLY);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(SetupGate.refusal(machine, elsewhere, false, true).isPresent(),
                            "a Linux without Framer takes no Frames setup");
                    helper.assertTrue(Framer.runsOn(machine).isEmpty(), "and has nothing that runs a Frames program");
                    machine.console().install(Framer.ID);
                    final List<String> before = Framer.runsOn(machine);
                    helper.assertTrue(!before.isEmpty() && before.stream().allMatch(id -> comesWithFrames(id)
                            || machine.console().isInstalled(id)),
                            "Framer runs what comes with Frames and what is installed, nothing else; got " + before);
                    helper.assertTrue(!before.contains(FRAMES_ONLY.toString()), "a program not installed is not run");
                    final Optional<Text> refusal = SetupGate.refusal(machine, elsewhere, false, true);
                    helper.assertTrue(refusal.isEmpty(), "with Framer its setup is taken; refused with " + refusal);
                    machine.console().install(FRAMES_ONLY.toString());
                    helper.assertTrue(Framer.runsOn(machine).contains(FRAMES_ONLY.toString()),
                            "and once installed Framer runs it");
                })
                .thenSucceed();
    }

    private static boolean comesWithFrames(final String program) {
        return OsRegistry.getProgram(ResourceLocation.parse(program)).preinstalled();
    }

    private static ResourceLocation jsc(final String path) {
        return ResourceLocation.fromNamespaceAndPath("jsc", path);
    }
}
