/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.disk;

import dev.jstech.computers.os.FileSystemType;

/**
 * What Linux's disk tools call a partition: the row of the table of partition types fdisk prints, on either scheme,
 * and the word lsblk and blkid have for its file system. Names of the tools' own, so data in every language. Pure.
 */
public final class PartitionNames {

    private PartitionNames() {
    }

    /** A partition's type as fdisk names it on a GUID Partition Table. */
    public static String gpt(final DiskReport.Part part) {
        final FileSystemType fs = part.fileSystem();
        if (part.role() == PartitionRole.EFI) {
            return "EFI System";
        }
        if (fs == null) {
            return "Linux filesystem";
        }
        return switch (fs) {
            case SWAP -> "Linux swap";
            case EXT2, EXT3, EXT4, XFS, BTRFS -> "Linux filesystem";
            case UFS -> "FreeBSD UFS";
            case ZFS -> "FreeBSD ZFS";
            case VXFS -> "PK-UX data";
            case HFS, HFS_PLUS, HFS_PLUS_JOURNALED -> "Apple HFS/HFS+";
            case APFS -> "Apple APFS";
            default -> "Microsoft basic data";
        };
    }

    /** A partition's type as fdisk names it on a Master Boot Record, its id first in two places and a space. */
    public static String dos(final DiskReport.Part part) {
        final FileSystemType fs = part.fileSystem();
        if (part.role() == PartitionRole.EFI) {
            return "ef EFI (FAT-12/16/32)";
        }
        if (fs == null) {
            return "83 Linux";
        }
        return switch (fs) {
            case FAT12 -> " 1 FAT12";
            case FAT16 -> " 6 FAT16";
            case FAT32 -> " c W95 FAT32 (LBA)";
            case NTFS, EXFAT -> " 7 HPFS/NTFS/exFAT";
            case SWAP -> "82 Linux swap / Solaris";
            case UFS, ZFS -> "a5 FreeBSD";
            case HFS, HFS_PLUS, HFS_PLUS_JOURNALED, APFS -> "af HFS / HFS+";
            default -> "83 Linux";
        };
    }

    /** A partition's file system as lsblk and blkid name it, vfat for every FAT; empty for a raw one. */
    public static String lsblk(final DiskReport.Part part) {
        final FileSystemType fs = part.fileSystem();
        if (fs == null) {
            return "";
        }
        return switch (fs) {
            case FAT12, FAT16, FAT32 -> "vfat";
            case ZFS -> "zfs_member";
            case HFS_PLUS, HFS_PLUS_JOURNALED -> "hfsplus";
            default -> fs.serializedName();
        };
    }
}
