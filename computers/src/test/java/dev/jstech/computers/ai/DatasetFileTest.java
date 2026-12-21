/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

class DatasetFileTest {

    @Test
    void read_givesBackWhatWriteWrote() {
        final DatasetFile items = DatasetFile.ofItems("minecraft:diamond", 4_096L, 512L, "srv-store");
        assertEquals(items, DatasetFile.read(items.write()));
        final DatasetFile stock = DatasetFile.ofStock("minecraft:redstone", List.of(310L, 290L, 262L));
        assertEquals(stock, DatasetFile.read(stock.write()));
        final DatasetFile plans = DatasetFile.ofPlans("shop", 4_096L);
        assertEquals(plans, DatasetFile.read(plans.write()));
    }

    @Test
    void bytes_growsWithWhatItHolds() {
        assertEquals(4_096L * DatasetFile.BYTES_PER_SAMPLE,
                DatasetFile.ofItems("minecraft:diamond", 4_096L, 0L, "").bytes());
        assertEquals(3L * DatasetFile.BYTES_PER_READING,
                DatasetFile.ofStock("minecraft:redstone", List.of(1L, 2L, 3L)).bytes());
    }

    @Test
    void syntheticBp_isTheShareMadeByModels() {
        assertEquals(1_250, DatasetFile.ofItems("minecraft:diamond", 4_096L, 512L, "").syntheticBp());
    }

    @Test
    void read_isNullForAnyOtherText() {
        assertNull(DatasetFile.read("hello"));
        assertNull(DatasetFile.read(null));
    }

    @Test
    void ofItems_refusesMoreSyntheticOnesThanSamples() {
        assertThrows(IllegalArgumentException.class, () -> DatasetFile.ofItems("minecraft:diamond", 5L, 6L, ""));
    }
}
