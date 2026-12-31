/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.install;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Where on its disk the player told the installer to put the system (computers/docs/design/storage-devices.md): on
 * which partition or in which free space, with which file system, beside which system and how much of its partition
 * that one keeps, and, for ZFS, the second disk of a mirror. What is left at its default the installer decides itself.
 *
 * @param startMb    where the chosen partition or free space starts, or {@link #ANYWHERE}
 * @param fileSystem the file system to format with by its serialized name, {@link #KEEP} to leave the partition's as it
 *                   is, or empty for the installer's own
 * @param shrinkToMb how big the partition of the system beside it is left, or 0 when nothing is shrunk
 * @param mirrorSlot the slot of the second disk of a ZFS mirror, or {@link InstallerFlow#NO_DISK}
 * @param folders    the folders of the system that go on partitions of their own ({@code home}), each with where on the
 *                   same disk its partition starts
 */
public record Placement(long startMb, String fileSystem, long shrinkToMb, int mirrorSlot,
                        Map<String, Long> folders) {

    /** The installer decides where. */
    public static final long ANYWHERE = -1L;

    /** The partition's file system left as it is, with what it holds. */
    public static final String KEEP = "keep";

    /** Nothing chosen: the installer decides it all. */
    public static final Placement NONE = new Placement(ANYWHERE, "", 0L, InstallerFlow.NO_DISK, Map.of());

    public Placement {
        fileSystem = fileSystem == null ? "" : fileSystem;
        shrinkToMb = Math.max(0L, shrinkToMb);
        folders = folders == null ? Map.of() : Map.copyOf(folders);
    }

    /** On the partition or in the free space starting at {@code mb}, nothing shrunk. */
    public Placement at(final long mb) {
        return new Placement(mb, this.fileSystem, 0L, this.mirrorSlot, this.folders);
    }

    /** Formatted with that file system, or {@link #KEEP}, or empty for the installer's own. */
    public Placement formattedAs(final String name) {
        return new Placement(this.startMb, name, this.shrinkToMb, this.mirrorSlot, this.folders);
    }

    /** Beside the system on its disk, whose partition is left at {@code mb}. */
    public Placement shrinking(final long mb) {
        return new Placement(ANYWHERE, this.fileSystem, mb, this.mirrorSlot, this.folders);
    }

    /** With the disk in {@code slot} as the second of a ZFS mirror, or none. */
    public Placement mirroredOn(final int slot) {
        return new Placement(this.startMb, this.fileSystem, this.shrinkToMb, slot, this.folders);
    }

    /** With that folder of the system on the partition starting at {@code mb}, which no other folder keeps. */
    public Placement mounting(final String folder, final long mb) {
        final Map<String, Long> next = new LinkedHashMap<>(this.folders);
        next.values().remove(mb);
        next.put(folder, mb);
        return new Placement(this.startMb, this.fileSystem, this.shrinkToMb, this.mirrorSlot, next);
    }

    /** With every folder where the system is. */
    public Placement mountingNone() {
        return new Placement(this.startMb, this.fileSystem, this.shrinkToMb, this.mirrorSlot, Map.of());
    }

    /** Where it goes, what is shrunk and its folders forgotten, as choosing another disk does; the file system stays. */
    public Placement onAnotherDisk() {
        return new Placement(ANYWHERE, this.fileSystem, 0L, this.mirrorSlot, Map.of());
    }
}
