/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ShellFamily;
import dev.jstech.computers.program.tty.ITtyProcess;
import dev.jstech.computers.program.tty.TtyScript;
import dev.jstech.computers.program.tty.TtyScriptProcess;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** A batch file one of whose lines leaves a tool running, as an install does, and a pipe given one. */
class BatchFileToolTest {

    private final List<String> done = new ArrayList<>();
    private final Fake computer = new Fake();
    private CliShell shell;

    /* How long the tool works, in ticks. */
    private static final int WORK = 10;

    @BeforeEach
    void setUp() {
        shell = new CliShell(List.of(new Verb("note", context -> done.add(context.arg(0))),
                new Verb("work", context -> context.out().start(new TtyScriptProcess(TtyScript.script()
                        .flood(WORK, WORK, index -> CliLine.plain("part " + index))
                        .effect(() -> done.add("work"))
                        .done())))), 52);
    }

    @Test
    void run_linesAfterAToolWaitForItToEnd() {
        computer.files.put("setup.bat", "note first\nwork\nnote second\nwork\nnote third\n");
        final ITtyProcess batch = shell.run("setup", computer).started();
        assertNotNull(batch, "the terminal is given what runs in front of it");
        assertEquals(List.of("first"), done);
        batch.begin(0L);
        batch.advance(WORK / 2, null);
        assertEquals(List.of("first"), done, "half way through the tool nothing after it has run");
        batch.advance(WORK, null);
        assertEquals(List.of("first", "work", "second"), done);
        assertFalse(batch.over(), "the second tool holds it now");
        batch.advance(3L * WORK, null);
        assertEquals(List.of("first", "work", "second", "work", "third"), done);
        assertTrue(batch.over());
    }

    @Test
    void run_interruptStopsTheLinesLeftToo() {
        computer.files.put("setup.bat", "work\nnote after\n");
        final ITtyProcess batch = shell.run("setup", computer).started();
        assertNotNull(batch);
        batch.begin(0L);
        batch.interrupt(1L, null);
        batch.advance(5L * WORK, null);
        assertTrue(batch.over());
        assertEquals(List.of(), done, "neither the tool's work nor what came after it");
    }

    @Test
    void run_aFileWithNoToolLeavesNothingRunning() {
        computer.files.put("setup.bat", "note first\nnote second\n");
        assertNull(shell.run("setup", computer).started());
        assertEquals(List.of("first", "second"), done);
    }

    @Test
    void run_aFileThatCallsItselfPastAToolStillEnds() {
        computer.files.put("setup.bat", "work\nsetup\n");
        final ITtyProcess batch = shell.run("setup", computer).started();
        assertNotNull(batch);
        batch.begin(0L);
        for (long tick = 1L; tick < 100L * WORK && !batch.over(); tick++) {
            batch.advance(tick, null);
        }
        assertTrue(batch.over(), "it is stopped as deep as batch files may call one another");
    }

    @Test
    void run_aToolInAPipeIsRefusedAndNotRun() {
        final CliShell.Response said = shell.run("work | note", computer);
        assertNull(said.started());
        assertTrue(said.lines().stream().anyMatch(line -> line.style() == CliStyle.ERROR
                && line.text().contains("work")), "it is said why: " + said.lines());
        assertEquals(List.of(), done, "and nothing after it on the line runs");
    }

    /** A command of the test's own, on every computer. */
    private record Verb(String name, IDone does) implements ICliCommand {

        @Override
        public CommandScope scope() {
            return CommandScope.everywhere();
        }

        @Override
        public boolean available(final ICliComputer on) {
            return true;
        }

        @Override
        public Text summary() {
            return Text.literal(name);
        }

        @Override
        public void run(final CliContext context) {
            does.run(context);
        }
    }

    /** What a command of the test's own does. */
    @FunctionalInterface
    private interface IDone {

        void run(CliContext context);
    }

    /** An MC-DOS machine with files and nothing else. */
    private static final class Fake implements ICliComputer {

        private final Map<String, String> files = new LinkedHashMap<>();

        @Override
        public Platform platform() {
            return Platform.MC_DOS;
        }

        @Override
        public ShellFamily shellFamily() {
            return ShellFamily.DOS;
        }

        @Override
        public boolean hasFiles() {
            return true;
        }

        @Override
        public FsResult readFile(final String path) {
            final String held = files.get(path);
            return held == null ? FsResult.fail("no such file: " + path) : FsResult.content(held);
        }
    }
}
