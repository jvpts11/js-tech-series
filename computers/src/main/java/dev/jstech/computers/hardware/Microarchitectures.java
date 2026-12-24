/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import java.util.List;

/**
 * The chip designs this mod's processors and graphics cards are built on, each with the work one of its cores does
 * per gigahertz.
 *
 * <p>The names follow one rule: a maker's product brand gets the parody the mod sells it under, and a design's own
 * codename stays the real one. So Intel's Core design reads as Centro, the line the mod sells it in, and AMD's Zen as
 * Way, while Haswell, K10 and Kepler keep their names. A graphics design sold under a brand and never given a public
 * design name of its own is left unnamed, and its card names its chip instead.
 *
 * <p>The processor efficiencies count one core of the P6 design (the Pentium Pro, II and III) at a gigahertz as 1.0.
 * A graphics design's efficiency is on the same scale as a processor's capacity, so that a card's power reads in the
 * same items per tick: the fastest card of an era does a little more than the fastest processor of it. What a card
 * lists as its cores changes over the years (pipelines on the early ones, shaders on the later), which is why those
 * efficiencies swing so far between generations while the power they give climbs steadily.
 */
public final class Microarchitectures {

    /** A part that says nothing of its design is counted as the P6 is. */
    public static final Microarchitecture UNSPECIFIED = new Microarchitecture("unspecified", "", 1000);

    // Processors, oldest first.

