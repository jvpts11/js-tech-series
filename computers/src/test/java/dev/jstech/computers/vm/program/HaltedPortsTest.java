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
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * The ports of a program that stopped on a mistake or ended itself: it answers nothing any more, so it has none,
 * whoever calls them is refused, and they are free for another program or for the same one run again.
 */
class HaltedPortsTest {

    private static final long ROOM = 64L * 1024;
    private static final int PLENTY = 100_000;
    private static final int PORT = 7000;
    private static final String PRELUDE = "using System.*; using System.IO.*; using System.Collections.*; "
            + "using System.Utils.*; using System.Machine.*; using System.Network.*; using System.Operations.*; "
            + "using System.Execution.*; namespace Tests; ";

    @Test
    void holdsPort_isTrueOfAProgramThatListensAndGoesOn() {
        final Process process = run("");

        assertEquals(Process.State.FINISHED, process.state(), () -> String.valueOf(process.message()));
        assertTrue(process.holdsPort(PORT, false));
        assertEquals(List.of(PORT), process.openPorts(false));
        assertTrue(process.listensToNetwork());
    }

    @Test
    void holdsPort_isFalseOnceTheProgramStoppedOnAMistake() {
        final Process process = run("""
                        List<string> names = new List<string>();
                        List<string> also = names;
                        dispose names;
                        also.Add("late");
                """);

        assertEquals(Process.State.HALTED, process.state());
        assertFalse(process.holdsPort(PORT, false), "a stopped program's port is nobody's");
        assertEquals(List.of(), process.openPorts(false));
        assertFalse(process.listensToNetwork());
    }

    @Test
    void holdsPort_isFalseOnceTheProgramEndedItself() {
        final Process process = run("Program.Exit(0);");

        assertFalse(process.holdsPort(PORT, false), "a program that ended leaves its port");
        assertEquals(List.of(), process.openPorts(false));
        assertFalse(process.listensToNetwork());
    }

    /* A program that listens on the port and then does {@code after}. */
    private static Process run(final String after) {
        final SigmaCompiler.Result built = SigmaCompiler.compile(List.of(new SourceFile("Monitor.sgs", PRELUDE
                + "class Monitor : IScript {\n"
                + "    public void OnInit() { }\n"
                + "    public void OnTick() {\n"
                + "        Port.Listen(" + PORT + ", c => Console.PrintLine(\"took \" + c.Remote));\n"
                + after + "\n    }\n"
                + "    public void OnDestroy() { }\n}\n")));
        assertTrue(built.ok(), () -> String.join("\n", built.lines()));
        final AsmReader reader = new AsmReader(built.assembly());
        final AsmProgram listing = reader.read();
        assertFalse(reader.hasProblems(), () -> String.join("\n",
                reader.problems().stream().map(ListingProblem::format).toList()));
        final ProgramImage program = ProgramImage.of(listing);
        final Process process = new Process(program, ROOM, IHost.still());
        process.begin(process.create(program.entryPoint()), "OnTick");
        process.step(PLENTY);
        return process;
    }
}
