/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.notebook;

import dev.jstech.computers.hardware.StorageTier;
import org.jetbrains.annotations.Nullable;

/**
 * A notebook's storage as it leaves the factory (computers/docs/design/storage-devices.md): its floppy drives on the
 * first ones, a hard disk on IDE to the Legacy and on SATA after it, a SATA SSD, M.2 drives as the NVMe drives, or
 * flash soldered on the board, which comes with it and never swaps.
 *
 * <p>Pure: no part of the game.
 *
 * @param kind       what it is
 * @param count      how many: drives, disks or M.2 seats
 * @param shippedMb  how much each holds as it comes, in megabytes; nothing for floppy drives
 */
public record NotebookStorage(Kind kind, int count, long shippedMb) {

    /** What a notebook stores on: the kind of desk disk it counts as, none for floppy drives, and whether it swaps. */
    public enum Kind {
        FLOPPY(null, false),
        HARD_DISK(StorageTier.HDD, true),
        SSD(StorageTier.SSD, true),
        M2(StorageTier.NVME, true),
        SOLDERED(StorageTier.SSD, false);

        @Nullable
        private final StorageTier tier;
        private final boolean swaps;

        Kind(@Nullable final StorageTier tier, final boolean swaps) {
            this.tier = tier;
            this.swaps = swaps;
        }

        /** The kind of disk it counts as, which a seat of it takes; null for floppy drives. */
        @Nullable
        public StorageTier tier() {
            return tier;
        }

        /** Whether a disk of this kind sits in a seat a player opens, so it swaps. */
        public boolean swaps() {
            return swaps;
        }
    }

    public NotebookStorage {
        if (kind == null || count < 1 || count > 3) {
            throw new IllegalArgumentException("a notebook stores on one to three drives; got " + count);
        }
        if ((kind == Kind.FLOPPY) != (shippedMb == 0L) || shippedMb < 0L) {
            throw new IllegalArgumentException("only floppy drives come empty; got " + shippedMb + " MB");
        }
    }
}
