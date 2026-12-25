/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.boot.SystemIntegrity;
import dev.jstech.computers.os.fs.ProgramFilesProjection;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.CliCommands;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.CliShell;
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
 * The system's own files and the installed programs' folders, as the prompt sees them.
 *
 * <p>A system folder with nothing in it and a Program Files with no programs are not a computer
 * anybody has used. Both are generated from what the machine runs and has installed, so they are
 * there to read, appear when a program is set up, and cannot be deleted.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ProgramFilesGameTests {

    private ProgramFilesGameTests() {
    }

    private static final String ARENA = "empty";
    private static final int SETTLE = 2;

    private static ResourceLocation jsc(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }

    private static CraftingComputerBlockEntity computer(final GameTestHelper helper, final BlockPos at,
                                                        final String os) {
        return TestWorldBuilder.forGameTest(helper).placeCraftingComputer(at,
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, os));
    }

    private static String run(final CliShell shell, final ServerCliComputer cli, final String line) {
        final StringBuilder out = new StringBuilder();
        for (final CliLine each : shell.run(line, cli).lines()) {
            out.append(each.text()).append('\n');
        }
        return out.toString();
    }

    /** Frames: the system under its own folder, a program under Program Files once it is installed. */
    @GameTest(template = ARENA)
    public static void frames_listsTheSystemFolderAndEachInstalledProgram(final GameTestHelper helper) {
        final CraftingComputerBlockEntity computer = computer(helper, new BlockPos(2, 2, 2), "frames_xp");
        if (computer == null) {
            return;
        }
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerCliComputer cli = new ServerCliComputer(computer, helper.getLevel());
                    final CliShell shell = CliCommands.shellFor(cli, 52);
                    final String root = run(shell, cli, "dir");
                    helper.assertTrue(root.contains("Frames") && !root.contains("Windows"),
                            "the system folder is the system's own; got " + root);
                    final String system = run(shell, cli, "dir Frames\\System");
                    helper.assertTrue(system.contains("kernel.sys") && system.contains("frames.ini"),
                            "the system folder has a system in it; got " + system);
                    helper.assertTrue(system.contains("editor.exe") || system.contains("files.exe"),
                            "what every edition ships with lives with the system; got " + system);
                    final String ini = run(shell, cli, "type Frames\\System\\frames.ini");
                    helper.assertTrue(ini.contains("edition=Frames XP"), "the ini names the edition; got " + ini);
                    final String before = run(shell, cli, "dir \"Program Files\"");
                    helper.assertFalse(before.contains("Minesweeper"), "nothing installed, nothing listed; got " + before);

                    /*
                     * Frames XP is a 32 bit edition, with one Program Files: Minesweeper, of the generation
                     * before XP's, goes there as the studio, written for XP, does; only a 64 bit edition keeps
                     * a second folder for the older ones.
                     */
                    computer.console().install(jsc("minesweeper").toString());
                    computer.console().install(jsc("virtual_studio").toString());
                    final String after = run(shell, cli, "dir \"Program Files\"");
                    helper.assertTrue(after.contains("Virtual Studio") && after.contains("Minesweeper"),
                            "every installed program has a folder there; got " + after);
                    helper.assertFalse(run(shell, cli, "dir").contains("Program Files (x86)"),
                            "a 32 bit edition has no (x86); got " + run(shell, cli, "dir"));
                    final String inside = run(shell, cli, "dir \"Program Files\\Minesweeper\"");
                    helper.assertTrue(inside.contains("mines.exe") && inside.contains("readme.txt")
                            && inside.contains("uninstall.exe"), "with its program in it; got " + inside);
                    final String readme = run(shell, cli, "type \"Program Files\\Minesweeper\\readme.txt\"");
                    helper.assertTrue(readme.contains("Minesweeper 5.1"),
                            "the readme names the program and its version; got " + readme);
                    final String moved = run(shell, cli, "cd \"Program Files\\Minesweeper\"");
                    helper.assertFalse(moved.contains("not found") || moved.contains("No such"),
                            "the prompt can enter it; got " + moved);
                    // Read from inside the folder the prompt entered, so the listing proves the cd as well.
                    final String still = run(shell, cli, "dir");
                    helper.assertTrue(still.contains("mines.exe") && still.contains("readme.txt"),
                            "the prompt is in the program's folder with its readme; got " + still);
                    // A program's own file goes as any file does, and installing the program again puts it back.
                    run(shell, cli, "del readme.txt");
                    helper.assertFalse(run(shell, cli, "dir").contains("readme.txt"), "deleted, it is gone");
                    // What every way of installing it again does once it is set up.
                    ProgramFilesProjection.restoreProgram(computer, OsRegistry.getProgram(jsc("minesweeper")));
                    final String again = run(shell, cli, "type readme.txt");
                    helper.assertTrue(again.contains("Minesweeper 5.1"), "installed again, it reads; got " + again);
                })
                .thenSucceed();
    }

    /**
     * MC-DOS: the system at the root of the disk, its tools under DOS, and a directory of its own for a program
     * once it is installed, which the startup file's search path then names.
     */
    @GameTest(template = ARENA)
    public static void mcDos_keepsItselfAtTheRootOfTheDisk(final GameTestHelper helper) {
        final CraftingComputerBlockEntity computer = computer(helper, new BlockPos(2, 2, 2), "mc_dos");
        if (computer == null) {
            return;
        }
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerCliComputer cli = new ServerCliComputer(computer, helper.getLevel());
                    final CliShell shell = CliCommands.shellFor(cli, 52);
                    final String root = run(shell, cli, "dir");
                    helper.assertFalse(root.contains("File Not Found"), "the root is not empty; got " + root);
                    helper.assertTrue(root.contains("COMMAND.COM") && root.contains("MCDOS.SYS")
                                    && root.contains("CONFIG.SYS") && root.contains("AUTOEXEC.BAT")
                                    && root.contains("DOS"),
                            "the system is at the root of its disk; got " + root);
                    helper.assertFalse(root.contains("Program Files") || root.contains("usr"),
                            "and nothing of another family's is; got " + root);
                    final String tools = run(shell, cli, "dir DOS");
                    helper.assertTrue(tools.contains("HIMEM.SYS") && tools.contains("README.TXT"),
                            "its tools are under DOS; got " + tools);
                    final String typed = run(shell, cli, "type autoexec.bat");
                    helper.assertTrue(typed.contains("PATH C:\\DOS"),
                            "a name is found whatever case it is typed in; got " + typed);
                    helper.assertFalse(typed.contains("C:\\SCC"), "and names no program before one is installed");

                    computer.console().install(jsc("scc").toString());
                    helper.assertTrue(run(shell, cli, "dir").contains("SCC"), "an installed program has a directory");
                    final String program = run(shell, cli, "dir SCC");
                    helper.assertTrue(program.contains("SCC.EXE") && program.contains("README.TXT"),
                            "with the program and its notes in it; got " + program);
                    helper.assertTrue(run(shell, cli, "type AUTOEXEC.BAT").contains("PATH C:\\DOS;C:\\SCC"),
                            "and the search path names it");
                    // The command processor goes as any file does; the machine then will not start without it.
                    final String del = run(shell, cli, "del COMMAND.COM");
                    helper.assertFalse(run(shell, cli, "dir").contains("COMMAND.COM"),
                            "the command processor can be deleted; del said " + del);
                    helper.assertFalse(SystemIntegrity.check(computer).whole(), "and the system will not start");
                })
                .thenSucceed();
    }

    /** Linux: an installed package under /usr/bin and /usr/share, and the distribution in /etc/os-release. */
    @GameTest(template = ARENA)
    public static void linux_listsInstalledPackagesUnderUsr(final GameTestHelper helper) {
        final CraftingComputerBlockEntity computer = computer(helper, new BlockPos(2, 2, 2), "ubuntu");
        if (computer == null) {
            return;
        }
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerCliComputer cli = new ServerCliComputer(computer, helper.getLevel());
                    final CliShell shell = CliCommands.shellFor(cli, 52);
                    final String release = run(shell, cli, "cat /etc/os-release");
                    helper.assertTrue(release.contains("NAME=\"Ubuntu\""), "the distribution names itself; got " + release);
                    computer.console().install(jsc("screenfetch").toString());
                    final String bin = run(shell, cli, "ls /usr/bin");
                    helper.assertTrue(bin.contains("screenfetch"), "an installed package has its binary; got " + bin);
                    final String share = run(shell, cli, "cat /usr/share/screenfetch/readme");
                    helper.assertTrue(share.contains("screenfetch 3.9.1"), "and its readme with its version; got " + share);
                })
                .thenSucceed();
    }

    /** Linux: what is under /etc and in the logs says what the machine is, and /etc/hostname takes a name. */
    @GameTest(template = ARENA)
    public static void linux_settingsFilesSayWhatTheMachineIsAndHostnameTakesAName(final GameTestHelper helper) {
        final CraftingComputerBlockEntity computer = computer(helper, new BlockPos(2, 2, 2), "ubuntu");
        if (computer == null) {
            return;
        }
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final TerminalHand hand = new TerminalHand(computer, helper.getLevel());
                    final String name = hand.type("hostname").strip();
                    helper.assertTrue(hand.type("cat /etc/hostname").strip().equals(name),
                            "/etc/hostname holds the machine's name");
                    final String hosts = hand.type("cat /etc/hosts");
                    helper.assertTrue(hosts.contains("127.0.0.1") && hosts.contains(name),
                            "/etc/hosts names the machine; got " + hosts);
                    final String passwd = hand.type("cat /etc/passwd");
                    helper.assertTrue(passwd.contains("root:x:0:0") && passwd.contains("player:x:1000"),
                            "/etc/passwd lists the accounts; got " + passwd);
                    final String fstab = hand.type("cat /etc/fstab");
                    helper.assertTrue(fstab.contains("/dev/sda") && fstab.contains("ext4"),
                            "/etc/fstab lists what is mounted; got " + fstab);
                    final String taken = hand.type("echo quarry-7 > /etc/hostname");
                    helper.assertTrue(taken.isBlank() && hand.type("hostname").strip().equals("quarry-7"),
                            "a name written there is the machine's from then on; got " + taken);
                    final String refused = hand.type("echo -bad-name- > /etc/hostname");
                    helper.assertTrue(refused.contains("a hostname is letters, digits and hyphens"),
                            "what is no hostname is refused; got " + refused);
                    helper.assertTrue(hand.type("cat /etc/hostname").strip().equals("quarry-7"),
                            "and the name stays");
                    computer.console().install(jsc("screenfetch").toString());
                    final String binary = hand.type("cat /usr/bin/screenfetch");
                    helper.assertTrue(binary.contains("binary file"), "a program says it is no text; got " + binary);
                })
                .thenSucceed();
    }
}
