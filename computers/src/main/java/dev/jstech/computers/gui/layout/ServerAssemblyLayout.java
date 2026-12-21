/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import dev.jstech.core.gui.layout.GuiLayout;

/**
 * A rack server's assembly screen: its chassis with four sockets, eight banks and six cards in two I/O cages, its wall
 * of fans, and before them the drive bays it carries in its item, five to a strip (computers/docs/design/
 * servers-and-racks.md), and five readouts on its front panel (orchestration, queues, RAM buffer, draw, drives or
 * storage). The menu seats its slots from here and the screen draws from here, so the two can never disagree.
 */
public final class ServerAssemblyLayout {

    /** The front panel's readouts: orchestration, queues, RAM buffer, draw, drives. */
    public static final int READOUTS = 5;

    private ServerAssemblyLayout() {
    }

    /** Where everything stands on a server's screen with no bays of its own, as a Floor Server's server has. */
    public static AssemblyGeometry geometry() {
        return geometry(0);
    }

    /** Where everything stands on the screen of a server with {@code bays} drive bays of its own. */
    public static AssemblyGeometry geometry(final int bays) {
        return geometry(bays, false);
    }

    /** As {@link #geometry(int)}, an AI Server's ({@code ai}) with its cards on its GPU baseboard. */
    public static AssemblyGeometry geometry(final int bays, final boolean ai) {
        return ai ? AssemblyGeometry.aiServer(READOUTS, bays) : AssemblyGeometry.server(READOUTS, bays);
    }

    /** The layout the menu seats its slots from: every seat, the panels, the inventory and the captions. */
    public static GuiLayout layout() {
        return layout(0);
    }

    /** As {@link #layout()}, for a server with {@code bays} drive bays of its own: their slots {@code disk_<i>}. */
    public static GuiLayout layout(final int bays) {
        return layout(bays, false);
    }

    /** As {@link #layout(int)}, an AI Server's ({@code ai}): its baseboard seats {@code gpu_0} to {@code gpu_7}. */
    public static GuiLayout layout(final int bays, final boolean ai) {
        return geometry(bays, ai).layout("gpu");
    }
}
