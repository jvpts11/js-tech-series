/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.fs.DiskFiles;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.FilesystemContents;
import dev.jstech.computers.os.fs.FsPaths;
import dev.jstech.computers.os.fs.StoredFile;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.tests.JsTests;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What a line added to a file costs on a disk that holds many: a program that keeps a log adds one each tick, and
 * the others on its disk are not weighed again for it, however many they are. What the disk says its files weigh
 * stays what weighing each of them afresh adds up to.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class FileAppendCostGameTests {

    private static final String ARENA = "empty";
    private static final String LOG = "var/app.txt";
    private static final int LINES = 100;
    private static final int FEW = 20;
    private static final int MANY = 400;

    private FileAppendCostGameTests() {
    }

    @GameTest(template = ARENA)
    public static void append_weighsNoFileButTheOneItAddsTo(final GameTestHelper helper) {
        final long few = weighedByAppends(helper, FEW);
        final long many = weighedByAppends(helper, MANY);
        helper.assertValueEqual(many, few, "contents weighed for " + LINES + " lines added on a disk of " + MANY
                + " files, as on one of " + FEW);
        helper.assertTrue(many <= 2L * LINES, "a line added weighs the file it is added to and no other: " + many
                + " contents were weighed for " + LINES + " lines");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void weight_keptAsFilesComeAndGoIsWhatWeighingThemAllGives(final GameTestHelper helper) {
        final ItemStack disk = diskWith(MANY);
        for (int line = 0; line < LINES; line++) {
            add(helper, disk, "line " + line + "\n");
            if (line % 10 == 0) {
                DiskFiles.set(disk, DiskFiles.of(disk).without(name(line)));
                DiskFiles.set(disk, DiskFiles.of(disk).with(new StoredFile("notes/extra" + line + ".txt",
                        FileType.TXT, "x".repeat(line + 1))));
            }
            helper.assertValueEqual(DiskFiles.weight(disk), weighedAfresh(disk), "the weight kept after line " + line);
        }
        final FilesystemContents files = DiskFiles.of(disk);
        helper.assertValueEqual(DiskFiles.summary(disk).weight(), weighedAfresh(disk), "the weight on the item");
        helper.assertValueEqual(DiskFiles.summary(disk).total(), files.files().size(), "the files on the item");
        helper.assertValueEqual(DiskFiles.summary(disk).kinds().get(FileType.TXT.extension()), files.files().size(),
                "the text files the item counts");
        helper.succeed();
    }

    /* How many contents are weighed while {@code LINES} lines are added to a log on a disk of that many files. */
    private static long weighedByAppends(final GameTestHelper helper, final int files) {
        final ItemStack disk = diskWith(files);
        // The first line weighs the disk once, as reading its free room does; the count starts after it.
        add(helper, disk, "first\n");
        final long before = StoredFile.weighed();
        for (int line = 0; line < LINES; line++) {
            add(helper, disk, "line " + line + "\n");
        }
        return StoredFile.weighed() - before;
    }

    private static void add(final GameTestHelper helper, final ItemStack disk, final String line) {
        // The room is read first, as a machine reads it before it writes: that weighs the disk too.
        final long weight = DiskFiles.weight(disk);
        helper.assertTrue(weight >= 0L && DiskFilesystem.append(disk, LOG, FileType.TXT, line, Long.MAX_VALUE,
                FilesystemKind.HIERARCHICAL, 0L) == DiskFilesystem.WriteResult.OK, "a line is added to the log");
    }

    private static ItemStack diskWith(final int files) {
        final ItemStack disk = new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1));
        final Map<String, StoredFile> held = new LinkedHashMap<>();
        for (int file = 0; file < files; file++) {
            held.put(name(file), new StoredFile(name(file), FileType.TXT, ("row " + file + "\n").repeat(40)));
        }
        DiskFiles.set(disk, new FilesystemContents(held));
        return disk;
    }

    private static String name(final int file) {
        return "notes/file" + file + ".txt";
    }

    /* What the files weigh on the disk, each weighed again from its content. */
    private static long weighedAfresh(final ItemStack disk) {
        final Era era = DiskFilesystem.eraOf(disk);
        long weight = 0L;
        for (final StoredFile file : DiskFiles.of(disk).files().values()) {
            weight += FsPaths.sizeMbEq(StoredFile.bytesOf(file.type(), file.content()), era);
        }
        return weight;
    }
}
