/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import dev.jstech.computers.hardware.CaseCooling;
import dev.jstech.core.gui.layout.GuiLayout;
import dev.jstech.core.jstechseries.tier.Era;

/**
 * The Workstation Computer's assembly screen: its era's tower in the Mainframe's width, its two processors in two rows
 * with four modules each, its seven slots in two columns, its four disks down the front, its cooling face, and the
 * Personal Computer's five readouts. The menu seats its slots from here and the screen draws from here, so the two can
 * never disagree.
 */
public final class WorkstationComputerLayout {

    /** The front panel's readouts, five on either face, as the Personal Computer's. */
    public static final int READOUTS = PersonalComputerLayout.READOUTS;

    private WorkstationComputerLayout() {
    }

    /** Where everything stands on a Workstation Computer's screen of that era, its case cooling as {@code cooling}. */
    public static AssemblyGeometry geometry(final Era era, final CaseCooling cooling) {
        return AssemblyGeometry.workstation(era, cooling, READOUTS);
    }

    /** The layout the menu seats its board's slots from: every seat, the panels, the inventory and the captions. */
    public static GuiLayout layout(final Era era, final CaseCooling cooling) {
        return geometry(era, cooling).layout("gpu");
    }
}
