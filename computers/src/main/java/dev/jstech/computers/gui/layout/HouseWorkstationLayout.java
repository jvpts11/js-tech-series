/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import dev.jstech.computers.hardware.HouseWorkstation;
import dev.jstech.core.gui.layout.GuiLayout;

/**
 * The assembly screen of one of Sun's workstations: the Workstation Computer's width, its own case and board, the
 * seats its board lays out (computers/docs/design/computers.md), its cooling face with only its fans, and the
 * Personal Computer's five readouts. The menu seats its slots from here and the screen draws from here, so the two can
 * never disagree.
 */
public final class HouseWorkstationLayout {

    /** The front panel's readouts, five on either face, as the Personal Computer's. */
    public static final int READOUTS = PersonalComputerLayout.READOUTS;

    private HouseWorkstationLayout() {
    }

    /** Where everything stands on the screen of {@code machine}. */
    public static AssemblyGeometry geometry(final HouseWorkstation machine) {
        return AssemblyGeometry.house(machine, machine.cooling(), READOUTS);
    }

    /** The layout the menu seats its board's slots from: every seat, the panels, the inventory and the captions. */
    public static GuiLayout layout(final HouseWorkstation machine) {
        return geometry(machine).layout("gpu");
    }
}
