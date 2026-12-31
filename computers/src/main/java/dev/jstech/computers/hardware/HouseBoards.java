/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

/**
 * The forms of Sun's and Pakard's own boards, for their workstations, their Floor Servers and their Mainframes
 * (computers/docs/design/computers.md). Their machines are closed hardware, as Quince's machines are: each takes only
 * the board made for it, and that board goes in no other maker's case, neither a Personal Computer nor a generic
 * Workstation Computer, Floor Server or Mainframe, so every machine has a form of its own. Pakard's zx1 is the one
 * shared, by the zx6000 and the Integrum rx4640, as HP's zx1 chipset served both. A Mainframe's cabinet took the
 * later boards of its line, as the Superdome took the sx2000 cells and the Superdome 2 its i4 and i6 blades, so the
 * Hyperdomes' forms hold boards of more than one era.
 *
 * <p>No workstation's board drives a screen by itself: the workstations of the time showed their picture through a
 * graphics card, an SBus frame buffer in the SPARKstations and the Ultra 1, a card in a PCI slot after them. The
 * Starflare shows its console through a frame buffer in an SBus slot too. Pakard's Hyperdomes do drive one: their
 * cells were reached through the cabinet's management processor, which gave the console its screen, and their slots
 * took no graphics card of their time (eight lanes wide, where every graphics card is sixteen), so without it a
 * Hyperdome 2 could never show its console at all.
 */
public final class HouseBoards {

    public static final FormFactor SUN_SPARKSTATION_1 = FormFactor.own("sun_sparkstation_1", "SPARKstation 1", false);
    public static final FormFactor SUN_SPARKSTATION_5 = FormFactor.own("sun_sparkstation_5", "SPARKstation 5", false);
    public static final FormFactor SUN_SPARKSTATION_20 = FormFactor.own("sun_sparkstation_20", "SPARKstation 20",
            false);
    public static final FormFactor SUN_ULTRA_1 = FormFactor.own("sun_ultra_1", "Ultra 1", false);
    public static final FormFactor SUN_ULTRA_60 = FormFactor.own("sun_ultra_60", "Ultra 60", false);
    public static final FormFactor SUN_BLADE_1000 = FormFactor.own("sun_blade_1000", "Blade 1000", false);
    public static final FormFactor SUN_ENTERPRISE_450 = FormFactor.own("sun_enterprise_450", "Enterprise 450", false);
    public static final FormFactor PAKARD_ZX1 = FormFactor.own("pakard_zx1", "zx1", false);
    public static final FormFactor PAKARD_ZX2 = FormFactor.own("pakard_zx2", "zx2", false);
    /** The Starflare's system board. */
    public static final FormFactor SUN_STARFLARE = FormFactor.own("sun_starflare", "Starflare", false);
    /** The Hyperdome's cells, the sx1000 and the later sx2000. */
    public static final FormFactor PAKARD_HYPERDOME = FormFactor.own("pakard_hyperdome", "Hyperdome", true);
    /** The Hyperdome 2's cells, its own and the later i4 and i6. */
    public static final FormFactor PAKARD_HYPERDOME_2 = FormFactor.own("pakard_hyperdome_2", "Hyperdome 2", true);

    private HouseBoards() {
    }
}
