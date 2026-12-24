/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import java.util.List;
import java.util.Optional;

/**
 * A house that makes hardware: the name a part's own name opens with ("Integra Servo 2620") and the form a copyright
 * line prints. The software houses are {@link SoftwareHouse}; a house that makes both, as Prophet does, is one of each
 * under the same name, and its mark is the same ({@link HouseMarks}). The makers and their product lines are in
 * computers/docs/design/eras.md.
 *
 * <p>A record rather than an enum so an add-on can bring its own maker.
 *
 * @param name      the short name, as a part's name and a banner print it
 * @param legalName the form a copyright line prints; the name when the house gives no other
 */
public record HardwareMaker(String name, String legalName) {

    /** Processors, the Phi coprocessors and the graphics on their dies. */
    public static final HardwareMaker INTEGRA = new HardwareMaker("Integra", "");
    /** Processors, and the Radiance graphics cards from the HD 6000 on. */
    public static final HardwareMaker VELOCION = new HardwareMaker("Velocion", "");
    /** Graphics cards until 2010: Wonder, Rave and Radiance. */
    public static final HardwareMaker ATRION = new HardwareMaker("Atrion", "");
    /** Graphics cards, Prism to Vertex, and the Tessera compute cards. */
    public static final HardwareMaker ENVYA = new HardwareMaker("Envya", "");
    /** The Voodoo graphics cards. */
    public static final HardwareMaker TRIDEX = new HardwareMaker("Tridex", "");
    /** The 3D Blaster graphics card and the Tone Blaster sound cards. */
    public static final HardwareMaker ARTISAN = new HardwareMaker("Artisan", "");
    /** Memory: the Layer line, with its RDIMM modules for servers. */
    public static final HardwareMaker STRATIX = new HardwareMaker("Stratix", "");
    /** Disks: Trench, Link, Keep, Swift and Bolt. */
    public static final HardwareMaker VAULTIS = new HardwareMaker("Vaultis", "Vaultis Storage Inc.");
    /** Boards and power supplies, and the Eeh PC, Zenbuk and Realm notebooks. */
    public static final HardwareMaker MF = new HardwareMaker("MF", "");
    /** The FPGA accelerators of the Crafting Cards. */
    public static final HardwareMaker FORGE_LOGIC = new HardwareMaker("Forge Logic", "");
    /** SPARC workstations and servers, until Prophet buys it in 2010. */
    public static final HardwareMaker SUN_MESOSYSTEMS = new HardwareMaker("Sun Mesosystems", "");
    /** Sun's SPARC machines after 2010. */
    public static final HardwareMaker PROPHET = new HardwareMaker("Prophet", "Prophet Corporation");
    /** Itanic workstations, rack and floor servers and the Hyperdome Mainframes; notebooks. */
    public static final HardwareMaker PAKARD = new HardwareMaker("Pakard", "");
    /** The ThinkPack notebooks until 2005, the Exa Mainframe and the quantum processor modules. */
    public static final HardwareMaker IMB = new HardwareMaker("IMB", "Intelligent Machine Business");
    /** The first portables and notebooks, until Pakard buys it in 2002. */
    public static final HardwareMaker KOMPAKT = new HardwareMaker("Kompakt", "");
    /** Notebooks: the T1100, Satelight, Libretta and Portage. */
    public static final HardwareMaker TOKIBA = new HardwareMaker("Tokiba", "");
    /** The ThinkPack from 2005, the Yogi 2-in-1s and the Legio gaming notebooks. */
    public static final HardwareMaker LEGENDO = new HardwareMaker("Legendo", "");
    /** The Latitudo, Inspirion and XPZ notebooks and the Alienwarp gaming line. */
    public static final HardwareMaker DWELL = new HardwareMaker("Dwell", "");
    /** The modular notebook, every part swappable. */
    public static final HardwareMaker FORMWORK = new HardwareMaker("Formwork", "");
    /** The Snapdrake ARM processors of Frames notebooks. */
    public static final HardwareMaker QUADCOMM = new HardwareMaker("Quadcomm", "");
    /** The TPX neural processor cards, and the Chromobook Pixel and Pixelbook notebooks. */
    public static final HardwareMaker DOODLE = new HardwareMaker("Doodle", "");
    /** The Trainium neural processor cards. */
    public static final HardwareMaker AMAZONE = new HardwareMaker("Amazone", "");
    /** The augmented reality glasses. */
    public static final HardwareMaker METTA = new HardwareMaker("Metta", "");
    /** Modems. */
    public static final HardwareMaker HAYZES = new HardwareMaker("Hayzes", "");
    /** The CS-3 wafer-scale engine. */
    public static final HardwareMaker CEREBRUM_SYSTEMS = new HardwareMaker("Cerebrum Systems", "");
    /** The HX1, a card with one model cast into its silicon. */
    public static final HardwareMaker TALLAS = new HardwareMaker("Tallas", "");

    /** Every maker the mod brings, in the order the design lists them. */
    public static final List<HardwareMaker> ALL = List.of(INTEGRA, VELOCION, ATRION, ENVYA, TRIDEX, ARTISAN, STRATIX,
            VAULTIS, MF, FORGE_LOGIC, SUN_MESOSYSTEMS, PROPHET, PAKARD, IMB, KOMPAKT, TOKIBA, LEGENDO, DWELL, FORMWORK,
            QUADCOMM, DOODLE, AMAZONE, METTA, HAYZES, CEREBRUM_SYSTEMS, TALLAS);

    public HardwareMaker {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("a maker needs a name");
        }
        if (legalName == null || legalName.isBlank()) {
            legalName = name;
        }
    }

    /** The maker the mod brings under {@code name}, if any. */
    public static Optional<HardwareMaker> named(final String name) {
        return ALL.stream().filter(maker -> maker.name.equals(name)).findFirst();
    }

    /** The file name of this maker's mark, when it has one. */
    public Optional<String> mark() {
        return HouseMarks.of(name);
    }
}
