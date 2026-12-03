/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.create;

import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Where each network's Logistics Uplinks stand, in one level, so a statement or a program finds them without walking
 * the network's cables: each says so every tick, and one that stops (broken, its chunk gone) drops out. Nothing of it
 * is saved.
 */
public final class LogisticsUplinks {

    private static final Map<ServerLevel, LogisticsUplinks> BY_LEVEL = new WeakHashMap<>();
    /* How long an uplink stands without saying so again, in ticks. */
    private static final long STANDS_FOR = 1L;

    private final Map<Long, Said> said = new LinkedHashMap<>();
    private final ServerLevel level;

    private LogisticsUplinks(final ServerLevel level) {
        this.level = level;
    }

    /** The uplinks of {@code level}. */
    public static LogisticsUplinks of(final ServerLevel level) {
        return BY_LEVEL.computeIfAbsent(level, LogisticsUplinks::new);
    }

    /** The uplink at {@code pos} is on {@code network} at {@code now}. */
    public void publish(final long pos, final NetworkUuid network, final long now) {
        said.put(pos, new Said(network, now));
    }

    /** The uplinks on {@code network} now, in the order they first said so. */
    public List<LogisticsUplinkBlockEntity> on(final NetworkUuid network) {
        final long now = level.getGameTime();
        said.values().removeIf(entry -> entry.at() < now - STANDS_FOR);
        final List<LogisticsUplinkBlockEntity> found = new ArrayList<>();
        for (final Map.Entry<Long, Said> entry : said.entrySet()) {
            if (entry.getValue().network().equals(network) && Loaded.blockEntity(level, BlockPos.of(entry.getKey()))
                    instanceof LogisticsUplinkBlockEntity uplink) {
                found.add(uplink);
            }
        }
        return found;
    }

    /** The uplink on {@code network} that answers to {@code name}, whatever the case of its letters, or null. */
    public @Nullable LogisticsUplinkBlockEntity named(final NetworkUuid network, final String name) {
        for (final LogisticsUplinkBlockEntity uplink : on(network)) {
            if (uplink.answersTo().equalsIgnoreCase(name)) {
                return uplink;
            }
        }
        return null;
    }

    private record Said(NetworkUuid network, long at) {
    }
}
