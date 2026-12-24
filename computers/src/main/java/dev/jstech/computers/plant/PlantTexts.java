/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.plant;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/**
 * What the cooling loops say to a player (computers/docs/design/temperature.md): which port is which, on the CDU, on a
 * rack and on the block looked at; what the CDU is waiting for; and what a bucket of water poured into one of them did.
 */
@TextHolder
public final class PlantTexts {

    /** The CDU's four ports, each by the way its water goes and where its roof has it. */
    public static final TextKey TO_RACKS = TextKey.of("jsc.cdu.port.to_racks",
            "To the racks: COLD, front left of its roof");
    public static final TextKey FROM_RACKS = TextKey.of("jsc.cdu.port.from_racks",
            "From the racks: HOT, back left of its roof");
    public static final TextKey FROM_PLANT = TextKey.of("jsc.cdu.port.from_plant",
            "From the plant: COLD, front right of its roof");
    public static final TextKey TO_PLANT = TextKey.of("jsc.cdu.port.to_plant",
            "To the plant: HOT, back right of its roof");
    /** What the CDU's item says of it besides: what it is filled with, and its energy. */
    public static final TextKey CDU_FILL = TextKey.of("jsc.cdu.fill",
            "Pour buckets of water in: the racks' loop, then the plant's");
    public static final TextKey CDU_ENERGY = TextKey.of("jsc.cdu.energy", "Energy: bottom of its back left");

    /** What a CDU that is not working waits for, in the order it says them, and what it does when it works. */
    public static final TextKey NO_ENERGY = TextKey.of("jsc.cdu.state.no_energy",
            "No energy: bring it to the bottom of its back left");
    public static final TextKey NO_RACK_WATER = TextKey.of("jsc.cdu.state.no_rack_water",
            "No water in the racks' loop: pour in a bucket of water");
    public static final TextKey NO_PLANT_WATER = TextKey.of("jsc.cdu.state.no_plant_water",
            "No cold water from the plant: pipe it in, or pour in a bucket of water");
    public static final TextKey RESTING = TextKey.of("jsc.cdu.state.resting",
            "Resting: the racks send no hot water back");
    public static final TextKey OUTLET_FULL = TextKey.of("jsc.cdu.state.outlet_full",
            "An outlet is full: pipe its water on");
    /** The water it moves a second and the heat that carries: "24 mB/s, 24 kW". */
    public static final TextKey FLOWING = TextKey.of("jsc.cdu.state.flowing", "%s mB/s, %s kW");

    /** What a bucket poured into the CDU did: which loop it went in, and what each holds in the CDU now. */
    public static final TextKey POURED_RACKS = TextKey.of("jsc.cdu.poured.racks",
            "Poured into the racks' loop. Racks: %s mB, plant: %s mB");
    public static final TextKey POURED_PLANT = TextKey.of("jsc.cdu.poured.plant",
            "Poured into the plant's loop. Racks: %s mB, plant: %s mB");
    public static final TextKey CDU_FULL = TextKey.of("jsc.cdu.poured.full",
            "Both loops are full. Racks: %s mB, plant: %s mB");

    /** The two water ports of a rack cooled by water, and of a Mainframe's Cooling Module. */
    public static final TextKey COLD_INLET = TextKey.of("jsc.cooling.cold_inlet",
            "COLD inlet: Cold Water, or plain water, goes in here");
    public static final TextKey HOT_OUTLET = TextKey.of("jsc.cooling.hot_outlet",
            "HOT outlet: Hot Water comes out here");
    /** What the item of a rack cooled by water says of them. */
    public static final TextKey RACK_PORTS = TextKey.of("jsc.cooling.rack_ports",
            "Water cooling: COLD in at its top back right, HOT out at its top front left");
    /** What the item of a Cooling Module says of its own. */
    public static final TextKey MODULE_PORTS = TextKey.of("jsc.cooling.module_ports",
            "Water: COLD in at the front of its roof, HOT out at the back; pour a bucket in");
    /** What a bucket poured into one of those did: what its inlet holds now, and what it takes. */
    public static final TextKey POURED = TextKey.of("jsc.cooling.poured", "Cold Water at its inlet: %s of %s mB");
    public static final TextKey FULL = TextKey.of("jsc.cooling.full",
            "No room for a whole bucket. Cold Water at its inlet: %s of %s mB");

    private PlantTexts() {
    }
}
