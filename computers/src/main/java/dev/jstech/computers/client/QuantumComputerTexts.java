/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** The words of the quantum computer's console. */
@TextHolder
final class QuantumComputerTexts {

    static final TextKey TITLE = TextKey.of("jsc.quantum_computer.title", "QUANTUM SYSTEM");
    static final TextKey CRYOSTAT = TextKey.of("jsc.quantum_computer.cryostat", "CRYOSTAT");
    static final TextKey OPERATIONS = TextKey.of("jsc.quantum_computer.operations", "OPERATIONS");
    static final TextKey NOTHING_TO_SOLVE = TextKey.of("jsc.quantum_computer.nothing_to_solve",
            "Nothing to solve: a craft with many ways to be made brings work");
    static final TextKey POWER = TextKey.of("jsc.quantum_computer.power", "POWER");
    static final TextKey QUBITS = TextKey.of("jsc.quantum_computer.qubits", "QUBITS");
    static final TextKey LOGICAL = TextKey.of("jsc.quantum_computer.logical", "%s logical");
    static final TextKey NONE_YET = TextKey.of("jsc.quantum_computer.none_yet", "none yet");
    static final TextKey GATES = TextKey.of("jsc.quantum_computer.gates", "GATES");
    static final TextKey MILLIONS_A_JOB = TextKey.of("jsc.quantum_computer.millions_a_job", "%s M a job");
    static final TextKey BILLIONS_A_JOB = TextKey.of("jsc.quantum_computer.billions_a_job", "%s B a job");
    static final TextKey MIXING = TextKey.of("jsc.quantum_computer.mixing", "MIXING");
    static final TextKey DRAW = TextKey.of("jsc.quantum_computer.draw", "DRAW");
    static final TextKey DRAW_VALUE = TextKey.of("jsc.quantum_computer.draw_value", "%s / %s kW");
    static final TextKey CALIBRATE = TextKey.of("jsc.quantum_computer.calibrate", "CALIBRATE");
    static final TextKey CALIBRATE_TIP = TextKey.of("jsc.quantum_computer.calibrate_tip",
            "Calibrates its processor from the start, which takes a minute. It does it by itself each time it cools"
                    + " down");
    static final TextKey HELIUM_LINE = TextKey.of("jsc.quantum_computer.helium_line", "HELIUM LINE");
    static final TextKey HELIUM_LINE_TIP = TextKey.of("jsc.quantum_computer.helium_line_tip",
            "Needs J's Industrial: liquid helium, to cool down faster on less energy");
    static final TextKey LAMP_COLD = TextKey.of("jsc.quantum_computer.lamp_cold", "COLD");
    static final TextKey LAMP_CONTROL = TextKey.of("jsc.quantum_computer.lamp_control", "CTRL");
    static final TextKey LAMP_NET = TextKey.of("jsc.quantum_computer.lamp_net", "NET");
    static final TextKey STRUCTURE_SHORT = TextKey.of("jsc.quantum_computer.structure_short",
            "ITS STRUCTURE IS NOT WHOLE");
    static final TextKey COOLING_DOWN = TextKey.of("jsc.quantum_computer.cooling_down", "COOLING DOWN %s%%");
    static final TextKey CALIBRATING_NOW = TextKey.of("jsc.quantum_computer.calibrating_now", "CALIBRATING %s%%");
    static final TextKey LOST_TO = TextKey.of("jsc.quantum_computer.lost_to", "CALIBRATION LOST: %s");
    static final TextKey SET_A_MODULE = TextKey.of("jsc.quantum_computer.set_a_module",
            "SET A QPU IN ITS CHANDELIER");
    static final TextKey WANTS_POWER = TextKey.of("jsc.quantum_computer.wants_power", "WARMING: NO ENERGY");
    static final TextKey WANTS_REPAIR = TextKey.of("jsc.quantum_computer.wants_repair", "WARMING: USE A REPAIR KIT");
    static final TextKey WANTS_ITS_VOLTAGE = TextKey.of("jsc.quantum_computer.wants_its_voltage",
            "WARMING: WANTS LOW VOLTAGE");
    static final TextKey WANTS_A_FUSE = TextKey.of("jsc.quantum_computer.wants_a_fuse", "WARMING: ITS FUSE BLEW");
    static final TextKey HELD_STILL = TextKey.of("jsc.quantum_computer.held_still", "WARMING: HELD BY REDSTONE");
    static final TextKey WANTS_WATER = TextKey.of("jsc.quantum_computer.wants_water", "WARMING: NO COLD WATER");
    static final TextKey WANTS_HELIUM = TextKey.of("jsc.quantum_computer.wants_helium",
            "ITS MIXTURE: %s OF %s mB OF HELIUM");
    static final TextKey CRAFT_PLAN = TextKey.of("jsc.quantum_computer.craft_plan",
            "Craft plan: %s alternatives, %s qubits");
    static final TextKey ROUTES = TextKey.of("jsc.quantum_computer.routes", "Bus routes: %s places, %s qubits");
    static final TextKey SCHEDULE = TextKey.of("jsc.quantum_computer.schedule", "Schedule: %s waiting, %s qubits");
    static final TextKey WALLET_KEY = TextKey.of("jsc.quantum_computer.wallet_key", "Key of %s wallet, %s qubits");
    static final TextKey RUNNING = TextKey.of("jsc.quantum_computer.running", "RUNNING %s%%");
    static final TextKey QUEUED = TextKey.of("jsc.quantum_computer.queued", "QUEUED");
    static final TextKey HELD = TextKey.of("jsc.quantum_computer.held", "HELD");

    private QuantumComputerTexts() {
    }
}
