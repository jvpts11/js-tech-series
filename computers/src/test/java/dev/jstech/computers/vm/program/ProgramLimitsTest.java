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
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.sigma.SigmaCompiler;
import dev.jstech.computers.sigma.SourceFile;
import dev.jstech.computers.vm.listing.AsmReader;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;

/** What a program cannot make the machine running the game do, however it is written. */
class ProgramLimitsTest {

    private static final long ROOM = 4L << 20;
    private static final int A_TICK = 200_000;
    private static final int PLENTY = 4_000_000;
    private static final String PRELUDE = "using System.*; using System.IO.*; using System.Collections.*; "
            + "using System.Text.*; using System.Threading.*; using Standard.Script; namespace Tests; ";

    @Test
    void contains_onTextsMadeToBeSlow_isPaidForByWhatItReads() {
        final Process process = loaded("", """
                string s = "a";
                for (int i = 0; i < 17; i++) { s = s + s; }
                string t = s.Substring(0, 60000) + "b";
                int turns = 0;
                while (turns < 100000) {
                    if (s.Contains(t)) { Console.PrintLine("never"); }
                    turns++;
                }
                """);

        final int used = assertTimeoutPreemptively(Duration.ofSeconds(20), () -> process.step(A_TICK));

        assertTrue(used >= A_TICK, "the tick's instructions went on reading, used " + used);
        assertEquals(Process.State.RUNNING, process.state(), () -> String.valueOf(process.message()));
    }

    @Test
    void stringify_ofAListThatHoldsItselfTwice_stopsTheProgram() {
        final Process process = assertTimeoutPreemptively(Duration.ofSeconds(20), () -> ran("", """
                List<object> l = new List<object>();
                l.Add(l);
                l.Add(l);
                Console.PrintLine(Json.Stringify(l));
                """));

        assertEquals(Process.State.HALTED, process.state());
    }

    @Test
    void equals_ofLongChainsOfRecords_neverRunsOutOfStack() {
        final Process process = ran("record Node(Node Next, int V);", """
                Node a = null;
                Node b = null;
                for (int i = 0; i < 20000; i++) { a = new Node(a, i); b = new Node(b, i); }
                Console.PrintLine(a == b ? "same" : "not");
                """);

        assertEquals(List.of("same"), process.console(), () -> String.valueOf(process.message()));
    }

    @Test
    void threads_pastTheMost_areRefused() {
        final Process process = ran("", """
                for (int i = 0; i < 200; i++) {
                    Thread t = Thread.Start(() => { Thread.Sleep(100000); });
                }
                """);

        assertEquals(Process.State.HALTED, process.state());
        assertTrue(process.threads() <= CallDispatch.MOST_THREADS, "it has " + process.threads());
    }

    @Test
    void fields_andArrays_startAsTheirTypesDo() {
        final Process process = ran("enum Side { LEFT, RIGHT } class Tally { public int Count; "
                + "public static long Total; public bool On; public string Name; public Side At; }", """
                Tally tally = new Tally();
                int[] seen = new int[3];
                bool zeroed = tally.Count == 0 && Tally.Total == 0 && !tally.On && tally.Name == null;
                Console.PrintLine(zeroed ? "yes" : "no");
                Console.PrintLine("total " + tally.Count + " " + seen[1]);
                Console.PrintLine(seen[2] == 0 && tally.At == Side.LEFT ? "yes" : "no");
                """);

        assertEquals(List.of("yes", "total 0 0", "yes"), process.console(), () -> String.valueOf(process.message()));
    }

    @Test
    void constructors_ofAsManyArguments_areToldApartByTheirTypes() {
        final Process process = ran("class Money { public string Said; public Money(int cents) { Said = \"cents\"; } "
                + "public Money(string text) { Said = \"text\"; } }", """
                Console.PrintLine(new Money("5,50").Said + " " + new Money(550).Said);
                """);

        assertEquals(List.of("text cents"), process.console(), () -> String.valueOf(process.message()));
    }

    @Test
    void save_keepsWhatABuilderAppendedAndAnArrayOfNumbers() {
        final ProgramImage program = built("", """
                StringBuilder sb = new StringBuilder();
                sb.AppendLine("one");
                int[] table = new int[50000];
                table[49999] = 7;
                Yield();
                sb.AppendLine("two");
                Console.PrintLine(sb.ToString().Length + " " + table[49999]);
                """.replace("Yield();", "Thread.Sleep(1);"));
        final Process process = new Process(program, ROOM, IHost.still());
        process.begin(process.create(program.entryPoint()), "OnTick");
        process.step(PLENTY);
        assertTrue(process.console().isEmpty(), "it is asleep half way");

        final Snapshot shot = process.save();
        final Process back = Process.restore(program, shot, IHost.still());

        assertTrue(shot.heap().held().stream().anyMatch(Snapshot.IHeld.Packed.class::isInstance),
                "the array is written as the numbers it is");
        assertEquals(shot, back.save(), "what comes back is what was put away");
    }

    @Test
    void json_andCsv_ofRowsSharedAMillionTimes_stopTheProgram() {
        final Process process = assertTimeoutPreemptively(Duration.ofSeconds(20), () -> ran("", """
                List<string> row = new List<string>();
                for (int i = 0; i < 100000; i++) { row.Add("x"); }
                List<List<string>> rows = new List<List<string>>();
                for (int i = 0; i < 100000; i++) { rows.Add(row); }
                Console.PrintLine(Csv.Write(rows));
                """));

        assertEquals(Process.State.HALTED, process.state());
    }

    private static ProgramImage built(final String types, final String body) {
        final SigmaCompiler.Result built = SigmaCompiler.compile(List.of(new SourceFile("Says.sgs", PRELUDE + types
                + " class Says : Script { public override void OnTick() { " + body + " } }")));
        assertTrue(built.ok(), () -> String.join("\n", built.lines()));
        final AsmReader reader = new AsmReader(built.assembly());
        final ProgramImage program = ProgramImage.of(reader.read());
        assertFalse(reader.hasProblems(), () -> String.valueOf(reader.problems()));
        return program;
    }

    private static Process loaded(final String types, final String body) {
        final ProgramImage program = built(types, body);
        final Process process = new Process(program, ROOM, IHost.still());
        process.begin(process.create(program.entryPoint()), "OnTick");
        return process;
    }

    private static Process ran(final String types, final String body) {
        final Process process = loaded(types, body);
        process.step(PLENTY);
        return process;
    }
}
