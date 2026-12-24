/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.eventlog.NetworkEvents;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.persistence.NetworkRegistry;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * Two networks of one name, which a world from before a name was one network's alone may have: as a name is also the
 * network's domain, all but one of them take a number after it as the server starts, and the log of each says so.
 */
@TextHolder
public final class SharedNames {

    public static final TextKey RENAMED = TextKey.of("jsc.event_log.network_renamed",
            "Another network has this one's name too: it is called %s now");

    private SharedNames() {
    }

    /** Hears the server start, once, from the mod's constructor. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(ServerStartedEvent.class, event -> tellApart(event.getServer()));
    }

    /** Gives each network of {@code server} a name of its own, and writes it into the log of each renamed. */
    public static void tellApart(final MinecraftServer server) {
        NetworkNames.tellApart(server).forEach((network, name) -> {
            for (final ServerLevel level : server.getAllLevels()) {
                if (NetworkRegistry.networkState(level, network) != null) {
                    NetworkEvents.record(level, network, EventLevel.WARN, null, "", RENAMED.with(name));
                }
            }
        });
    }
}
