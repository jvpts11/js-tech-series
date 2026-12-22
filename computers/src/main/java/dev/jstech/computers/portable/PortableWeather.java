/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import dev.jstech.computers.operation.payload.portable.PortableWeatherPayload;
import dev.jstech.computers.weather.NetworkForecasts;
import dev.jstech.computers.weather.WeatherDays;
import dev.jstech.core.heat.HeatClimate;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import dev.jstech.core.weather.cycle.Sky;
import dev.jstech.core.weather.cycle.WeatherCycle;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * A portable's Weather app on the server (computers/docs/design/wireless.md): the sky and the air where its player
 * stands, and the days to come as its network's forecast has them, which a supercomputer's weather job sees further
 * into. A device on no network has the sky over it and no forecast, as a phone with no signal.
 */
public final class PortableWeather {

    private static final double KELVIN = 273.15;
    private static final int THOUSAND = 1_000;
    private static final int MOST_BY = 48;

    private PortableWeather() {
    }

    /** Sends {@code player} what the Weather app of the device {@code device} shows. */
    public static void tell(final ServerPlayer player, final ServerLevel level, final UUID device,
                            final PortableState state) {
        // With location off in its settings, it does not know where it is.
        PacketDistributor.sendToPlayer(player, of(level, device, player.blockPosition(),
                state.settings().on(MobileSetting.LOCATION)));
    }

    /** What the Weather app of the device {@code device} at {@code at} shows; no place where it may not say it. */
    public static PortableWeatherPayload of(final ServerLevel level, final UUID device, final BlockPos at,
                                            final boolean located) {
        final PortableLinks.Joined joined = PortableLinks.of(level, device);
        final int celsius = (int) Math.round(HeatClimate.ambient(level, at) - KELVIN);
        final Sky now = Sky.of(level.isRaining(), level.isThundering());
        final Text place = located ? biome(level, at) : Text.EMPTY;
        if (joined == null) {
            return new PortableWeatherPayload(device, place, celsius, now, false, "", level.getDayTime(), 0, List.of());
        }
        final NetworkForecasts.Outlook outlook = NetworkForecasts.outlook(level, joined.network(), false);
        final List<WeatherDays.Spell> spells = new ArrayList<>();
        for (final WeatherCycle.Span span : outlook.forecast().spans()) {
            spells.add(new WeatherDays.Spell(span.from(), span.to(), span.sky(),
                    (int) Math.round(span.sure() * THOUSAND)));
        }
        return new PortableWeatherPayload(device, place, celsius, now, true, TextBounds.clip(outlook.by(), MOST_BY),
                level.getDayTime(), outlook.forecast().reach(), spells);
    }

    /* The name of the biome {@code at} is in, as the game says it. */
    private static Text biome(final ServerLevel level, final BlockPos at) {
        return level.getBiome(at).unwrapKey().map(ResourceKey::location)
                .map(id -> GameText.of(Component.translatable(id.toLanguageKey("biome")))).orElse(Text.EMPTY);
    }
}
