/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.monitor;

import dev.jstech.computers.blockentity.AbstractCabinetComputerBlockEntity;
import dev.jstech.core.text.TextKey;

/**
 * The groups a machine's parts are drawn out of their seats in, on a Holographic Monitor, with the slots of a cabinet
 * each takes: the board; the processors; the memory; the cards; the disks; the power supply.
 */
enum PartGroup {
    BOARD(PartsTexts.BOARD, AbstractCabinetComputerBlockEntity.MOTHERBOARD_SLOT, 1),
    PROCESSORS(PartsTexts.PROCESSORS, 1, AbstractCabinetComputerBlockEntity.CPU_SLOTS),
    MEMORY(PartsTexts.MEMORY, 1 + AbstractCabinetComputerBlockEntity.CPU_SLOTS,
            AbstractCabinetComputerBlockEntity.RAM_SLOTS),
    CARDS(PartsTexts.CARDS, 1 + AbstractCabinetComputerBlockEntity.CPU_SLOTS
            + AbstractCabinetComputerBlockEntity.RAM_SLOTS, AbstractCabinetComputerBlockEntity.GPU_SLOTS),
    DISKS(PartsTexts.DISKS, AbstractCabinetComputerBlockEntity.PSU_SLOT + 1,
            AbstractCabinetComputerBlockEntity.DISK_SLOTS),
    POWER(PartsTexts.POWER, AbstractCabinetComputerBlockEntity.PSU_SLOT, 1);

    private final TextKey words;
    private final int first;
    private final int count;

    PartGroup(final TextKey words, final int first, final int count) {
        this.words = words;
        this.first = first;
        this.count = count;
    }

    /** What the group is called. */
    TextKey words() {
        return this.words;
    }

    /** How many of the group's parts the cabinet holds. */
    int installed(final AbstractCabinetComputerBlockEntity cabinet) {
        int installed = 0;
        for (int slot = this.first; slot < this.first + this.count; slot++) {
            if (cabinet.hardwareInstalled(slot)) {
                installed++;
            }
        }
        return installed;
    }
}
