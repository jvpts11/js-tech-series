/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.os.OpenWindow;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.StartFolder;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.program.StartUse;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * GameTests for what a machine keeps for its Start menu, the folder each program is in, and standing by: everything
 * open kept in memory with the machine off its network.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class StartMenuGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos PC = new BlockPos(2, 2, 2);
    private static final UUID SOMEBODY = new UUID(7L, 9L);
    private static final ResourceLocation FRAMES_XP = ResourceLocation.fromNamespaceAndPath("jsc", "frames_xp");

    private StartMenuGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 1200)
    public static void standBy_keepsTheWindowsAndWakesWithThem(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(PC, FRAMES_XP);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(up(pc), "the machine comes up"))
                .thenExecute(() -> {
                    pc.setOpenWindows(List.of(new OpenWindow("jsc:calculator", 10, 10, 120, 120, false, false, "", 1,
                            0)));
                    pc.standBy();
                    helper.assertTrue(pc.standingBy() && pc.isRunning(), "it stands by, still switched on");
                })
                .thenIdle(40)
                .thenExecute(() -> {
                    helper.assertTrue(pc.standingBy(), "it goes on standing by");
                    helper.assertTrue(pc.openWindows().size() == 1, "its windows are kept; got " + pc.openWindows());
                    helper.assertTrue(!pc.networkAttached(), "it is on no network while it does");
                    pc.togglePower();
                    helper.assertTrue(!pc.standingBy() && pc.isRunning(),
                            "its power button wakes it rather than switching it off");
                    helper.assertTrue(pc.openWindows().size() == 1, "with what it had open; got " + pc.openWindows());
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 1200)
    public static void standBy_endsWhenTheMachineIsSwitchedOff(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(PC, FRAMES_XP);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(up(pc), "the machine comes up"))
                .thenExecute(() -> {
                    pc.standBy();
                    pc.setPowered(false);
                    helper.assertTrue(!pc.standingBy() && !pc.isRunning(), "switched off, it stands by no more");
                    pc.setPowered(true);
                    helper.assertTrue(!pc.standingBy(), "and it comes back afresh");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 1200)
    public static void startUse_isKeptThroughASave(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(PC, FRAMES_XP);
        final StartUse use = pc.console().settings().startUse();
        pc.console().installNew("jsc:snake");
        pc.console().install("jsc:kubiki");
        helper.assertTrue(use.unopened().equals(List.of("jsc:snake")),
                "a program a person installed is new, and one the machine came with is not; got " + use.unopened());
        use.started(SOMEBODY, "jsc:calculator");
        use.started(SOMEBODY, "jsc:calculator");
        use.opened(SOMEBODY, "notes.txt");

        final CompoundTag saved = pc.saveWithoutMetadata(helper.getLevel().registryAccess());
        pc.console().settings().startUse().restore(SOMEBODY, Map.of(), List.of());
        pc.console().settings().startUse().restoreUnopened(List.of());
        pc.loadWithComponents(saved, helper.getLevel().registryAccess());

        final StartUse read = pc.console().settings().startUse();
        helper.assertTrue(read.startedBy(SOMEBODY).equals(Map.of("jsc:calculator", 2)),
                "how often each program was started comes back; got " + read.startedBy(SOMEBODY));
        helper.assertTrue(read.recentOf(SOMEBODY).equals(List.of("notes.txt")),
                "and the files opened last; got " + read.recentOf(SOMEBODY));
        helper.assertTrue(read.unopened().equals(List.of("jsc:snake")),
                "and the programs still new; got " + read.unopened());
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void startFolder_filesEveryProgramSomewhereThatExists(final GameTestHelper helper) {
        helper.assertTrue(folder("minesweeper").equals(StartFolder.GAMES), "the games stand together");
        helper.assertTrue(StartFolder.ACCESSORIES.equals(folder("device_manager").within()),
                "the system's tools are in Accessories");
        helper.assertTrue(folder("internet_expedition").equals(StartFolder.NONE), "the browser is outside them all");
        helper.assertTrue(folder("autodeck").equals(folder("craft_planner")), "a house's programs share its folder");
        for (final ProgramSpec spec : Programs.all()) {
            helper.assertTrue(StartFolder.of(spec) != null, spec.id() + " is in no folder");
        }
        helper.succeed();
    }

    private static StartFolder folder(final String program) {
        return StartFolder.of(Programs.get(ResourceLocation.fromNamespaceAndPath("jsc", program)));
    }

    private static boolean up(final PersonalComputerBlockEntity pc) {
        return pc.isRunning() && !pc.needsPost() && !pc.booting() && !pc.atBootMenu();
    }
}
