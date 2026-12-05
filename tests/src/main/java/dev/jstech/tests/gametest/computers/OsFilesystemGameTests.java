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
import dev.jstech.computers.machine.DiscCopies;
import dev.jstech.computers.os.DiskSystems;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.OsDisks;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.VolumeLabel;
import dev.jstech.computers.os.boot.BootController;
import dev.jstech.computers.os.fs.DiskFileStore;
import dev.jstech.computers.os.fs.DiskFiles;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.FilesystemContents;
import dev.jstech.computers.os.fs.RecordingFile;
import dev.jstech.computers.os.fs.StoredFile;
import dev.jstech.computers.os.fs.SystemLayout;
import dev.jstech.computers.program.DesktopLayout;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.storage.DriveVolumes;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.audio.media.MediaId;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * In-world integration tests for the disk filesystem data model:
 * a disk's files (kept in the world's save under the id its stack carries) and its DISK_SYSTEMS data component.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class OsFilesystemGameTests {

    private OsFilesystemGameTests() {
    }

    private static final String ARENA = "empty";
    private static final int SETTLE = 4;

    @GameTest(template = ARENA)
    public static void fs_componentsRoundTripOnDisk(final GameTestHelper helper) {
        // Build a disk's stack (NVMe 1 TB, since any registered disk works).
        final ItemStack stack = new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1));

        // Write one IQL file on it: kept in the world's save under the id the stack carries.
        final StoredFile file = new StoredFile("a.iql", FileType.IQL, "SELECT *");
        final FilesystemContents fs = new FilesystemContents(Map.of("a.iql", file));
        DiskFiles.set(stack, fs);

        // Stamp it with the systems component identifying mc_net.
        final ResourceLocation osId =
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "mc_net");
        stack.set(ComputingComponents.DISK_SYSTEMS.get(), DiskSystems.of(osId));

        /*
         * copy() exercises the DataComponent codec path (the components are serialised and
         * deserialised into a fresh stack, exactly as happens on save/load).
         */
        final ItemStack copy = stack.copy();

        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(!copy.has(ComputingComponents.FILESYSTEM.get())
                                    && copy.has(ComputingComponents.FILES_ID.get())
                                    && DiskFiles.summary(copy).total() == 1,
                            "the item carries the files' id and their summary, never the files");
                    final FilesystemContents recovered = DiskFiles.of(copy);

                    final StoredFile recovered_file = recovered.files().get("a.iql");
                    helper.assertTrue(recovered_file != null,
                            "The 'a.iql' entry must be present after copy");
                    helper.assertTrue("SELECT *".equals(recovered_file.content()),
                            "File content must survive copy; got: " + recovered_file.content());
                    helper.assertTrue(FileType.IQL == recovered_file.type(),
                            "File type must survive copy; got: " + recovered_file.type());

                    final ResourceLocation recoveredOs =
                            OsDisks.systemOn(copy);
                    helper.assertTrue(recoveredOs != null,
                            "DISK_SYSTEMS component must survive stack.copy()");
                    helper.assertTrue(osId.equals(recoveredOs),
                            "the system on the disk must equal jsc:mc_net after copy; got: " + recoveredOs);
                })
                .thenSucceed();
    }

    /* A disk saved while its files rode on the item hands them to the world's save the first time they are read. */
    @GameTest(template = ARENA)
    public static void fs_aDiskSavedWithItsFilesOnTheItem_handsThemToTheWorld(final GameTestHelper helper) {
        final ItemStack stack = new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1));
        final StoredFile notes = new StoredFile("notes.txt", FileType.TXT, "kept");
        stack.set(ComputingComponents.FILESYSTEM.get(), new FilesystemContents(Map.of("notes.txt", notes)));
        final StoredFile read = DiskFiles.of(stack).files().get("notes.txt");
        helper.assertTrue(read != null && "kept".equals(read.content()), "the files read as they were saved");
        final UUID id = stack.get(ComputingComponents.FILES_ID.get());
        helper.assertTrue(id != null && !stack.has(ComputingComponents.FILESYSTEM.get()),
                "and the item carries their id from then on, not the files");
        helper.assertTrue(DiskFileStore.get(helper.getLevel().getServer()).files(id).files().containsKey("notes.txt"),
                "which are kept in the world's save under it");
        helper.assertTrue(DiskFiles.summary(stack).total() == 1 && DiskFiles.summary(stack).weight() > 0L,
                "with what the tooltip shows of them on the item: how many and what they weigh");
        helper.succeed();
    }

    /*
     * A disk made off the server's thread, as a creative tab makes one with a system on it, writes its files in
     * steps that read back what was written before, and carries them on the item; the server keeps them in the
     * world's save the first time it reads them.
     */
    @GameTest(template = ARENA)
    public static void fs_aDiskMadeOffTheServersThread_carriesItsFilesUntilTheServerReadsThem(
            final GameTestHelper helper) {
        final ItemStack stack = new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1));
        final Thread client = new Thread(() -> {
            DiskFiles.set(stack, DiskFiles.of(stack).withDir("Frames"));
            DiskFiles.set(stack, DiskFiles.of(stack).with(new StoredFile("Frames/boot.ini", FileType.TXT, "boot")));
        });
        client.start();
        try {
            client.join();
        } catch (final InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
        final FilesystemContents carried = stack.get(ComputingComponents.FILESYSTEM.get());
        helper.assertTrue(carried != null && carried.directories().contains("Frames")
                        && carried.files().containsKey("Frames/boot.ini"),
                "both steps ride on the item, the second reading back the first; got " + carried);
        helper.assertTrue(DiskFiles.summary(stack).total() == 1, "with what its tooltip shows of them");
        helper.assertTrue(DiskFiles.of(stack).files().containsKey("Frames/boot.ini")
                        && stack.has(ComputingComponents.FILES_ID.get())
                        && !stack.has(ComputingComponents.FILESYSTEM.get()),
                "the server reads them and keeps them in the world's save from then on");
        helper.succeed();
    }

    /* A disc copied onto another gives the copy files of its own, and an emptied disk lets its files go. */
    @GameTest(template = ARENA)
    public static void fs_aCopyHasFilesOfItsOwn_andFormattingLetsThemGo(final GameTestHelper helper) {
        final ItemStack image = new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1));
        DiskFiles.set(image, new FilesystemContents(Map.of("a.txt", new StoredFile("a.txt", FileType.TXT, "a"))));
        final ItemStack onto = new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1));
        DiscCopies.copyOnto(image, onto);
        final UUID imageId = image.get(ComputingComponents.FILES_ID.get());
        final UUID ontoId = onto.get(ComputingComponents.FILES_ID.get());
        helper.assertTrue(ontoId != null && !ontoId.equals(imageId) && DiskFiles.of(onto).files().containsKey("a.txt"),
                "the copy holds the same files under an id of its own");
        DiskFiles.set(onto, DiskFiles.of(onto).with(new StoredFile("b.txt", FileType.TXT, "b")));
        helper.assertTrue(!DiskFiles.of(image).files().containsKey("b.txt"),
                "so a file written on the copy is not on the disc it was copied from");
        DiskFiles.clear(onto);
        helper.assertTrue(DiskFileStore.get(helper.getLevel().getServer()).files(ontoId).files().isEmpty()
                        && DiskFiles.summary(onto).isEmpty(),
                "an emptied disk keeps nothing in the world's save, and its item shows no files");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void fs_volumeLabelRoundTripsAndClears(final GameTestHelper helper) {
        final ItemStack stack = new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1));

        // With no label set, a volume reads as its fallback name.
        helper.assertTrue("Local Disk".equals(VolumeLabel.of(stack, "Local Disk")),
                "An unlabeled volume must read as its fallback name");

        // A set label survives the DataComponent codec path (copy).
        VolumeLabel.set(stack, "Games");
        final ItemStack copy = stack.copy();

        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue("Games".equals(VolumeLabel.of(copy, "Local Disk")),
                            "A set volume label must survive copy; got: " + VolumeLabel.of(copy, "Local Disk"));

                    // Clearing the label (blank) restores the fallback name.
                    VolumeLabel.set(copy, "   ");
                    helper.assertTrue("Local Disk".equals(VolumeLabel.of(copy, "Local Disk")),
                            "Clearing the label must restore the fallback name");
                })
                .thenSucceed();
    }

    /**
     * Verifies that the installed OS lives on the system disk's DISK_SYSTEMS component:
     * installing the OS stamps the disk, and removing that disk makes hasOs() return false
     * (the computer falls back to firmware).
     */
    @GameTest(template = ARENA)
    public static void os_osLivesOnSystemDisk(final GameTestHelper helper) {
        final BlockPos pos = new BlockPos(2, 2, 2);

        // Place a Mainframe and install a valid hardware build including a disk.
        helper.setBlock(pos, ComputingModule.MAINFRAME.get());
        if (!(helper.getBlockEntity(pos) instanceof MainframeBlockEntity mainframe)) {
            helper.fail("no MainframeBlockEntity at " + pos);
            return;
        }
        final ItemStackHandler inv = mainframe.getInventory();
        inv.setStackInSlot(MainframeBlockEntity.MOTHERBOARD_SLOT,
                new ItemStack(ComputingModule.MOTHERBOARD_MTX_S_2011.get()));
        inv.setStackInSlot(MainframeBlockEntity.CPU_SLOTS_START,
                new ItemStack(ComputingModule.CPU_SERVO_2620.get()));
        inv.setStackInSlot(MainframeBlockEntity.RAM_SLOTS_START,
                new ItemStack(ComputingModule.RAM_DDR3_8192.get()));
        inv.setStackInSlot(MainframeBlockEntity.PSU_SLOT,
                new ItemStack(ComputingModule.PSU_650G.get()));
        // The disk must be installed BEFORE installOs() so the footprint check finds a disk.
        inv.setStackInSlot(MainframeBlockEntity.DISK_SLOTS_START,
                new ItemStack(ComputingModule.disk(StorageTier.HDD, DiskSize.GB_500)));
        mainframe.togglePower();

        final ResourceLocation soRede =
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "mc_net");

        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    // Install the Network OS onto the disk.
                    final boolean installed = mainframe.installOs(soRede);
                    helper.assertTrue(installed, "installOs(mc_net) must return true");
                    helper.assertTrue(mainframe.hasOs(), "hasOs() must be true after installation");
                    helper.assertTrue(soRede.equals(mainframe.installedOsId()),
                            "installedOsId() must equal jsc:mc_net; got " + mainframe.installedOsId());

                    // The system disk stack must carry the DISK_SYSTEMS component.
                    final ItemStack sysDisk = mainframe.systemDisk();
                    helper.assertFalse(sysDisk.isEmpty(), "systemDisk() must return a non-empty stack");
                    final ResourceLocation onDisk = OsDisks.systemOn(sysDisk);
                    helper.assertTrue(soRede.equals(onDisk),
                            "the system disk stack must carry that system == jsc:mc_net; got " + onDisk);

                    // Remove the disk from the inventory, and the OS must disappear with it.
                    inv.setStackInSlot(MainframeBlockEntity.DISK_SLOTS_START, ItemStack.EMPTY);

                    helper.assertFalse(mainframe.hasOs(),
                            "hasOs() must be false once the system disk is removed");
                    final BootController.BootTarget target =
                            BootController.targetForComputer(mainframe);
                    helper.assertTrue(target == BootController.BootTarget.FIRMWARE,
                            "boot target must be FIRMWARE without the system disk; got " + target);
                })
                .thenSucceed();
    }

    // DiskFilesystem

    /**
     * A file never takes the name of a folder, whether the folder was made on its own or exists because files
     * sit in it. Writing, renaming or copying onto one used to leave a file and a folder of the same name.
     */
    @GameTest(template = ARENA)
    public static void fs_aFileIsNeverPutWhereAFolderIs(final GameTestHelper helper) {
        final ItemStack disk = new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1));
        final FilesystemKind kind = FilesystemKind.HIERARCHICAL;
        helper.assertTrue(DiskFilesystem.mkdir(disk, "Reports", kind), "a folder is made");
        DiskFilesystem.write(disk, "Docs/notes.txt", FileType.TXT, "inside", Long.MAX_VALUE, kind);
        DiskFilesystem.write(disk, "summary.txt", FileType.TXT, "the summary", Long.MAX_VALUE, kind);

        helper.assertTrue(DiskFilesystem.write(disk, "Reports", FileType.TXT, "x", Long.MAX_VALUE, kind)
                        == DiskFilesystem.WriteResult.INVALID_PATH, "a file is not written over a folder");
        helper.assertTrue(DiskFilesystem.write(disk, "Docs", FileType.TXT, "x", Long.MAX_VALUE, kind)
                        == DiskFilesystem.WriteResult.INVALID_PATH, "nor over one that holds files");
        helper.assertFalse(DiskFilesystem.rename(disk, "summary.txt", "Reports", kind),
                "a file is not renamed onto a folder");
        helper.assertFalse(DiskFilesystem.copy(disk, "summary.txt", "Docs", Long.MAX_VALUE, kind),
                "nor copied onto one");
        helper.assertTrue(DiskFilesystem.exists(disk, "summary.txt"), "and the file it would have been is untouched");
        helper.succeed();
    }

    /** A write followed by a read must return the same content (FLAT filesystem). */
    @GameTest(template = ARENA)
    public static void fs_writeThenReadRoundTrips(final GameTestHelper helper) {
        final ItemStack disk = new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1));

        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final DiskFilesystem.WriteResult result = DiskFilesystem.write(
                            disk, "daily.iql", FileType.IQL, "SELECT *", 1000L,
                            FilesystemKind.FLAT);
                    helper.assertTrue(result == DiskFilesystem.WriteResult.OK,
                            "write must return OK; got: " + result);

                    final Optional<String> content = DiskFilesystem.read(disk, "daily.iql");
                    helper.assertTrue(content.isPresent(),
                            "read must return a non-empty Optional after write");
                    helper.assertTrue("SELECT *".equals(content.get()),
                            "read content must equal the written value; got: " + content.get());
                })
                .thenSucceed();
    }

    /**
     * A write whose content cost exceeds the free-weight budget must return DISK_FULL
     * without modifying the disk.
     */
    @GameTest(template = ARENA)
    public static void fs_writeRejectsWhenDiskFull(final GameTestHelper helper) {
        final ItemStack disk = new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1));

        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    // Build a content string whose byte size (in mB-eq) exceeds the 0 budget.
                    final String largeContent = "A".repeat(4097); // 4 097 bytes → 2 mB-eq
                    final DiskFilesystem.WriteResult result = DiskFilesystem.write(
                            disk, "big.txt", FileType.TXT, largeContent, 0L,
                            FilesystemKind.FLAT);
                    helper.assertTrue(result == DiskFilesystem.WriteResult.DISK_FULL,
                            "write must return DISK_FULL when cost > freeWeight; got: " + result);

                    // The disk must NOT have been mutated.
                    helper.assertFalse(DiskFilesystem.exists(disk, "big.txt"),
                            "the file must not exist on the disk after a DISK_FULL rejection");
                })
                .thenSucceed();
    }

    /**
     * Writing with FileType.DAT (a virtual projection type) must be rejected as READ_ONLY.
     */
    @GameTest(template = ARENA)
    public static void fs_cannotWriteDatType(final GameTestHelper helper) {
        final ItemStack disk = new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1));

        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final DiskFilesystem.WriteResult result = DiskFilesystem.write(
                            disk, "storage.dat", FileType.DAT, "", 1000L,
                            FilesystemKind.FLAT);
                    helper.assertTrue(result == DiskFilesystem.WriteResult.READ_ONLY,
                            "write with FileType.DAT must return READ_ONLY; got: " + result);
                })
                .thenSucceed();
    }

    // StorageProjection

    /**
     * A disk whose storage volume holds two StorageKeys must surface two read-only .dat entries in
     * list(); read() on a .dat path must return empty; delete() on a .dat path must return false.
     */
    @GameTest(template = ARENA)
    public static void fs_datProjectionMirrorsStorageReadOnly(final GameTestHelper helper) {
        final ItemStack disk = new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1));

        // Fill the disk's volume with two distinct StorageKeys.
        final StorageKey cobble = StorageKey.of(Items.COBBLESTONE);
        final StorageKey iron = StorageKey.of(Items.IRON_INGOT);
        final long cobbleQty = 500L;
        final long ironQty = 3L;
        final Map<StorageKey, Long> map = new LinkedHashMap<>();
        map.put(cobble, cobbleQty);
        map.put(iron, ironQty);
        DriveVolumes.write(disk, map);

        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    // list() in FLAT mode must include two .dat entries.
                    final List<DiskFilesystem.FileEntry> entries =
                            DiskFilesystem.list(disk, "", FilesystemKind.FLAT);
                    final long datCount = entries.stream()
                            .filter(e -> e.type() == FileType.DAT)
                            .count();
                    helper.assertTrue(datCount == 2L,
                            "expected 2 .dat entries from the storage volume; got: " + datCount);

                    // All .dat entries must be read-only.
                    final boolean allReadOnly = entries.stream()
                            .filter(e -> e.type() == FileType.DAT)
                            .allMatch(DiskFilesystem.FileEntry::readOnly);
                    helper.assertTrue(allReadOnly,
                            ".dat entries must all be marked readOnly");

                    // Each .dat entry's weight must equal key.weight(qty).
                    boolean cobbleWeightOk = false;
                    boolean ironWeightOk = false;
                    for (final DiskFilesystem.FileEntry e : entries) {
                        if (e.type() != FileType.DAT) {
                            continue;
                        }
                        if (e.weight() == cobble.weight(cobbleQty)) {
                            cobbleWeightOk = true;
                        }
                        if (e.weight() == iron.weight(ironQty)) {
                            ironWeightOk = true;
                        }
                    }
                    helper.assertTrue(cobbleWeightOk,
                            "no .dat entry with weight == cobble.weight(500)");
                    helper.assertTrue(ironWeightOk,
                            "no .dat entry with weight == iron.weight(3)");

                    // read() on a .dat path must return empty.
                    final String firstDatPath = entries.stream()
                            .filter(e -> e.type() == FileType.DAT)
                            .findFirst()
                            .map(DiskFilesystem.FileEntry::path)
                            .orElse("");
                    helper.assertFalse(firstDatPath.isEmpty(),
                            "expected at least one .dat entry to have a path");
                    final Optional<String> readResult = DiskFilesystem.read(disk, firstDatPath);
                    helper.assertFalse(readResult.isPresent(),
                            "read() on a .dat path must return empty; got: " + readResult);

                    // delete() on a .dat path must return false.
                    final boolean deleted = DiskFilesystem.delete(disk, firstDatPath);
                    helper.assertFalse(deleted,
                            "delete() on a .dat path must return false");
                })
                .thenSucceed();
    }

    // Real directories (hierarchical filesystem, the Frames desktop)

    /**
     * mkdir creates a persistent empty directory on a hierarchical disk and listDirs surfaces it;
     * a flat filesystem rejects directories.
     */
    @GameTest(template = ARENA)
    public static void fs_mkdirCreatesAndListsDirectory(final GameTestHelper helper) {
        final ItemStack disk = new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1));

        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(DiskFilesystem.mkdir(disk, "Projects", FilesystemKind.HIERARCHICAL),
                            "mkdir must return true on a hierarchical disk");
                    final List<String> dirs =
                            DiskFilesystem.listDirs(disk, "", FilesystemKind.HIERARCHICAL);
                    helper.assertTrue(dirs.contains("Projects"),
                            "listDirs must include the new directory; got " + dirs);
                    helper.assertFalse(DiskFilesystem.mkdir(disk, "More", FilesystemKind.FLAT),
                            "mkdir must return false on a flat filesystem");
                })
                .thenSucceed();
    }

    /**
     * A file written under a subdirectory implies that directory in listDirs and is listed inside
     * it (not at the root).
     */
    @GameTest(template = ARENA)
    public static void fs_listDirsInfersFromNestedFile(final GameTestHelper helper) {
        final ItemStack disk = new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1));

        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final DiskFilesystem.WriteResult r = DiskFilesystem.write(
                            disk, "Docs/notes.txt", FileType.TXT, "hi", 1000L,
                            FilesystemKind.HIERARCHICAL);
                    helper.assertTrue(r == DiskFilesystem.WriteResult.OK,
                            "nested write must succeed; got " + r);
                    final List<String> dirs =
                            DiskFilesystem.listDirs(disk, "", FilesystemKind.HIERARCHICAL);
                    helper.assertTrue(dirs.contains("Docs"),
                            "listDirs must infer 'Docs' from the nested file; got " + dirs);
                    final List<DiskFilesystem.FileEntry> atRoot =
                            DiskFilesystem.list(disk, "", FilesystemKind.HIERARCHICAL);
                    helper.assertTrue(atRoot.stream().noneMatch(e -> e.path().equals("Docs/notes.txt")),
                            "the nested file must not appear at the root");
                    final List<DiskFilesystem.FileEntry> inDocs =
                            DiskFilesystem.list(disk, "Docs", FilesystemKind.HIERARCHICAL);
                    helper.assertTrue(inDocs.stream().anyMatch(e -> e.path().equals("Docs/notes.txt")),
                            "the nested file must be listed inside Docs");
                })
                .thenSucceed();
    }

    /**
     * rmdir removes a directory and everything nested under it.
     */
    @GameTest(template = ARENA)
    public static void fs_rmdirRemovesRecursively(final GameTestHelper helper) {
        final ItemStack disk = new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1));

        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    DiskFilesystem.mkdir(disk, "Work", FilesystemKind.HIERARCHICAL);
                    DiskFilesystem.write(disk, "Work/a.txt", FileType.TXT, "x", 1000L,
                            FilesystemKind.HIERARCHICAL);
                    DiskFilesystem.write(disk, "Work/sub/b.txt", FileType.TXT, "y", 1000L,
                            FilesystemKind.HIERARCHICAL);
                    helper.assertTrue(DiskFilesystem.rmdir(disk, "Work", FilesystemKind.HIERARCHICAL),
                            "rmdir must return true when it removed content");
                    helper.assertFalse(DiskFilesystem.exists(disk, "Work/a.txt"),
                            "nested file a.txt must be gone");
                    helper.assertFalse(DiskFilesystem.exists(disk, "Work/sub/b.txt"),
                            "nested file b.txt must be gone");
                    helper.assertTrue(
                            DiskFilesystem.listDirs(disk, "", FilesystemKind.HIERARCHICAL).isEmpty(),
                            "no directories must remain after rmdir of the only tree");
                })
                .thenSucceed();
    }

    /**
     * The root is not a folder rmdir removes: a delete that reached it, as one of a whole medium did, would take
     * everything on the disk with it.
     */
    @GameTest(template = ARENA)
    public static void fs_rmdirLeavesTheRootAlone(final GameTestHelper helper) {
        final ItemStack disk = new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1));
        DiskFilesystem.mkdir(disk, "Work", FilesystemKind.HIERARCHICAL);
        DiskFilesystem.write(disk, "Work/a.txt", FileType.TXT, "x", 1000L, FilesystemKind.HIERARCHICAL);
        DiskFilesystem.write(disk, "top.txt", FileType.TXT, "y", 1000L, FilesystemKind.HIERARCHICAL);
        helper.assertFalse(DiskFilesystem.rmdir(disk, "", FilesystemKind.HIERARCHICAL),
                "rmdir of the root removes nothing");
        helper.assertTrue(DiskFilesystem.exists(disk, "Work/a.txt") && DiskFilesystem.exists(disk, "top.txt"),
                "every file stays on the disk");
        helper.succeed();
    }

    /**
     * Renaming a directory re-keys every file nested under it, preserving content.
     */
    @GameTest(template = ARENA)
    public static void fs_renameDirectoryRekeysContents(final GameTestHelper helper) {
        final ItemStack disk = new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1));

        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    DiskFilesystem.write(disk, "Old/a.txt", FileType.TXT, "data", 1000L,
                            FilesystemKind.HIERARCHICAL);
                    helper.assertTrue(DiskFilesystem.rename(disk, "Old", "New", FilesystemKind.HIERARCHICAL),
                            "directory rename must succeed");
                    helper.assertFalse(DiskFilesystem.exists(disk, "Old/a.txt"), "old path must be gone");
                    helper.assertTrue(DiskFilesystem.exists(disk, "New/a.txt"),
                            "content must move to the new path");
                    final Optional<String> c = DiskFilesystem.read(disk, "New/a.txt");
                    helper.assertTrue(c.isPresent() && "data".equals(c.get()),
                            "content must survive the rename");
                })
                .thenSucceed();
    }

    /**
     * A file's kind follows its name: renamed from .txt to .sgs it is a program, since its kind is read
     * off the extension everywhere else and a text file wearing a program's name would open in nothing.
     */
    @GameTest(template = ARENA)
    public static void fs_renameChangesTheKindWithTheExtension(final GameTestHelper helper) {
        final ItemStack disk = new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1));

        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    DiskFilesystem.write(disk, "progs/hello.txt", FileType.TXT, "class A {}", 1000L,
                            FilesystemKind.HIERARCHICAL);
                    helper.assertTrue(DiskFilesystem.rename(disk, "progs/hello.txt", "progs/hello.sgs",
                                    FilesystemKind.HIERARCHICAL), "renaming across kinds must succeed");
                    FileType kind = null;
                    for (final DiskFilesystem.FileEntry entry
                            : DiskFilesystem.list(disk, "progs", FilesystemKind.HIERARCHICAL)) {
                        if (entry.path().equals("progs/hello.sgs")) {
                            kind = entry.type();
                        }
                    }
                    helper.assertTrue(kind == FileType.SGS, "the renamed file must be a program, was " + kind);
                    final Optional<String> content = DiskFilesystem.read(disk, "progs/hello.sgs");
                    helper.assertTrue(content.isPresent() && "class A {}".equals(content.get()),
                            "the content must survive the change of kind");
                })
                .thenSucceed();
    }

    /**
     * Renaming into a kind the machine writes by itself is refused, the way writing one by hand is: a
     * .dat is a view of what a drive holds, and a real file under that name would be one nothing can edit.
     */
    @GameTest(template = ARENA)
    public static void fs_renameRefusesAKindTheMachineOwns(final GameTestHelper helper) {
        final ItemStack disk = new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1));

        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    DiskFilesystem.write(disk, "notes.txt", FileType.TXT, "keep", 1000L,
                            FilesystemKind.HIERARCHICAL);
                    helper.assertFalse(DiskFilesystem.rename(disk, "notes.txt", "notes.dat",
                            FilesystemKind.HIERARCHICAL), "renaming into .dat must be refused");
                    helper.assertFalse(DiskFilesystem.rename(disk, "notes.txt", "setup.exe",
                            FilesystemKind.HIERARCHICAL), "renaming into .exe must be refused");
                    helper.assertTrue(DiskFilesystem.exists(disk, "notes.txt"),
                            "the file must still be where it was after a refused rename");
                    // A name with no extension keeps the kind it had, so the file can still be opened.
                    helper.assertTrue(DiskFilesystem.rename(disk, "notes.txt", "notes",
                            FilesystemKind.HIERARCHICAL), "dropping the extension is allowed");
                    for (final DiskFilesystem.FileEntry entry
                            : DiskFilesystem.list(disk, "", FilesystemKind.HIERARCHICAL)) {
                        if (entry.path().equals("notes")) {
                            helper.assertTrue(entry.type() == FileType.TXT,
                                    "a file with no extension keeps its kind, was " + entry.type());
                        }
                    }
                })
                .thenSucceed();
    }

    /**
     * Renaming a directory onto an already-occupied destination is rejected, so colliding files in the
     * destination are never silently overwritten (no data loss).
     */
    @GameTest(template = ARENA)
    public static void fs_relocateRejectsDirectoryCollision(final GameTestHelper helper) {
        final ItemStack disk = new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1));

        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    DiskFilesystem.write(disk, "Old/a.txt", FileType.TXT, "moving", 1000L,
                            FilesystemKind.HIERARCHICAL);
                    DiskFilesystem.write(disk, "New/a.txt", FileType.TXT, "keep", 1000L,
                            FilesystemKind.HIERARCHICAL);
                    helper.assertFalse(
                            DiskFilesystem.rename(disk, "Old", "New", FilesystemKind.HIERARCHICAL),
                            "renaming a directory onto an occupied one must be rejected");
                    final Optional<String> kept = DiskFilesystem.read(disk, "New/a.txt");
                    helper.assertTrue(kept.isPresent() && "keep".equals(kept.get()),
                            "the destination file must NOT be overwritten when the rename is rejected");
                    final Optional<String> src = DiskFilesystem.read(disk, "Old/a.txt");
                    helper.assertTrue(src.isPresent() && "moving".equals(src.get()),
                            "the source file must remain after the rejected rename (no data lost)");
                })
                .thenSucceed();
    }

    /**
     * A program runs only on an OS that meets its declared capability and era: the ISMS needs a full desktop
     * (Frames), the IQL Engine service runs anywhere, an unregistered program is unrestricted, and a gated
     * program is refused when no OS is installed.
     */
    @GameTest(template = ARENA)
    public static void os_programGatingHonorsCapability(final GameTestHelper helper) {
        final ResourceLocation isms = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "isms");
        final ResourceLocation iql = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "iqlengine");
        final ResourceLocation frames95 = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "frames_95");
        final ResourceLocation framesXp = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "frames_xp");
        final ResourceLocation mcDos = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "mc_dos");
        final ResourceLocation unknown =
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "no_such_program");

        // Ample hardware, so only the platform and OS-version gates decide the outcome here.
        final int cpu = 9999;
        final int vram = 9999;
        helper.assertFalse(OsRegistry.canRunProgram(frames95, isms, cpu, vram),
                "the ISMS needs Frames XP or newer, so Frames 95 must refuse it");
        helper.assertTrue(OsRegistry.canRunProgram(framesXp, isms, cpu, vram),
                "the ISMS must run on Frames XP");
        helper.assertFalse(OsRegistry.canRunProgram(mcDos, isms, cpu, vram),
                "the ISMS must be refused on MC-DOS (wrong platform)");
        helper.assertTrue(OsRegistry.canRunProgram(mcDos, iql, cpu, vram),
                "the IQL Engine (a headless service) still runs on a non-Frames Mainframe");
        helper.assertFalse(OsRegistry.canRunProgram(null, isms, cpu, vram),
                "a gated program must be refused when no OS is installed");
        helper.assertTrue(OsRegistry.canRunProgram(mcDos, unknown, cpu, vram),
                "an unregistered program declares no requirement and must pass");
        // The Automation Manager reaches back to Frames XP, so a Legacy network keeps its jobs; not to Frames 95.
        final ResourceLocation frames11 = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "frames_11");
        final ResourceLocation autoMgr =
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "automation_manager");
        helper.assertFalse(OsRegistry.canRunProgram(frames95, autoMgr, cpu, vram),
                "the Automation Manager needs Frames XP or newer, so Frames 95 must refuse it");
        helper.assertTrue(OsRegistry.canRunProgram(framesXp, autoMgr, cpu, vram),
                "the Automation Manager must run on Frames XP");
        helper.assertTrue(OsRegistry.canRunProgram(frames11, autoMgr, cpu, vram),
                "the Automation Manager must run on Frames 11");
        helper.succeed();
    }

    /**
     * The single program registry is well-formed: every built-in program is registered, and each carries a
     * usable command name, display name and at least one platform. This guards the descriptor list against a
     * registration mistake (an empty field, a program that never reached the registry).
     */
    @GameTest(template = ARENA)
    public static void programs_registryIsWellFormed(final GameTestHelper helper) {
        final var builtins = dev.jstech.computers.os.OsBootstrap.builtinPrograms();
        helper.assertTrue(!builtins.isEmpty(), "the built-in program list must not be empty");
        for (final var spec : builtins) {
            helper.assertTrue(OsRegistry.getProgram(spec.id()) == spec,
                    "program " + spec.id() + " must be registered in the registry");
            helper.assertTrue(!spec.commandName().isBlank(), "program " + spec.id() + " needs a command name");
            helper.assertTrue(!spec.displayName().isBlank(), "program " + spec.id() + " needs a display name");
            helper.assertTrue(!spec.platforms().isEmpty(), "program " + spec.id() + " needs a platform");
        }
        // A known program resolves, and its title key follows the vanilla convention.
        final ResourceLocation isms = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "isms");
        helper.assertTrue(OsRegistry.getProgram(isms) != null, "the ISMS must be registered");
        helper.assertTrue(OsRegistry.getProgram(isms).titleKey().equals("program.jsc.isms"),
                "the title key must be program.jsc.isms");
        helper.assertTrue(OsRegistry.getProgram(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "nms"))
                == null, "the studio's old name is no longer a program of its own");

        /*
         * The OS registry is well-formed too: every built-in OS is registered with a display name and a
         * kernel that itself exists, so its lang key and install disc derive cleanly.
         */
        final var oses = dev.jstech.computers.os.OsBootstrap.builtinOses();
        helper.assertTrue(!oses.isEmpty(), "the built-in OS list must not be empty");
        for (final var os : oses) {
            helper.assertTrue(OsRegistry.getOs(os.id()) == os, "OS " + os.id() + " must be registered");
            helper.assertTrue(!os.displayName().isBlank(), "OS " + os.id() + " needs a display name");
            helper.assertTrue(OsRegistry.getKernel(os.kernelId()) != null,
                    "OS " + os.id() + " references kernel " + os.kernelId() + " which must be registered");
        }
        helper.succeed();
    }

    /**
     * Moving a file into a directory relocates it, keeping its name.
     */
    @GameTest(template = ARENA)
    public static void fs_moveFileIntoDirectory(final GameTestHelper helper) {
        final ItemStack disk = new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1));

        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    DiskFilesystem.write(disk, "report.txt", FileType.TXT, "z", 1000L,
                            FilesystemKind.HIERARCHICAL);
                    DiskFilesystem.mkdir(disk, "Archive", FilesystemKind.HIERARCHICAL);
                    helper.assertTrue(
                            DiskFilesystem.move(disk, "report.txt", "Archive", FilesystemKind.HIERARCHICAL),
                            "move must succeed");
                    helper.assertFalse(DiskFilesystem.exists(disk, "report.txt"),
                            "the file must leave the root");
                    helper.assertTrue(DiskFilesystem.exists(disk, "Archive/report.txt"),
                            "the file must arrive in Archive");
                })
                .thenSucceed();
    }

    /**
     * Installing a graphical desktop OS seeds the Windows-like system folder skeleton on the disk.
     */
    @GameTest(template = ARENA)
    public static void os_desktopInstallSeedsSystemFolders(final GameTestHelper helper) {
        final BlockPos pos = new BlockPos(2, 2, 2);
        helper.setBlock(pos, ComputingModule.MAINFRAME.get());
        if (!(helper.getBlockEntity(pos) instanceof MainframeBlockEntity mainframe)) {
            helper.fail("no MainframeBlockEntity at " + pos);
            return;
        }
        final ItemStackHandler inv = mainframe.getInventory();
        inv.setStackInSlot(MainframeBlockEntity.MOTHERBOARD_SLOT,
                new ItemStack(ComputingModule.MOTHERBOARD_MTX_S_2011.get()));
        inv.setStackInSlot(MainframeBlockEntity.CPU_SLOTS_START,
                new ItemStack(ComputingModule.CPU_SERVO_2620.get()));
        inv.setStackInSlot(MainframeBlockEntity.RAM_SLOTS_START,
                new ItemStack(ComputingModule.RAM_DDR3_8192.get()));
        inv.setStackInSlot(MainframeBlockEntity.PSU_SLOT,
                new ItemStack(ComputingModule.PSU_650G.get()));
        inv.setStackInSlot(MainframeBlockEntity.DISK_SLOTS_START,
                new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1)));
        mainframe.togglePower();

        final ResourceLocation framesXp =
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "frames_xp");

        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(mainframe.installOs(framesXp), "installOs(frames_xp) must succeed");
                    final ItemStack disk = mainframe.systemDisk();
                    helper.assertFalse(disk.isEmpty(), "system disk must be present");
                    final FilesystemContents fs = DiskFiles.of(disk);
                    helper.assertTrue(!fs.directories().isEmpty(),
                            "the disk must hold its folders after a desktop install");
                    helper.assertTrue(fs.hasDir("Program Files"), "Program Files must be seeded");
                    // Frames XP keeps its person under Documents and Settings, and has no Users.
                    helper.assertTrue(fs.hasDir("Documents and Settings/player/Desktop"),
                            "the desktop folder must be seeded where Frames XP keeps it");
                    helper.assertTrue(fs.hasDir("Documents and Settings/All Users/Documents"),
                            "the shared documents must be seeded");
                    helper.assertFalse(fs.hasDir("Users"), "Frames XP has no Users folder");
                    helper.assertFalse(fs.hasDir("Program Files (x86)"), "a 32 bit Frames has one Program Files");
                })
                .thenSucceed();
    }

    /**
     * Frames 95 lays down its own tree: My Documents and the desktop in its system folder, and the two files it starts
     * by at the root of the disk, autoexec.bat and config.sys; no Users folder of the later editions.
     */
    @GameTest(template = ARENA)
    public static void os_framesNinetyFiveSeedsItsOwnTree(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(
                new BlockPos(2, 2, 2), ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "frames_95"));
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final FilesystemContents fs = DiskFiles.of(pc.systemDisk());
                    helper.assertTrue(fs.hasDir("My Documents"), "My Documents is at the root of the disk");
                    helper.assertTrue(fs.hasDir("Frames/Desktop"), "the desktop is in the system folder");
                    helper.assertTrue(fs.files().containsKey("autoexec.bat"), "autoexec.bat is at the root");
                    helper.assertTrue(fs.files().containsKey("config.sys"), "config.sys is at the root");
                    helper.assertFalse(fs.hasDir("Users"), "Frames 95 has no Users folder");
                    helper.assertFalse(fs.hasDir("Program Files (x86)"), "Frames 95 has one Program Files");
                    // The desktop the machine shows is the one its edition keeps.
                    helper.assertTrue(SystemLayout.desktopDirFor(pc.installedOs(),
                            OsRegistry.kernelOf(pc.installedOs())).equals("Frames/Desktop"),
                            "the machine's desktop folder is Frames 95's");
                })
                .thenSucceed();
    }

    /**
     * The console state (installed programs and the desktop personalization) must survive an
     * NBT save/load round-trip (a world reload).
     */
    @GameTest(template = ARENA)
    public static void console_prefsAndInstallPersistNbt(final GameTestHelper helper) {
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final dev.jstech.computers.program.ComputerConsoleState state =
                            new dev.jstech.computers.program.ComputerConsoleState();
                    state.install("jsc:isms");
                    state.desktop().setWallpaper("winxp");
                    state.setComputerName("HAL");
                    final net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
                    state.save(tag);

                    final dev.jstech.computers.program.ComputerConsoleState loaded =
                            new dev.jstech.computers.program.ComputerConsoleState();
                    loaded.load(tag);
                    helper.assertTrue(loaded.isInstalled("jsc:isms"),
                            "an installed program must persist across a reload");
                    helper.assertTrue("winxp".equals(loaded.desktop().wallpaper()),
                            "the chosen wallpaper must persist; got " + loaded.desktop().wallpaper());
                    helper.assertTrue("HAL".equals(loaded.computerName()),
                            "the computer name must persist; got " + loaded.computerName());
                })
                .thenSucceed();
    }

    /**
     * A free-positioned desktop icon's grid cell must survive an NBT save/load round-trip (a world reload),
     * so an icon the player moved stays exactly where they left it.
     */
    @GameTest(template = ARENA)
    public static void console_iconPositionPersistsNbt(final GameTestHelper helper) {
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final dev.jstech.computers.program.ComputerConsoleState state =
                            new dev.jstech.computers.program.ComputerConsoleState();
                    final int cell = DesktopLayout.packCell(2, 3);
                    state.desktop().setIconCell("file:Notes.txt", cell);
                    state.desktop().setIconCell("app:jsc:network", DesktopLayout.packCell(1, 0));
                    final net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
                    state.save(tag);

                    final dev.jstech.computers.program.ComputerConsoleState loaded =
                            new dev.jstech.computers.program.ComputerConsoleState();
                    loaded.load(tag);
                    final Integer back = loaded.desktop().iconCells().get("file:Notes.txt");
                    helper.assertTrue(back != null && back == cell,
                            "a pinned icon's cell must persist; got " + back);
                    helper.assertTrue(DesktopLayout.cellColumn(back) == 2, "the persisted column must be 2");
                    helper.assertTrue(DesktopLayout.cellRow(back) == 3, "the persisted row must be 3");
                    helper.assertTrue(loaded.desktop().iconCells().containsKey("app:jsc:network"),
                            "a pinned launcher's cell must persist too");
                })
                .thenSucceed();
    }

    /**
     * Dragging a file from the desktop folder into another folder, then back to the desktop, conserves the
     * file and its content end to end (the move never loses or duplicates it), the data path behind the
     * cross-window desktop&lt;-&gt;explorer drag.
     */
    @GameTest(template = ARENA)
    public static void fs_moveBetweenDesktopAndFolderConservesFile(final GameTestHelper helper) {
        final ItemStack disk = new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1));
        final String desktop = dev.jstech.computers.os.fs.SystemLayout.DESKTOP_DIR;

        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    // Seed a file on the desktop and a destination folder.
                    DiskFilesystem.write(disk, desktop + "/notes.txt", FileType.TXT, "payload", 100000L,
                            FilesystemKind.HIERARCHICAL);
                    DiskFilesystem.mkdir(disk, "Documents", FilesystemKind.HIERARCHICAL);

                    // Desktop -> Documents (the cross-window drag from the desktop into an explorer window).
                    helper.assertTrue(
                            DiskFilesystem.move(disk, desktop + "/notes.txt", "Documents",
                                    FilesystemKind.HIERARCHICAL),
                            "desktop -> folder move must succeed");
                    helper.assertFalse(DiskFilesystem.exists(disk, desktop + "/notes.txt"),
                            "the file must leave the desktop");
                    helper.assertTrue(DiskFilesystem.exists(disk, "Documents/notes.txt"),
                            "the file must arrive in Documents");

                    // Documents -> Desktop (the cross-window drag from an explorer window back onto the desktop).
                    helper.assertTrue(
                            DiskFilesystem.move(disk, "Documents/notes.txt", desktop,
                                    FilesystemKind.HIERARCHICAL),
                            "folder -> desktop move must succeed");
                    helper.assertFalse(DiskFilesystem.exists(disk, "Documents/notes.txt"),
                            "the file must leave Documents");
                    helper.assertTrue(DiskFilesystem.exists(disk, desktop + "/notes.txt"),
                            "the file must return to the desktop");

                    // Content survives the whole round-trip (conservation).
                    final Optional<String> content = DiskFilesystem.read(disk, desktop + "/notes.txt");
                    helper.assertTrue(content.isPresent() && "payload".equals(content.get()),
                            "the file content must survive the round-trip; got " + content);
                })
                .thenSucceed();
    }

    /**
     * A {@code .dat} projection cannot be moved between folders by hand, and the move is refused without
     * mutating the disk, so the no-drag rule holds at the data layer (the desktop and explorer also block
     * it client-side and raise the locked dialog).
     */
    @GameTest(template = ARENA)
    public static void fs_datCannotBeMovedBetweenFolders(final GameTestHelper helper) {
        final ItemStack disk = new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1));

        // A stored key projects exactly one read-only .dat at the root.
        final StorageKey cobble = StorageKey.of(Items.COBBLESTONE);
        final Map<StorageKey, Long> map = new LinkedHashMap<>();
        map.put(cobble, 64L);
        DriveVolumes.write(disk, map);

        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    DiskFilesystem.mkdir(disk, "Documents", FilesystemKind.HIERARCHICAL);
                    // On a hierarchical disk the .dat projection lives under "Storage".
                    final String datPath =
                            DiskFilesystem.list(disk, "Storage", FilesystemKind.HIERARCHICAL).stream()
                                    .filter(e -> e.type() == FileType.DAT)
                                    .findFirst()
                                    .map(DiskFilesystem.FileEntry::path)
                                    .orElse("");
                    helper.assertFalse(datPath.isEmpty(), "a projected .dat must be present to test the rule");
                    helper.assertFalse(
                            DiskFilesystem.move(disk, datPath, "Documents", FilesystemKind.HIERARCHICAL),
                            "moving a .dat between folders must be refused");
                    // The projection still surfaces (nothing was mutated); the .dat did not relocate.
                    final boolean stillProjected =
                            DiskFilesystem.list(disk, "Storage", FilesystemKind.HIERARCHICAL)
                                    .stream().anyMatch(e -> e.type() == FileType.DAT);
                    helper.assertTrue(stillProjected, "the .dat projection must remain after a refused move");
                })
                .thenSucceed();
    }

    /** A name cannot be a file and a folder at once, so nothing is put under a path whose parent is a file. */
    @GameTest(template = ARENA)
    public static void fs_nothingIsPutUnderAFile(final GameTestHelper helper) {
        final ItemStack disk = new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1));
        final FilesystemKind kind = FilesystemKind.HIERARCHICAL;
        DiskFilesystem.write(disk, "a.txt", FileType.TXT, "file", Long.MAX_VALUE, kind);
        DiskFilesystem.write(disk, "b.txt", FileType.TXT, "other", Long.MAX_VALUE, kind);

        helper.assertTrue(DiskFilesystem.write(disk, "a.txt/b.txt", FileType.TXT, "x", Long.MAX_VALUE, kind)
                == DiskFilesystem.WriteResult.INVALID_PATH, "a file is not written under a file");
        helper.assertTrue(DiskFilesystem.append(disk, "a.txt/c.txt", FileType.TXT, "x", Long.MAX_VALUE, kind, 0L)
                == DiskFilesystem.WriteResult.INVALID_PATH, "nor appended under one");
        helper.assertFalse(DiskFilesystem.copy(disk, "b.txt", "a.txt/b.txt", Long.MAX_VALUE, kind),
                "nor copied under one");
        helper.assertFalse(DiskFilesystem.rename(disk, "b.txt", "a.txt/b.txt", kind), "nor renamed under one");
        helper.assertFalse(DiskFilesystem.list(disk, "a.txt", kind).stream()
                .anyMatch(e -> e.path().startsWith("a.txt/")), "so nothing ever sits inside the file");
        helper.succeed();
    }

    /**
     * A recording's lines are never kept as another kind of file, and appending them is no way around that. Lines
     * added after other text are no recording file, which must start with its mark, so only a text that ends up as
     * the lines alone is refused.
     */
    @GameTest(template = ARENA)
    public static void fs_appendingRecordingLinesToTextIsRefused(final GameTestHelper helper) {
        final ItemStack disk = new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1));
        final FilesystemKind kind = FilesystemKind.HIERARCHICAL;
        // The media line names the recording by the SHA-256 of its bytes; without a real one it is no recording's line.
        final String lines = RecordingFile.MAGIC + "\nmedia " + "0".repeat(MediaId.HASH_DIGITS) + ".ogg 1000\n";

        helper.assertTrue(DiskFilesystem.append(disk, "song.txt", FileType.TXT, lines, Long.MAX_VALUE, kind, 0L)
                == DiskFilesystem.WriteResult.READ_ONLY, "recording lines are not appended to a new text file");
        DiskFilesystem.write(disk, "empty.txt", FileType.TXT, "", Long.MAX_VALUE, kind);
        helper.assertTrue(DiskFilesystem.append(disk, "empty.txt", FileType.TXT, lines, Long.MAX_VALUE, kind, 0L)
                == DiskFilesystem.WriteResult.READ_ONLY, "nor to an empty text file that is there");
        DiskFilesystem.write(disk, "notes.txt", FileType.TXT, "notes\n", Long.MAX_VALUE, kind);
        helper.assertTrue(DiskFilesystem.append(disk, "notes.txt", FileType.TXT, lines, Long.MAX_VALUE, kind, 0L)
                == DiskFilesystem.WriteResult.OK, "after other text they are only text, and are kept");
        helper.succeed();
    }

    /** A disk that holds as many systems as it can has no room for another, which would be lost off its end. */
    @GameTest(template = ARENA)
    public static void roomFor_aFullListOfSystems_refusesAnother(final GameTestHelper helper) {
        final ItemStack disk = new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1));
        DiskSystems systems = DiskSystems.of(ResourceLocation.fromNamespaceAndPath("jsc", "filler_0"));
        for (int i = 1; i < DiskSystems.MOST_SYSTEMS; i++) {
            systems = systems.with(ResourceLocation.fromNamespaceAndPath("jsc", "filler_" + i));
        }
        disk.set(ComputingComponents.DISK_SYSTEMS.get(), systems);
        final ResourceLocation mcNet = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "mc_net");

        helper.assertFalse(OsDisks.roomFor(1, slot -> disk, mcNet, 0),
                "a seventeenth system must be refused rather than dropped after the install");
        helper.succeed();
    }
}
