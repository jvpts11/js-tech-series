/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** What Linux Mint's "Something else" says, and the three words at the foot of every page of its installer. */
@TextHolder
public final class MintPartitionTexts {

    public static final TextKey QUIT = TextKey.of("jsc.installer.mint.quit", "Quit");
    public static final TextKey BACK = TextKey.of("jsc.installer.mint.back", "Back");
    public static final TextKey INSTALL_NOW = TextKey.of("jsc.installer.mint.install_now", "Install Now");

    static final TextKey HEADING = TextKey.of("jsc.installer.mint.partitioner.heading", "Installation type");
    static final TextKey DEVICE = TextKey.of("jsc.installer.mint.partitioner.device", "Device");
    static final TextKey TYPE = TextKey.of("jsc.installer.mint.partitioner.type", "Type");
    static final TextKey MOUNT = TextKey.of("jsc.installer.mint.partitioner.mount", "Mount point");
    static final TextKey FORMAT = TextKey.of("jsc.installer.mint.partitioner.format", "Format?");
    static final TextKey SIZE = TextKey.of("jsc.installer.mint.partitioner.size", "Size");
    static final TextKey USED = TextKey.of("jsc.installer.mint.partitioner.used", "Used");
    static final TextKey SYSTEM = TextKey.of("jsc.installer.mint.partitioner.system", "System");
    static final TextKey FREE = TextKey.of("jsc.installer.mint.partitioner.free", "free space");
    static final TextKey CHANGE = TextKey.of("jsc.installer.mint.partitioner.change", "Change...");
    static final TextKey NEW_TABLE = TextKey.of("jsc.installer.mint.partitioner.new_table", "New Partition Table...");
    static final TextKey REVERT = TextKey.of("jsc.installer.mint.partitioner.revert", "Revert");
    static final TextKey BOOT_LOADER = TextKey.of("jsc.installer.mint.partitioner.boot_loader",
            "Device for boot loader installation");
    static final TextKey WHERE_ROOT_IS = TextKey.of("jsc.installer.mint.partitioner.where_root_is",
            "the disk / is on starts the computer");
    static final TextKey NO_ROOT = TextKey.of("jsc.installer.mint.partitioner.no_root",
            "No root file system is defined. Please correct this from the partitioning menu.");
    static final TextKey CREATE = TextKey.of("jsc.installer.mint.partitioner.create", "Create partition");
    static final TextKey EDIT = TextKey.of("jsc.installer.mint.partitioner.edit", "Edit partition");
    static final TextKey MB_OF = TextKey.of("jsc.installer.mint.partitioner.mb_of", "MB, of %s free");
    static final TextKey MB = TextKey.of("jsc.installer.mint.partitioner.mb", "MB");
    static final TextKey PUT_IT = TextKey.of("jsc.installer.mint.partitioner.put_it", "Put it");
    static final TextKey AT_START = TextKey.of("jsc.installer.mint.partitioner.at_start", "at the start");
    static final TextKey AT_END = TextKey.of("jsc.installer.mint.partitioner.at_end", "at the end");
    static final TextKey USE_AS = TextKey.of("jsc.installer.mint.partitioner.use_as", "Use as");
    static final TextKey FORMAT_IT = TextKey.of("jsc.installer.mint.partitioner.format_field", "Format the partition");
    static final TextKey CANCEL = TextKey.of("jsc.installer.mint.partitioner.cancel", "Cancel");
    static final TextKey OK = TextKey.of("jsc.installer.mint.partitioner.ok", "OK");

    static final TextKey THE_SYSTEM = TextKey.of("jsc.installer.mint.partitioner.folder.root", "the system");
    static final TextKey YOUR_FILES = TextKey.of("jsc.installer.mint.partitioner.folder.home", "your files");
    static final TextKey WHAT_STARTS_IT = TextKey.of("jsc.installer.mint.partitioner.folder.boot", "what starts it");
    static final TextKey LOGS = TextKey.of("jsc.installer.mint.partitioner.folder.var", "logs, mail and databases");
    static final TextKey SERVED = TextKey.of("jsc.installer.mint.partitioner.folder.srv", "what the network serves");
    static final TextKey FOR_LATER = TextKey.of("jsc.installer.mint.partitioner.folder.none", "none, for later");
    static final TextKey TAKEN = TextKey.of("jsc.installer.mint.partitioner.folder.taken", "on %s already");
    static final TextKey ELSEWHERE = TextKey.of("jsc.installer.mint.partitioner.folder.elsewhere",
            "the others are on another disk");

    static final TextKey USE_EXT4 = TextKey.of("jsc.installer.mint.use.ext4", "Ext4 journaling file system");
    static final TextKey USE_BTRFS = TextKey.of("jsc.installer.mint.use.btrfs", "Btrfs journaling file system");
    static final TextKey USE_XFS = TextKey.of("jsc.installer.mint.use.xfs", "XFS journaling file system");
    static final TextKey USE_FAT32 = TextKey.of("jsc.installer.mint.use.fat32", "FAT32 file system");
    static final TextKey USE_SWAP = TextKey.of("jsc.installer.mint.use.swap", "swap area");
    static final TextKey USE_EFI = TextKey.of("jsc.installer.mint.use.efi", "EFI System Partition");

    private MintPartitionTexts() {
    }
}
