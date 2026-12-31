/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.supercomputer;

import dev.jstech.computers.blockentity.HbwInterfaceBlockEntity;
import dev.jstech.computers.slurry.Slurry;
import dev.jstech.computers.supercomputer.Supercomputers;
import dev.jstech.computers.weather.NetworkForecasts;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.text.Text;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.weather.Forecast;
import dev.jstech.core.weather.cycle.WeatherCycle;
import dev.jstech.core.world.event.WorldEvent;
import dev.jstech.core.world.event.WorldEvents;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * What the computer answers the Weather program: its forecast, worked out by the network's last WEATHER job or by the
 * computer itself, with the supercomputers it may ask; a run asked now; and how the network asks for its runs.
 *
 * <p>Rows: the first
 * {@code made|reach|by|nodes|flops|job|nextRunIn|held|now|dayOffset|on|wanted|auto|every|server|network|named}, the
 * network by its name or, unnamed, by its number; {@code N|sent|words}, what came of the run asked now;
 * {@code S|from|to|sky|sureThousandths} per spell; {@code E|type|startsAt|endsAt|name} per world event (its name as
 * text in JSON); and {@code M|name|readyNodes} per supercomputer.
 */
public final class WeatherAnswers {

    public static final int OUTLOOK = 0;
    public static final int RUN = 1;
    public static final int SETTINGS = 2;
    private static final String CELL = "|";

    private WeatherAnswers() {
    }

    /** The rows answering {@code action}, or null for one this program does not ask. */
    @Nullable
    public static List<String> answer(final ServerLevel level, @Nullable final NetworkUuid network,
                                      final boolean server, final int action, final String arg,
                                      @Nullable final UUID player) {
        final String[] parts = arg.split("\\|", -1);
        final Slurry.Submission sent = network == null || action != RUN ? null : NetworkForecasts.runAsked(level,
                network, parts[0], number(parts, 1, NetworkForecasts.NODES), player);
        if (network != null && action == SETTINGS) {
            NetworkForecasts.settings(level, network, parts[0], number(parts, 1, NetworkForecasts.NODES),
                    parts.length > 2 && "1".equals(parts[2]), number(parts, 3, NetworkForecasts.EVERY_MINUTES));
        }
        if (action != OUTLOOK && action != RUN && action != SETTINGS) {
            return null;
        }
        final NetworkForecasts.Outlook outlook = NetworkForecasts.outlook(level, network, server);
        final Forecast forecast = outlook.forecast();
        final NetworkForecasts.Kept kept = outlook.settings();
        final Optional<String> named = network == null ? Optional.empty()
                : NetworkNames.of(level.getServer(), network);
        final List<String> rows = new ArrayList<>();
        rows.add(String.join(CELL, Long.toString(kept.madeAt()), Integer.toString(forecast.reach()), outlook.by(),
                Integer.toString(outlook.nodes()), Double.toString(outlook.flops()), Integer.toString(outlook.job()),
                Integer.toString(outlook.nextRunIn()), forecast.held() ? "1" : "0", Long.toString(forecast.at()),
                Long.toString(level.getDayTime() - level.getGameTime()), kept.on(), Integer.toString(kept.wanted()),
                kept.auto() ? "1" : "0", Integer.toString(kept.every()), server ? "1" : "0",
                network == null ? "" : named.orElse(ShortId.of(network.value().toString())).replace(CELL, "/"),
                named.isPresent() ? "1" : "0"));
        if (sent != null) {
            rows.add(String.join(CELL, "N", sent.queued() ? "1" : "0", AnswerText.cell(sent.said())));
        }
        for (final WeatherCycle.Span span : forecast.spans()) {
            rows.add(String.join(CELL, "S", Integer.toString(span.from()), Integer.toString(span.to()),
                    span.sky().name(), Integer.toString((int) Math.round(span.sure() * 1000))));
        }
        for (final WorldEvent event : forecast.events()) {
            // The event's name goes as text, so the window names it in its reader's language.
            final Text title = WorldEvents.get(level, event.type()).map(type -> type.title().text())
                    .orElse(Text.literal(event.type().toString()));
            rows.add(String.join(CELL, "E", event.type().toString(), Long.toString(event.startsAt()),
                    Long.toString(event.endsAt()), AnswerText.cell(title)));
        }
        for (final HbwInterfaceBlockEntity hub : Supercomputers.on(level, network)) {
            rows.add(String.join(CELL, "M", Supercomputers.name(level, hub),
                    Integer.toString(Supercomputers.figures(level, hub).readyNodes())));
        }
        return rows;
    }

    private static int number(final String[] parts, final int at, final int fallback) {
        try {
            return at < parts.length ? Integer.parseInt(parts[at].trim()) : fallback;
        } catch (final NumberFormatException e) {
            return fallback;
        }
    }
}
