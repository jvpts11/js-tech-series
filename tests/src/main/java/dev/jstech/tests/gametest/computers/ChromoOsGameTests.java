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
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.operation.payload.firmware.FirmwarePayloads;
import dev.jstech.computers.operation.payload.firmware.InstallerPayloads;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.OsDisks;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.PanelStyle;
import dev.jstech.computers.os.boot.BootSplash;
import dev.jstech.computers.os.boot.DiskCheck;
import dev.jstech.computers.os.boot.SystemIntegrity;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.RemovedFiles;
import dev.jstech.computers.os.install.InstallerFlow;
import dev.jstech.computers.os.install.InstallerStyle;
import dev.jstech.computers.os.media.MediaItem;
import dev.jstech.computers.os.media.MediaKind;
import dev.jstech.computers.os.media.MediaReaderBlockEntity;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.EraKit;
import dev.jstech.tests.testkit.computers.EraNetwork;
import dev.jstech.tests.testkit.computers.TerminalHand;
import dev.jstech.tests.testkit.computers.TestMirrors;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * ChromoOS (computers/docs/design/operating-systems.md): it comes up at its own desktop on any x86-64 PC of the
 * Standard, puts its own damaged files right at the next start and leaves its owner's alone, stops at its page when its
 * kernel is gone, installs from its medium or runs from it first, takes programs with apt, and starts over as new when
 * it is told to.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ChromoOsGameTests {

    private static final String ARENA = "empty";
    private static final String BENCH = "bench";
    private static final BlockPos WHERE = new BlockPos(2, 2, 2);
    private static final int SETTLE = 4;
    /* Long enough for a machine to test itself, come up, go off and come up again. */
    private static final int PATIENT = 1_600;
    private static final ResourceLocation CHROMO_OS = rl("chromo_os");
    private static final String CHROMO = rl("chromo").toString();
    private static final String VIM = rl("vim").toString();
    private static final String KERNEL = "boot/vmlinuz";
    /* Files of the system's own its start needs or its programs use, none of them the kernel. */
    private static final List<String> DAMAGED = List.of("sbin/init", "lib/libc.so.6", "bin/ls");
    private static final String NOTES = "home/notes.txt";
    private static final String WORDS = "bread, iron, redstone";

    private ChromoOsGameTests() {
    }

    /** It goes on a Standard x86-64 PC with its browser, and comes up at its own desktop. */
    @GameTest(template = ARENA, timeoutTicks = PATIENT)
    public static void chromoOs_comesUpAtItsOwnDesktopOnAStandardPc(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = placed(helper);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(up(pc), "the computer comes up"))
                .thenExecute(() -> {
                    helper.assertTrue(CHROMO_OS.equals(pc.installedOsId()), "ChromoOS is installed");
                    helper.assertTrue(CHROMO_OS.equals(pc.installedDesktopId()), "it comes up at its own desktop; got "
                            + pc.installedDesktopId());
                    helper.assertTrue(OsRegistry.getDesktop(CHROMO_OS).panelStyle() == PanelStyle.CHROMO,
                            "with its shelf");
                    helper.assertTrue(pc.installedOs().bootSplash() == BootSplash.CHROMO, "behind its own mark");
                    helper.assertTrue(pc.console().isInstalled(CHROMO), "with Chromo");
                })
                .thenSucceed();
    }

    /** Files of its own deleted are back at the next start, which says so; the owner's are as they were. */
    @GameTest(template = ARENA, timeoutTicks = PATIENT)
    public static void verifiedBoot_putsTheSystemsOwnFilesBackAndTouchesNoOthers(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = placed(helper);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(up(pc), "the computer comes up"))
                .thenExecute(() -> {
                    keepNotes(helper, pc);
                    for (final String file : DAMAGED) {
                        helper.assertTrue(RemovedFiles.remove(pc.systemDisk(), file), file + " is deleted");
                    }
                    helper.assertTrue(SystemIntegrity.check(pc).whole(), "none of which stops its start");
                    restart(pc);
                })
                .thenWaitUntil(() -> helper.assertTrue(pc.booting() && !pc.diskCheck().isEmpty(),
                        "its next start begins by putting itself right"))
                .thenExecute(() -> helper.assertTrue(pc.diskCheck().look() == DiskCheck.Look.CHROMO_REPAIR,
                        "and says so; got " + pc.diskCheck()))
                .thenWaitUntil(() -> helper.assertTrue(up(pc), "the system comes up after it"))
                .thenExecute(() -> {
                    for (final String file : DAMAGED) {
                        helper.assertFalse(RemovedFiles.removed(pc.systemDisk(), file), file + " is back");
                    }
                    helper.assertTrue(DiskFilesystem.read(pc.systemDisk(), NOTES).orElse("").equals(WORDS),
                            "and the owner's notes are as they were");
                })
                .thenSucceed();
    }

    /** With its kernel gone it cannot put itself right: the machine stops, in the system's own words. */
    @GameTest(template = ARENA, timeoutTicks = PATIENT)
    public static void verifiedBoot_withoutTheKernelStopsAtItsPage(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = placed(helper);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(up(pc), "the computer comes up"))
                .thenExecute(() -> {
                    keepNotes(helper, pc);
                    helper.assertTrue(RemovedFiles.remove(pc.systemDisk(), KERNEL), "the kernel is deleted");
                    final SystemIntegrity.Result health = SystemIntegrity.check(pc);
                    helper.assertTrue(health.state() == SystemIntegrity.State.NO_LOADER,
                            "the system is found and will not start; got " + health);
                    helper.assertTrue(health.complaint().english().equals("ChromoOS is missing or damaged."),
                            "in its own words; got " + health.complaint().english());
                    restart(pc);
                })
                .thenWaitUntil(() -> helper.assertTrue(pc.haltedAtPost(), "and the machine stops there"))
                .thenExecute(() -> {
                    helper.assertTrue(RemovedFiles.removed(pc.systemDisk(), KERNEL), "with nothing put back");
                    helper.assertTrue(DiskFilesystem.read(pc.systemDisk(), NOTES).orElse("").equals(WORDS),
                            "nor taken");
                })
                .thenSucceed();
    }

    /** Its terminal is a Debian's: apt installs from the Mirror, and offers no desktop in the place of its own. */
    @GameTest(template = BENCH, timeoutTicks = 2_000)
    public static void apt_installsFromTheMirrorButNoOtherDesktop(final GameTestHelper helper) {
        final EraNetwork network = EraNetwork.lay(TestWorldBuilder.forGameTest(helper), EraKit.STANDARD);
        final PersonalComputerBlockEntity computer = network.computer();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(computer.isRunning() && computer.networkUuid() != null,
                        "the computer is up on the network"))
                .thenExecute(() -> {
                    TestMirrors.whole(network.mainframe());
                    computer.togglePower();
                    computer.formatDisk(0);
                    helper.assertTrue(computer.installOs(CHROMO_OS), "ChromoOS installs");
                    computer.togglePower();
                    final TerminalHand hand = new TerminalHand(computer, helper.getLevel());
                    final String said = hand.yes("apt install vim");
                    helper.assertTrue(computer.console().isInstalled(VIM), "apt installs Vim; it said " + said);
                    hand.yes("apt install gnome");
                    helper.assertFalse(computer.console().isInstalled(rl("gnome").toString()),
                            "it has a desktop of its own and takes no other");
                    helper.assertTrue(CHROMO_OS.equals(computer.installedDesktopId()), "which is the one it keeps");
                })
                .thenSucceed();
    }

    /** Its medium opens ChromoOS Flex's page, which offers to try it first, and trying it writes nothing. */
    @GameTest(template = ARENA)
    public static void installer_offersToTryItFirstAndWritesNothing(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = mainframeWithInstallMedia(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE + 4, () -> {
                    mainframe.setNeedsPost(false);
                    helper.assertTrue(FirmwarePayloads.beginInstall(helper.getLevel(), mainframe, -1L, -1) == null,
                            "the installer opens");
                    final InstallerFlow flow = mainframe.installer();
                    helper.assertTrue(flow != null && flow.style() == InstallerStyle.CHROMO, "ChromoOS Flex's own");
                    helper.assertTrue(flow.has(InstallerFlow.TRY_FIRST), "with the offer to try it");
                    helper.assertTrue(InstallerPayloads.tryFirst(mainframe, flow), "which the machine takes");
                    helper.assertTrue(mainframe.installer() == null, "leaving the installer");
                    mainframe.settleLiveSession();
                    helper.assertTrue(mainframe.liveSession() && CHROMO_OS.equals(mainframe.installedOsId()),
                            "for a live session of ChromoOS");
                    helper.assertTrue(OsDisks.systemOn(mainframe.diskInSlot(0)) == null, "with the disk as it was");
                    helper.assertFalse(mainframe.powerwash(), "and nothing in it to start over");
                })
                .thenSucceed();
    }

    /** Powerwash takes the files and the programs and leaves the system as new; no other system has it. */
    @GameTest(template = ARENA, timeoutTicks = PATIENT)
    public static void powerwash_takesEverythingOffAndLeavesTheSystemAsNew(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = placed(helper);
        final PersonalComputerBlockEntity other = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(WHERE.east(3), rl("ubuntu"));
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(up(pc) && up(other), "both computers come up"))
                .thenExecute(() -> {
                    keepNotes(helper, pc);
                    pc.console().install(VIM);
                    helper.assertTrue(pc.powerwash(), "the machine starts over");
                    helper.assertFalse(DiskFilesystem.exists(pc.systemDisk(), NOTES), "without the notes");
                    helper.assertFalse(pc.console().isInstalled(VIM), "nor the program that was added");
                    helper.assertTrue(CHROMO_OS.equals(pc.installedOsId()), "with ChromoOS on it");
                    helper.assertTrue(pc.console().isInstalled(CHROMO), "and what it ships");
                    helper.assertFalse(other.powerwash(), "Ubuntu has no Powerwash");
                })
                .thenSucceed();
    }

    private static ResourceLocation rl(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }

    /* A Personal Computer of the Standard with ChromoOS on its one disk, switched on. */
    private static PersonalComputerBlockEntity placed(final GameTestHelper helper) {
        return TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(WHERE, CHROMO_OS);
    }

    private static boolean up(final PersonalComputerBlockEntity pc) {
        return pc.isRunning() && !pc.needsPost() && !pc.booting() && !pc.atBootMenu();
    }

    /* Switched off, cleanly, and on again. */
    private static void restart(final PersonalComputerBlockEntity pc) {
        pc.togglePower();
        pc.togglePower();
    }

    private static void keepNotes(final GameTestHelper helper, final PersonalComputerBlockEntity pc) {
        helper.assertTrue(DiskFilesystem.write(pc.systemDisk(), NOTES, FileType.TXT, WORDS, Long.MAX_VALUE,
                FilesystemKind.HIERARCHICAL) == DiskFilesystem.WriteResult.OK, "the owner keeps some notes");
    }

    /* A running Mainframe with an empty disk and, beside it, a CD drive holding ChromoOS's medium. */
    private static MainframeBlockEntity mainframeWithInstallMedia(final GameTestHelper helper) {
        helper.setBlock(WHERE, ComputingModule.MAINFRAME.get());
        if (!(helper.getBlockEntity(WHERE) instanceof MainframeBlockEntity mainframe)) {
            throw new IllegalStateException("no Mainframe at " + WHERE);
        }
        final ItemStackHandler inv = mainframe.getInventory();
        inv.setStackInSlot(MainframeBlockEntity.MOTHERBOARD_SLOT,
                new ItemStack(ComputingModule.MOTHERBOARD_MTX_S_2011.get()));
        inv.setStackInSlot(MainframeBlockEntity.CPU_SLOTS_START, new ItemStack(ComputingModule.CPU_SERVO_2620.get()));
        inv.setStackInSlot(MainframeBlockEntity.RAM_SLOTS_START, new ItemStack(ComputingModule.RAM_DDR3_8192.get()));
        inv.setStackInSlot(MainframeBlockEntity.PSU_SLOT, new ItemStack(ComputingModule.PSU_650G.get()));
        inv.setStackInSlot(MainframeBlockEntity.DISK_SLOTS_START,
                new ItemStack(ComputingModule.disk(StorageTier.HDD, DiskSize.GB_500)));
        mainframe.togglePower();
        final BlockPos readerPos = WHERE.east();
        helper.setBlock(readerPos, ComputingModule.CD_DRIVE.get());
        if (!(helper.getBlockEntity(readerPos) instanceof MediaReaderBlockEntity reader)) {
            throw new IllegalStateException("no reader at " + readerPos);
        }
        final ItemStack disc = new ItemStack(ComputingModule.CD_ROM.get());
        MediaItem.setKind(disc, MediaKind.OS_INSTALL);
        MediaItem.setPayload(disc, CHROMO_OS);
        reader.mediaSlot().setStackInSlot(0, disc);
        return mainframe;
    }
}
