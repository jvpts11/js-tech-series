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
import dev.jstech.computers.os.fs.DiskFiles;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TerminalAt;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * cp and mv onto a name another file has: as on any Unix the file written takes the place of the one there, and one
 * copied onto itself is left alone. And a folder shared by its Unix path is closed again by it.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class CopyOverGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    private static final BlockPos AT = new BlockPos(2, 2, 2);
    private static final String ONE = "/home/player/one.txt";
    private static final String TWO = "/home/player/two.txt";

    private CopyOverGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void cp_ontoAFileTakesItsPlace(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = computer(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    twoFiles(helper, computer);
                    final String said = terminal(helper, computer).type("cp one.txt two.txt");
                    helper.assertTrue(said.isBlank(), "cp says nothing when it is done; got " + said);
                    helper.assertValueEqual(read(helper, computer, ONE), "first", "the file copied");
                    helper.assertValueEqual(read(helper, computer, TWO), "first", "the file written over");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void mv_ontoAFileTakesItsPlaceAndLeavesItsOwn(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = computer(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    twoFiles(helper, computer);
                    final String said = terminal(helper, computer).type("mv one.txt two.txt");
                    helper.assertTrue(said.isBlank(), "mv says nothing when it is done; got " + said);
                    helper.assertFalse(new ServerCliComputer(computer, helper.getLevel()).readFile(ONE).ok(),
                            "the file moved is gone from where it was");
                    helper.assertValueEqual(read(helper, computer, TWO), "first", "the file written over");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void cp_ontoItselfLeavesTheFileAlone(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = computer(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    twoFiles(helper, computer);
                    final String said = terminal(helper, computer).type("cp one.txt one.txt");
                    helper.assertTrue(said.contains("are the same file"), "cp says so; got " + said);
                    helper.assertValueEqual(read(helper, computer, ONE), "first", "the file");
                })
                .thenSucceed();
    }

    /** On the DOS family a file moved into a folder keeps its name there, and one renamed on the way takes it. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void move_intoAFolderKeepsTheFilesName(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(
                AT, ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "frames_xp"));
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final TerminalAt terminal = terminal(helper, computer);
                    for (final String line : List.of("mkdir trip", "mkdir trip\\box", "write trip\\note.txt first",
                            "copy trip\\note.txt trip\\copy.txt", "ren trip\\copy.txt moved.txt",
                            "move trip\\moved.txt trip\\box")) {
                        final String said = terminal.type(line);
                        helper.assertFalse(said.contains("not found"), line + " said " + said);
                    }
                    final List<String> held = new ServerCliComputer(computer, helper.getLevel()).listDisk("trip\\box")
                            .entries().stream().map(entry -> entry.name()).toList();
                    helper.assertValueEqual(held, List.of("moved.txt"), "what the folder holds");
                    final String gone = terminal.type("del trip\\box\\moved.txt");
                    helper.assertFalse(gone.contains("not found"), "and it is deleted by that name; got " + gone);
                    helper.assertValueEqual(DiskFiles.of(computer.systemDisk()).files().keySet().stream()
                            .filter(path -> path.startsWith("trip")).toList(), List.of("trip/note.txt"),
                            "what is left on the disk, a copy to a new name having made no folder of it");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void unshare_takesTheFoldersUnixPath(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = computer(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerCliComputer cli = new ServerCliComputer(computer, helper.getLevel());
                    cli.makeDir("/home/player/pub");
                    helper.assertTrue(cli.setConfig("share", "/home/player/pub").ok(), "the folder is shared");
                    helper.assertTrue(cli.setConfig("unshare", "/home/player/pub").ok(), "and closed by its path");
                    helper.assertFalse(cli.setConfig("unshare", "/home/player/pub").ok(), "with nothing left to close");
                })
                .thenSucceed();
    }

    private static void twoFiles(final GameTestHelper helper, final PersonalComputerBlockEntity computer) {
        final ServerCliComputer cli = new ServerCliComputer(computer, helper.getLevel());
        helper.assertTrue(cli.writeFile(ONE, "first").ok() && cli.writeFile(TWO, "second").ok(), "the two files are");
    }

    private static String read(final GameTestHelper helper, final PersonalComputerBlockEntity computer,
                               final String path) {
        return new ServerCliComputer(computer, helper.getLevel()).readFile(path).message().english();
    }

    private static TerminalAt terminal(final GameTestHelper helper, final PersonalComputerBlockEntity computer) {
        return new TerminalAt(computer, helper.getLevel());
    }

    private static PersonalComputerBlockEntity computer(final GameTestHelper helper) {
        return TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(AT,
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "debian"));
    }
}
