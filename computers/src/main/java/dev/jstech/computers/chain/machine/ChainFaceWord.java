/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.chain.machine;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * The words on the chain machines' faces (ChainFaces), and the machines' names as their name plates write them, each a
 * sentence of its own, so a player reads them in their language. A face's file writes each in English; what it writes
 * besides (a gas's formula over its empty tank, the readings the game puts in) is data, drawn as it is.
 */
@TextHolder
public enum ChainFaceWord {

    // What its two places for a computer hint while they are empty: the case it is built in, and the one written onto.
    CASE(TextKey.of("jsc.machine_face_word.case", "CASE")),
    WORK(TextKey.of("jsc.machine_face_word.work", "WORK")),
    // The two sides of the CDU's water, and the tanks of a machine with an inlet for each.
    RACKS(TextKey.of("jsc.machine_face_word.racks", "RACKS")),
    PLANT(TextKey.of("jsc.machine_face_word.plant", "PLANT")),
    GAS(TextKey.of("jsc.machine_face_word.gas", "GAS")),
    GAS_A(TextKey.of("jsc.machine_face_word.gas_a", "GAS A")),
    GAS_B(TextKey.of("jsc.machine_face_word.gas_b", "GAS B")),
    LIQUID_A(TextKey.of("jsc.machine_face_word.liquid_a", "LIQ A")),
    LIQUID_B(TextKey.of("jsc.machine_face_word.liquid_b", "LIQ B")),
    // The machines' names as their name plates write them, short.
    AIR_SEPARATION(TextKey.of("jsc.machine_face_word.air_separation", "AIR SEPARATION")),
    ASSEMBLY_ADVANCED(TextKey.of("jsc.machine_face_word.assembly_advanced", "ASSEMBLY ADVANCED")),
    ASSEMBLY_EXA(TextKey.of("jsc.machine_face_word.assembly_exa", "ASSEMBLY EXA")),
    ASSEMBLY_LEGACY(TextKey.of("jsc.machine_face_word.assembly_legacy", "ASSEMBLY LEGACY")),
    ASSEMBLY_STANDARD(TextKey.of("jsc.machine_face_word.assembly_standard", "ASSEMBLY STANDARD")),
    ASSEMBLY_TRANSITION(TextKey.of("jsc.machine_face_word.assembly_transition", "ASSEMBLY TRANSITION")),
    ASSEMBLY_VINTAGE(TextKey.of("jsc.machine_face_word.assembly_vintage", "ASSEMBLY VINTAGE")),
    BOARD_ETCHER(TextKey.of("jsc.machine_face_word.board_etcher", "BOARD ETCHER")),
    CDU(TextKey.of("jsc.machine_face_word.cdu", "CDU")),
    CERAMIC_KILN(TextKey.of("jsc.machine_face_word.ceramic_kiln", "CERAMIC KILN")),
    CHEM_REACTOR(TextKey.of("jsc.machine_face_word.chem_reactor", "CHEM REACTOR")),
    CHILLER(TextKey.of("jsc.machine_face_word.chiller", "CHILLER")),
    COIL_WINDER(TextKey.of("jsc.machine_face_word.coil_winder", "COIL WINDER")),
    COKE_OVEN(TextKey.of("jsc.machine_face_word.coke_oven", "COKE OVEN")),
    COOLING_TOWER(TextKey.of("jsc.machine_face_word.cooling_tower", "COOLING TOWER")),
    CRUSHER(TextKey.of("jsc.machine_face_word.crusher", "CRUSHER")),
    CRYSTAL_PULLER(TextKey.of("jsc.machine_face_word.crystal_puller", "CRYSTAL PULLER")),
    DEPOSITION(TextKey.of("jsc.machine_face_word.deposition", "DEPOSITION")),
    DISPLAY_LINE(TextKey.of("jsc.machine_face_word.display_line", "DISPLAY LINE")),
    DRY_COOLER(TextKey.of("jsc.machine_face_word.dry_cooler", "DRY COOLER")),
    ELECTROLYTIC(TextKey.of("jsc.machine_face_word.electrolytic", "ELECTROLYTIC")),
    FIBRE_DRAW(TextKey.of("jsc.machine_face_word.fibre_draw", "FIBRE DRAW")),
    GRINDER(TextKey.of("jsc.machine_face_word.grinder", "GRINDER")),
    HYBRID_BOND(TextKey.of("jsc.machine_face_word.hybrid_bond", "HYBRID BOND")),
    INDUCTION(TextKey.of("jsc.machine_face_word.induction", "INDUCTION")),
    INJECTION_MOULDER(TextKey.of("jsc.machine_face_word.injection_moulder", "INJECTION MOULDER")),
    ION_IMPLANTER(TextKey.of("jsc.machine_face_word.ion_implanter", "ION IMPLANTER")),
    LAMINATOR(TextKey.of("jsc.machine_face_word.laminator", "LAMINATOR")),
    LARGE_PREBUILDER(TextKey.of("jsc.machine_face_word.large_prebuilder", "LARGE PREBUILDER")),
    LARGE_PREINSTALLER(TextKey.of("jsc.machine_face_word.large_preinstaller", "LARGE PREINSTALLER")),
    LITHOGRAPHY(TextKey.of("jsc.machine_face_word.lithography", "LITHOGRAPHY")),
    LITHOGRAPHY_EXA(TextKey.of("jsc.machine_face_word.lithography_exa", "LITHOGRAPHY EXA")),
    LS_PRINTER(TextKey.of("jsc.machine_face_word.ls_printer", "LS PRINTER")),
    OPTICAL_POLISHER(TextKey.of("jsc.machine_face_word.optical_polisher", "OPTICAL POLISHER")),
    PACKAGING_LINE(TextKey.of("jsc.machine_face_word.packaging_line", "PACKAGING LINE")),
    PLASMA_ETCHER(TextKey.of("jsc.machine_face_word.plasma_etcher", "PLASMA ETCHER")),
    PREBUILDER(TextKey.of("jsc.machine_face_word.prebuilder", "PREBUILDER")),
    PREINSTALLER(TextKey.of("jsc.machine_face_word.preinstaller", "PREINSTALLER")),
    ROLLING_MILL(TextKey.of("jsc.machine_face_word.rolling_mill", "ROLLING MILL")),
    SIEMENS(TextKey.of("jsc.machine_face_word.siemens", "SIEMENS")),
    WAFER_SAW(TextKey.of("jsc.machine_face_word.wafer_saw", "WAFER SAW")),
    WIRE_DRAWER(TextKey.of("jsc.machine_face_word.wire_drawer", "WIRE DRAWER"));

    private final TextKey text;

    private static final Map<String, ChainFaceWord> BY_ENGLISH = new HashMap<>();

    static {
        for (final ChainFaceWord word : values()) {
            BY_ENGLISH.put(word.text.english(), word);
        }
    }

    ChainFaceWord(final TextKey text) {
        this.text = text;
    }

    /** The word a face's file writes as {@code english}, or none for data (a number, a unit, a formula). */
    public static Optional<ChainFaceWord> of(final String english) {
        return Optional.ofNullable(BY_ENGLISH.get(english));
    }

    /** Its sentence. */
    public TextKey text() {
        return this.text;
    }
}
