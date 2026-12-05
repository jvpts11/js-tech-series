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

/** The words on the screens of J's Computers' blocks for Create: engraved on their steel, or on the station's board. */
@TextHolder
final class IntegrationScreenTexts {

    static final TextKey NO_COMPUTER = TextKey.of("jsc.create_panel.no_computer", "NO COMPUTER");
    static final TextKey DRIVE = TextKey.of("jsc.create_panel.drive", "DRIVE");
    static final TextKey READ = TextKey.of("jsc.create_panel.read", "READ");
    static final TextKey OVER = TextKey.of("jsc.create_panel.over", "OVER");
    static final TextKey GEARBOX = TextKey.of("jsc.create_panel.gearbox", "GEARBOX");
    static final TextKey STRESS_KSU = TextKey.of("jsc.create_panel.stress_ksu", "STRESS KSU");
    static final TextKey SPEED = TextKey.of("jsc.create_panel.speed", "SPEED");
    static final TextKey CAPACITY_SU = TextKey.of("jsc.create_panel.capacity_su", "CAPACITY SU");
    static final TextKey RPM = TextKey.of("jsc.create_panel.rpm", "%s RPM");
    static final TextKey HUNDREDS = TextKey.of("jsc.create_panel.hundreds", "x100");
    static final TextKey BLOCKS = TextKey.of("jsc.create_panel.blocks", "%s BLOCKS");
    static final TextKey BLOCK_OF = TextKey.of("jsc.create_panel.block_of", "BLOCK %s OF %s");
    static final TextKey NETWORK_STRESS = TextKey.of("jsc.create_panel.network_stress", "NETWORK STRESS");
    static final TextKey TOTAL = TextKey.of("jsc.create_panel.total", "%s OF %s SU");
    static final TextKey SCAN = TextKey.of("jsc.create_panel.scan", "SCAN");
    static final TextKey NO_NETWORK = TextKey.of("jsc.create_panel.no_network", "NO NETWORK");
    static final TextKey SPEED_AND_LOAD = TextKey.of("jsc.create_panel.speed_and_load", "%s RPM  %s SU");
    static final TextKey AT = TextKey.of("jsc.create_panel.at", "AT %s %s %s");
    static final TextKey HOLD = TextKey.of("jsc.create_panel.hold", "HOLD");
    static final TextKey SEND = TextKey.of("jsc.create_panel.send", "SEND");
    static final TextKey EDIT = TextKey.of("jsc.create_panel.edit", "Edit");
    static final TextKey NO_TRAINS = TextKey.of("jsc.create_panel.no_trains", "NO TRAINS DUE");
    static final TextKey NOW = TextKey.of("jsc.create_panel.now", "NOW");
    static final TextKey NO_SCHEDULE = TextKey.of("jsc.create_panel.no_schedule", "No train, no schedule");
    static final TextKey NAME_FIELD = TextKey.of("jsc.create_panel.name_field", "Name");

    private IntegrationScreenTexts() {
    }
}
