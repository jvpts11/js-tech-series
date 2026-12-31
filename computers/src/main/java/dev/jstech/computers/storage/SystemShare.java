/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.storage;

import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.os.DiskSystems;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsDisks;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.fs.DiskFiles;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.util.Sizes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * What a volume a server's system runs from keeps out of the network's storage (computers/docs/design/storage.md):
 * the room its systems, their page files and its files take, and a share of the volume beyond them, as ext4 keeps
 * five percent of a volume for root. Without it the network filled such a volume to its last megabyte, and the server
 * could no longer install a program, write a log or save a file. A volume that carries no system keeps nothing.
 */
public final class SystemShare {

    /** The share of a volume that carries a system kept free for it, in hundredths of the volume. */
    public static final int PERCENT = 5;

    private SystemShare() {
    }

    /**
     * How much of {@code volume}, whose whole room is {@code wholeWeight}, is not the network's to fill, in data
     * weight; nothing for a volume no system was installed on. Read from what the disk carries with it, so it costs
     * the same however many files the volume holds.
     */
    public static long keptWeight(final ItemStack volume, final long wholeWeight) {
        final DiskSystems systems = OsDisks.systemsOn(volume);
        if (systems.count() == 0) {
            return 0L;
        }
        final DiskSpec spec = HardwareRegistry.disk(volume);
        if (spec == null) {
            return 0L;
        }
        long items = 0L;
        for (final ResourceLocation id : systems.ids()) {
            final OsDef os = OsRegistry.getOs(id);
            if (os != null) {
                items += OsDisks.footprintItemsOn(volume, os, spec.era()) + OsDisks.pageItemsOn(volume, id, spec.era())
                        + OsDisks.programItemsOn(volume, id, spec.era());
            }
        }
        final long taken = Sizes.plus(Sizes.times(items, StorageKey.MB_EQ_PER_ITEM),
                DiskFiles.summary(volume).weight());
        return Sizes.plus(taken, wholeWeight / 100L * PERCENT);
    }
}
