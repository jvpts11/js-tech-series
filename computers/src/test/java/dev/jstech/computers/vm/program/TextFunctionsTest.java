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
import dev.jstech.computers.vm.listing.AsmReader;
import java.util.List;
import org.junit.jupiter.api.Test;

class TextFunctionsTest {

    private static final long ROOM = 256L * 1024;
    private static final int PLENTY = 2_000_000;
    private static final String PRELUDE = "using System.*; using System.IO.*; using System.Collections.*; "
            + "using System.Text.*; using Standard.Script; namespace Tests; ";

    @Test
    void split_splitsOnTheLetterACharIs() {
        final Process process = ran("""
                List<string> words = "run report now".Split(' ');
                Console.PrintLine(words[0] + "|" + words[1] + "|" + words[2] + " " + words.Count);
                """);
        assertEquals(Process.State.FINISHED, process.state(), () -> String.valueOf(process.message()));
        assertEquals(List.of("run|report|now 3"), process.console());
    }

    /** A program run to its end or its halt. */
    private static Process ran(final String body) {
        final SigmaCompiler.Result built = SigmaCompiler.compile(List.of(new SourceFile("Says.sgs", PRELUDE
                + "class Says : Script { public override void OnTick() { " + body + " } }")));
        assertTrue(built.ok(), () -> String.join("\n", built.lines()));
        final AsmReader reader = new AsmReader(built.assembly());
        final ProgramImage program = ProgramImage.of(reader.read());
        assertFalse(reader.hasProblems(), () -> String.valueOf(reader.problems()));
        final Process process = new Process(program, ROOM, IHost.still());
        process.begin(process.create(program.entryPoint()), "OnTick");
        process.step(PLENTY);
        return process;
    }
}
