/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.remote;

import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.operation.payload.network.RemotePayload;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * TeamPeeker's free licence at work (computers/docs/design/programs.md): a session from a computer without a licence
 * runs for some minutes, then TeamPeeker suspects commercial use, says so, and ends the session a few seconds later, as
 * the real one does. A licensed computer's sessions run as long as they last.
 */
public final class TeamPeekerNags {

    /* The free sessions running, by their player: when each started, and when it was warned, if it was. */
    private static final Map<UUID, Watch> WATCHED = new ConcurrentHashMap<>();

    private TeamPeekerNags() {
    }

    /** Hands the game's bus what this answers, once, from the mod's constructor. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, event -> tick(event.getServer()));
        NeoForge.EVENT_BUS.addListener(ServerStoppingEvent.class, event -> {
            WATCHED.clear();
            TeamPeeker.forgetAll();
        });
    }

    /** {@code player}'s TeamPeeker session started at {@code gameTime}; a free one is watched. */
    public static void started(final ServerPlayer player, final long gameTime, final boolean free) {
        if (free) {
            WATCHED.put(player.getUUID(), new Watch(gameTime, -1L));
        } else {
            WATCHED.remove(player.getUUID());
        }
    }

    private static void tick(final MinecraftServer server) {
        if (WATCHED.isEmpty()) {
            return;
        }
        final long now = server.overworld().getGameTime();
        for (final Map.Entry<UUID, Watch> entry : Map.copyOf(WATCHED).entrySet()) {
            final Optional<RemoteSessions.Session> session = RemoteSessions.of(entry.getKey())
                    .filter(on -> on.protocol() == RemoteProtocol.TEAMPEEKER);
            final ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            if (session.isEmpty() || player == null) {
                WATCHED.remove(entry.getKey());
                continue;
            }
            final Watch watch = entry.getValue();
            if (watch.warnedAt() < 0 && now - watch.startedAt() >= TeamPeeker.NAG_TICKS) {
                final ServerLevel level = player.serverLevel();
                final boolean farIsServer =
                        !(Hosts.at(level, session.get().far()) instanceof PersonalComputerBlockEntity);
                PacketDistributor.sendToPlayer(player, new RemotePayload.Nag(session.get().far(),
                        session.get().via(), TeamPeeker.NAG_SECONDS, farIsServer));
                WATCHED.put(entry.getKey(), new Watch(watch.startedAt(), now));
            } else if (watch.warnedAt() >= 0 && now - watch.warnedAt() >= TeamPeeker.NAG_SECONDS * 20L) {
                WATCHED.remove(entry.getKey());
                RemoteSessions.end(entry.getKey());
                PacketDistributor.sendToPlayer(player, new RemotePayload.Ended(session.get().far()));
                RemoteLocks.tellWatchers(player.serverLevel(), session.get().far());
            }
        }
    }

    /** A free session watched: when it started, and when it was warned, negative before it was. */
    private record Watch(long startedAt, long warnedAt) {
    }
}
