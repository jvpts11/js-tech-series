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
import dev.jstech.computers.eventlog.NetworkEvent;
import dev.jstech.computers.eventlog.NetworkEventLog;
import dev.jstech.computers.machine.IMachineRuntime;
import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.os.fs.StoredFile;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.sigma.SigmaCompiler;
import dev.jstech.computers.sigma.SourceFile;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.TerminalAt;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What a player's program leaves behind on its machine: the word that it fell, in the network's event log for whoever
 * was not watching it; its own log and settings files, and none of the system's; the memory its machine gives one that
 * asks for none; and a program longer than any text file, which is kept and runs all the same.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ProgramFallGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    private static final int CREDITS = 4_096;
    private static final int MOST = 32;
    /* How many methods the long program has, and how long the words of each are, no two alike. */
    private static final int LONG_PARTS = 280;
    private static final int WORDS = 4_000;
    private static final BlockPos MAINFRAME = new BlockPos(1, 2, 2);
    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final ResourceLocation DEBIAN = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "debian");
    private static final String FALLS = """
            using System.*;
            using System.IO.*;
            namespace Falls;
            class Falls {
                static void Main() {
                    int none = 0;
                    Console.PrintLine("" + 7 / none);
                }
            }
            """;
    private static final String KEEPS_A_LOG = """
            using System.*;
            using System.IO.*;
            namespace Keeps;
            class Keeps {
                static void Main() {
                    Console.PrintLine("log " + File.Write("shop.log", "one sold"));
                    Console.PrintLine("ini " + File.Write("shop.ini", "open=yes"));
                    Console.PrintLine("system " + File.Write("/var/log/boot.log", "nothing happened"));
                    Console.PrintLine("read " + File.Read("shop.log"));
                }
            }
            """;

    private ProgramFallGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void fall_ofAProgramNobodyWatchesIsInTheNetworksEventLog(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = computer(helper);
        final ServerLevel level = helper.getLevel();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final MachinePrograms.Started started =
                            computer.programs().start("falls.asm", listing(FALLS), 1, computer);
                    helper.assertTrue(started.ok(), "it starts: " + started.message());
                })
                .thenWaitUntil(() -> {
                    final List<NetworkEvent> told = NetworkEventLog.of(level).newest(computer.networkUuid(),
                            level.getGameTime(), event -> event.message().english().contains("falls"), MOST);
                    helper.assertTrue(told.size() == 1, "its fall is in the event log, once; got " + told);
                })
                .thenSucceed();
    }

    /** A program writes its own .log and .ini, reads them back, and is refused a file of the system's. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void write_takesAProgramsOwnLogAndNoneOfTheSystems(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = computer(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final MachinePrograms programs = computer.programs();
                    helper.assertTrue(programs.start("keeps.asm", listing(KEEPS_A_LOG), 1, computer).ok(), "it starts");
                    final IMachineRuntime running = programs.byId(programs.view().getFirst().id()).process();
                    programs.tick(CREDITS);
                    final String all = String.join("; ", running.console()).toLowerCase(Locale.ROOT);
                    helper.assertTrue(all.contains("log true") && all.contains("ini true"),
                            "its own files are written; got " + all);
                    helper.assertTrue(all.contains("system false"), "the system's log is not; got " + all);
                    helper.assertTrue(all.contains("read one sold"), "and its own is read back; got " + all);
                })
                .thenSucceed();
    }

    /** What a program that asks for no memory is given grows with its machine's era; a build may ask for its own. */
    @GameTest(template = ARENA)
    public static void heap_byDefaultGrowsWithTheEra(final GameTestHelper helper) {
        int before = 0;
        for (final Era era : HardwareEra.WITH_PARTS) {
            final int given = MachinePrograms.defaultHeapMb(era);
            helper.assertTrue(given >= Math.max(1, before), era.path() + " gives no less than the era before it");
            before = given;
        }
        helper.assertTrue(before > MachinePrograms.defaultHeapMb(null), "and the newest gives more than the first");
        helper.succeed();
    }

    /** A program whose file passes what a text file holds is kept whole, and runs. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void program_longerThanATextFileIsKeptAndRuns(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = computer(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerCliComputer cli = new ServerCliComputer(computer, helper.getLevel());
                    final StringBuilder source = new StringBuilder("""
                            using System.*;
                            using System.IO.*;
                            namespace Long;
                            class Long {
                                static void Main() {
                                    Console.PrintLine("last " + Words%d());
                                }
                            """.formatted(LONG_PARTS - 1));
                    for (int i = 0; i < LONG_PARTS; i++) {
                        source.append("static string Words").append(i).append("() { return \"")
                                .append(scrambled(i)).append("\"; }\n");
                    }
                    final String built = listing(source.append("}\n").toString());
                    helper.assertTrue(built.length() > StoredFile.MOST_CHARS, "its listing passes a text file's most");
                    helper.assertTrue(cli.writeMade("/home/player/long.asm", built).ok(), "it is kept on the disk");
                    helper.assertTrue(cli.readFile("/home/player/long.asm").ok(), "and is there");
                })
                .thenExecute(() -> {
                    final String said = new TerminalAt(computer, helper.getLevel()).type("sigma run long.asm");
                    helper.assertFalse(said.contains("error"), "it starts; got " + said);
                })
                .thenSucceed();
    }

    /* Letters that no two methods share the order of, so packing the listing does not make it short. */
    private static String scrambled(final int seed) {
        final StringBuilder out = new StringBuilder(WORDS);
        long state = 0x9E3779B97F4A7C15L * (seed + 1);
        for (int i = 0; i < WORDS; i++) {
            state ^= state << 13;
            state ^= state >>> 7;
            state ^= state << 17;
            out.append((char) ('a' + Math.floorMod(state, 26)));
        }
        return out.toString();
    }

    private static String listing(final String source) {
        final SigmaCompiler.Result built = SigmaCompiler.compile(List.of(new SourceFile("Script.sgs", source)));
        if (!built.ok()) {
            throw new IllegalStateException(String.join("\n", built.lines()));
        }
        return built.assembly();
    }

    /* A Mainframe and, through a router, a computer running Debian. */
    private static PersonalComputerBlockEntity computer(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        world.placeRunningMainframe(MAINFRAME);
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        helper.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        TestCables.lay(helper, new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        final PersonalComputerBlockEntity computer = world.placeRunningPersonalComputer(COMPUTER, DEBIAN);
        computer.console().install(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "sigma").toString());
        return computer;
    }
}
