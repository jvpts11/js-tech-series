/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.machine.MachineListing;
import dev.jstech.computers.machine.ProgramView;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.vm.listing.PackedListing;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TerminalHand;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * {@code sigma build} of a folder, as the editors' Run asks for it: the program whose sources are in the folder's
 * {@code src}, built into {@code bin} beside it under the name the machine's system runs programs by, and with
 * {@code --start} started the moment it is built.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class SigmaBuildGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos AT = new BlockPos(2, 2, 2);
    private static final int TRANSCRIPT = 1_200;
    /* Enough methods for a listing no file holds as it is. */
    private static final int METHODS = 400;

    /** A program that stays up, so the machine still lists it once it has started. */
    private static final String WATCH = """
            using System.*;
            using System.IO.*;
            namespace Watch;
            class Watch : IScript {
                public void OnInit() { Console.PrintLine("built and started"); }
                public void OnTick() { }
                public void OnDestroy() { }
            }
            """;

    private SigmaBuildGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void build_ofAFolder_buildsItsSrcIntoBinAndStartsIt(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(AT);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(pc.isRunning(), "the computer is up"))
                .thenExecute(() -> {
                    for (final String id : new String[] {"sgsc", "sigma"}) {
                        pc.console().install(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, id).toString());
                    }
                    DiskFilesystem.write(pc.systemDisk(), "progs/watch/src/Watch.sgs", FileType.SGS, WATCH,
                            Long.MAX_VALUE, FilesystemKind.HIERARCHICAL);
                    final TerminalHand hand = new TerminalHand(pc, helper.getLevel());
                    hand.type("cd \\");
                    hand.type("cd /");
                    hand.type("sigma build progs/watch --start");
                    final ServerCliComputer cli = new ServerCliComputer(pc, helper.getLevel());
                    final String program = "/progs/watch/bin/Debug/" + MachineListing.builtName("Watch",
                            cli.platform());
                    helper.assertTrue(cli.readFile(program).ok(), "the program is in bin beside src, at " + program
                            + "; got " + hand.transcript(TRANSCRIPT));
                })
                .thenWaitUntil(() -> helper.assertTrue(pc.programs().view().stream().map(ProgramView::id)
                                .anyMatch(id -> pc.programs().byId(id).process().console()
                                        .contains("built and started")),
                        "and --start starts it at once"))
                .thenSucceed();
    }

    /** A program whose listing is longer than a file holds is kept packed, and starts by its own name all the same. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void build_ofALongProgram_isKeptPackedAndStarts(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(AT);
        final StringBuilder source = new StringBuilder("using System.*; using System.IO.*; namespace Long;\n"
                + "class Long : IScript {\npublic void OnInit() { Console.PrintLine(\"long and started\"); }\n"
                + "public void OnTick() { }\npublic void OnDestroy() { }\n");
        for (int n = 0; n < METHODS; n++) {
            source.append("int M").append(n).append("(int a) { return a * ").append(n).append(" + a; }\n");
        }
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(pc.isRunning(), "the computer is up"))
                .thenExecute(() -> {
                    for (final String id : new String[] {"sgsc", "sigma"}) {
                        pc.console().install(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, id).toString());
                    }
                    DiskFilesystem.write(pc.systemDisk(), "progs/Long.sgs", FileType.SGS, source.append("}").toString(),
                            Long.MAX_VALUE, FilesystemKind.HIERARCHICAL);
                    final TerminalHand hand = new TerminalHand(pc, helper.getLevel());
                    hand.type("cd \\");
                    hand.type("sigma build progs\\Long.sgs");
                    final ServerCliComputer cli = new ServerCliComputer(pc, helper.getLevel());
                    final String program = "progs\\bin\\Debug\\" + MachineListing.builtName("Long", cli.platform());
                    helper.assertTrue(cli.readFile(program).message().english().startsWith(PackedListing.HEAD),
                            "it is packed at " + program + "; got " + hand.transcript(TRANSCRIPT));
                    hand.type("\"" + program + "\"");
                })
                .thenWaitUntil(() -> helper.assertTrue(pc.programs().view().stream().map(ProgramView::id)
                                .anyMatch(id -> pc.programs().byId(id).process().console()
                                        .contains("long and started")),
                        "and it starts by its own name"))
                .thenSucceed();
    }
}
