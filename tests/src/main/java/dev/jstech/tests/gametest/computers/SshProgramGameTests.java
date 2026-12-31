/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.operation.payload.WireLine;
import dev.jstech.computers.operation.payload.WireSink;
import dev.jstech.computers.operation.payload.program.DesktopShellPayloads;
import dev.jstech.computers.operation.payload.program.SshProgram;
import dev.jstech.computers.operation.payload.program.TerminalTools;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.proc.LiveProcess;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.CliCommands;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.cli.SshTerminal;
import dev.jstech.computers.program.tty.ITtyProcess;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.TerminalAt;
import dev.jstech.tests.testkit.computers.TestShell;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A program started over ssh is in front of the terminal it was started from: what it prints on the far computer comes
 * out there, the line typed there is its to read, the prompt is back once it returns, and Ctrl+C stops it on the far
 * computer. A command given with the computer's name opens no session at all.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class SshProgramGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    private static final String FAR = "far";
    /* The signal nothing survives. */
    private static final int KILL = 9;
    private static final String RUN = "sigma run progs/asks.asm";
    private static final String ASKS = """
            using System.IO.*;
            namespace Programs;
            class Asks {
                static void Main() {
                    Console.PrintLine("name?");
                    Console.PrintLine("hello " + Console.ReadLine());
                }
            }
            """;

    private SshProgramGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void program_isReadAndAnsweredWhereItWasStarted(final GameTestHelper helper) {
        final Pair pair = pair(helper);
        final AtomicReference<ITtyProcess> tool = new AtomicReference<>();
        final WireSink printed = new WireSink();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> tool.set(started(helper, pair)))
                .thenWaitUntil(() -> {
                    tool.get().advance(helper.getLevel().getGameTime(), printed);
                    helper.assertTrue(says(printed, "name?") && tool.get().asking() != null,
                            "what it printed comes out here, and it waits for a line; printed " + printed.lines());
                })
                .thenExecute(() -> tool.get().answer("Ada", helper.getLevel().getGameTime(), printed))
                .thenWaitUntil(() -> {
                    tool.get().advance(helper.getLevel().getGameTime(), printed);
                    helper.assertTrue(tool.get().over(), "it returns, and the prompt is back");
                })
                .thenExecute(() -> helper.assertTrue(says(printed, "hello Ada"),
                        "the line typed here is what it read; printed " + printed.lines()))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void program_isStoppedOnTheFarComputerByCtrlC(final GameTestHelper helper) {
        final Pair pair = pair(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> TerminalTools.started(pair.local(), helper.getLevel(), RUN,
                        started(helper, pair)))
                .thenWaitUntil(() -> {
                    final ITtyProcess front = pair.local().console().foreground().tool();
                    helper.assertTrue(front != null && front.asking() != null,
                            "it is in front of the terminal it was started from, waiting for a line");
                })
                .thenExecute(() -> {
                    final TerminalTools.Turn stopped = TerminalTools.typed(pair.local(), helper.getLevel(),
                            DesktopShellPayloads.INTERRUPT);
                    helper.assertTrue(stopped != null && stopped.ended(), "Ctrl+C gives the prompt back");
                    helper.assertTrue(pair.far().programs().held() == 0 && pair.far().programs().view().isEmpty(),
                            "and the far computer runs it no more");
                })
                .thenSucceed();
    }

    /**
     * The far computer lists an sshd of the session's own while somebody is signed in to it, and ending that process
     * from its own list drops the session at the computer it was opened at.
     */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void session_isAProcessOfTheFarComputerAndEndsWithIt(final GameTestHelper helper) {
        final Pair pair = pair(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    pair.far().console().setChosenHostname(FAR);
                    helper.assertTrue(sessions(helper, pair).isEmpty(), "nobody is signed in to it yet");
                    helper.assertTrue(new ServerCliComputer(pair.local(), helper.getLevel()).sshConnect(FAR).ok(),
                            "ssh connects");
                    final List<LiveProcess> open = sessions(helper, pair);
                    helper.assertTrue(open.size() == 1, "one session, one process of its own; got " + open);
                    final ICliComputer.OpResult ended = new ServerCliComputer(pair.far(), helper.getLevel())
                            .signal(open.getFirst().pid(), KILL, "");
                    helper.assertTrue(pair.local().console().sshTarget() == null,
                            "ending it drops the session where it was opened; kill said " + ended);
                    helper.assertTrue(sessions(helper, pair).isEmpty(), "and the process is gone with it");
                })
                .thenSucceed();
    }

    /** A command given with the computer's name runs there, prints here, and leaves the terminal where it was. */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void command_givenWithTheComputerRunsThereAndLeavesYouHere(final GameTestHelper helper) {
        final Pair pair = pair(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    pair.far().console().setChosenHostname(FAR);
                    final TerminalAt near = new TerminalAt(pair.local(), helper.getLevel());
                    final String said = near.type("ssh " + FAR + " hostname");
                    helper.assertTrue(said.contains(FAR), "the far computer answers with its own name; got " + said);
                    helper.assertTrue(pair.local().console().sshTarget() == null, "and no session stays open");
                    helper.assertFalse(near.type("hostname").contains(FAR), "so the next line is this computer's");
                    helper.assertTrue(near.type("ssh nobody hostname").contains("nobody"),
                            "a computer that is not there is named");
                })
                .thenSucceed();
    }

    /** {@code net view} lists the computers that are on and what one of them shares, or that it is not there. */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void netView_listsTheComputersThatAreOn(final GameTestHelper helper) {
        final Pair pair = pair(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    pair.far().console().setChosenHostname(FAR);
                    final TerminalAt near = new TerminalAt(pair.local(), helper.getLevel());
                    final String listed = near.type("net view");
                    helper.assertTrue(listed.contains("\\\\" + FAR), "the other computer is listed; got " + listed);
                    final String none = near.type("net view \\\\" + FAR);
                    helper.assertTrue(none.contains("no entries"), "it shares nothing yet; got " + none);
                    final String nobody = near.type("net view \\\\nobody");
                    helper.assertTrue(nobody.contains("System error 53"), "a name nobody has; got " + nobody);
                })
                .thenSucceed();
    }

    /* The far computer's processes that are a session's, by its own list. */
    private static List<LiveProcess> sessions(final GameTestHelper helper, final Pair pair) {
        return new ServerCliComputer(pair.far(), helper.getLevel()).liveProcesses().stream()
                .filter(one -> one.description().equals("an ssh session")).toList();
    }

    /* Signs in to the far computer and starts the program there; what the near terminal has in front of it then. */
    private static ITtyProcess started(final GameTestHelper helper, final Pair pair) {
        pair.far().console().setChosenHostname(FAR);
        for (final String program : List.of("sgsc", "sigma")) {
            pair.far().console().install(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, program).toString());
        }
        DiskFilesystem.write(pair.far().systemDisk(), "progs/asks.sgs", FileType.SGS, ASKS, Long.MAX_VALUE,
                FilesystemKind.HIERARCHICAL);
        final List<String> compiled = TestShell.shell(helper, pair.far(), "sgsc progs/asks.sgs");
        helper.assertTrue(TestShell.says(compiled, "wrote"), "the program compiles there; said " + compiled);
        helper.assertTrue(new ServerCliComputer(pair.local(), helper.getLevel()).sshConnect(FAR).ok(), "ssh connects");
        final SshTerminal.Session session = SshTerminal.targetOf(pair.local(), helper.getLevel(), RUN);
        helper.assertTrue(session != null, "the line goes to the far computer");
        final ServerCliComputer there = new ServerCliComputer(session.terminal(), helper.getLevel());
        final int before = SshProgram.inFront(session, there);
        final String said = TestShell.text(session.run(
                () -> CliCommands.shellFor(there, TestShell.WIDTH).run(RUN, there)));
        final ITtyProcess tool = SshProgram.startedBy(session, there, before);
        helper.assertTrue(tool != null, "the program is in front of the terminal; said " + said);
        return tool;
    }

    private static boolean says(final WireSink printed, final String words) {
        return printed.lines().stream().map(WireLine::text).anyMatch(line -> line.contains(words));
    }

    /* Two computers on one network, a Mainframe at its head. */
    private static Pair pair(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        world.placeRunningMainframe(new BlockPos(1, 2, 2));
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        helper.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        TestCables.lay(helper, new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        TestCables.lay(helper, new BlockPos(4, 2, 3), ComputingModule.ETHERNET_CABLE);
        final ResourceLocation system = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "frames_xp");
        return new Pair(world.placeRunningPersonalComputer(new BlockPos(5, 2, 2), system),
                world.placeRunningPersonalComputer(new BlockPos(5, 2, 3), system));
    }

    /* The computer the player is at, and the one the session reaches. */
    private record Pair(PersonalComputerBlockEntity local, PersonalComputerBlockEntity far) {
    }
}
