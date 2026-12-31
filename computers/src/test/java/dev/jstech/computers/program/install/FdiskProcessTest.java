/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.install;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FdiskProcessTest {

    private LiveDisks disks;
    private FdiskProcess fdisk;

    @BeforeEach
    void setUp() {
        this.disks = new LiveDisks("root");
        this.fdisk = new FdiskProcess(this.disks, "sda", 20_480L);
    }

    @Test
    void newPartition_afterOneThatTookTheRestMakesNoSecondOne() {
        type("n", "", "", "");
        type("n", "", "", "+100M");
        type("w");

        assertEquals(1, this.disks.table("sda").size());
        assertEquals(0, this.disks.table("sda").get(0).sizeMb());
    }

    @Test
    void newPartition_aPlainLastAnswerIsASectorNotMegabytes() {
        // Starts at sector 2048; 2099199 is the last sector of the first 1 GiB.
        type("n", "", "", "2099199");
        type("w");

        assertEquals(1024, this.disks.table("sda").get(0).sizeMb());
    }

    @Test
    void newPartition_aLastSectorBeforeTheStartIsRefused() {
        type("n", "", "", "100");
        type("w");

        assertEquals(0, this.disks.table("sda").size());
    }

    @Test
    void newPartition_aPlusSizeStillMeansThatMuch() {
        type("n", "", "", "+512M");
        type("w");

        assertEquals(512, this.disks.table("sda").get(0).sizeMb());
    }

    @Test
    void newPartition_aDecimalSizeIsRefusedRatherThanMisread() {
        type("n", "", "", "+0.5G");
        type("n", "", "", "+1.5G");
        type("w");

        assertEquals(0, this.disks.table("sda").size());
    }

    @Test
    void newPartition_aSizeInPetabytesIsThatMuchAndSoOutOfRange() {
        type("n", "", "", "+1P");
        type("w");

        assertEquals(0, this.disks.table("sda").size());
    }

    @Test
    void newPartition_aNumberOrFirstSectorItCannotHonourIsAskedAgain() {
        type("n", "3", "", "4096", "", "+100M");
        type("w");

        assertEquals(1, this.disks.table("sda").size(), "the refused answers made nothing");
        assertEquals(100, this.disks.table("sda").get(0).sizeMb(), "and the defaults then made the one asked for");
    }

    @Test
    void delete_leavesTheOthersWhereTheyAreAndItsPlaceToTheNext() {
        type("n", "", "", "+512M", "n", "", "", "+1G", "n", "", "", "+2G");
        type("d", "2", "w");
        assertEquals(List.of(0L, 1_536L), this.starts());

        type("n", "", "", "");
        assertEquals(List.of(0L, 1_536L), this.starts(), "the editor is over once it has written");
        final FdiskProcess again = new FdiskProcess(this.disks, "sda", 20_480L);
        for (final String line : List.of("n", "", "", "", "w")) {
            again.answer(line, 0L, null);
        }
        assertEquals(List.of(0L, 512L, 1_536L), this.starts());
        assertEquals(1_024, this.disks.table("sda").get(1).sizeMb(), "a new one takes the hole and no more");
    }

    private List<Long> starts() {
        return this.disks.table("sda").stream().map(LiveDisks.Partition::startMb).toList();
    }

    private void type(final String... lines) {
        for (final String line : lines) {
            this.fdisk.answer(line, 0L, null);
        }
    }
}
