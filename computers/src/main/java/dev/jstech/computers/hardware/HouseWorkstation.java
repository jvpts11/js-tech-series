/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import dev.jstech.core.jstechseries.tier.Era;
import java.util.List;
import java.util.Objects;

/**
 * One of Sun's or Pakard's workstations as its case makes it (computers/docs/design/computers.md): a Workstation
 * Computer of closed hardware, taking only the one board made for it, laid out inside as the real machine was.
 *
 * <p>A pizza box lies low, its lid comes off, its board lies on its floor and its power switch is at the back, as the
 * SPARKstations' and the Ultra 1's were; a tower stands as a PC does, its left side comes off and its button is on its
 * front. The seats are the board's: its processors in rows (the SPARKstation 20's four MBus modules two by two, or one
 * soldered on the board), its memory, its slots and its disks, the bays its front shows.
 *
 * @param model     the name its model goes by, such as {@code sun_sparkstation_5}
 * @param era       its era
 * @param board     the form of the one board it takes
 * @param pizza     whether it is a pizza box, opened by its lid, rather than a tower
 * @param title     what its assembly screen is headed with, the machine's line: SPARKSTATION, ULTRA, BLADE
 * @param power     its power button, on its front for a tower and behind for a pizza box, in sixty-fourths of that face
 *                  from its top left as it is seen
 * @param bays      each 5.25-inch bay its front shows, the bezel of the drive in it
 * @param processors its processor seats
 * @param perRow    how many of them stand in a row on its screen
 * @param soldered  whether its one processor is soldered on its board, its seat taking no other
 * @param memory    its memory seats
 * @param cards     its expansion slots
 * @param disks     its disk seats
 * @param fans      its fan seats: one at the back of a pizza box, one more at the front of a tower
 * @param coolWatt  the heat its case carries away, in watts
 */
public record HouseWorkstation(String model, Era era, FormFactor board, boolean pizza, String title, FrontArea power,
                               List<FrontArea> bays, int processors, int perRow, boolean soldered, int memory,
                               int cards, int disks, int fans, int coolWatt) {

    public HouseWorkstation {
        Objects.requireNonNull(model, "model");
        Objects.requireNonNull(era, "era");
        Objects.requireNonNull(board, "board");
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(power, "power");
        bays = List.copyOf(bays);
        if (processors < 1 || perRow < 1 || soldered && processors != 1) {
            throw new IllegalArgumentException("a workstation seats a processor at least, one if it is soldered");
        }
        if (fans < 1 || coolWatt < 0) {
            throw new IllegalArgumentException("a workstation's case has a fan and carries heat away");
        }
    }

    /** The front a click on it is read against: a tower's button and every machine's bays. */
    public CaseFrontLayout front() {
        return new CaseFrontLayout(pizza ? FrontArea.NOWHERE : power, bays, List.of());
    }

    /**
     * What its case cools: the fan at its back, and a tower's at its front. Its processors cool themselves, a module
     * under its own sink and a soldered chip as its board was built, so none of them is ever bare.
     */
    public CaseCooling cooling() {
        return new CaseCooling(coolWatt, 1, 0, fans - 1, true);
    }

    /** How many rows its processors stand in on its screen. */
    public int processorRows() {
        return (processors + perRow - 1) / perRow;
    }
}
