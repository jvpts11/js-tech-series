/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mainframe.window;

import dev.jstech.computers.blockentity.AbstractModularCabinetBlockEntity;
import dev.jstech.computers.blockentity.PowerModuleBlockEntity;
import dev.jstech.computers.mainframe.window.ModuleReadings.Fact;
import dev.jstech.computers.mainframe.window.ModuleReadings.Tone;
import dev.jstech.computers.power.UpsRating;
import dev.jstech.computers.power.UpsReading;
import dev.jstech.core.text.Text;
import java.util.List;
import java.util.Locale;
import org.jetbrains.annotations.Nullable;

/**
 * The Power Module's. Its figures are how full its batteries are in thousandths, and whether the line and the batteries
 * carry the Mainframe now, 1 for each that does; its words are what the line, the batteries and the Mainframe say.
 */
final class PowerReadings {

    /* A battery under this many thousandths is told in amber. */
    private static final int LOW = 500;
    private static final int WARM_LOAD = 800;
    private static final double JOULES_A_MEGAJOULE = 1_000_000.0;
    private static final int PERMILLE = 1_000;
    private static final int TENTHS = 10;

    private PowerReadings() {
    }

    static ModuleReadings of(final PowerModuleBlockEntity module,
                             @Nullable final AbstractModularCabinetBlockEntity mainframe) {
        final UpsReading now = module.reading();
        final UpsRating rating = module.rating();
        final boolean cut = now.onBattery();
        final boolean bypass = now.mode() == UpsReading.Mode.BYPASS;
        final boolean runs = mainframe != null && mainframe.isRunning();
        final int watts = runs ? mainframe.lineWatts() : 0;
        final long lasts = cut ? now.minutesLeft() : UpsRating.minutesLeft(module.charge(), Math.max(1, watts));
        final int load = module.loadPermille() / TENTHS;
        final Tone battery = now.permille() < LOW ? Tone.AMBER : Tone.GREEN;
        final List<Fact> facts = List.of(
                Fact.of(ModuleWindowTexts.RATED, ModuleReader.watts(rating.carryWatts())),
                Fact.of(ModuleWindowTexts.LOAD, ModuleWindowTexts.PERCENT.with(load), bypass ? Tone.RED
                        : module.loadPermille() > WARM_LOAD ? Tone.AMBER : Tone.GREEN),
                Fact.of(ModuleWindowTexts.BATTERY, ModuleWindowTexts.PERCENT.with(now.permille() / TENTHS), battery),
                Fact.of(ModuleWindowTexts.LASTS, runs ? ModuleWindowTexts.MINUTES.with(lasts)
                        : ModuleWindowTexts.NONE.text(), cut ? Tone.AMBER : Tone.PLAIN),
                Fact.of(ModuleWindowTexts.KEEPS, ModuleWindowTexts.MEGAJOULES.with(String.format(Locale.ROOT, "%.1f",
                        rating.batteryJoules() / JOULES_A_MEGAJOULE))));
        final int shutsAt = UpsRating.SHUTDOWN_PERMILLE / TENTHS;
        final Text title = (bypass ? ModuleWindowTexts.TOO_MUCH : cut ? ModuleWindowTexts.RUNS_OUT
                : ModuleWindowTexts.WHEN_CUT).text();
        final Text note = bypass ? ModuleWindowTexts.TOO_MUCH_NOTE.with(ModuleReader.kilowatts(rating.carryWatts()))
                : cut ? ModuleWindowTexts.RUNS_OUT_NOTE.with(shutsAt)
                : ModuleWindowTexts.WHEN_CUT_NOTE.with(lasts, shutsAt);
        final List<Text> words = List.of((cut ? ModuleWindowTexts.LINE_CUT : ModuleWindowTexts.LINE_THERE).text(),
                cut ? ModuleWindowTexts.LEFT.with(now.permille() / TENTHS, lasts)
                        : ModuleWindowTexts.PERCENT.with(now.permille() / TENTHS),
                runs ? ModuleReader.watts(watts) : ModuleWindowTexts.OFF.text());
        final Text state = cut ? ModuleWindowTexts.ON_BATTERY.text() : bypass ? ModuleWindowTexts.BYPASS.text()
                : ModuleReader.state(mainframe);
        return new ModuleReadings(state, cut || bypass ? Tone.AMBER : ModuleReader.tone(mainframe), facts, title,
                note, bypass ? Tone.RED : cut ? Tone.AMBER : Tone.DIM,
                List.of(Math.min(PERMILLE, now.permille()), cut ? 0 : 1, cut ? 1 : 0, runs ? 1 : 0), words);
    }
}
