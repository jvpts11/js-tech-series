/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.sigma.SigmaCompiler;
import dev.jstech.computers.sigma.SourceFile;
import dev.jstech.computers.vm.listing.AsmProgram;
import dev.jstech.computers.vm.listing.AsmReader;
import dev.jstech.computers.vm.listing.ListingProblem;
import dev.jstech.core.text.Text;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * What a save holds of a program that never frees what it makes: the language has no collector, so such a program
 * holds every text it ever put together, and a save that wrote them all grew with the world's age. A save holds what
 * the program can still reach, and counts the rest.
 */
class SnapshotUnreachedTest {

    private static final long ROOM = 256L * 1024;
    private static final int PLENTY = 5_000_000;
    /* How many instructions run between two saves, and how many saves a program is given to end in. */
    private static final int SLICE = 250;
    private static final int PATIENCE = 20_000;
    private static final String PRELUDE = "using System.*; using System.IO.*; using System.Collections.*; "
            + "using System.Utils.*; using System.Machine.*; using System.Network.*; using System.Operations.*; "
            + "using System.Execution.*; namespace Tests; ";

    @Test
    void save_doesNotGrowWithWhatTheProgramDroppedAndNeverFreed() {
        final Process few = straight(dropping(40));
        final Process many = straight(dropping(1_200));
        assertEquals(Process.State.FINISHED, many.state(), () -> String.valueOf(many.message()));
        assertTrue(many.heap().used() > few.heap().used(), "the texts never freed are still held");

        assertEquals(few.save().heap().held().size(), many.save().heap().held().size(),
                "a save holds as many things after thirty times the texts made and dropped");
    }

    @Test
    void save_bringsBackEveryByteHeldOnTheLineThatMadeIt() {
        final ProgramImage program = dropping(300);
        final Process process = straight(program);

        final Process back = Process.restore(program, process.save(), IHost.still());

        assertEquals(process.heap().used(), back.heap().used());
        assertEquals(english(process.heap().liveByLine()), english(back.heap().liveByLine()));
        assertEquals(process.save().heap(), back.save().heap(), "what comes back is put away the same again");
    }

    @Test
    void save_keepsWhatTheProgramStillReaches() {
        final ProgramImage program = load("""
                        List<string> kept = new List<string>();
                        int letters = 0;
                        for (int i = 0; i < 50; i++) {
                            string dropped = "gone " + i;
                            letters = letters + dropped.Length;
                            kept.Add("row " + i);
                        }
                        Console.PrintLine(kept.Count + " " + kept[49]);
                """);
        Process process = new Process(program, ROOM, IHost.still());
        process.begin(process.create(program.entryPoint()), "OnTick");
        // Put away and read back every few instructions, with the list half filled and texts dropped behind it.
        for (int i = 0; i < PATIENCE && process.state() == Process.State.RUNNING; i++) {
            process.step(7);
            process = Process.restore(program, process.save(), IHost.still());
        }

        assertEquals(List.of("50 row 49"), process.console(), String.valueOf(process.message()));
    }

    @Test
    void save_leavesAProgramThatNeverFreesToRunOutWhereItWouldHave() {
        final ProgramImage program = load("""
                        int made = 0;
                        while (true) {
                            made = made + 1;
                            string dropped = "one more " + made;
                            made = made + dropped.Length - dropped.Length;
                        }
                """);
        final Process straight = straight(program);
        assertEquals(Process.State.HALTED, straight.state());

        Process saved = new Process(program, ROOM, IHost.still());
        saved.begin(saved.create(program.entryPoint()), "OnTick");
        int biggest = 0;
        for (int i = 0; i < PATIENCE && saved.state() == Process.State.RUNNING; i++) {
            saved.step(SLICE);
            final Snapshot shot = saved.save();
            biggest = Math.max(biggest, shot.heap().held().size());
            saved = Process.restore(program, shot, IHost.still());
        }

        assertEquals(Process.State.HALTED, saved.state());
        assertEquals(straight.message().english(), saved.message().english(),
                "it runs out of the same memory, on the same lines, saved and read back all the way");
        assertTrue(biggest < 64, "no save on the way held what was dropped; the biggest held " + biggest);
    }

    private static List<String> english(final List<Text> lines) {
        return lines.stream().map(Text::english).toList();
    }

    /* A program that puts together that many texts and keeps none. */
    private static ProgramImage dropping(final int texts) {
        return load("        int letters = 0;\n        for (int i = 0; i < " + texts + "; i++) {\n"
                + "            string dropped = \"row \" + i;\n            letters = letters + dropped.Length;\n"
                + "        }");
    }

    private static ProgramImage load(final String body) {
        final SigmaCompiler.Result built = SigmaCompiler.compile(List.of(new SourceFile("Monitor.sgs", PRELUDE
                + "class Monitor : IScript {\n"
                + "    public void OnInit() { }\n"
                + "    public void OnTick() {\n" + body + "\n    }\n"
                + "    public void OnDestroy() { }\n}\n")));
        assertTrue(built.ok(), () -> String.join("\n", built.lines()));
        final AsmReader reader = new AsmReader(built.assembly());
        final AsmProgram program = reader.read();
        assertFalse(reader.hasProblems(), () -> String.join("\n",
                reader.problems().stream().map(ListingProblem::format).toList()));
        return ProgramImage.of(program);
    }

    private static Process straight(final ProgramImage program) {
        final Process process = new Process(program, ROOM, IHost.still());
        process.begin(process.create(program.entryPoint()), "OnTick");
        process.step(PLENTY);
        return process;
    }
}
