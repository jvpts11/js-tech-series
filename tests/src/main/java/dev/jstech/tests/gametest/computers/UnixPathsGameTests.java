/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import static dev.jstech.tests.testkit.computers.TestShell.says;
import static dev.jstech.tests.testkit.computers.TestShell.shell;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.operation.payload.files.FilePayloads;
import dev.jstech.computers.os.fs.DiskFiles;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.CliCommands;
import dev.jstech.computers.program.cli.CliShell;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestShell;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A path typed at a Unix prompt is one file whatever reads it: the home under a tilde and the folder another drive is
 * mounted at lead to the same place for a command, for the arrows of a line, for a word with a star in it and for an
 * editor. And what those systems say of a file is said their own way, by the name it was typed by.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class UnixPathsGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos WHERE = new BlockPos(2, 2, 2);
    private static final int SETTLE = 6;

    private UnixPathsGameTests() {
    }

    /** The file after an arrow is read as every command reads one: in the home, and on another drive. */
    @GameTest(template = ARENA)
    public static void arrows_leadWhereTheirPathSays(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = twoDrives(helper, "debian");
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    shell(helper, pc, "cd /etc");
                    shell(helper, pc, "echo in the home > ~/x.txt");
                    helper.assertTrue(DiskFiles.of(pc.diskInSlot(0)).files().containsKey("home/player/x.txt"),
                            "> ~/x.txt is a file of the home; the disk has "
                                    + DiskFiles.of(pc.diskInSlot(0)).files().keySet());
                    shell(helper, pc, "echo pears > /media/d/y.txt");
                    shell(helper, pc, "echo apples >> /media/d/y.txt");
                    helper.assertTrue(DiskFiles.of(pc.diskInSlot(1)).files().containsKey("y.txt"),
                            "> /media/d/y.txt is a file of the other drive; it has "
                                    + DiskFiles.of(pc.diskInSlot(1)).files().keySet());
                    final List<String> sorted = shell(helper, pc, "sort < /media/d/y.txt");
                    helper.assertTrue(sorted.equals(List.of("apples", "pears")), "and < reads it back; got " + sorted);
                })
                .thenSucceed();
    }

    /** The folder a Unix mounts its other drives in lists each of them, as the folder it is reached by. */
    @GameTest(template = ARENA)
    public static void mountsFolder_listsTheOtherDrives(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = twoDrives(helper, "debian");
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final List<String> media = shell(helper, pc, "ls /media");
                    helper.assertTrue(media.stream().map(String::strip).anyMatch("d/"::equals),
                            "ls /media lists the second drive's folder; got " + media);
                })
                .thenSucceed();
    }

    /** A star matches the names of the folder its path is in, and a file's name lists as that file. */
    @GameTest(template = ARENA)
    public static void stars_matchInTheHomeAndOnAnotherDrive(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = twoDrives(helper, "debian");
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    shell(helper, pc, "echo one > ~/a.txt");
                    shell(helper, pc, "echo two > ~/b.txt");
                    shell(helper, pc, "echo three > /media/d/c.txt");
                    final List<String> home = shell(helper, pc, "ls ~/*.txt");
                    helper.assertTrue(says(home, "a.txt") && says(home, "b.txt"), "ls ~/*.txt lists both; got " + home);
                    final List<String> media = shell(helper, pc, "cat /media/d/*.txt");
                    helper.assertTrue(media.equals(List.of("three")), "cat /media/d/*.txt reads it; got " + media);
                    final List<String> one = shell(helper, pc, "ls ~/a.txt");
                    helper.assertTrue(one.size() == 1 && one.getFirst().contains("a.txt"),
                            "a file lists as itself; got " + one);
                    shell(helper, pc, "cd /media/d");
                    final List<String> here = shell(helper, pc, "ls *.txt");
                    helper.assertTrue(here.size() == 1 && here.getFirst().equals("c.txt"),
                            "and where the prompt stands; got " + here);
                    final List<String> none = shell(helper, pc, "ls nothing.txt");
                    helper.assertTrue(says(none, "nothing.txt") && says(none, "No such file or directory"),
                            "a name that is not there is said to be; got " + none);
                })
                .thenSucceed();
    }

    /** The two names a shell keeps for where the player lives and stands are paths of the tree, drive and all. */
    @GameTest(template = ARENA)
    public static void homeAndPwd_areWholePathsOfTheTree(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = twoDrives(helper, "debian");
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(shell(helper, pc, "echo $HOME").equals(List.of("/home/player")),
                            "the home; got " + shell(helper, pc, "echo $HOME"));
                    shell(helper, pc, "cd /media/d");
                    helper.assertTrue(shell(helper, pc, "echo $PWD").equals(List.of("/media/d")),
                            "where the prompt stands; got " + shell(helper, pc, "echo $PWD"));
                })
                .thenSucceed();
    }

    /** An editor and a pager open the file their path names, on whichever drive the prompt stands. */
    @GameTest(template = ARENA)
    public static void editors_openTheFileOfTheDriveNamed(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = twoDrives(helper, "openbsd");
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    shell(helper, pc, "echo on the system disk > ~/x.txt");
                    shell(helper, pc, "echo on the other drive > /media/d/x.txt");
                    helper.assertTrue(opened(helper, pc, "vi /media/d/x.txt").contains("other drive"),
                            "vi opens the file of the drive; got " + opened(helper, pc, "vi /media/d/x.txt"));
                    shell(helper, pc, "cd /media/d");
                    helper.assertTrue(opened(helper, pc, "vi x.txt").contains("other drive"),
                            "also from its own folder; got " + opened(helper, pc, "vi x.txt"));
                    helper.assertTrue(opened(helper, pc, "less x.txt").contains("other drive"),
                            "and so does the pager; got " + opened(helper, pc, "less x.txt"));
                    helper.assertTrue(opened(helper, pc, "vi ~/x.txt").contains("system disk"),
                            "the home is on the system's disk still; got " + opened(helper, pc, "vi ~/x.txt"));
                })
                .thenSucceed();
    }

    /** What a file command could not do is said as these systems say it, never in DOS words. */
    @GameTest(template = ARENA)
    public static void refusals_areInUnixWordsByTheNameTyped(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = twoDrives(helper, "debian");
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    for (final String line : List.of("cp ~/none.txt ~/b.txt", "mv ~/none.txt ~/b.txt",
                            "cat ~/none.txt", "rm ~/none.txt")) {
                        final List<String> said = shell(helper, pc, line);
                        helper.assertTrue(says(said, "~/none.txt") && says(said, "No such file or directory"),
                                line + " says so in its own words; got " + said);
                        helper.assertFalse(says(said, "cannot find") || says(said, "C:"),
                                line + " says nothing of DOS; got " + said);
                    }
                })
                .thenSucceed();
    }

    /** whoami names the player on every Unix, and a word a system does not have is answered as that system would. */
    @GameTest(template = ARENA)
    public static void whoami_namesThePlayerOnEveryUnix(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final Map<String, PersonalComputerBlockEntity> machines = new LinkedHashMap<>();
        for (final String system : List.of("debian", "netbsd", "freebsd", "openbsd", "solarix_11")) {
            machines.put(system, world.placeRunningPersonalComputer(new BlockPos(1 + machines.size(), 2, 2),
                    ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, system)));
        }
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    machines.forEach((system, pc) -> {
                        helper.assertTrue(system.equals(pc.installedOsId().getPath()), system + " is on its disk");
                        final List<String> said = shell(helper, pc, "whoami");
                        helper.assertTrue(said.equals(List.of("player")), system + " says who it is; got " + said);
                    });
                    final List<String> unknown = shell(helper, machines.get("netbsd"), "nosuchthing");
                    helper.assertTrue(says(unknown, "nosuchthing: not found") && !says(unknown, "type 'help'"),
                            "NetBSD has no help to point at; got " + unknown);
                })
                .thenSucceed();
    }

    /** man, asked for no page, suggests one that is there to read. */
    @GameTest(template = ARENA)
    public static void man_suggestsAPageItHas(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = twoDrives(helper, "debian");
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final List<String> said = shell(helper, pc, "man");
                    helper.assertTrue(says(said, "man man") && !says(said, "man intro"),
                            "it suggests its own page; got " + said);
                    helper.assertFalse(says(shell(helper, pc, "man man"), "No manual entry"),
                            "which is there; got " + shell(helper, pc, "man man"));
                })
                .thenSucceed();
    }

    /* A computer with that system on its first disk, and a second one beside it with nothing on it. */
    private static PersonalComputerBlockEntity twoDrives(final GameTestHelper helper, final String system) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(WHERE,
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, system));
        pc.getHardware().setStackInSlot(PersonalComputerBlockEntity.DISK_SLOTS_START + 1,
                new ItemStack(ComputingModule.disk(StorageTier.HDD, DiskSize.GB_500)));
        return pc;
    }

    /* What the editor or pager that line gives the terminal to reads as its file, or what the line said instead. */
    private static String opened(final GameTestHelper helper, final PersonalComputerBlockEntity pc,
                                 final String line) {
        final ServerCliComputer computer = new ServerCliComputer(pc, helper.getLevel());
        final CliShell.Response response = CliCommands.shellFor(computer, TestShell.WIDTH).run(line, computer);
        return response.handOver() == null ? TestShell.text(response)
                : FilePayloads.readDiskFile(helper.getLevel(), pc, response.handOver().path())
                        .orElse("nothing at " + response.handOver().path());
    }
}
