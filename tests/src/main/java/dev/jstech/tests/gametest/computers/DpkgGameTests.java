/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.install.InstallerFlow;
import dev.jstech.computers.os.install.Installers;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestShell;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What a Debian does with no Mirror on its network, or no network at all: its {@code dpkg} knows what is installed
 * (computers/docs/design/programs.md), and its disc brings the desktops its installer offers.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class DpkgGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    private static final double RATE = 10.0;
    private static final BlockPos AT = new BlockPos(2, 2, 2);
    private static final String GAME = "jsc:minesweeper";

    private DpkgGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void dpkg_knowsWhatIsInstalledAndTakesItOff(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = on(helper, "debian");
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    computer.console().install(GAME);
                    holds(helper, computer, "dpkg -l", "ii  mines");
                    holds(helper, computer, "dpkg -s mines", "Status: install ok installed");
                    holds(helper, computer, "dpkg -L mines", "/usr/bin/mines");
                    holds(helper, computer, "dpkg -S /usr/bin/mines", "mines: /usr/bin/mines");
                    holds(helper, computer, "dpkg --print-architecture", "amd64");
                    holds(helper, computer, "dpkg -s nothing", "is not installed");
                    TestShell.shell(helper, computer, "dpkg -r mines");
                })
                // Taking a package off is a job of its own, as putting it in is.
                .thenWaitUntil(() -> helper.assertFalse(computer.console().isInstalled(GAME), "it is taken off"))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void dpkg_isOnlyOnTheSystemsWithApt(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = on(helper, "fedora");
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> holds(helper, computer, "dpkg -l", "not found"))
                .thenSucceed();
    }

    /** With no network, an installer read off its disc offers the desktops the disc carries; one off a wire, none. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void debiansDisc_offersItsDesktopsWithNoMirror(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = on(helper, "debian");
        final OsDef debian = OsRegistry.getOs(id("debian"));
        final InstallerFlow wire = Installers.beginning(computer, helper.getLevel(), debian, RATE);
        helper.assertTrue(wire.desktops().isEmpty(), "with nobody serving it, none");
        final InstallerFlow disc = Installers.beginning(computer, helper.getLevel(), debian, RATE, true);
        final List<String> offered = disc.desktops().stream().map(InstallerFlow.Desktop::id).toList();
        helper.assertTrue(offered.contains("jsc:gnome") && offered.contains("jsc:kde_plasma"),
                "its disc's: " + offered);
        helper.assertTrue(disc.has(InstallerFlow.OWN_DESKTOPS) && !disc.mirrorAnswers(), "and says they are its own");
        helper.succeed();
    }

    private static PersonalComputerBlockEntity on(final GameTestHelper helper, final String system) {
        return TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(AT, id(system));
    }

    private static ResourceLocation id(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }

    private static void holds(final GameTestHelper helper, final PersonalComputerBlockEntity computer,
                              final String line, final String words) {
        final List<String> said = TestShell.shell(helper, computer, line);
        helper.assertTrue(TestShell.says(said, words), line + " says " + words + "; got " + said);
    }
}
