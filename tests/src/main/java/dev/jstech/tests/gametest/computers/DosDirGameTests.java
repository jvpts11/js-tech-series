/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TerminalAt;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The DOS family's {@code dir} on a Frames computer: what a folder holds with the switches it has always taken, before
 * or after the folder's name, and what it says of a name that is not there or a switch it does not have.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class DosDirGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos WHERE = new BlockPos(2, 2, 2);
    private static final ResourceLocation FRAMES_XP = ResourceLocation.fromNamespaceAndPath("jsc", "frames_xp");

    private DosDirGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void dir_listsWhatItsSwitchesAskFor(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(WHERE, FRAMES_XP);
        helper.startSequence()
                .thenExecuteAfter(5, () -> {
                    put(pc, "mine/iron.txt", FileType.TXT, "a longer page than the other one there");
                    put(pc, "mine/coal.txt", FileType.TXT, "short");
                    put(pc, "mine/deep/gold.txt", FileType.TXT, "found");
                    put(pc, "mine/train.sgs", FileType.SGS, "// the train");
                    final TerminalAt terminal = new TerminalAt(pc, helper.getLevel());
                    final String all = terminal.type("dir C:\\mine");
                    helper.assertTrue(all.contains("iron.txt") && all.contains("<DIR>") && all.contains("3 File(s)"),
                            "the files, the folder and how many; got " + all);
                    final String bare = terminal.type("dir /b C:\\mine");
                    helper.assertTrue(bare.contains("coal.txt") && !bare.contains("File(s)"),
                            "/B gives only the names; got " + bare);
                    final String folders = terminal.type("dir C:\\mine /a:d /b");
                    helper.assertTrue(folders.contains("deep") && !folders.contains("coal.txt"),
                            "/A:D only the folders, after the name too; got " + folders);
                    final String matched = terminal.type("dir C:\\mine\\*.txt /b");
                    helper.assertTrue(matched.contains("iron.txt") && !matched.contains("train.sgs"),
                            "a * matches names; got " + matched);
                    final String deep = terminal.type("dir C:\\mine /s/b");
                    helper.assertTrue(deep.contains("gold.txt"), "/S goes into the folders; got " + deep);
                    final String sized = terminal.type("dir C:\\mine\\*.txt /o:-s /b");
                    helper.assertTrue(sized.indexOf("iron.txt") < sized.indexOf("coal.txt"),
                            "/O:-S puts the largest first; got " + sized);
                    helper.assertTrue(terminal.type("dir C:\\mine\\*.png").contains("File Not Found"),
                            "nothing of that kind is said to be so");
                    helper.assertTrue(terminal.type("dir /z").contains("Invalid switch"),
                            "and so is a switch there is not");
                })
                .thenSucceed();
    }

    private static void put(final PersonalComputerBlockEntity pc, final String path, final FileType type,
                            final String words) {
        DiskFilesystem.write(pc.systemDisk(), path, type, words, Long.MAX_VALUE, FilesystemKind.HIERARCHICAL);
    }
}
