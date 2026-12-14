/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import dev.jstech.core.jstechseries.operation.OperationBalance;
import org.jetbrains.annotations.ApiStatus;

/**
 * The performance class of a disk. The seek latency the operations wait is a balance value the server config owns;
 * the rest is fixed by the hardware, its speed as the real ones (computers/docs/design/storage-devices.md): a hard
 * disk about 120 MB/s with 10 ms to find its place, a SATA SSD about 500 MB/s and 0.1 ms, an NVMe drive about 3,500
 * MB/s and 0.02 ms.
 */
public enum StorageTier {

    HDD(1, 6, "Vaultis Keep HDD", 120, 10_000),
    SSD(4, 3, "Vaultis Swift SSD", 500, 100),
    NVME(16, 5, "Vaultis Bolt NVMe", 3500, 20);

    /** What an item weighs as data, in megabytes: everything is data, and one item is 4 MB. */
    @ApiStatus.Experimental
    public static final int MB_PER_ITEM = 4;

    private final int speedMultiplier;
    private final int tdpWatts;
    private final String productName;
    private final int mbPerSecond;
    private final int seekMicros;

    StorageTier(final int speedMultiplier, final int tdpWatts, final String productName, final int mbPerSecond,
                final int seekMicros) {
        this.speedMultiplier = speedMultiplier;
        this.tdpWatts = tdpWatts;
        this.productName = productName;
        this.mbPerSecond = mbPerSecond;
        this.seekMicros = seekMicros;
    }

    /** How fast it reads and writes, in megabytes a second. */
    @ApiStatus.Experimental
    public int mbPerSecond() {
        return mbPerSecond;
    }

    /** How long it takes to find its place, in microseconds. */
    @ApiStatus.Experimental
    public int seekMicros() {
        return seekMicros;
    }

    /** How many items a second it moves, each weighing {@link #MB_PER_ITEM} as data. */
    @ApiStatus.Experimental
    public int itemsPerSecond() {
        return mbPerSecond / MB_PER_ITEM;
    }

    public int tdpWatts() {
        return tdpWatts;
    }

    public String productName() {
        return productName;
    }

    /** The seek latency in ticks before a SubOperation on this tier starts streaming, from the balance. */
    public int latencyTicks() {
        return switch (this) {
            case HDD -> OperationBalance.hddLatencyTicks();
            case SSD -> OperationBalance.ssdLatencyTicks();
            case NVME -> OperationBalance.nvmeLatencyTicks();
        };
    }

    public int speedMultiplier() {
        return speedMultiplier;
    }

    /**
     * The faster of the two by hardware class, whatever the configured latencies happen to be. The classes are
     * declared slowest first.
     */
    public StorageTier faster(final StorageTier other) {
        return other.compareTo(this) > 0 ? other : this;
    }
}
