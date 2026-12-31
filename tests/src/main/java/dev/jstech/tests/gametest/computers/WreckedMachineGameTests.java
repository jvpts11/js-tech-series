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
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.boot.SystemIntegrity;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.ProgramFilesProjection;
import dev.jstech.computers.os.fs.RemovedFiles;
import dev.jstech.computers.os.fs.SystemTree;
import dev.jstech.computers.os.media.MediaItem;
import dev.jstech.computers.os.media.MediaKind;
import dev.jstech.computers.os.media.MediaReaderBlockEntity;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static dev.jstech.tests.testkit.computers.TestShell.shell;

/**
 * Wrecking your own computer, and what it costs you.
 *
 * <p>Nothing here is protected: a player who deletes the system has deleted it. What that means is decided by
 * what is missing, and it is decided at the next start, because a machine that is already running has the
 * system in memory and does not care, exactly as a real one would not.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class WreckedMachineGameTests {

    private WreckedMachineGameTests() {
    }

    private static final String ARENA = "empty";
    private static final int SETTLE = 6;

    /** How long a self-test is given to play out before the machine is asked where it got to. */
    private static final int POST_WAIT = 200;
    /** A drive beside the machine at (2,2,2), where a disc to start from goes. */
    private static final BlockPos DRIVE = new BlockPos(3, 2, 2);

    private static final ResourceLocation FRAMES_XP =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "frames_xp");
    private static final ResourceLocation FRAMES_11 =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "frames_11");
    private static final ResourceLocation DEBIAN =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "debian");

    /**
     * A running machine with that system on its disk.
     *
     * <p>Installed twice on purpose when the fixture already put one there: the second is the repair path,
     * and it is what writes the loader onto a disk whose system was put there before there were loaders.
     */
    private static PersonalComputerBlockEntity machine(final GameTestHelper helper,
                                                       final ResourceLocation system) {
        final PersonalComputerBlockEntity computer = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(new BlockPos(2, 2, 2));
        computer.installOs(system);
        computer.installOs(system);
        return computer;
    }

    /* Whether the system's file at {@code path} is on the machine's disk, as its explorer and its prompt list it. */
    private static boolean present(final PersonalComputerBlockEntity computer, final String path) {
        return ProgramFilesProjection.isFile(computer, path);
    }

    /* Deletes the system's file at {@code path}, as the player's own delete does; true when it was there. */
    private static boolean delete(final PersonalComputerBlockEntity computer, final String path) {
        return ProgramFilesProjection.remove(computer, computer.systemDisk(), path);
    }

    /** What is installed has its loader on the disk, or there would be nothing to delete. */
    @GameTest(template = ARENA)
    public static void installing_writesTheFileThatStartsTheSystem(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = machine(helper, FRAMES_XP);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final String loader = SystemIntegrity.loaderOf(computer.installedOs());
                    helper.assertTrue(present(computer, loader), "the loader is on the disk at " + loader);
                    helper.assertTrue(SystemIntegrity.check(computer).whole(),
                            "and the machine reads its own disk as whole");
                })
                .thenSucceed();
    }

    /**
     * The loader alone deleted: the system is found and will not start, and the machine says which file it
     * wanted, in the words its own family used.
     */
    @GameTest(template = ARENA)
    public static void deletingTheLoader_leavesASystemThatWillNotStart(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = machine(helper, FRAMES_XP);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final String loader = SystemIntegrity.loaderOf(computer.installedOs());
                    helper.assertTrue(delete(computer, loader), "nothing is protected, so it really goes");
                    helper.assertFalse(present(computer, loader), "and it is gone from the disk");

                    final SystemIntegrity.Result health = SystemIntegrity.check(computer);
                    helper.assertTrue(health.state() == SystemIntegrity.State.NO_LOADER,
                            "the system is found and will not start; got " + health);
                    helper.assertTrue(health.complaint().english().equals("kickmgr is missing"),
                            "in this family's own words; got " + health.complaint());
                    helper.assertTrue(computer.hasOs(),
                            "the disk still says a system is installed, which is why it is found at all");
                })
                .thenSucceed();
    }

    /** The whole folder gone: nothing to find at all, which is the same as an empty disk. */
    @GameTest(template = ARENA)
    public static void deletingTheSystemFolder_leavesNothingToFind(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = machine(helper, FRAMES_XP);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final String loader = SystemIntegrity.loaderOf(computer.installedOs());
                    delete(computer, loader);
                    DiskFilesystem.rmdir(computer.systemDisk(),
                            SystemIntegrity.folderOf(computer.installedOs()), FilesystemKind.HIERARCHICAL);

                    helper.assertTrue(SystemIntegrity.check(computer).state() == SystemIntegrity.State.NO_SYSTEM,
                            "there is no system on this disk at all; got " + SystemIntegrity.check(computer));
                })
                .thenSucceed();
    }

    /**
     * A Linux says it in its own words, over its own file, which is the whole point of asking the system: its kernel
     * gone, GRUB cannot load it and stops at its rescue prompt; the first program gone, the kernel panics.
     */
    @GameTest(template = ARENA)
    public static void aLinux_complainsTheWayALinuxDoes(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = machine(helper, DEBIAN);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    delete(computer, SystemIntegrity.loaderOf(computer.installedOs()));
                    final SystemIntegrity.Result health = SystemIntegrity.check(computer);
                    helper.assertTrue(health.complaint().english().contains("grub rescue"),
                            "GRUB stops at its rescue prompt; got " + health.complaint());
                    computer.installOs(DEBIAN);
                    delete(computer, "sbin/init");
                    helper.assertTrue(SystemIntegrity.check(computer).complaint().english().contains("Kernel panic"),
                            "a Linux with no init panics; got " + SystemIntegrity.check(computer).complaint());
                })
                .thenSucceed();
    }

    /**
     * A file the system does not need to start takes away only what it does: the shell gone, the machine still
     * starts, with no desktop; installing over it puts the shell back.
     */
    @GameTest(template = ARENA)
    public static void deletingTheShell_leavesAMachineThatStartsWithNoDesktop(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = machine(helper, FRAMES_XP);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(delete(computer, "Frames/explorer.exe"), "the shell can be deleted");
                    helper.assertTrue(SystemIntegrity.check(computer).whole(), "the machine still starts");
                    helper.assertTrue(RemovedFiles.missingRoles(computer.systemDisk(), Platform.FRAMES, false)
                            .contains(SystemTree.Role.SHELL), "with its shell gone");
                    computer.installOs(FRAMES_XP);
                    helper.assertTrue(present(computer, "Frames/explorer.exe"), "installing over it puts it back");
                })
                .thenSucceed();
    }

    /**
     * The newest Frames is wreckable like every other: its loader is on the disk, the player's own DEL takes
     * it off, and the self-test that follows stops the machine where it stands.
     *
     * <p>Through the shell rather than through the filesystem API, because what has to be true is that the
     * player can do it with the machine in front of them, and a file the API can delete but the prompt will
     * not is a file nobody can really delete.
     */
    @GameTest(template = ARENA)
    public static void theNewestFrames_isWreckedByThePlayersOwnDelete(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = machine(helper, FRAMES_11);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final String loader = SystemIntegrity.loaderOf(computer.installedOs());
                    helper.assertTrue(present(computer, loader), "the newest Frames has its loader too, at " + loader);

                    final List<String> listed = shell(helper, computer, "dir " + dos(loader));
                    helper.assertTrue(listed.stream().anyMatch(line -> line.contains("kickmgr")),
                            "and the player can see it from the prompt; got " + listed);

                    final List<String> said = shell(helper, computer, "del " + dos(loader));
                    helper.assertTrue(!present(computer, loader),
                            "DEL really takes it off the disk; the machine said " + said);

                    final SystemIntegrity.Result health = SystemIntegrity.check(computer);
                    helper.assertTrue(health.state() == SystemIntegrity.State.NO_LOADER
                                    && health.complaint().english().equals("kickmgr is missing"),
                            "and the machine knows what it is missing; got " + health);
                })
                .thenSucceed();
    }

    /** A machine whose loader is gone stops at its own self-test instead of showing a desktop. */
    @GameTest(template = ARENA, timeoutTicks = POST_WAIT * 2)
    public static void aWreckedMachine_stopsAtItsOwnSelfTest(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = machine(helper, FRAMES_11);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    delete(computer, SystemIntegrity.loaderOf(computer.installedOs()));
                    computer.setNeedsPost(true);
                })
                .thenExecuteAfter(POST_WAIT, () -> helper.assertTrue(computer.haltedAtPost(),
                        "the machine is standing at its own failure rather than showing a desktop"))
                .thenSucceed();
    }

    /**
     * A machine with no system folder left stands at its failure too, and a medium is what lets it go on.
     *
     * <p>The two halts are the same halt to the machine: what is on the disk is not whole, so there is
     * nowhere to go. A disk still saying a system is installed is not somewhere to go, which is the whole
     * mistake a machine would be making if it booted one.
     */
    @GameTest(template = ARENA, timeoutTicks = POST_WAIT * 3)
    public static void aMachineWithNoSystemLeft_staysAtItsFailureUntilThereIsSomewhereToGo(
            final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = machine(helper, FRAMES_11);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    delete(computer, SystemIntegrity.loaderOf(computer.installedOs()));
                    DiskFilesystem.rmdir(computer.systemDisk(),
                            SystemIntegrity.folderOf(computer.installedOs()), FilesystemKind.HIERARCHICAL);
                    computer.setNeedsPost(true);
                })
                .thenExecuteAfter(POST_WAIT, () -> {
                    helper.assertTrue(computer.haltedAtPost(),
                            "with nothing left on the disk the machine stays where it is");
                    helper.assertTrue(computer.hasOs(),
                            "although the disk still says a system is installed, which is the trap");
                    // An install disc in a drive beside it is somewhere to go.
                    helper.setBlock(DRIVE, ComputingModule.CD_DRIVE.get());
                    final ItemStack disc = new ItemStack(ComputingModule.CD_ROM.get());
                    MediaItem.setKind(disc, MediaKind.OS_INSTALL);
                    MediaItem.setPayload(disc, FRAMES_XP);
                    ((MediaReaderBlockEntity) helper.getBlockEntity(DRIVE)).mediaSlot().setStackInSlot(0, disc);
                })
                .thenWaitUntil(() -> helper.assertFalse(computer.haltedAtPost(),
                        "a disc this machine can start from lets it go on"))
                .thenExecute(() -> helper.assertTrue(!computer.booting() && !computer.atBootMenu(),
                        "on to the disc, never into the system whose folder is gone"))
                .thenSucceed();
    }

    /** A DOS path for a file the disk keeps under slashes, which is how a player writes it at the prompt. */
    private static String dos(final String path) {
        return "C:\\" + path.replace('/', '\\');
    }

    /** Installing over it writes the loader back, which is how a wrecked machine is repaired. */
    @GameTest(template = ARENA)
    public static void installingOverIt_putsTheSystemBack(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = machine(helper, FRAMES_XP);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    DiskFilesystem.write(computer.systemDisk(), "Users/Public/Desktop/notes.txt",
                            FileType.TXT, "the player's own", Long.MAX_VALUE,
                            FilesystemKind.HIERARCHICAL);
                    delete(computer, SystemIntegrity.loaderOf(computer.installedOs()));
                    helper.assertFalse(SystemIntegrity.check(computer).whole(), "the loader gone, it will not start");

                    computer.installOs(FRAMES_XP);

                    helper.assertTrue(SystemIntegrity.check(computer).whole(),
                            "installing over it puts the system back");
                    helper.assertTrue(DiskFilesystem.exists(computer.systemDisk(),
                                    "Users/Public/Desktop/notes.txt"),
                            "and the player's own files are still there");
                })
                .thenSucceed();
    }
}
