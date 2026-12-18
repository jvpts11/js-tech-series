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
import dev.jstech.computers.os.install.InstallerFlow;
import dev.jstech.computers.os.install.Installers;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TerminalAt;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A computer's one name: the one it was given on its own screen is the one its system is installed under, and the one
 * its Command Prompt answers {@code hostname} with.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class MachineNameGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos AT = new BlockPos(4, 2, 4);
    private static final ResourceLocation FRAMES_10 = ResourceLocation.fromNamespaceAndPath("jsc", "frames_10");

    private MachineNameGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void hostname_atFramesCommandPrompt_printsTheHostnameNotTheDescription(
            final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(AT, FRAMES_10);
        pc.setCustomName("Carbon PC");
        final TerminalAt term = new TerminalAt(pc, helper.getLevel());
        helper.startSequence()
                .thenExecute(() -> {
                    final String auto = term.type("hostname");
                    helper.assertTrue(auto.contains("pc-") && !auto.contains("carbon"),
                            "the name given the machine is its description; the hostname is automatic; got " + auto);
                    helper.assertTrue(pc.console().setChosenHostname("carbon-pc"), "a hostname is set in the system");
                    final String said = term.type("hostname");
                    helper.assertTrue(said.contains("carbon-pc"),
                            "Frames' Command Prompt answers hostname with the computer's hostname; got " + said);
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void install_suggestsTheComputersOwnName_notOneItsDiskBrought(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(AT, FRAMES_10);
        pc.setCustomName("carbon-pc");
        // The disk's console still names the computer it came from.
        pc.console().setComputerName("vinyl-rw-pc");
        final InstallerFlow flow = Installers.beginning(pc, helper.getLevel(), OsRegistry.getOs(FRAMES_10), 1.0);
        helper.assertTrue("carbon-pc".equals(flow.computerName()),
                "a new system is installed under the computer's own name; it suggests " + flow.computerName());
        helper.succeed();
    }
}