    public static final Microarchitecture I486 = new Microarchitecture("i486", "486", 450);
    public static final Microarchitecture P5 = new Microarchitecture("p5", "P5", 600);
    public static final Microarchitecture K5 = new Microarchitecture("k5", "K5", 600);
    public static final Microarchitecture K6 = new Microarchitecture("k6", "K6", 750);
    public static final Microarchitecture P6 = new Microarchitecture("p6", "P6", 1000);
    public static final Microarchitecture K7 = new Microarchitecture("k7", "K7", 1100);
    public static final Microarchitecture NETBURST = new Microarchitecture("netburst", "NetBurst", 700);
    public static final Microarchitecture K8 = new Microarchitecture("k8", "K8", 1300);
    /** Intel's Core design, named after the line the mod sells it in. */
    public static final Microarchitecture CENTRO = new Microarchitecture("centro", "Centro", 1600);
    public static final Microarchitecture K10 = new Microarchitecture("k10", "K10", 1500);
    public static final Microarchitecture NEHALEM = new Microarchitecture("nehalem", "Nehalem", 2000);
    public static final Microarchitecture WESTMERE = new Microarchitecture("westmere", "Westmere", 2000);
    public static final Microarchitecture SANDY_BRIDGE = new Microarchitecture("sandy_bridge", "Sandy Bridge", 2400);
    public static final Microarchitecture IVY_BRIDGE = new Microarchitecture("ivy_bridge", "Ivy Bridge", 2400);
    public static final Microarchitecture HASWELL = new Microarchitecture("haswell", "Haswell", 2700);
    public static final Microarchitecture BULLDOZER = new Microarchitecture("bulldozer", "Bulldozer", 1350);
    public static final Microarchitecture PILEDRIVER = new Microarchitecture("piledriver", "Piledriver", 1350);
    public static final Microarchitecture SKYLAKE = new Microarchitecture("skylake", "Skylake", 2900);
    public static final Microarchitecture KABY_LAKE = new Microarchitecture("kaby_lake", "Kaby Lake", 2900);
    public static final Microarchitecture COFFEE_LAKE = new Microarchitecture("coffee_lake", "Coffee Lake", 2900);
    public static final Microarchitecture COMET_LAKE = new Microarchitecture("comet_lake", "Comet Lake", 2900);
    /** AMD's Zen and Zen+, named Way as the Awayken line is. */
    public static final Microarchitecture WAY_1 = new Microarchitecture("way_1", "Way 1", 2700);
    public static final Microarchitecture WAY_1_PLUS = new Microarchitecture("way_1_plus", "Way 1+", 2700);
    public static final Microarchitecture WAY_2 = new Microarchitecture("way_2", "Way 2", 3100);
    public static final Microarchitecture WAY_3 = new Microarchitecture("way_3", "Way 3", 3500);
    public static final Microarchitecture WAY_4 = new Microarchitecture("way_4", "Way 4", 3800);
    public static final Microarchitecture WAY_5 = new Microarchitecture("way_5", "Way 5", 4100);
    /** The performance cores of the hybrid chips; their efficiency cores are the two designs after. */
    public static final Microarchitecture ALDER_LAKE = new Microarchitecture("alder_lake", "Alder Lake", 3600);
    public static final Microarchitecture RAPTOR_LAKE = new Microarchitecture("raptor_lake", "Raptor Lake", 3600);
    public static final Microarchitecture ARROW_LAKE = new Microarchitecture("arrow_lake", "Arrow Lake", 3900);
    public static final Microarchitecture GRACEMONT = new Microarchitecture("gracemont", "Gracemont", 2300);
    public static final Microarchitecture SKYMONT = new Microarchitecture("skymont", "Skymont", 2900);
    public static final Microarchitecture SKYLAKE_SP = new Microarchitecture("skylake_sp", "Skylake-SP", 2800);
    public static final Microarchitecture CASCADE_LAKE = new Microarchitecture("cascade_lake", "Cascade Lake", 2800);
    public static final Microarchitecture ICE_LAKE_SP = new Microarchitecture("ice_lake_sp", "Ice Lake-SP", 3100);
    public static final Microarchitecture COOPER_LAKE = new Microarchitecture("cooper_lake", "Cooper Lake", 3100);
    public static final Microarchitecture SAPPHIRE_RAPIDS =
            new Microarchitecture("sapphire_rapids", "Sapphire Rapids", 3400);
    public static final Microarchitecture EMERALD_RAPIDS =
            new Microarchitecture("emerald_rapids", "Emerald Rapids", 3400);
    /* Between Emerald Rapids and the Exa's Diamond Rapids, the generation between them. */
    public static final Microarchitecture GRANITE_RAPIDS =
            new Microarchitecture("granite_rapids", "Granite Rapids", 3700);
    /*
     * The designs of Quince's machines (computers/docs/design/quince.md): the 68000, which took eight clocks or so to
     * an instruction, a fifth of what a 486 did a clock; the G3's 750 and the G4's 7450, a little ahead of the P6 a
     * clock; and the cores of Quince's own chips, a performance and an efficiency design for each, the performance
     * ones doing a little more a clock than the best x86 cores of their years. All are estimates.
     */
    public static final Microarchitecture M68000 = new Microarchitecture("m68000", "68000", 100);
    public static final Microarchitecture PPC_750 = new Microarchitecture("ppc_750", "750", 1100);
    public static final Microarchitecture PPC_7450 = new Microarchitecture("ppc_7450", "7450", 1200);
    public static final Microarchitecture FIRESTORM = new Microarchitecture("firestorm", "Firestorm", 3900);
    public static final Microarchitecture ICESTORM = new Microarchitecture("icestorm", "Icestorm", 2000);
    public static final Microarchitecture AVALANCHE = new Microarchitecture("avalanche", "Avalanche", 4000);
    public static final Microarchitecture BLIZZARD = new Microarchitecture("blizzard", "Blizzard", 2200);
    public static final Microarchitecture EVEREST = new Microarchitecture("everest", "Everest", 4150);
    public static final Microarchitecture SAWTOOTH = new Microarchitecture("sawtooth", "Sawtooth", 2400);
    /*
     * The Exa's designs (computers/docs/design/new-parts.md): each a step over the one before it by what its maker
     * gains a generation, the gains shrinking as the real ones have; the E designs a step over Skymont.
     */
    public static final Microarchitecture NOVA_LAKE = new Microarchitecture("nova_lake", "Nova Lake", 4300);
    public static final Microarchitecture ARCTIC_WOLF = new Microarchitecture("arctic_wolf", "Arctic Wolf", 3200);
    public static final Microarchitecture RAZOR_LAKE = new Microarchitecture("razor_lake", "Razor Lake", 4600);
    public static final Microarchitecture RAZOR_LAKE_E = new Microarchitecture("razor_lake_e", "Razor Lake E", 3400);
    public static final Microarchitecture HAMMER_LAKE = new Microarchitecture("hammer_lake", "Hammer Lake", 4900);
    public static final Microarchitecture HAMMER_LAKE_E =
            new Microarchitecture("hammer_lake_e", "Hammer Lake E", 3600);
    public static final Microarchitecture JUNIPER_LAKE = new Microarchitecture("juniper_lake", "Juniper Lake", 5200);
    public static final Microarchitecture JUNIPER_LAKE_E =
            new Microarchitecture("juniper_lake_e", "Juniper Lake E", 3850);
    public static final Microarchitecture SPRUCE_LAKE = new Microarchitecture("spruce_lake", "Spruce Lake", 5450);
    public static final Microarchitecture SPRUCE_LAKE_E =
            new Microarchitecture("spruce_lake_e", "Spruce Lake E", 4050);
    public static final Microarchitecture LARCH_LAKE = new Microarchitecture("larch_lake", "Larch Lake", 5700);
    public static final Microarchitecture LARCH_LAKE_E = new Microarchitecture("larch_lake_e", "Larch Lake E", 4250);
    public static final Microarchitecture WAY_6 = new Microarchitecture("way_6", "Way 6", 4500);
    public static final Microarchitecture WAY_7 = new Microarchitecture("way_7", "Way 7", 4850);
    public static final Microarchitecture WAY_8 = new Microarchitecture("way_8", "Way 8", 5200);
    public static final Microarchitecture WAY_9 = new Microarchitecture("way_9", "Way 9", 5500);
    public static final Microarchitecture WAY_10 = new Microarchitecture("way_10", "Way 10", 5800);
    public static final Microarchitecture WAY_11 = new Microarchitecture("way_11", "Way 11", 6050);
    public static final Microarchitecture DIAMOND_RAPIDS =
            new Microarchitecture("diamond_rapids", "Diamond Rapids", 4000);
    public static final Microarchitecture CORAL_RAPIDS = new Microarchitecture("coral_rapids", "Coral Rapids", 4300);
    public static final Microarchitecture RUBY_RAPIDS = new Microarchitecture("ruby_rapids", "Ruby Rapids", 4600);
    public static final Microarchitecture TOPAZ_RAPIDS = new Microarchitecture("topaz_rapids", "Topaz Rapids", 4900);
    public static final Microarchitecture OPAL_RAPIDS = new Microarchitecture("opal_rapids", "Opal Rapids", 5150);
    public static final Microarchitecture ONYX_RAPIDS = new Microarchitecture("onyx_rapids", "Onyx Rapids", 5400);
    public static final Microarchitecture DARKMONT = new Microarchitecture("darkmont", "Darkmont", 3100);
    public static final Microarchitecture CEDAR_FOREST = new Microarchitecture("cedar_forest", "Cedar Forest", 3350);
    public static final Microarchitecture MAPLE_FOREST = new Microarchitecture("maple_forest", "Maple Forest", 3750);
    public static final Microarchitecture ASPEN_FOREST = new Microarchitecture("aspen_forest", "Aspen Forest", 4050);
    /*
     * Sun's SPARC designs and Integra's Itanic (computers/docs/design/new-parts.md), on the same scale as the x86 ones:
     * the SPARC's carry their many threads' gain, and the Itanic's floating point, which the formula does not count,
     * leaves them a little under the x86 of their years.
     */
    public static final Microarchitecture SPARC_V7_DESIGN = new Microarchitecture("sparc_v7", "SPARC V7", 450);
    public static final Microarchitecture MICROSPARK_II = new Microarchitecture("microspark_ii", "microSPARK-II", 550);
    public static final Microarchitecture SUPERSPARK = new Microarchitecture("superspark", "SuperSPARK", 600);
    public static final Microarchitecture SUPERSPARK_II = new Microarchitecture("superspark_ii", "SuperSPARK-II", 750);
    public static final Microarchitecture ULTRASPARK_I = new Microarchitecture("ultraspark_i", "UltraSPARK I", 950);
    public static final Microarchitecture ULTRASPARK_II = new Microarchitecture("ultraspark_ii", "UltraSPARK II", 1000);
    public static final Microarchitecture ULTRASPARK_III =
            new Microarchitecture("ultraspark_iii", "UltraSPARK III", 1250);
    public static final Microarchitecture NIAGARA = new Microarchitecture("niagara", "Niagara", 1000);
    public static final Microarchitecture NIAGARA_2 = new Microarchitecture("niagara_2", "Niagara 2", 2000);
    public static final Microarchitecture S3 = new Microarchitecture("s3", "S3", 1800);
    public static final Microarchitecture S3_PLUS = new Microarchitecture("s3_plus", "S3+", 2000);
    public static final Microarchitecture S4 = new Microarchitecture("s4", "S4", 2400);
    public static final Microarchitecture S5 = new Microarchitecture("s5", "S5", 2600);
    public static final Microarchitecture MERCED = new Microarchitecture("merced", "Merced", 900);
    public static final Microarchitecture MCKINLEY = new Microarchitecture("mckinley", "McKinley", 1300);
    public static final Microarchitecture MADISON = new Microarchitecture("madison", "Madison", 1800);
    public static final Microarchitecture MONTECITO = new Microarchitecture("montecito", "Montecito", 2100);
    public static final Microarchitecture MONTVALE = new Microarchitecture("montvale", "Montvale", 2100);
    public static final Microarchitecture TUKWILA = new Microarchitecture("tukwila", "Tukwila", 2100);
    public static final Microarchitecture POULSON = new Microarchitecture("poulson", "Poulson", 2600);
    public static final Microarchitecture KITTSON = new Microarchitecture("kittson", "Kittson", 2600);

