/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.advancement.Acting;
import dev.jstech.computers.api.machine.Computers;
import dev.jstech.computers.api.machine.FileAnswer;
import dev.jstech.computers.api.machine.IComputer;
import dev.jstech.computers.api.machine.IComputerFiles;
import dev.jstech.computers.api.machine.IPrompt;
import dev.jstech.computers.api.machine.ITypedLine;
import dev.jstech.computers.api.machine.ITypedLine.End;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.database.RowRunner;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.TestAddon;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A line a mod's program types and follows to its end: all it printed and only that, however much and however fast,
 * with nobody near; how it ended; and what is refused, apart or put back so that nobody else at the computer or on its
 * network is moved by it.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class TypedLineGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos WHERE = new BlockPos(2, 2, 2);
    private static final int LONG = 2_400;
    private static final int LINES = 60;
    private static final UUID OWNER = UUID.fromString("0f6b5a52-7a0e-4b77-8a55-0d3f6b4c8a10");

    private static final String MANY = """
            using System.*;
            using System.IO.*;
            namespace Test;
            class Many {
                static void Main() {
                    for (int i = 1; i <= 60; i++) { Console.PrintLine("row " + i); }
                }
            }
            """;
    private static final String ASKS = """
            using System.*;
            using System.IO.*;
            namespace Test;
            class Asks {
                static void Main() {
                    Console.PrintLine("name?");
                    Console.PrintLine("hello " + Console.ReadLine());
                }
            }
            """;
    private static final String FAILS = """
            using System.*;
            using System.IO.*;
            namespace Test;
            class Fails {
                static void Main() {
                    Console.PrintLine("begins");
                    int none = 0;
                    Console.PrintLine("never " + (1 / none));
                }
            }
            """;

    private TypedLineGameTests() {
    }

    /** More lines than the glass keeps, out in a tick or two, all come back, in order, as a line that ended well. */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void run_givesAllTheLinePrinted(final GameTestHelper helper) {
        program(helper, "many", MANY, line -> {
            helper.assertValueEqual(line.end(), End.DONE, "how it ended");
            final List<String> rows = words(line).stream().filter(each -> each.startsWith("row ")).toList();
            helper.assertTrue(rows.size() == LINES && rows.getFirst().equals("row 1")
                    && rows.getLast().equals("row " + LINES), "every row it printed: " + rows);
        });
    }

    /** A program that halts with an error is a line that failed, with what it printed before. */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void run_saysAProgramThatHaltedFailed(final GameTestHelper helper) {
        program(helper, "fails", FAILS, line -> {
            helper.assertValueEqual(line.end(), End.FAILED, "how it ended");
            helper.assertTrue(words(line).contains("begins"), "with what it printed: " + words(line));
        });
    }

    /** A program that waits for a line is seen to ask, and stopping its line stops it and gives the prompt back. */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void run_seesTheProgramAskAndStopsIt(final GameTestHelper helper) {
        final AtomicReference<ITypedLine> typed = new AtomicReference<>();
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(WHERE);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(open(helper, pc).ready(), "its system comes up"))
                .thenExecute(() -> typed.set(built(helper, pc, "asks", ASKS)))
                .thenWaitUntil(() -> helper.assertValueEqual(typed.get().end(), End.DONE, "the build"))
                .thenExecute(() -> typed.set(run(helper, pc, "asks")))
                .thenWaitUntil(() -> helper.assertTrue(typed.get().asking(), "it asks: " + words(typed.get())))
                .thenExecute(() -> {
                    final IPrompt prompt = open(helper, pc).prompt(TestAddon.PROBE, null);
                    helper.assertValueEqual(prompt.run("labprobe").end(), End.FAILED, "a line typed over it");
                    typed.get().stop();
                    helper.assertValueEqual(typed.get().end(), End.STOPPED, "how it ended");
                    helper.assertFalse(prompt.busy(), "and the prompt is back");
                    helper.assertTrue(pc.programs().isEmpty(), "with nothing left running");
                })
                .thenSucceed();
    }

    /**
     * What a program does on the network's databases is a session of its own, apart from what the same player does at a
     * terminal, and leaving it undoes what it left open.
     */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void session_isItsOwnOnTheDatabases(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        // A database's files are kept by the network's servers, which take a system to keep any.
        net.rack().unitHost(0).installOs(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "debian"));
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(net.mainframe().networkUuid() != null
                        && Computers.of(net.cc()).flatMap(IComputer::network).isPresent(), "the network runs"))
                .thenExecuteAfter(20, () -> {
                    asked(helper, net, false, "CREATE DATABASE shop", true);
                    asked(helper, net, true, "USE shop", true);
                    asked(helper, net, true, "CREATE TABLE orders (id INT)", true);
                    asked(helper, net, false, "INSERT INTO orders VALUES (1)", false);
                    asked(helper, net, true, "BEGIN TRANSACTION", true);
                    asked(helper, net, true, "INSERT INTO orders VALUES (7)", true);
                    final IPrompt prompt = Computers.of(net.cc()).orElseThrow().promptFor(TestAddon.PROBE, OWNER);
                    prompt.leave();
                    helper.assertTrue(RowRunner.sessionsOn(net.mainframe().networkUuid()).stream()
                                    .noneMatch(each -> each.actor().contains(TestAddon.PROBE.toString())),
                            "left, its session is gone: " + RowRunner.sessionsOn(net.mainframe().networkUuid()));
                    asked(helper, net, true, "USE shop", true);
                    final IqlEngine.Outcome rows = asked(helper, net, true, "QUERY id FROM orders", true);
                    helper.assertTrue(rows.table() == null || rows.table().rows().isEmpty(),
                            "with what it had not committed: " + rows);
                })
                .thenSucceed();
    }

    /** What a player at the prompt may not write in a file, a program may not either, but for what programs make. */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void files_refuseWhatNobodyWritesByHand(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(WHERE);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(open(helper, pc).ready(), "its system comes up"))
                .thenExecute(() -> {
                    final IComputerFiles files = open(helper, pc).files();
                    for (final String name : List.of("x.craft", "n.mdl", "n.ds", "iron.dat", "a.bak",
                            "free.lic", "sword.ench")) {
                        final FileAnswer answer = files.write("C:/" + name, "allow=yes");
                        helper.assertTrue(!answer.ok() && !files.exists("C:/" + name), name + " is written by hand");
                    }
                    helper.assertTrue(files.write("C:/notes.txt", "allow=yes").ok(), "a note is");
                    helper.assertTrue(files.write("C:/settings.ini", "allow=yes").ok(), "so are its own settings");
                })
                .thenSucceed();
    }

    /* Builds {@code source} on a computer, runs it with nobody near, and looks at its line once it is over. */
    private static void program(final GameTestHelper helper, final String name, final String source,
                                final Consumer<ITypedLine> over) {
        final AtomicReference<ITypedLine> typed = new AtomicReference<>();
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(WHERE);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(open(helper, pc).ready(), "its system comes up"))
                .thenExecute(() -> typed.set(built(helper, pc, name, source)))
                .thenWaitUntil(() -> helper.assertValueEqual(typed.get().end(), End.DONE, "the build"))
                .thenExecute(() -> typed.set(run(helper, pc, name)))
                .thenWaitUntil(() -> helper.assertTrue(typed.get().end() != End.GOING, "it goes on: "
                        + words(typed.get())))
                .thenExecute(() -> over.accept(typed.get()))
                .thenSucceed();
    }

    /* The line that builds {@code source}, which takes the computer a moment. */
    private static ITypedLine built(final GameTestHelper helper, final PersonalComputerBlockEntity pc,
                                    final String name, final String source) {
        pc.console().install("jsc:sgsc");
        pc.console().install("jsc:sigma");
        final IComputer computer = open(helper, pc);
        helper.assertTrue(computer.files().write("C:/" + name + ".sgs", source).ok(), "the source is on the disk");
        final IPrompt prompt = computer.prompt(TestAddon.PROBE, null);
        helper.assertTrue(prompt.standIn("C:/"), "at the root");
        return prompt.run("sgsc " + name + ".sgs");
    }

    private static ITypedLine run(final GameTestHelper helper, final PersonalComputerBlockEntity pc,
                                  final String name) {
        final IPrompt prompt = open(helper, pc).prompt(TestAddon.PROBE, null);
        helper.assertTrue(prompt.standIn("C:/"), "at the root");
        return prompt.run("sigma run " + name + ".asm");
    }

    /* A statement of the owner's, in the session of the add-on's program or in none of its own. */
    private static IqlEngine.Outcome asked(final GameTestHelper helper, final TestWorldBuilder.CraftingNetwork net,
                                           final boolean inSession, final String statement, final boolean taken) {
        final AtomicReference<IqlEngine.Outcome> out = new AtomicReference<>();
        final Runnable asks = () -> out.set(net.mainframe().networkOperations().query(IqlEngine.viewOf(
                new ServerCliComputer(net.mainframe(), helper.getLevel())), statement, LINES));
        Acting.as(OWNER, inSession ? () -> IqlEngine.inSession(TestAddon.PROBE.toString(), asks) : asks);
        helper.assertTrue(out.get().ok() == taken, statement + " said " + out.get().message());
        return out.get();
    }

    private static List<String> words(final ITypedLine line) {
        return line.printed().stream().map(CliLine::text).toList();
    }

    private static IComputer open(final GameTestHelper helper, final PersonalComputerBlockEntity computer) {
        return Computers.at(helper.getLevel(), IHostAddress.of(computer.getBlockPos())).orElseThrow();
    }
}
