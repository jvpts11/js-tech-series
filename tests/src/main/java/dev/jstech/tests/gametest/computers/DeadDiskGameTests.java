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
import dev.jstech.computers.os.FileSystemType;
import dev.jstech.computers.os.disk.DiskLayout;
import dev.jstech.computers.os.disk.DiskPartitions;
import dev.jstech.computers.os.disk.DiskReport;
import dev.jstech.computers.os.disk.DiskSnapshots;
import dev.jstech.computers.os.disk.PartitionRole;
import dev.jstech.computers.storage.DiskCorruption;
import dev.jstech.computers.storage.DriveVolumes;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.storage.StorageVolume;
import dev.jstech.tests.JsTests;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A disk that died of its corruption stays dead however it is partitioned: its partition deleted and another made in
 * its place, a snapshot taken of that one, the table taken off and the whole disk formatted. A living disk partitioned
 * the same way is as good as it was. And a snapshot named by nothing is refused.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class DeadDiskGameTests {

    private static final String ARENA = "empty";
    private static final StorageKey STONE = StorageKey.of(Items.STONE);
    private static final long STORED = 1_000L;

    private DeadDiskGameTests() {
    }

    @GameTest(template = ARENA)
    public static void relayout_neverBringsADeadDiskBack(final GameTestHelper helper) {
        final ItemStack disk = disk();
        DiskCorruption.corrupt(disk, 1.0, null, false, helper.getLevel().random);
        helper.assertTrue(DriveVolumes.health(disk).dead(), "all of it corrupted, the disk dies");
        final ItemStack made = remade(disk);
        helper.assertTrue(DriveVolumes.health(made).dead(), "the partition made in its place is as dead");
        DiskSnapshots.take(made, "@x", 0L);
        helper.assertTrue(DriveVolumes.health(made).dead() && DriveVolumes.of(made).dead(),
                "and a snapshot of it brings nothing back");
        DiskPartitions.commit(disk, made);
        DiskPartitions.wipe(disk, 1);
        helper.assertTrue(DriveVolumes.health(DiskPartitions.view(disk, 1)).dead(), "nor does formatting it");
        DiskPartitions.unpartition(disk);
        DriveVolumes.erase(disk);
        helper.assertTrue(DriveVolumes.health(disk).dead() && DriveVolumes.of(disk).dead(),
                "nor taking the table off and formatting the whole disk");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void relayout_givesALivingDiskAnEmptyPartition(final GameTestHelper helper) {
        final ItemStack disk = disk();
        final ItemStack made = remade(disk);
        helper.assertFalse(DriveVolumes.health(made).dead(), "a living disk's new partition is sound");
        helper.assertTrue(DriveVolumes.of(made).items().isEmpty(), "and holds nothing of the one before it");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void take_refusesASnapshotWithNoName(final GameTestHelper helper) {
        final ItemStack made = remade(disk());
        for (final String name : new String[] {"", "@", "/usr/home@", ".snapshots/"}) {
            helper.assertTrue(DiskSnapshots.take(made, name, 0L) == DiskReport.Refusal.NAMELESS_SNAPSHOT,
                    "a snapshot called '" + name + "' is refused");
        }
        helper.assertTrue(DriveVolumes.of(made).snapshots().isEmpty(), "and none is kept");
        helper.assertTrue(DiskSnapshots.take(made, "@day4", 0L) == null, "one with a name is taken");
        helper.succeed();
    }

    /* A hard disk with stone on it. */
    private static ItemStack disk() {
        final ItemStack disk = new ItemStack(ComputingModule.disk(StorageTier.HDD, DiskSize.GB_500));
        final StorageVolume volume = DriveVolumes.of(disk);
        volume.add(STONE, STORED);
        DriveVolumes.refreshUsage(disk, volume);
        return disk;
    }

    /* The disk's one partition deleted, and a ZFS one made over the whole of it: that one, as a volume. */
    private static ItemStack remade(final ItemStack disk) {
        final DiskLayout was = DiskPartitions.layout(disk);
        final DiskLayout empty = DiskLayout.empty(was.scheme(), was.diskMb());
        DiskPartitions.relayout(disk, empty);
        DiskPartitions.relayout(disk, empty.create(0L, empty.reachMb(), FileSystemType.ZFS, PartitionRole.DATA)
                .layout());
        return DiskPartitions.view(disk, 1);
    }
}