    // Graphics cards, oldest first.

    public static final Microarchitecture VGA = new Microarchitecture("vga", "VGA", 10_000);
    /** Rendition's design, sold under a brand and never named otherwise; its card names the chip. */
    public static final Microarchitecture RENDITION = new Microarchitecture("rendition", "", 60_000);
    public static final Microarchitecture NV3 = new Microarchitecture("nv3", "NV3", 20_000);
    /**
     * ATI's design of the Rage line, sold under the brand and never named otherwise; left unnamed. A little behind
     * the NV3 of the same year, as the Rage Pro was behind the RIVA 128.
     */
    public static final Microarchitecture RAGE = new Microarchitecture("rage", "", 40_000);
    /** 3dfx's design, sold under the Voodoo brand; left unnamed. */
    public static final Microarchitecture THREEDFX = new Microarchitecture("threedfx", "", 30_000);
    /**
     * The RIVA TNT's and TNT2's: the TNT lands between the RIVA 128 and the Voodoo2 of its year, and the TNT2 M64
     * that opens the next era under the Celsius cards above it.
     */
    public static final Microarchitecture FAHRENHEIT = new Microarchitecture("fahrenheit", "Fahrenheit", 36_000);
    public static final Microarchitecture CELSIUS = new Microarchitecture("celsius", "Celsius", 25_000);
    /** The first Radeon's; its one-pipeline card sits with the TNT2 M64 at the floor of its era. */
    public static final Microarchitecture R100 = new Microarchitecture("r100", "R100", 50_000);
    public static final Microarchitecture R200 = new Microarchitecture("r200", "R200", 25_000);
    public static final Microarchitecture KELVIN = new Microarchitecture("kelvin", "Kelvin", 30_000);
    public static final Microarchitecture R300 = new Microarchitecture("r300", "R300", 25_000);
    /** The GeForce FX's, whose entry card was slower per pipeline than the cards before it. */
    public static final Microarchitecture RANKINE = new Microarchitecture("rankine", "Rankine", 13_000);
    /** The GeForce 6's: its 6800 Ultra and the R400's X800 XT top their era a little above its fastest processor. */
    public static final Microarchitecture CURIE = new Microarchitecture("curie", "Curie", 23_500);
    public static final Microarchitecture R400 = new Microarchitecture("r400", "R400", 19_000);
    /** The Radeon X1000's; its X1950 XTX sits a little under the Vertex 7800 GTX it chased. */
    public static final Microarchitecture R500 = new Microarchitecture("r500", "R500", 22_000);
    /**
     * The first unified Radeons', from the HD 2000 to the HD 4000: their shaders worked in groups of five, as the
     * TeraScale 2 ones did, so a card is counted a group at a time.
     */
    public static final Microarchitecture TERASCALE = new Microarchitecture("terascale", "TeraScale", 6500, 5);
    /** Counted at the clock its shaders run at, which is twice the rest of the chip's. */
    public static final Microarchitecture TESLA = new Microarchitecture("tesla", "Tesla", 2400);
    /** Counted at the clock its shaders run at, which is twice the rest of the chip's. */
    public static final Microarchitecture FERMI = new Microarchitecture("fermi", "Fermi", 1800);
    /** Its shaders worked in groups of five, so a card is counted a group at a time. */
    public static final Microarchitecture TERASCALE_2 = new Microarchitecture("terascale_2", "TeraScale 2", 5000, 5);
    /*
     * The Radeons from the HD 7000 to the RX Vega: their shaders did about as much a clock through the generations of
     * the design, so one entry covers them, and each card names its chip.
     */
    public static final Microarchitecture GCN = new Microarchitecture("gcn", "GCN", 1000);
    public static final Microarchitecture KEPLER = new Microarchitecture("kepler", "Kepler", 1000);
    /** Each of its shaders did about a third more a clock than a Kepler one. */
    public static final Microarchitecture MAXWELL = new Microarchitecture("maxwell", "Maxwell", 1350);
    /** Maxwell's shaders on a finer process, doing as much a clock at a much higher clock. */
    public static final Microarchitecture PASCAL = new Microarchitecture("pascal", "Pascal", 1350);
    /** The compute design of the Tessera V100, whose shaders ran beside the first tensor cores. */
    public static final Microarchitecture VOLTA = new Microarchitecture("volta", "Volta", 1600);
    /** Its shaders ran whole and fractional work side by side, doing about two fifths more a clock than Pascal's. */
    public static final Microarchitecture TURING = new Microarchitecture("turing", "Turing", 1850);
    /** The Radeon design after GCN, doing about three quarters more a shader and a clock. */
    public static final Microarchitecture RDNA = new Microarchitecture("rdna", "RDNA", 1750);
    /*
     * Twice the shaders of the design before it in the same space, each doing less on its own; the Tessera A100 is
     * built on it too.
     */
    public static final Microarchitecture AMPERE = new Microarchitecture("ampere", "Ampere", 1350);
    public static final Microarchitecture RDNA_2 = new Microarchitecture("rdna_2", "RDNA 2", 2000);
    public static final Microarchitecture ADA = new Microarchitecture("ada", "Ada Lovelace", 1350);
    /** The compute design of the Tessera H100. */
    public static final Microarchitecture HOPPER = new Microarchitecture("hopper", "Hopper", 1350);
    public static final Microarchitecture RDNA_3 = new Microarchitecture("rdna_3", "RDNA 3", 2000);
    public static final Microarchitecture BLACKWELL = new Microarchitecture("blackwell", "Blackwell", 1350);
    public static final Microarchitecture RDNA_4 = new Microarchitecture("rdna_4", "RDNA 4", 2100);
    /*
     * Integra's graphics designs, the Arcos': the first did little a clock for its many cores, which the second made up
     * for. The Exa's gain a tenth a generation, the first two by the names Integra has given them.
     */
    public static final Microarchitecture ALCHEMIST = new Microarchitecture("alchemist", "Alchemist", 800);
    public static final Microarchitecture BATTLEMAGE = new Microarchitecture("battlemage", "Battlemage", 1200);
    public static final Microarchitecture CELESTIAL = new Microarchitecture("celestial", "Celestial", 1350);
    public static final Microarchitecture DRUID = new Microarchitecture("druid", "Druid", 1450);
    public static final Microarchitecture ENCHANTER = new Microarchitecture("enchanter", "Enchanter", 1550);
    public static final Microarchitecture FAMILIAR = new Microarchitecture("familiar", "Familiar", 1650);
    /*
     * The Exa's graphics designs (computers/docs/design/new-parts.md): NVIDIA's keep the 1.35 of Ampere to Blackwell,
     * their gain showing in cores, clocks and the matrix factor; RDNA gains a tenth a generation; AMD's compute designs
     * are Hopper's class.
     */
    public static final Microarchitecture RUBIN = new Microarchitecture("rubin", "Rubin", 1350);
    public static final Microarchitecture FEYNMAN = new Microarchitecture("feynman", "Feynman", 1350);
    public static final Microarchitecture DIRAC = new Microarchitecture("dirac", "Dirac", 1350);
    public static final Microarchitecture PLANCK = new Microarchitecture("planck", "Planck", 1350);
    public static final Microarchitecture NOETHER = new Microarchitecture("noether", "Noether", 1350);
    public static final Microarchitecture BORN = new Microarchitecture("born", "Born", 1350);
    public static final Microarchitecture RDNA_5 = new Microarchitecture("rdna_5", "RDNA 5", 2200);
    public static final Microarchitecture RDNA_6 = new Microarchitecture("rdna_6", "RDNA 6", 2300);
    public static final Microarchitecture RDNA_7 = new Microarchitecture("rdna_7", "RDNA 7", 2400);
    public static final Microarchitecture RDNA_8 = new Microarchitecture("rdna_8", "RDNA 8", 2500);
    public static final Microarchitecture RDNA_9 = new Microarchitecture("rdna_9", "RDNA 9", 2600);
    public static final Microarchitecture RDNA_10 = new Microarchitecture("rdna_10", "RDNA 10", 2700);
    public static final Microarchitecture CDNA_4 = new Microarchitecture("cdna_4", "CDNA 4", 1350);
    public static final Microarchitecture CDNA_5 = new Microarchitecture("cdna_5", "CDNA 5", 1350);
    public static final Microarchitecture CDNA_6 = new Microarchitecture("cdna_6", "CDNA 6", 1350);
    public static final Microarchitecture CDNA_7 = new Microarchitecture("cdna_7", "CDNA 7", 1350);
    public static final Microarchitecture CDNA_8 = new Microarchitecture("cdna_8", "CDNA 8", 1350);
    public static final Microarchitecture CDNA_9 = new Microarchitecture("cdna_9", "CDNA 9", 1350);
    public static final Microarchitecture CDNA_10 = new Microarchitecture("cdna_10", "CDNA 10", 1350);
    public static final Microarchitecture CDNA_11 = new Microarchitecture("cdna_11", "CDNA 11", 1350);
    public static final Microarchitecture CDNA_12 = new Microarchitecture("cdna_12", "CDNA 12", 1350);
    public static final Microarchitecture CDNA_13 = new Microarchitecture("cdna_13", "CDNA 13", 1350);

