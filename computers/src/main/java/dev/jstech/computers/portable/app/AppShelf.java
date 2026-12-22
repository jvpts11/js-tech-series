/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable.app;

import dev.jstech.computers.mirror.MirrorDisk;
import dev.jstech.computers.mirror.MirrorRepository;
import dev.jstech.computers.mirror.MirrorServers;
import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.computers.portable.PortableDevices;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

/**
 * The apps made by players a portable's store lists (computers/docs/design/wireless.md): the packages for its family
 * in the players' repositories of its network's Mirror Servers, read again after a few seconds, so many devices at
 * their stores read the Mirrors once.
 */
public final class AppShelf {

    private static final Map<Shelf, Read> READ = new HashMap<>();
    /* How long what was read is good for, in ticks, and the most apps a store lists. */
    private static final long FRESH = 100L;
    private static final int MOST_LISTED = 64;

    private AppShelf() {
    }

    /** Forgets what was read when the server stops, once, from the mod's constructor. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, event -> READ.clear());
    }

    /** The cards of every app for {@code family} on {@code network}'s Mirrors, in the order its makers put them. */
    public static List<AppCard> cards(final ServerLevel level, final NetworkUuid network, final MobileFamily family) {
        return List.copyOf(read(level, network, family).values());
    }

    /** The app that goes by {@code id} on {@code network}'s Mirrors, or none. */
    public static Optional<AppPackage> find(final ServerLevel level, final NetworkUuid network, final String id) {
        for (final MirrorServers.Served served : MirrorServers.on(level, network)) {
            final Optional<AppPackage> found = served.onIt(level, shell -> {
                for (final MirrorRepository player : MirrorDisk.players(shell)) {
                    if (MirrorDisk.held(shell, player).containsKey(id)) {
                        return AppPackage.read(MirrorDisk.readPackage(shell, player, id))
                                .map(app -> app.madeBy(player.name()));
                    }
                }
                return Optional.empty();
            });
            if (found.isPresent()) {
                return found;
            }
        }
        return Optional.empty();
    }

    private static Map<String, AppCard> read(final ServerLevel level, final NetworkUuid network,
                                             final MobileFamily family) {
        final long now = level.getGameTime();
        READ.values().removeIf(one -> now - one.at() > FRESH || now < one.at());
        return READ.computeIfAbsent(new Shelf(network, family), any -> new Read(now, list(level, network, family)))
                .cards();
    }

    private static Map<String, AppCard> list(final ServerLevel level, final NetworkUuid network,
                                             final MobileFamily family) {
        final Map<String, AppCard> out = new LinkedHashMap<>();
        final Map<String, Integer> installs = PortableDevices.get(level.getServer()).installsOfOwn();
        final String mark = "-" + family.packageExtension();
        for (final MirrorServers.Served served : MirrorServers.on(level, network)) {
            served.onIt(level, shell -> {
                for (final MirrorRepository player : MirrorDisk.players(shell)) {
                    for (final String name : new ArrayList<>(MirrorDisk.held(shell, player).keySet())) {
                        if (!name.endsWith(mark) || out.containsKey(name) || out.size() >= MOST_LISTED) {
                            continue;
                        }
                        final String text = MirrorDisk.readPackage(shell, player, name);
                        AppPackage.read(text).ifPresent(app -> out.put(name, AppCard.of(app.madeBy(player.name()),
                                text.length(), installs.getOrDefault(app.id(), 0))));
                    }
                }
                return out;
            });
        }
        return out;
    }

    /* The shelf of one family on one network, and what was on it when it was read. */
    private record Shelf(NetworkUuid network, MobileFamily family) {
    }

    private record Read(long at, Map<String, AppCard> cards) {
    }
}
