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

/** The words of the immersion tank's screen. */
@TextHolder
final class ImmersionTankTexts {

    static final TextKey TITLE = TextKey.of("jsc.immersion_tank.title", "IMMERSION TANK");
    static final TextKey SINGLE_PHASE = TextKey.of("jsc.immersion_tank.single_phase", "SINGLE-PHASE");
    static final TextKey TWO_PHASE = TextKey.of("jsc.immersion_tank.two_phase", "TWO-PHASE");
    static final TextKey NO_FLUID = TextKey.of("jsc.immersion_tank.no_fluid", "NO FLUID: POUR ITS FLUID IN FROM ABOVE");
    static final TextKey TOP_UP = TextKey.of("jsc.immersion_tank.top_up", "TOP UP: FLUID AT %s%%");
    static final TextKey POWER = TextKey.of("jsc.immersion_tank.power", "POWER");
    static final TextKey POWER_TIP = TextKey.of("jsc.immersion_tank.power_tip",
            "Switches every server in the tank off, or every one on when none runs");
    static final TextKey HEAT = TextKey.of("jsc.immersion_tank.heat", "HEAT");
    static final TextKey HEAT_VALUE = TextKey.of("jsc.immersion_tank.heat_value", "%s / %s kW");
    static final TextKey HEAT_TIP = TextKey.of("jsc.immersion_tank.heat_tip",
            "What its servers give off against what its water takes away");
    static final TextKey LEVEL = TextKey.of("jsc.immersion_tank.level", "LEVEL");
    static final TextKey PERCENT = TextKey.of("jsc.immersion_tank.percent", "%s%%");
    static final TextKey FLUID = TextKey.of("jsc.immersion_tank.fluid", "FLUID");
    static final TextKey DEGREES = TextKey.of("jsc.immersion_tank.degrees", "%s °C");
    static final TextKey HEAT_OUT = TextKey.of("jsc.immersion_tank.heat_out", "HEAT OUT");
    static final TextKey OUT_WATER = TextKey.of("jsc.immersion_tank.out_water", "Water");
    static final TextKey OUT_SHORT = TextKey.of("jsc.immersion_tank.out_short", "Short of water");
    static final TextKey OUT_NONE = TextKey.of("jsc.immersion_tank.out_none", "No water");
    static final TextKey OUT_PUMP_OFF = TextKey.of("jsc.immersion_tank.out_pump_off", "Pump off");
    static final TextKey PUMP = TextKey.of("jsc.immersion_tank.pump", "PUMP");
    static final TextKey HEAT_LINE = TextKey.of("jsc.immersion_tank.heat_line", "HEAT LINE");
    static final TextKey HEAT_LINE_TIP = TextKey.of("jsc.immersion_tank.heat_line_tip",
            "Needs J's Industrial: the heat out through a HEAT line to its machines");
    static final TextKey LAMP_POWER = TextKey.of("jsc.immersion_tank.lamp_power", "PWR");
    static final TextKey LAMP_FLUID = TextKey.of("jsc.immersion_tank.lamp_fluid", "FLUID");
    static final TextKey LAMP_NET = TextKey.of("jsc.immersion_tank.lamp_net", "NET");
    static final TextKey ONLINE = TextKey.of("jsc.immersion_tank.online", "ONLINE");
    static final TextKey SLOWED = TextKey.of("jsc.immersion_tank.slowed", "SLOWED");
    static final TextKey TRIPPED = TextKey.of("jsc.immersion_tank.tripped", "TRIPPED");
    static final TextKey OFF = TextKey.of("jsc.immersion_tank.off", "OFF");
    static final TextKey SEAT_DRIVES = TextKey.of("jsc.immersion_tank.seat_drives", "%s of %s bays with drives");

    private ImmersionTankTexts() {
    }
}
