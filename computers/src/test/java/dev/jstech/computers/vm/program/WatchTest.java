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
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Being told instead of asking.
 *
 * <p>The thing worth getting right is not the telling but the not-telling: a program told once that the
 * iron has run low must not be told again every tick that it is still low, and must be told again if it
 * runs low a second time.
 */
class WatchTest {

    private static final long ROOM = 64L * 1024;
    private static final int PLENTY = 1_000_000;

    private static Process start(final String body) {
        final String source = "using System.*; using System.IO.*; using System.Collections.*; using System.Utils.*; "
                + "using System.Machine.*; using System.Network.*; using System.Operations.*; namespace Tests; "
                + "class Watcher : IScript {\n"
                + "    public void OnInit() {\n" + body + "\n    }\n"
                + "    public void OnTick() { }\n"
                + "    public void Told(StockEvent e) {\n"
                + "        Console.PrintLine(e.Item + \" \" + e.Previous + \" -> \" + e.Total);\n"
                + "    }\n"
                + "    public void OnDestroy() { }\n}\n";
        final SigmaCompiler.Result built =
                SigmaCompiler.compile(List.of(new SourceFile("Watcher.sgs", source)));
        assertTrue(built.ok(), () -> String.join("\n", built.lines()));
        final AsmReader reader = new AsmReader(built.assembly());
        final AsmProgram written = reader.read();
        assertFalse(reader.hasProblems(), () -> String.join("\n",
                reader.problems().stream().map(ListingProblem::format).toList()));
        final ProgramImage program = ProgramImage.of(written);
        final Process process = new Process(program, ROOM, IHost.still());
        process.begin(process.create(program.entryPoint()), "OnInit");
        process.step(PLENTY);
        assertEquals(Process.State.FINISHED, process.state(),
                () -> "setting the watch up: " + process.message());
        return process;
    }

    /** Hands the process a reading and lets it run whatever that set off. */
    private static void hold(final Process process, final long total) {
        process.deliver(Map.of("iron", total));
        process.step(PLENTY);
    }

    @Test
    void watch_tellsTheProgramWhenTheNumberChanges() {
        final Process process = start("        Network.Watch(\"iron\", Told);");
        hold(process, 100);
        hold(process, 100);
        hold(process, 80);
        // The first reading is only a reading: a program has not seen a change until there is one.
        assertEquals(List.of("iron 100 -> 80"), process.console());
    }

    @Test
    void watchBelow_tellsItOnTheWayDownAndNotAgainWhileItStaysDown() {
        final Process process = start("        Network.WatchBelow(\"iron\", 50, Told);");
        hold(process, 100);
        hold(process, 40);
        hold(process, 30);
        hold(process, 20);
        assertEquals(List.of("iron 100 -> 40"), process.console());
    }

    @Test
    void watchBelow_tellsItAgainWhenItHasBeenBackUp() {
        final Process process = start("        Network.WatchBelow(\"iron\", 50, Told);");
        hold(process, 100);
        hold(process, 40);
        hold(process, 90);
        hold(process, 10);
        assertEquals(List.of("iron 100 -> 40", "iron 90 -> 10"), process.console());
    }

    @Test
    void watchBelow_startedAtTheThresholdTellsItWhenOneIsTakenOut() {
        final Process process = start("        Network.WatchBelow(\"iron\", 8, Told);");
        hold(process, 8);
        hold(process, 8);
        hold(process, 7);
        hold(process, 6);
        // At the threshold it is not past it yet: the first one taken out is the crossing, and the only one told.
        assertEquals(List.of("iron 8 -> 7"), process.console());
    }

    @Test
    void watchBelow_reachedAtTheThresholdIsToldOnceAndNotAgainBelowIt() {
        final Process process = start("        Network.WatchBelow(\"iron\", 8, Told);");
        hold(process, 9);
        hold(process, 8);
        hold(process, 8);
        hold(process, 7);
        hold(process, 5);
        hold(process, 8);
        hold(process, 7);
        assertEquals(List.of("iron 9 -> 8", "iron 8 -> 7"), process.console());
    }

    @Test
    void watchAbove_startedAtTheThresholdTellsItWhenOneMoreComesIn() {
        final Process process = start("        Network.WatchAbove(\"iron\", 8, Told);");
        hold(process, 8);
        hold(process, 9);
        hold(process, 10);
        assertEquals(List.of("iron 8 -> 9"), process.console());
    }

    @Test
    void watchAbove_tellsItOnTheWayUp() {
        final Process process = start("        Network.WatchAbove(\"iron\", 500, Told);");
        hold(process, 100);
        hold(process, 900);
        hold(process, 1000);
        assertEquals(List.of("iron 100 -> 900"), process.console());
    }

    @Test
    void watch_doesNotGoOffForAProgramThatStartedWithItAlreadyLow() {
        final Process process = start("        Network.WatchBelow(\"iron\", 50, Told);");
        hold(process, 10);
        hold(process, 5);
        // It has not just run low; it was already low. Telling the program otherwise would be a lie.
        assertEquals(List.of(), process.console());
    }

    @Test
    void watch_stopsWhenTheProgramLetsGoOfIt() {
        final Process process = start("""
                        Subscription kept = Network.Watch("iron", Told);
                        dispose kept;
                """);
        hold(process, 100);
        hold(process, 50);
        assertEquals(List.of(), process.console());
        assertTrue(process.watching().isEmpty(), "and the machine stops looking it up");
    }

    @Test
    void watch_namesEverythingBeingWatchedOnceEachHoweverManyAreWaiting() {
        final Process process = start("""
                        Network.Watch("iron", Told);
                        Network.WatchBelow("iron", 10, Told);
                        Network.Watch("copper", Told);
                """);
        assertEquals(List.of("iron", "copper"), process.watching());
    }

    @Test
    void watch_carriesOnAcrossASaveWithoutCryingWolf() {
        final Process before = start("        Network.WatchBelow(\"iron\", 50, Told);");
        hold(before, 100);
        hold(before, 40);
        assertEquals(List.of("iron 100 -> 40"), before.console());
        final Process after = Process.restore(before.program(), before.save(), IHost.still());
        hold(after, 30);
        hold(after, 20);
        // It knew it was already below when the world came back, so it does not say so a second time.
        assertEquals(List.of("iron 100 -> 40"), after.console());
        hold(after, 80);
        hold(after, 10);
        assertEquals(List.of("iron 100 -> 40", "iron 80 -> 10"), after.console());
    }
}
