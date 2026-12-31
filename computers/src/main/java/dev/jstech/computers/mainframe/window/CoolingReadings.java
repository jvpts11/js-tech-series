/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mainframe.window;

import dev.jstech.computers.blockentity.AbstractModularCabinetBlockEntity;
import dev.jstech.computers.hardware.ThermalState;
import dev.jstech.computers.mainframe.window.ModuleReadings.Fact;
import dev.jstech.computers.mainframe.window.ModuleReadings.Tone;
import dev.jstech.computers.plant.CoolingModuleBlockEntity;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * The Cooling Module's. Its figures are the share of its most it carries now, in hundredths, and how full its Cold and
 * its Hot Water are; its words are what stands by the Mainframe's plate and by the building's, two lines each, and what
 * its pump moves.
 */
final class CoolingReadings {

    private static final int HUNDRED = 100;
    /* Its Hot Water is in the way past this many hundredths. */
    private static final int BLOCKED = 95;

    private CoolingReadings() {
    }

    static ModuleReadings of(final CoolingModuleBlockEntity module,
                             @Nullable final AbstractModularCabinetBlockEntity mainframe) {
        final int most = CoolingModuleBlockEntity.MOST_A_SECOND * CoolingModuleBlockEntity.WATTS_A_MILLIBUCKET;
        final int carried = module.carriedWatts();
        final int cold = module.water(false);
        final int hot = module.water(true);
        final int tank = CoolingModuleBlockEntity.TANK;
        final ThermalState heat = mainframe == null ? null : mainframe.thermal();
        final int clock = heat == null ? HUNDRED : heat.clockPercent();
        final boolean blocked = hot * HUNDRED / tank >= BLOCKED;
        final boolean dry = cold == 0;
        final List<Fact> facts = List.of(
                Fact.of(ModuleWindowTexts.CARRIES, ModuleReader.watts(carried), carried > 0 ? Tone.GREEN : Tone.DIM),
                Fact.of(ModuleWindowTexts.AT_MOST, ModuleReader.watts(most)),
                Fact.of(ModuleWindowTexts.COLD_WATER, ModuleWindowTexts.OF.with(cold, tank), dry ? Tone.RED
                        : Tone.PLAIN),
                Fact.of(ModuleWindowTexts.HOT_WATER, ModuleWindowTexts.OF.with(hot, tank), blocked ? Tone.RED
                        : Tone.PLAIN),
                Fact.of(ModuleWindowTexts.CLOCK, ModuleWindowTexts.PERCENT.with(clock), clock < HUNDRED ? Tone.AMBER
                        : Tone.GREEN));
        final TextKey title = carried > 0 ? ModuleWindowTexts.CARRIES_ALL : dry ? ModuleWindowTexts.NO_COLD
                : blocked ? ModuleWindowTexts.HOT_FULL : ModuleWindowTexts.STANDS_STILL;
        final TextKey note = carried > 0 ? ModuleWindowTexts.CARRIES_ALL_NOTE : dry ? ModuleWindowTexts.NO_COLD_NOTE
                : blocked ? ModuleWindowTexts.HOT_FULL_NOTE : ModuleWindowTexts.STANDS_STILL_NOTE;
        final Tone noted = carried > 0 ? Tone.DIM : dry || blocked ? Tone.RED : Tone.AMBER;
        final List<Text> words = List.of(
                heat == null || !heat.known() ? ModuleWindowTexts.OFF.text()
                        : ModuleWindowTexts.DEGREES.with(heat.celsius()),
                ModuleReader.watts(heat == null ? 0 : heat.heatWatts()),
                ModuleWindowTexts.MILLIBUCKETS.with(cold), ModuleWindowTexts.MILLIBUCKETS.with(hot),
                ModuleWindowTexts.A_SECOND.with(carried / CoolingModuleBlockEntity.WATTS_A_MILLIBUCKET));
        return new ModuleReadings(ModuleReader.state(mainframe), ModuleReader.tone(mainframe), facts, title.text(),
                note.text(), noted, List.of(carried * HUNDRED / most, cold * HUNDRED / tank, hot * HUNDRED / tank),
                words);
    }
}
