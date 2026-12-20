/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.blockentity.AbstractServerHostBlockEntity;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.computers.top500.Top500;
import dev.jstech.computers.weather.NetworkForecasts;
import dev.jstech.computers.weather.WeatherDays;
import dev.jstech.computers.weather.WeatherWords;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.weather.Forecast;
import dev.jstech.core.weather.cycle.WeatherCycle;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;

/**
 * What a program reads of the supercomputers (computers/docs/design/servers-and-racks.md): the server's TOP500 list,
 * ranked by LINPACK, and today's weather as the network's forecast sees it, in the words of its Weather program.
 */
public final class SupercomputerService {

    private final IComputerTerminalHost terminal;
    private final ServerLevel level;

    public SupercomputerService(final IComputerTerminalHost terminal, final ServerLevel level) {
        this.terminal = terminal;
        this.level = level;
    }

    /** The server's TOP500 list, first place first. */
    public List<Top500.Entry> top500() {
        return Top500.ranked(level.getServer());
    }

    /** Today's weather as the network's forecast sees it, in words; the machine's own reach when on no network. */
    public String weatherToday() {
        final NetworkUuid network = terminal.networkUuid();
        final Forecast forecast = NetworkForecasts.outlook(level, network,
                terminal instanceof AbstractServerHostBlockEntity).forecast();
        final List<WeatherDays.Spell> spells = new ArrayList<>();
        for (final WeatherCycle.Span span : forecast.spans()) {
            spells.add(new WeatherDays.Spell(span.from(), span.to(), span.sky(), (int) Math.round(span.sure() * 1000)));
        }
        final long now = forecast.at() + level.getDayTime() - level.getGameTime();
        final List<WeatherDays.Day> days = WeatherDays.of(spells, now, forecast.reach(), 1);
        return days.isEmpty() ? WeatherWords.CLEAR.text().english() : WeatherWords.describe(days.getFirst()).english();
    }
}
