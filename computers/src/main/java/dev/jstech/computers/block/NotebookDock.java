/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.block;

import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import net.minecraft.util.StringRepresentable;

/**
 * The dock a notebook stands on, if any (computers/docs/design/peripherals.md): one an era, the series' own, each
 * taking only the notebooks of its era (the Port Replicator those of the Legacy and the Transition). A notebook on one
 * stands raised by the dock's plate and leaning as it leans, in front of the row of ports at its back, charged from the
 * line behind the dock and joined through it to the network and the dock's monitors; with its lid closed on a dock it
 * keeps running, its picture on the dock's monitors alone.
 */
public enum NotebookDock implements StringRepresentable {

    NONE("none", "", HardwareEra.VINTAGE, HardwareEra.EXA, 0.0F, 0.0F, 0.0F),
    EXPANSION_BASE("expansion_base", "Expansion Base", HardwareEra.VINTAGE, HardwareEra.VINTAGE, 2.5F, 3.0F, 0.0F),
    PORT_REPLICATOR("port_replicator", "Port Replicator", HardwareEra.LEGACY, HardwareEra.TRANSITION, 1.25F, 3.5F,
            0.0F),
    USB_DOCK("usb_dock", "USB Dock", HardwareEra.STANDARD, HardwareEra.STANDARD, 1.0F, 3.5F, 0.0F),
    USB_C_DOCK("usb_c_dock", "USB-C Dock", HardwareEra.ADVANCED, HardwareEra.ADVANCED, 0.75F, 3.5F, 10.0F),
    EXA_DOCK("exa_dock", "Exa Dock", HardwareEra.EXA, HardwareEra.EXA, 0.75F, 3.75F, 0.0F);

    /*
     * Its name in the game's ids and states, the name it is shown by, the eras it takes, its plate's height, where on
     * it from its middle its row of ports begins, and how many degrees its plate rises towards the back.
     */
    private final String path;
    private final String label;
    private final Era first;
    private final Era last;
    private final float height;
    private final float ports;
    private final float lean;

    /** The line a plate that leans does so about: its front edge, in sixteenths of a block from its middle. */
    public static final float FRONT = -5.0F;
    /* The gap between a notebook and the row of ports behind it. */
    private static final float CLEAR = 0.3F;

    NotebookDock(final String path, final String label, final Era first, final Era last, final float height,
                 final float ports, final float lean) {
        this.path = path;
        this.label = label;
        this.first = first;
        this.last = last;
        this.height = height;
        this.ports = ports;
        this.lean = lean;
    }

    /** Its name in the game's ids: {@code port_replicator}. */
    public String path() {
        return path;
    }

    /** The name it is shown by: {@code Port Replicator}. */
    public String label() {
        return label;
    }

    /** The first era whose notebooks it takes. */
    public Era first() {
        return first;
    }

    /** The last era whose notebooks it takes, {@link #first} itself for a dock of one era. */
    public Era last() {
        return last;
    }

    /** Whether it takes the notebooks of {@code era}. */
    public boolean takes(final Era era) {
        return this != NONE && era.isAtLeast(first) && era.isAtMost(last);
    }

    /** How far its plate raises the notebook on it, in sixteenths of a block. */
    public float height() {
        return height;
    }

    /**
     * How far forward of its middle a notebook stands on it that reaches {@code back} behind its own, in sixteenths of
     * a block: as much as leaves the row of ports at the dock's back clear of it.
     */
    public float forward(final float back) {
        return this == NONE ? 0.0F : Math.max(0.0F, back + CLEAR - ports);
    }

    /** How many degrees its plate rises towards the back, about {@link #FRONT}. */
    public float lean() {
        return lean;
    }

    @Override
    public String getSerializedName() {
        return path;
    }
}
