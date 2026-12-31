/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.machine.MachineJournals;
import dev.jstech.computers.os.journal.JournalEntry;
import dev.jstech.computers.os.journal.JournalLines;
import dev.jstech.computers.os.journal.JournalMark;
import dev.jstech.computers.os.journal.JournalSource;
import dev.jstech.computers.os.journal.MachineJournal;
import dev.jstech.core.text.Text;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TerminalAt;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A machine's journal tells its runs apart: when its system came up, whether it was shut down or lost its power, and
 * what was written in between. It outlives the machine's saving, keeps no more than it may, and is read at the prompt.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class MachineJournalGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos WHERE = new BlockPos(2, 2, 2);
    private static final String SYSTEM = "Debian";
    private static final ResourceLocation DEBIAN = ResourceLocation.fromNamespaceAndPath("jsc", "debian");

    private MachineJournalGameTests() {
    }

    @GameTest(template = ARENA)
    public static void journal_tellsAShutdownFromAPowerCut(final GameTestHelper helper) {
        final MachineJournal journal = new MachineJournal();
        journal.cameUp(100L, SYSTEM);
        journal.goodbye(200L, false);
        // What is said of a run that already ended changes nothing.
        journal.fell(210L, Text.literal("the power went out"));
        journal.cameUp(300L, SYSTEM);
        journal.fell(400L, Text.literal("the power went out"));
        journal.cameUp(500L, SYSTEM);
        final List<JournalLines.Run> runs = JournalLines.runs(journal.entries());
        helper.assertTrue(runs.size() == 3 && journal.boot() == 3, "three runs; got " + runs);
        helper.assertTrue(runs.getFirst().end().mark() == JournalMark.DOWN, "the first ended with a shutdown");
        helper.assertTrue(runs.get(1).end().mark() == JournalMark.FELL, "the second fell");
        helper.assertTrue(runs.getLast().end() == null, "the third is still under way");
        helper.assertTrue(runs.getLast().first().level() == EventLevel.WARN,
                "and it begins by saying the one before was not shut down");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void journal_isAsItWasOnceTheMachineIsLoadedAgain(final GameTestHelper helper) {
        final MachineJournal journal = new MachineJournal();
        journal.cameUp(100L, SYSTEM);
        journal.note(150L, EventLevel.ERROR, JournalSource.SERVICE, "nginx", Text.literal("the port is taken"));
        final CompoundTag tag = new CompoundTag();
        journal.save(tag);
        final MachineJournal back = new MachineJournal();
        back.load(tag);
        helper.assertTrue(back.entries().equals(journal.entries()), "the same lines; got " + back.entries());
        helper.assertTrue(back.open() && back.boot() == 1, "in a run that is still under way");
        final CompoundTag none = new CompoundTag();
        new MachineJournal().save(none);
        helper.assertTrue(none.isEmpty(), "an empty one writes nothing");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void journal_letsItsOldestLinesGo(final GameTestHelper helper) {
        final MachineJournal journal = new MachineJournal();
        journal.cameUp(0L, SYSTEM);
        for (int i = 0; i < MachineJournal.MOST + 5; i++) {
            journal.note(i, EventLevel.INFO, JournalSource.SYSTEM, "", Text.literal("line " + i));
        }
        final List<JournalEntry> kept = journal.entries();
        helper.assertTrue(kept.size() == MachineJournal.MOST, "no more than it may keep; got " + kept.size());
        helper.assertTrue(kept.getLast().words().english().equals("line " + (MachineJournal.MOST + 4))
                && kept.getFirst().words().english().equals("line 5"), "the oldest went first");
        helper.succeed();
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void journalctl_readsTheRunsOfItsMachine(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(WHERE, DEBIAN);
        helper.startSequence()
                .thenExecuteAfter(5, () -> {
                    final MachineJournal journal = MachineJournals.of(pc);
                    journal.clear();
                    journal.cameUp(100L, SYSTEM);
                    journal.note(150L, EventLevel.ERROR, JournalSource.SERVICE, "nginx",
                            Text.literal("the port is taken"));
                    journal.goodbye(200L, true);
                    journal.cameUp(300L, SYSTEM);
                    final TerminalAt terminal = new TerminalAt(pc, helper.getLevel());
                    final String all = terminal.type("journalctl");
                    helper.assertTrue(all.contains("the port is taken") && all.contains(SYSTEM + " is up."),
                            "all of it; got " + all);
                    final String now = terminal.type("journalctl -b");
                    helper.assertTrue(now.contains(SYSTEM + " is up.") && !now.contains("the port is taken"),
                            "-b reads this run alone; got " + now);
                    final String before = terminal.type("journalctl -b -1");
                    helper.assertTrue(before.contains("the port is taken"), "and -b -1 the one before; got " + before);
                })
                .thenSucceed();
    }
}
