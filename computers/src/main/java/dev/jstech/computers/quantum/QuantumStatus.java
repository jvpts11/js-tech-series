/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.quantum;

import dev.jstech.core.id.IStableId;
import dev.jstech.core.id.StableIds;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** What a quantum computer shows of itself (computers/docs/design/quantum.md): why it does not work, or how far on. */
@TextHolder
public enum QuantumStatus implements IStableId {
    /** Switched off. */
    OFF(0, TextKey.of("jsc.quantum_computer.off", "OFF")),
    /** On, with no processor in its chandelier. */
    NO_MODULE(1, TextKey.of("jsc.quantum_computer.no_module", "NO QPU")),
    /** On, without the energy it draws. */
    NO_POWER(2, TextKey.of("jsc.quantum_computer.no_power", "NO POWER")),
    /** On, without the cold water that takes its heat, or with the hot water's way out full. */
    NO_WATER(3, TextKey.of("jsc.quantum_computer.no_water", "NO WATER")),
    /** On, without the helium its refrigerator's mixture is made of. */
    NO_HELIUM(4, TextKey.of("jsc.quantum_computer.no_helium", "NO HELIUM")),
    /** Cooling down. */
    COOLING(5, TextKey.of("jsc.quantum_computer.cooling", "COOLING")),
    /** Cold, its processor being calibrated. */
    CALIBRATING(6, TextKey.of("jsc.quantum_computer.calibrating", "CALIBRATING")),
    /** Cold and calibrated: it takes problems. */
    ONLINE(7, TextKey.of("jsc.quantum_computer.online", "ONLINE")),
    /** Its structure does not stand whole. */
    NOT_BUILT(8, TextKey.of("jsc.quantum_computer.not_built", "NOT BUILT")),
    /** On, its power port burnt or itself broken, until it is repaired. */
    DAMAGED(9, TextKey.of("jsc.quantum_computer.damaged", "DAMAGED")),
    /** On, its line at another voltage than the one it runs on. */
    BAD_VOLTAGE(10, TextKey.of("jsc.quantum_computer.bad_voltage", "VOLTAGE")),
    /** On, its fuse blown. */
    BLOWN_FUSE(11, TextKey.of("jsc.quantum_computer.blown_fuse", "FUSE BLOWN")),
    /** On, held still by redstone. */
    HELD_BY_REDSTONE(12, TextKey.of("jsc.quantum_computer.held_by_redstone", "REDSTONE"));

    private static final StableIds<QuantumStatus> IDS = StableIds.of(QuantumStatus.class);

    private final int id;
    private final TextKey word;

    QuantumStatus(final int id, final TextKey word) {
        this.id = id;
        this.word = word;
    }

    /** The status whose id is {@code id}; off for a number none has. */
    public static QuantumStatus byId(final int id) {
        return IDS.byId(id, OFF);
    }

    @Override
    public int id() {
        return id;
    }

    /** The word its console and Quizkit show for it. */
    public TextKey word() {
        return word;
    }

    /** Whether something it needs is missing, which is warming it. */
    public boolean lacking() {
        return switch (this) {
            case NO_POWER, NO_WATER, NO_HELIUM, DAMAGED, BAD_VOLTAGE, BLOWN_FUSE, HELD_BY_REDSTONE -> true;
            case OFF, NO_MODULE, COOLING, CALIBRATING, ONLINE, NOT_BUILT -> false;
        };
    }
}