    private static final List<Microarchitecture> ALL = List.of(UNSPECIFIED,
            I486, P5, K5, K6, P6, K7, NETBURST, K8, CENTRO, K10, NEHALEM, WESTMERE, SANDY_BRIDGE, IVY_BRIDGE, HASWELL,
            BULLDOZER, PILEDRIVER, SKYLAKE, KABY_LAKE, COFFEE_LAKE, COMET_LAKE, WAY_1, WAY_1_PLUS, WAY_2, WAY_3, WAY_4,
            WAY_5, ALDER_LAKE, RAPTOR_LAKE, ARROW_LAKE, GRACEMONT, SKYMONT, SKYLAKE_SP, CASCADE_LAKE, ICE_LAKE_SP,
            COOPER_LAKE, SAPPHIRE_RAPIDS, EMERALD_RAPIDS, GRANITE_RAPIDS, M68000, PPC_750, PPC_7450, FIRESTORM,
            ICESTORM, AVALANCHE, BLIZZARD, EVEREST, SAWTOOTH,
            NOVA_LAKE, ARCTIC_WOLF, RAZOR_LAKE, RAZOR_LAKE_E, HAMMER_LAKE, HAMMER_LAKE_E, JUNIPER_LAKE, JUNIPER_LAKE_E,
            SPRUCE_LAKE, SPRUCE_LAKE_E, LARCH_LAKE, LARCH_LAKE_E, WAY_6, WAY_7, WAY_8, WAY_9, WAY_10, WAY_11,
            DIAMOND_RAPIDS, CORAL_RAPIDS, RUBY_RAPIDS, TOPAZ_RAPIDS, OPAL_RAPIDS, ONYX_RAPIDS, DARKMONT, CEDAR_FOREST,
            MAPLE_FOREST, ASPEN_FOREST,
            SPARC_V7_DESIGN, MICROSPARK_II, SUPERSPARK, SUPERSPARK_II, ULTRASPARK_I, ULTRASPARK_II, ULTRASPARK_III,
            NIAGARA, NIAGARA_2, S3, S3_PLUS, S4, S5, MERCED, MCKINLEY, MADISON, MONTECITO, MONTVALE, TUKWILA, POULSON,
            KITTSON,
            VGA, RENDITION, NV3, RAGE, THREEDFX, FAHRENHEIT, CELSIUS, R100, R200, KELVIN, R300, RANKINE, CURIE, R400,
            R500, TESLA, TERASCALE, FERMI, TERASCALE_2, GCN, KEPLER, MAXWELL, PASCAL, VOLTA, TURING, RDNA, AMPERE,
            RDNA_2, ADA, HOPPER, RDNA_3, BLACKWELL, RDNA_4, ALCHEMIST, BATTLEMAGE, CELESTIAL, DRUID, ENCHANTER,
            FAMILIAR,
            RUBIN, FEYNMAN, DIRAC, PLANCK, NOETHER, BORN, RDNA_5, RDNA_6, RDNA_7, RDNA_8, RDNA_9, RDNA_10, CDNA_4,
            CDNA_5, CDNA_6, CDNA_7, CDNA_8, CDNA_9, CDNA_10, CDNA_11, CDNA_12, CDNA_13);

    private Microarchitectures() {
    }

    /** Every design in the table. */
    public static List<Microarchitecture> all() {
        return ALL;
    }
}
