/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.config.ComputersServerConfig;
import dev.jstech.computers.hardware.ThermalState;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.operation.SwitchedOff;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.operation.payload.network.NetworkLookup;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.Comparator;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ServerLevelData;
import org.jetbrains.annotations.Nullable;

/** Gathers what a desk's widgets show: the network's machines, its running craft, its heat and the weather. */
public final class DeskGlances {

    private DeskGlances() {
    }

    /** What the desk of the machine at {@code host}, on the network {@code net} or on none, is told. */
    public static DeskGlancePayload of(final ServerLevel level, final IHostAddress host,
                                       @Nullable final NetworkUuid net) {
        final MainframeBlockEntity core = net == null ? null : NetworkLookup.resolveMainframe(level, net);
        return new DeskGlancePayload(host, false, core == null ? DeskGlancePayload.Network.NONE
                : network(level, net, core), core == null ? Optional.empty() : craft(level, core),
                core == null ? Optional.empty() : hottest(level, net),
                // A notebook is wherever it is carried, which the world's own start stands for.
                sky(level, host.blockPos() == null ? level.getSharedSpawnPos() : host.blockPos()));
    }

    private static DeskGlancePayload.Network network(final ServerLevel level, final NetworkUuid net,
                                                     final MainframeBlockEntity core) {
        int up = 0;
        int total = 0;
        String down = "";
        for (final NetworkHosts.Host host : HostIndex.hostsOf(level, net)) {
            if (host.guest() != null) {
                continue;
            }
            total++;
            if (host.running()) {
                up++;
            } else if (down.isEmpty()) {
                down = nameOf(host);
            }
        }
        for (final SwitchedOff.Seen off : core.switchedOff().all()) {
            total++;
            if (down.isEmpty()) {
                down = off.description().isBlank() ? off.hostname() : off.description();
            }
        }
        return new DeskGlancePayload.Network(NetworkLookup.networkLabel(level, net), up, total, down);
    }

    /* The craft with the most left to make; when it should be done is told by the pace it has gone at. */
    private static Optional<DeskGlancePayload.Craft> craft(final ServerLevel level, final MainframeBlockEntity core) {
        return core.activeOperationRecords().stream()
                .filter(record -> record.type() == OperationRecord.TYPE_CRAFT && record.requested() > 0)
                .max(Comparator.comparingLong(record -> record.requested() - record.moved()))
                .map(record -> {
                    final long left = record.requested() - record.moved();
                    final long doneAt = record.moved() <= 0 ? DeskGlancePayload.UNKNOWN
                            : level.getDayTime() + record.ranTicks() * left / record.moved();
                    return new DeskGlancePayload.Craft(record.key(), record.moved(), record.requested(), doneAt);
                });
    }

    private static Optional<DeskGlancePayload.Heat> hottest(final ServerLevel level, final NetworkUuid net) {
        DeskGlancePayload.Heat most = null;
        for (final NetworkHosts.Host host : HostIndex.hostsOf(level, net)) {
            if (host.guest() != null || !host.running() || host.machineHost().isEmpty()) {
                continue;
            }
            final ThermalState heat = host.machineHost().get().thermal();
            if (heat.known() && (most == null || heat.celsius() > most.celsius())) {
                most = new DeskGlancePayload.Heat(nameOf(host), heat.celsius());
            }
        }
        return Optional.ofNullable(most);
    }

    private static DeskGlancePayload.Sky sky(final ServerLevel level, final BlockPos where) {
        final byte kind = level.isThundering() ? DeskGlancePayload.Sky.STORM
                : level.isRaining() ? DeskGlancePayload.Sky.RAIN : DeskGlancePayload.Sky.IS_CLEAR;
        final int celsius = (int) Math.round(ComputersServerConfig.ambient(
                level.getBiome(where).value().getBaseTemperature(), level.dimension() == Level.NETHER));
        if (!level.getGameRules().getBoolean(GameRules.RULE_WEATHER_CYCLE)) {
            return new DeskGlancePayload.Sky(kind, DeskGlancePayload.UNKNOWN, celsius);
        }
        final ServerLevelData weather = level.getServer().getWorldData().overworldData();
        // The rain starts and ends when its own time runs out, once a clear spell somebody asked for has passed.
        final long left = weather.getClearWeatherTime() + (long) weather.getRainTime();
        return new DeskGlancePayload.Sky(kind, left <= 0 ? DeskGlancePayload.UNKNOWN : level.getDayTime() + left,
                celsius);
    }

    private static String nameOf(final NetworkHosts.Host host) {
        return host.description().isBlank() ? host.hostname() : host.description();
    }
}
