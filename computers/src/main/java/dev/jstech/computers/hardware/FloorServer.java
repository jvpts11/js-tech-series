/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import dev.jstech.computers.rack.RackChassis;
import dev.jstech.core.jstechseries.tier.Era;
import java.util.Objects;
import java.util.Set;

/**
 * One of the Floor Servers (computers/docs/design/computers.md): a real Server standing on the floor with no rack, a
 * big block two wide, one tall and two deep, lying with its top cover off and its board inside. It holds one server,
 * built in its own chassis, whose drives go in the bays of its front.
 *
 * @param model       the name its block and its server go by, such as {@code sun_enterprise_450}
 * @param trayRows    the rows of drive trays its front shows
 * @param trayColumns the trays in each of those rows
 * @param chassis     the chassis its server is built in: its era, the boards it takes and its front's bays
 */
public record FloorServer(String model, int trayRows, int trayColumns, RackChassis chassis) {

    public FloorServer {
        Objects.requireNonNull(model, "model");
        Objects.requireNonNull(chassis, "chassis");
        if (trayRows < 1 || trayColumns < 1) {
            throw new IllegalArgumentException("a Floor Server's front holds a drive tray at least");
        }
        if (chassis.rackType() != RackChassis.RackType.FLOOR) {
            throw new IllegalArgumentException("a Floor Server's server is built in a Floor Server's chassis");
        }
    }

    /**
     * A Floor Server of {@code era} taking the boards of {@code boards}, its front's trays {@code trayRows} by
     * {@code trayColumns}: one bay for each.
     */
    public static FloorServer of(final String model, final Era era, final Set<FormFactor> boards,
                                 final int trayRows, final int trayColumns) {
        return new FloorServer(model, trayRows, trayColumns, RackChassis.floor(boards, trayRows * trayColumns, era));
    }

    /** Its era, its chassis's. */
    public Era era() {
        return chassis.era();
    }

    /** The drive bays of its front, one for each tray. */
    public int drives() {
        return trayRows * trayColumns;
    }
}
