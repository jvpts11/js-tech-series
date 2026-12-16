/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import com.mojang.authlib.GameProfile;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.machine.FileCopyJobs;
import dev.jstech.computers.operation.payload.CopyProgressPayload;
import dev.jstech.computers.operation.payload.files.FileTransferPayloads;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.fs.CopyTiming;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.StoredFile;
import dev.jstech.computers.os.media.MediaFormat;
import dev.jstech.computers.os.media.MediaReaderBlockEntity;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.text.Text;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A file copy takes time: its size read at the pace of the slower volume, the file arriving when that time is up and
 * not before; a machine copies one file after another; paused copies stand still until taken up again; a cancelled
 * copy never arrives.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class FileCopyGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos PC = new BlockPos(2, 2, 2);
    private static final BlockPos DRIVE = new BlockPos(3, 2, 2);
    /** The longest file there is, so its copy onto a floppy takes long enough to be seen under way. */
    private static final int BIG_FILE_CHARS = StoredFile.MOST_CHARS;
    private static final String SOURCE = "big.txt";
    private static final String COPIED = "big - Copy.txt";
    /* A tick or two for the copy's end to be handled after its time. */
    private static final int SLACK = 3;

    private FileCopyGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void copy_ontoAFloppyArrivesWhenItsSizeAtTheFloppysPaceHasGone(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = withFloppy(helper);
        final ItemStack disk = computer.systemDisk();
        writeBigFile(helper, disk);
        final int ticks = expectedTicks(disk);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(computer.enabledEndpoints().contains(drive(helper)),
                        "the floppy drive links to the computer"))
                .thenExecute(() -> {
                    helper.assertTrue(ticks > SLACK, "the copy takes a while; it takes " + ticks + " ticks");
                    FileTransferPayloads.copy(helper.getLevel(), player(helper),
                            IHostAddress.of(helper.absolutePos(PC)), SOURCE,
                            floppy(helper));
                    helper.assertTrue(!onFloppy(helper, SOURCE), "nothing arrives the moment the copy starts");
                    helper.assertTrue(FileCopyJobs.runningOn(helper.getLevel(),
                            IHostAddress.of(helper.absolutePos(PC))) == 1,
                            "the copy is under way");
                })
                .thenExecuteAfter(ticks - 2, () -> helper.assertTrue(!onFloppy(helper, SOURCE),
                        "just before its time it has not arrived"))
                .thenExecuteAfter(SLACK + 2, () -> {
                    helper.assertTrue(onFloppy(helper, SOURCE), "it has arrived once its time is up");
                    helper.assertTrue(FileCopyJobs.runningOn(helper.getLevel(),
                            IHostAddress.of(helper.absolutePos(PC))) == 0,
                            "and nothing is under way any more");
                })
                .thenSucceed();
    }

    /** A folder pasted onto a medium goes across with every file and every folder it holds, and stays where it was. */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void copy_aFolderGoesAcrossWithAllItHolds(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = withFloppy(helper);
        final ItemStack disk = computer.systemDisk();
        DiskFilesystem.mkdirs(disk, "Recipes/Furnace", FilesystemKind.HIERARCHICAL);
        DiskFilesystem.write(disk, "Recipes/glass.txt", FileType.TXT, "sand", Long.MAX_VALUE,
                FilesystemKind.HIERARCHICAL);
        DiskFilesystem.write(disk, "Recipes/Furnace/iron.txt", FileType.TXT, "ore", Long.MAX_VALUE,
                FilesystemKind.HIERARCHICAL);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(computer.enabledEndpoints().contains(drive(helper)),
                        "the floppy drive links to the computer"))
                .thenExecute(() -> FileTransferPayloads.copy(helper.getLevel(), player(helper),
                        IHostAddress.of(helper.absolutePos(PC)), "Recipes", floppy(helper)))
                .thenWaitUntil(() -> helper.assertTrue(
                        FileCopyJobs.runningOn(helper.getLevel(),
                                IHostAddress.of(helper.absolutePos(PC))) == 0, "the copy settles"))
                .thenExecute(() -> {
                    final ItemStack floppy = ((MediaReaderBlockEntity) helper.getBlockEntity(DRIVE)).mediaSlot()
                            .getStackInSlot(0);
                    helper.assertTrue(DiskFilesystem.read(floppy, "Recipes/glass.txt").orElse("").equals("sand"),
                            "the folder's file is on the floppy");
                    helper.assertTrue(DiskFilesystem.read(floppy, "Recipes/Furnace/iron.txt").orElse("")
                            .equals("ore"), "and the file of the folder inside it");
                    helper.assertTrue(DiskFilesystem.read(computer.systemDisk(), "Recipes/Furnace/iron.txt")
                            .isPresent(), "the folder copied is still on the disk");
                })
                .thenSucceed();
    }

    /** A move onto a floppy that already holds a file of that name leaves both files as they were. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void move_ontoANameAlreadyTakenLeavesBothFilesAlone(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = withFloppy(helper);
        final ItemStack disk = computer.systemDisk();
        DiskFilesystem.write(disk, "note.txt", FileType.TXT, "from the disk", Long.MAX_VALUE,
                FilesystemKind.HIERARCHICAL);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(computer.enabledEndpoints().contains(drive(helper)),
                        "the floppy drive links to the computer"))
                .thenExecute(() -> {
                    final ItemStack floppy = ((MediaReaderBlockEntity) helper.getBlockEntity(DRIVE)).mediaSlot()
                            .getStackInSlot(0);
                    DiskFilesystem.write(floppy, "note.txt", FileType.TXT, "from the floppy", Long.MAX_VALUE,
                            FilesystemKind.HIERARCHICAL);
                    FileTransferPayloads.move(helper.getLevel(), player(helper),
                            IHostAddress.of(helper.absolutePos(PC)), "note.txt",
                            floppy(helper));
                })
                .thenWaitUntil(() -> helper.assertTrue(
                        FileCopyJobs.runningOn(helper.getLevel(),
                                IHostAddress.of(helper.absolutePos(PC))) == 0, "the move settles"))
                .thenExecute(() -> {
                    final ItemStack floppy = ((MediaReaderBlockEntity) helper.getBlockEntity(DRIVE)).mediaSlot()
                            .getStackInSlot(0);
                    helper.assertTrue(DiskFilesystem.read(floppy, "note.txt").orElse("").equals("from the floppy"),
                            "the floppy's own file is not written over");
                    helper.assertTrue(DiskFilesystem.read(computer.systemDisk(), "note.txt").isPresent(),
                            "and the file that was to move is still where it was");
                })
                .thenSucceed();
    }

    /** The same move, the player having chosen to replace: the moved file takes the floppy's file's place. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void move_ontoANameTakenWithReplaceTakesItsPlace(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = withFloppy(helper);
        DiskFilesystem.write(computer.systemDisk(), "note.txt", FileType.TXT, "from the disk", Long.MAX_VALUE,
                FilesystemKind.HIERARCHICAL);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(computer.enabledEndpoints().contains(drive(helper)),
                        "the floppy drive links to the computer"))
                .thenExecute(() -> {
                    final ItemStack floppy = ((MediaReaderBlockEntity) helper.getBlockEntity(DRIVE)).mediaSlot()
                            .getStackInSlot(0);
                    DiskFilesystem.write(floppy, "note.txt", FileType.TXT, "from the floppy", Long.MAX_VALUE,
                            FilesystemKind.HIERARCHICAL);
                    FileTransferPayloads.move(helper.getLevel(), player(helper),
                            IHostAddress.of(helper.absolutePos(PC)), "note.txt",
                            floppy(helper), true);
                })
                .thenWaitUntil(() -> helper.assertTrue(
                        FileCopyJobs.runningOn(helper.getLevel(),
                                IHostAddress.of(helper.absolutePos(PC))) == 0, "the move settles"))
                .thenExecute(() -> {
                    final ItemStack floppy = ((MediaReaderBlockEntity) helper.getBlockEntity(DRIVE)).mediaSlot()
                            .getStackInSlot(0);
                    helper.assertTrue(DiskFilesystem.read(floppy, "note.txt").orElse("").equals("from the disk"),
                            "the floppy now holds the moved file: "
                                    + DiskFilesystem.read(floppy, "note.txt").orElse("nothing"));
                    helper.assertTrue(DiskFilesystem.read(computer.systemDisk(), "note.txt").isEmpty(),
                            "and the disk no longer does, the file having moved");
                })
                .thenSucceed();
    }

    /** Within one disk too: the file cut and pasted into a folder replaces the one of its name there. */
    @GameTest(template = ARENA)
    public static void move_withinADiskWithReplaceTakesThePlaceOfTheFileOfItsName(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = withFloppy(helper);
        final ItemStack disk = computer.systemDisk();
        DiskFilesystem.write(disk, "notes/note.txt", FileType.TXT, "the old one", Long.MAX_VALUE,
                FilesystemKind.HIERARCHICAL);
        DiskFilesystem.write(disk, "note.txt", FileType.TXT, "the new one", Long.MAX_VALUE,
                FilesystemKind.HIERARCHICAL);
        FileTransferPayloads.move(helper.getLevel(), player(helper), IHostAddress.of(helper.absolutePos(PC)),
                "note.txt", "notes",
                false);
        helper.assertTrue(DiskFilesystem.read(computer.systemDisk(), "notes/note.txt").orElse("").equals("the old one")
                        && DiskFilesystem.read(computer.systemDisk(), "note.txt").isPresent(),
                "without replace the name taken leaves both files alone");
        FileTransferPayloads.move(helper.getLevel(), player(helper), IHostAddress.of(helper.absolutePos(PC)),
                "note.txt", "notes",
                true);
        helper.assertTrue(DiskFilesystem.read(computer.systemDisk(), "notes/note.txt").orElse("").equals("the new one"),
                "with replace the moved file is the one in the folder: "
                        + DiskFilesystem.read(computer.systemDisk(), "notes/note.txt").orElse("nothing"));
        helper.assertTrue(DiskFilesystem.read(computer.systemDisk(), "note.txt").isEmpty(),
                "and it has left where it was");
        helper.succeed();
    }

    /** When every numbered name up to 99 is taken, the copy is refused instead of writing over the last one. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void copy_withEveryCopyNameTakenWritesNothing(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = withFloppy(helper);
        DiskFilesystem.write(computer.systemDisk(), "note.txt", FileType.TXT, "from the disk", Long.MAX_VALUE,
                FilesystemKind.HIERARCHICAL);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(computer.enabledEndpoints().contains(drive(helper)),
                        "the floppy drive links to the computer"))
                .thenExecute(() -> {
                    final ItemStack floppy = ((MediaReaderBlockEntity) helper.getBlockEntity(DRIVE)).mediaSlot()
                            .getStackInSlot(0);
                    DiskFilesystem.write(floppy, "note.txt", FileType.TXT, "kept", Long.MAX_VALUE,
                            FilesystemKind.HIERARCHICAL);
                    DiskFilesystem.write(floppy, "note - Copy.txt", FileType.TXT, "kept", Long.MAX_VALUE,
                            FilesystemKind.HIERARCHICAL);
                    for (int n = 2; n <= 99; n++) {
                        DiskFilesystem.write(floppy, "note - Copy (" + n + ").txt", FileType.TXT, "kept",
                                Long.MAX_VALUE, FilesystemKind.HIERARCHICAL);
                    }
                    FileTransferPayloads.copy(helper.getLevel(), player(helper),
                            IHostAddress.of(helper.absolutePos(PC)), "note.txt",
                            floppy(helper));
                })
                .thenWaitUntil(() -> helper.assertTrue(
                        FileCopyJobs.runningOn(helper.getLevel(),
                                IHostAddress.of(helper.absolutePos(PC))) == 0, "the copy settles"))
                .thenExecute(() -> {
                    final ItemStack floppy = ((MediaReaderBlockEntity) helper.getBlockEntity(DRIVE)).mediaSlot()
                            .getStackInSlot(0);
                    helper.assertTrue(DiskFilesystem.read(floppy, "note - Copy (99).txt").orElse("").equals("kept"),
                            "the last numbered name is not written over");
                    helper.assertTrue(DiskFilesystem.read(floppy, "note.txt").orElse("").equals("kept"),
                            "and neither is the first");
                    helper.assertTrue(!DiskFilesystem.exists(floppy, "note - Copy (100).txt"),
                            "no name past the bound is invented");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void copies_onOneMachineGoOneAfterAnother(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = withFloppy(helper);
        final ItemStack disk = computer.systemDisk();
        writeBigFile(helper, disk);
        final int ticks = expectedTicks(disk);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(computer.enabledEndpoints().contains(drive(helper)),
                        "the floppy drive links to the computer"))
                .thenExecute(() -> {
                    FileTransferPayloads.copy(helper.getLevel(), player(helper),
                            IHostAddress.of(helper.absolutePos(PC)), SOURCE,
                            floppy(helper));
                    FileTransferPayloads.copy(helper.getLevel(), player(helper),
                            IHostAddress.of(helper.absolutePos(PC)), SOURCE,
                            floppy(helper));
                    helper.assertTrue(FileCopyJobs.runningOn(helper.getLevel(),
                            IHostAddress.of(helper.absolutePos(PC))) == 2,
                            "both copies are under way");
                })
                .thenExecuteAfter(ticks + SLACK, () -> {
                    helper.assertTrue(onFloppy(helper, SOURCE), "the first has arrived");
                    helper.assertTrue(!onFloppy(helper, COPIED), "the second is still going");
                })
                .thenExecuteAfter(ticks, () -> helper.assertTrue(onFloppy(helper, COPIED),
                        "the second arrives after its own time"))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void copy_calledOffNeverArrives(final GameTestHelper helper) {
        TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(PC);
        final AtomicInteger carried = new AtomicInteger();
        final long job = FileCopyJobs.start(helper.getLevel(), IHostAddress.of(helper.absolutePos(PC)), player(helper),
                new FileCopyJobs.Copy(CopyProgressPayload.COPY, "a.txt", Text.EMPTY, Text.EMPTY, 40L, 1.0), 40,
                carried::incrementAndGet);
        helper.assertTrue(job > 0L, "a copy that takes time is under way");
        FileCopyJobs.cancel(helper.getLevel(), IHostAddress.of(helper.absolutePos(PC)), job);
        helper.assertTrue(FileCopyJobs.runningOn(helper.getLevel(), IHostAddress.of(helper.absolutePos(PC))) == 0,
                "a cancelled copy is no longer under way");
        helper.runAfterDelay(50, () -> {
            helper.assertTrue(carried.get() == 0, "and never carried out");
            helper.succeed();
        });
    }

    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void copies_pausedStandStillAndGoOnWhenTakenUp(final GameTestHelper helper) {
        TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(PC);
        final AtomicInteger carried = new AtomicInteger();
        final BlockPos host = helper.absolutePos(PC);
        FileCopyJobs.start(helper.getLevel(), IHostAddress.of(host), player(helper),
                new FileCopyJobs.Copy(CopyProgressPayload.COPY, "a.txt", Text.EMPTY, Text.EMPTY, 40L, 1.0), 40,
                carried::incrementAndGet);
        FileCopyJobs.pause(helper.getLevel(), IHostAddress.of(host), true);
        helper.assertTrue(FileCopyJobs.pausedOn(helper.getLevel(), IHostAddress.of(host)),
                "the machine's copies are paused");
        // A copy asked for while the others stand waits with them, behind them.
        FileCopyJobs.start(helper.getLevel(), IHostAddress.of(host), player(helper),
                new FileCopyJobs.Copy(CopyProgressPayload.COPY, "b.txt", Text.EMPTY, Text.EMPTY, 20L, 1.0), 20,
                carried::incrementAndGet);
        helper.startSequence()
                .thenExecuteAfter(60, () -> {
                    helper.assertTrue(carried.get() == 0, "nothing is carried out while they stand, past their time");
                    FileCopyJobs.pause(helper.getLevel(), IHostAddress.of(host), false);
                    helper.assertTrue(!FileCopyJobs.pausedOn(helper.getLevel(), IHostAddress.of(host)),
                            "taken up again");
                })
                .thenExecuteAfter(35, () -> helper.assertTrue(carried.get() == 0,
                        "the first still has the whole of its time to go, having stood from its start"))
                .thenExecuteAfter(SLACK + 5, () -> helper.assertTrue(carried.get() == 1, "the first has arrived"))
                .thenExecuteAfter(20, () -> helper.assertTrue(carried.get() == 2, "and the second after it"))
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void copy_thatTakesNoTimeIsCarriedOutAtOnce(final GameTestHelper helper) {
        TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(PC);
        final AtomicInteger carried = new AtomicInteger();
        final long job = FileCopyJobs.start(helper.getLevel(), IHostAddress.of(helper.absolutePos(PC)), player(helper),
                new FileCopyJobs.Copy(CopyProgressPayload.COPY, "tiny.txt", Text.EMPTY, Text.EMPTY, 0L, 80.0), 0,
                carried::incrementAndGet);
        helper.assertTrue(job == 0L && carried.get() == 1, "a copy of nothing is done before anyone sees it");
        helper.succeed();
    }

    /* A running computer with a floppy drive against it and a floppy in the drive. */
    private static PersonalComputerBlockEntity withFloppy(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final PersonalComputerBlockEntity computer = world.placeRunningPersonalComputer(PC);
        world.setBlock(DRIVE, ComputingModule.FLOPPY_DRIVE.get());
        world.blockEntity(DRIVE, MediaReaderBlockEntity.class).mediaSlot()
                .setStackInSlot(0, new ItemStack(ComputingModule.FLOPPY_DISK.get()));
        return computer;
    }

    private static void writeBigFile(final GameTestHelper helper, final ItemStack disk) {
        final DiskFilesystem.WriteResult wrote = DiskFilesystem.write(disk, SOURCE, FileType.TXT,
                "x".repeat(BIG_FILE_CHARS), Long.MAX_VALUE, FilesystemKind.HIERARCHICAL);
        helper.assertTrue(wrote == DiskFilesystem.WriteResult.OK, "the big file is written; " + wrote);
    }

    /* The ticks the big file takes from the disk to the floppy: its weight at the slower of the two paces. */
    private static int expectedTicks(final ItemStack disk) {
        final int tier = HardwareRegistry.disk(disk) instanceof DiskSpec spec ? spec.tier().speedMultiplier() : 1;
        return CopyTiming.ticks(DiskFilesystem.weightOf(disk, SOURCE),
                CopyTiming.slowest(CopyTiming.diskRate(tier), CopyTiming.mediaRate(MediaFormat.FLOPPY)));
    }

    private static long drive(final GameTestHelper helper) {
        return helper.absolutePos(DRIVE).asLong();
    }

    /* The floppy as the explorer names it. */
    private static String floppy(final GameTestHelper helper) {
        return "media:" + drive(helper);
    }

    private static boolean onFloppy(final GameTestHelper helper, final String name) {
        return helper.getBlockEntity(DRIVE) instanceof MediaReaderBlockEntity reader
                && DiskFilesystem.exists(reader.mediaSlot().getStackInSlot(0), name);
    }

    private static ServerPlayer player(final GameTestHelper helper) {
        return FakePlayerFactory.get(helper.getLevel(), new GameProfile(UUID.randomUUID(), "copier"));
    }
}
