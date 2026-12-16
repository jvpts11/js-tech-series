/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.notebook;

import dev.jstech.core.text.TextKey;

/**
 * The expansion cards a Formwork notebook takes in its four bays (computers/docs/design/computers.md), each one port
 * on its side: the Formwork has the ports its cards give it and no others, as the real modular notebooks have. A USB-C
 * card charges it, links its peripherals (a monitor among them) and joins it to a dock, through which it reaches the
 * dock's network too; an HDMI card drives a monitor; a USB-A card links a USB device, as a Dock Station; an Ethernet
 * card takes a network cable.
 *
 * <p>Pure: no part of the game.
 */
public enum FormworkPort {

    USB_C("usb_c", "USB-C", NotebookTexts.CARD_USB_C, true, true, false, true),
    USB_A("usb_a", "USB-A", NotebookTexts.CARD_USB_A, false, true, false, false),
    HDMI("hdmi", "HDMI", NotebookTexts.CARD_HDMI, false, true, false, false),
    ETHERNET("ethernet", "Ethernet", NotebookTexts.CARD_ETHERNET, false, false, true, false);

    /* The card's name in its item's id, the port's as it is shown, and what its card's tooltip says it gives. */
    private final String path;
    private final String label;
    private final TextKey gives;
    /* What a card of it gives the notebook: charging, its peripherals, a network cable, a dock. */
    private final boolean charges;
    private final boolean peripherals;
    private final boolean network;
    private final boolean dock;

    FormworkPort(final String path, final String label, final TextKey gives, final boolean charges,
                 final boolean peripherals, final boolean network, final boolean dock) {
        this.path = path;
        this.label = label;
        this.gives = gives;
        this.charges = charges;
        this.peripherals = peripherals;
        this.network = network;
        this.dock = dock;
    }

    /** Its card's name in an id: {@code usb_c}, {@code usb_a}, {@code hdmi}, {@code ethernet}. */
    public String path() {
        return path;
    }

    /** The port as it is shown: {@code USB-C}, {@code USB-A}, {@code HDMI}, {@code Ethernet}. */
    public String label() {
        return label;
    }

    /** What its card gives the notebook, as its tooltip says it. */
    public TextKey gives() {
        return gives;
    }

    /** Whether its card charges the notebook from a charger or a dock. */
    public boolean charges() {
        return charges;
    }

    /** Whether its card links the notebook's peripherals: its monitors and its USB devices. */
    public boolean peripherals() {
        return peripherals;
    }

    /** Whether its card takes a network cable. */
    public boolean network() {
        return network;
    }

    /** Whether its card joins the notebook to a dock, and through it to the dock's power and network. */
    public boolean dock() {
        return dock;
    }
}
