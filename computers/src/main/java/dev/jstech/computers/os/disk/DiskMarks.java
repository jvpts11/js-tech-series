/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.disk;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/**
 * Short words written on a disk itself, outside every partition and file system, that tell it from another disk put in
 * the same bay: which software array it is a member of, and which system is being copied onto it. They go with the
 * disk wherever it goes and stay when it is partitioned or formatted, until whoever wrote them takes them off.
 */
public final class DiskMarks {

    /**
     * Where a disk says which system is being copied onto it. A copy that ends takes the word off; one cut short,
     * by the power, by its medium leaving, by the disk being pulled or its machine broken, leaves it, and that is
     * how a disk holding half a system is known wherever it is taken.
     */
    public static final String COPYING = "JscInstalling";

    private DiskMarks() {
    }

    /** Whether a copy of a system onto {@code disk} began and never ended: the disk holds half a system. */
    public static boolean halfInstalled(final ItemStack disk) {
        return !disk.isEmpty() && !read(disk, COPYING).isEmpty();
    }

    /** The word written on {@code disk} under {@code name}, or empty when it has none. */
    public static String read(final ItemStack disk, final String name) {
        final CustomData data = disk.get(DataComponents.CUSTOM_DATA);
        return data == null || !data.contains(name) ? "" : data.copyTag().getString(name);
    }

    /** Writes {@code word} on {@code disk} under {@code name}, or takes what is there off with an empty one. */
    public static void write(final ItemStack disk, final String name, final String word) {
        if (disk.isEmpty()) {
            return;
        }
        CustomData.update(DataComponents.CUSTOM_DATA, disk, tag -> {
            if (word.isEmpty()) {
                tag.remove(name);
            } else {
                tag.putString(name, word);
            }
        });
    }
}
