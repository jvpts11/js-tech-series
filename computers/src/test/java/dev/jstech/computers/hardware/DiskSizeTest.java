/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import dev.jstech.core.jstechseries.tier.HardwareEra;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DiskSizeTest {

    @Test
    void capacityItems_oneTerabyteIs4096Items() {
        // 1 TB = 1,048,576 MB / 256 MB per item = 4,096 items.
        assertEquals(4_096L, DiskSize.TB_1.capacityItems());
    }

    @Test
    void capacityItems_smallestIs2000Items() {
        // 500 GB = 512,000 MB / 256 MB = 2,000 items.
        assertEquals(2_000L, DiskSize.GB_500.capacityItems());
    }

    @Test
    void capacityItems_doublesWithSize() {
        assertEquals(DiskSize.TB_1.capacityItems() * 2, DiskSize.TB_2.capacityItems());
        assertEquals(DiskSize.TB_2.capacityItems() * 2, DiskSize.TB_4.capacityItems());
        assertEquals(DiskSize.TB_4.capacityItems() * 2, DiskSize.TB_8.capacityItems());
    }

    @Test
    void capacityItems_ofTheHeliumDisksFollowTheirTerabytes() {
        assertEquals(DiskSize.TB_4.capacityItems() * 3, DiskSize.TB_12.capacityItems());
        assertEquals(DiskSize.TB_8.capacityItems() * 2, DiskSize.TB_16.capacityItems());
        assertEquals(DiskSize.TB_4.capacityItems() * 5, DiskSize.TB_20.capacityItems());
        assertEquals(DiskSize.TB_12.capacityItems() * 2, DiskSize.TB_24.capacityItems());
    }

    @Test
    void comesAs_everySizeUpTo24TerabytesIsAHardDisk() {
        for (final DiskSize size : DiskSize.values()) {
            if (size.capacityItems() <= DiskSize.TB_24.capacityItems()) {
                assertTrue(size.comesAs(StorageTier.HDD), () -> size + " should come as a hard disk");
            }
        }
    }

    @Test
    void comesAs_theExaFlashSizesAreNvmeOnly() {
        for (final DiskSize size : new DiskSize[] {DiskSize.TB_64, DiskSize.TB_256, DiskSize.TB_512, DiskSize.PB_8}) {
            assertTrue(size.comesAs(StorageTier.NVME), () -> size + " should come as an NVMe drive");
            assertFalse(size.comesAs(StorageTier.HDD), () -> size + " should not come as a hard disk");
            assertFalse(size.comesAs(StorageTier.SSD), () -> size + " should not come as a SATA SSD");
        }
    }

    @Test
    void comesAs_the16TerabyteSizeIsEveryKind() {
        // The last SATA SSD and the first consumer NVMe of the Exa share the helium disks' 16 TB.
        assertTrue(DiskSize.TB_16.comesAs(StorageTier.HDD));
        assertTrue(DiskSize.TB_16.comesAs(StorageTier.SSD));
        assertTrue(DiskSize.TB_16.comesAs(StorageTier.NVME));
    }

    @Test
    void comesAs_theHeatAssistedSizesAreHardDisksOnly() {
        for (final DiskSize size : new DiskSize[] {DiskSize.TB_36, DiskSize.TB_100, DiskSize.TB_320}) {
            assertTrue(size.comesAs(StorageTier.HDD), () -> size + " should come as a hard disk");
            assertFalse(size.comesAs(StorageTier.NVME), () -> size + " should not come as an NVMe drive");
        }
    }

    @Test
    void comesAs_theHeliumSizesAreHardDisksOnly() {
        assertFalse(DiskSize.TB_12.comesAs(StorageTier.SSD));
        assertFalse(DiskSize.TB_24.comesAs(StorageTier.NVME));
        assertTrue(DiskSize.TB_8.comesAs(StorageTier.NVME));
    }

    @Test
    void capacityMb_matchesDiskSpec() {
        // A disk built from a size yields capacityMb = items × 256, regardless of tier.
        final DiskSpec hdd = new DiskSpec(StorageTier.HDD, HardwareEra.STANDARD, DiskSize.TB_1.capacityItems(), 6);
        final DiskSpec nvme = new DiskSpec(StorageTier.NVME, HardwareEra.STANDARD, DiskSize.TB_1.capacityItems(), 5);
        assertEquals(hdd.capacityMb(), nvme.capacityMb());
        assertEquals(1_048_576L, hdd.capacityMb());
    }
}
