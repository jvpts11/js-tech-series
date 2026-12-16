/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.hardware.IExpansionCardSpec;
import dev.jstech.computers.hardware.MotherboardSpec;
import dev.jstech.computers.hardware.PsuSpec;
import dev.jstech.computers.hardware.RamSpec;
import java.util.List;
import java.util.Objects;

/**
 * The parts a machine is built with that are no items in its seats, as a notebook's are soldered: its board, the
 * supply its charger is, its processors, the cards on its board, and the memory and storage soldered on it. What
 * swaps comes from its seats, counted on top.
 *
 * @param cards  the cards on its board, each in the slot of its place in the list
 */
record BuiltInParts(MotherboardSpec board, PsuSpec psu, List<CpuSpec> cpus, List<IExpansionCardSpec> cards,
                    List<RamSpec> rams, List<DiskSpec> disks) {

    BuiltInParts {
        Objects.requireNonNull(board, "board");
        Objects.requireNonNull(psu, "psu");
        cpus = List.copyOf(cpus);
        cards = List.copyOf(cards);
        rams = List.copyOf(rams);
        disks = List.copyOf(disks);
    }
}
