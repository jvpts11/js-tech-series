/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation;

/**
 * What item work weighs (computers/docs/design/operations.md): an item is 4 MB of data, so an Operation reads and
 * writes its drives at each drive's speed, a hard disk about 30 items a second, an SSD about 125 and NVMe about 875.
 * The server's configuration scales those speeds; 1 is the real drives'.
 */
public final class ItemWork {

    /** The drives' speeds as they are. */
    public static final double DEFAULT_DISK_SCALE = 1.0;

    private static volatile double diskScale = DEFAULT_DISK_SCALE;

    private ItemWork() {
    }

    /** The share of their real speed the drives move items at. */
    public static double diskScale() {
        return diskScale;
    }

    /** Sets the share of their real speed the drives move items at, as the server's configuration says. */
    public static void setDiskScale(final double scale) {
        diskScale = Double.isNaN(scale) || scale <= 0.0 ? DEFAULT_DISK_SCALE : scale;
    }
}
