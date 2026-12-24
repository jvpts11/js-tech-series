/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.rack;

import dev.jstech.computers.hardware.MotherboardSpec;

/**
 * How many seats of each kind a server has with a board in it (computers/docs/design/servers-and-racks.md): what its
 * board has, no more than what its chassis has room for. The server's own window opens as many slots, and a machine
 * that builds servers fills as many: a part past them would sit wired to nothing and keep the server from starting.
 *
 * @param processors the processors
 * @param memory     the memory modules
 * @param cards      the expansion cards
 */
public record ServerSeats(int processors, int memory, int cards) {

    /** The most a server item keeps of each kind, whatever its board and its chassis. */
    public static final int MOST_PROCESSORS = 4;
    public static final int MOST_MEMORY = RackChassis.MEMORY;
    public static final int MOST_CARDS = 6;

    /** The seats of a server of {@code chassis} with {@code board} in it. */
    public static ServerSeats of(final RackChassis chassis, final MotherboardSpec board) {
        // An AI Server's cards sit on its GPU baseboard, which has its eight seats whatever slots the board has.
        final int cards = chassis.isAiServer() ? RackChassis.AI_BASEBOARD_CARDS
                : Math.min(Math.min(MOST_CARDS, board.pcieSlots()), chassis.maxPcie());
        return new ServerSeats(Math.min(Math.min(MOST_PROCESSORS, board.cpuSlots()), chassis.maxCpus()),
                Math.min(Math.min(MOST_MEMORY, board.ramSlots()), chassis.computer().parts().memory()), cards);
    }
}
