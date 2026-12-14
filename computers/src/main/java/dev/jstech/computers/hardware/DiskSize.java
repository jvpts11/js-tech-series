/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import java.util.EnumSet;
import java.util.Set;

/**
 * The available disk sizes, what each holds at 256 MB an item, and the kinds of disk each is made in. The sizes from
 * 12 TB to 24 TB are hard disks only, the helium drives of their years, when flash that large was not sold to put in
 * a computer; from 16 TB the Exa's flash comes too, and its sizes go on (computers/docs/design/storage-devices.md):
 * the heat-assisted hard disks to 320 TB, the last SATA SSD at 16 TB, the NVMe drives to 8 PB.
 */
public enum DiskSize {

    GB_500("500g", "500G", 2_000L, Tiers.ALL),
    TB_1("1t", "1T", 4_096L, Tiers.ALL),
    TB_2("2t", "2T", 8_192L, Tiers.ALL),
    TB_4("4t", "4T", 16_384L, Tiers.ALL),
    TB_8("8t", "8T", 32_768L, Tiers.ALL),
    TB_12("12t", "12T", 49_152L, Tiers.HDD),
    TB_16("16t", "16T", 65_536L, Tiers.ALL),
    TB_20("20t", "20T", 81_920L, Tiers.HDD),
    TB_24("24t", "24T", 98_304L, Tiers.HDD),
    TB_36("36t", "36T", 147_456L, Tiers.HDD),
    TB_44("44t", "44T", 180_224L, Tiers.HDD),
    TB_60("60t", "60T", 245_760L, Tiers.HDD),
    TB_64("64t", "64T", 262_144L, Tiers.NVME),
    TB_100("100t", "100T", 409_600L, Tiers.HDD),
    TB_192("192t", "192T", 786_432L, Tiers.HDD),
    TB_256("256t", "256T", 1_048_576L, Tiers.NVME),
    TB_320("320t", "320T", 1_310_720L, Tiers.HDD),
    TB_512("512t", "512T", 2_097_152L, Tiers.NVME),
    PB_1("1p", "1P", 4_194_304L, Tiers.NVME),
    PB_2("2p", "2P", 8_388_608L, Tiers.NVME),
    PB_4("4p", "4P", 16_777_216L, Tiers.NVME),
    PB_8("8p", "8P", 33_554_432L, Tiers.NVME);

    private final String id;
    private final String displayName;
    private final long capacityItems;
    private final Set<StorageTier> tiers;

    DiskSize(final String id, final String displayName, final long capacityItems, final Set<StorageTier> tiers) {
        this.id = id;
        this.displayName = displayName;
        this.capacityItems = capacityItems;
        this.tiers = tiers;
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public long capacityItems() {
        return capacityItems;
    }

    /** Whether a disk of this size is made in that kind. */
    public boolean comesAs(final StorageTier tier) {
        return tiers.contains(tier);
    }

    /* The kinds of disk a size is made in. */
    private static final class Tiers {

        static final Set<StorageTier> ALL = EnumSet.allOf(StorageTier.class);
        static final Set<StorageTier> HDD = EnumSet.of(StorageTier.HDD);
        static final Set<StorageTier> NVME = EnumSet.of(StorageTier.NVME);

        private Tiers() {
        }
    }
}
