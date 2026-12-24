/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.remote;

import dev.jstech.computers.blockentity.IServerHost;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.menu.IMonitorMenu;
import dev.jstech.computers.operation.payload.network.RemotePayload;
import dev.jstech.computers.os.IOsHost;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The remote sessions on now (computers/docs/design/programs.md): each player's, the far computer they reach, the
 * computer they reach it from, how and since when. A session is what lets a player act on a computer whose screen is
 * not in front of them; it ends when they disconnect or leave the world.
 */
public final class RemoteSessions {

    /* How often the racks sessions reach are asked which of their servers they show, in ticks. */
    private static final int LOOK_AT_RACKS_EVERY = 20;
    /* The row of a computer that is no rack's server. */
    private static final int NO_ROW = -1;
    private static final Map<UUID, Session> SESSIONS = new ConcurrentHashMap<>();
    /* The sessions over the whole screen whose player had no screen of the far computer up at the last look. */
    private static final Map<UUID, Session> CLOSED = new HashMap<>();

    private RemoteSessions() {
    }

    /** Hands the game's bus what this answers, once, from the mod's constructor. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerLoggedOutEvent.class, event -> {
            final Session gone = SESSIONS.remove(event.getEntity().getUUID());
            // Whoever is at the far monitor sees it come free.
            if (gone != null && event.getEntity().level() instanceof ServerLevel level) {
                RemoteLocks.tellWatchers(level, gone.far());
            }
        });
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, event -> {
            if (event.getServer().getTickCount() % LOOK_AT_RACKS_EVERY == 0 && !SESSIONS.isEmpty()) {
                RemoteLocks.watchChannels(event.getServer());
                endClosed(event.getServer());
            }
        });
        NeoForge.EVENT_BUS.addListener(ServerStoppingEvent.class, event -> {
            SESSIONS.clear();
            CLOSED.clear();
        });
    }

    /** Starts {@code session}, ending any other its player had and answering it, so the monitor it locked is freed. */
    public static Optional<Session> start(final Session session) {
        return Optional.ofNullable(SESSIONS.put(session.player(), session));
    }

    /** Ends {@code player}'s session, if they have one. */
    public static void end(final UUID player) {
        SESSIONS.remove(player);
    }

    /** {@code player}'s session, if they have one. */
    public static Optional<Session> of(final UUID player) {
        return Optional.ofNullable(SESSIONS.get(player));
    }

    /** Whether {@code player} reaches the computer at {@code far} through a session. */
    public static boolean allows(final Player player, final IHostAddress far) {
        final Session session = SESSIONS.get(player.getUUID());
        return session != null && session.far().equals(far);
    }

    /**
     * The computers whose disks the computer at {@code machine} sees as shares: the near computer of a session to it
     * with drives on, and the far computer of a File transfer from it.
     */
    public static List<IHostAddress> disksSeenBy(final IHostAddress machine) {
        final List<IHostAddress> out = new ArrayList<>();
        for (final Session session : SESSIONS.values()) {
            if (session.drives() && session.far().equals(machine) && !out.contains(session.via())) {
                out.add(session.via());
            }
            if (session.transfer() && session.via().equals(machine) && !out.contains(session.far())) {
                out.add(session.far());
            }
        }
        return out;
    }

    /** The sessions reaching a server of a rack, which is one of the several at its address. */
    static List<Session> onRacks() {
        final List<Session> out = new ArrayList<>();
        for (final Session session : SESSIONS.values()) {
            if (session.slot() >= 0) {
                out.add(session);
            }
        }
        return out;
    }

    /** The sessions reaching the computer at {@code far}, for its monitor to say who is on it. */
    public static List<Session> on(final IHostAddress far) {
        final List<Session> out = new ArrayList<>();
        for (final Session session : SESSIONS.values()) {
            if (session.far().equals(far)) {
                out.add(session);
            }
        }
        return out;
    }

    /**
     * The sessions {@code machine} shows its screen to, each some work of its processor: a server in a rack counts its
     * own and none of the rack's others, and a File transfer reads the disk and shows no screen.
     */
    public static List<Session> watching(final IOsHost machine) {
        if (SESSIONS.isEmpty() || machine.block() == null) {
            return List.of();
        }
        final int row = machine.asItself(() -> machine.block() instanceof IServerHost rack ? rack.soleComputerSlot()
                : NO_ROW);
        final List<Session> out = new ArrayList<>();
        for (final Session session : on(machine.hostAddress())) {
            if (!session.transfer() && session.slot() == row) {
                out.add(session);
            }
        }
        return out;
    }

    /**
     * Whether {@code player}, at the desktop of {@code shown}, reaches {@code host} through a session in a window: the
     * far desktop drawn in a window of the near one, whose screen is the one the player holds.
     */
    public static boolean windowedOn(final Player player, final IHostAddress shown, final IHostAddress host) {
        final Session session = SESSIONS.get(player.getUUID());
        return session != null && session.windowed() && session.via().equals(shown) && session.far().equals(host);
    }

    /** Whether {@code player} has the desktop of the computer at {@code far} in a window of another's. */
    public static boolean windowedTo(final Player player, final IHostAddress far) {
        final Session session = SESSIONS.get(player.getUUID());
        return session != null && session.windowed() && session.far().equals(far);
    }

    /** Whether a session locks the monitor of the computer at {@code far}: an RDP one is on. */
    public static Optional<Session> locking(final IHostAddress far) {
        for (final Session session : SESSIONS.values()) {
            if (session.far().equals(far) && session.protocol().locksTheFarMonitor()) {
                return Optional.of(session);
            }
        }
        return Optional.empty();
    }

    /**
     * Ends the sessions over the whole screen whose player closed the far desktop, with Esc or by walking away, as the
     * bar's own button does: left on, one kept the far monitor locked and the near disk open to the far computer. Each
     * is ended at the second look in a row that finds it so, since a screen of the far computer that gives way to
     * another of its own, as it restarts, leaves neither up for a moment. Looked at once a second.
     */
    public static void endClosed(final MinecraftServer server) {
        CLOSED.keySet().retainAll(SESSIONS.keySet());
        for (final Session session : SESSIONS.values()) {
            final ServerPlayer player = server.getPlayerList().getPlayer(session.player());
            // One in a window lasts as its window does, and one of a pair of glasses ends as its desktop closes.
            if (player == null || session.windowed() || session.fromGlasses()
                    || player.containerMenu instanceof IMonitorMenu at && session.far().equals(at.hostAddress())) {
                CLOSED.remove(session.player());
            } else if (CLOSED.put(session.player(), session) == session) {
                CLOSED.remove(session.player());
                SESSIONS.remove(session.player(), session);
                PacketDistributor.sendToPlayer(player, new RemotePayload.Ended(session.far()));
                RemoteLocks.tellWatchers(player.serverLevel(), session.far());
            }
        }
    }

    /**
     * A remote session.
     *
     * @param player     who is on it
     * @param playerName their name, as the far monitor says it
     * @param far        the computer reached
     * @param slot       which server of the rack at {@code far} it reaches, or -1 for a computer that is no rack
     * @param via        the computer it is reached from
     * @param fromGiven  the name the reaching computer's owner gave it, else its hostname
     * @param from       the reaching computer's full name, as the far monitor says it
     * @param protocol   how
     * @param since      the world's time of day it started, which the far monitor's clock reads
     * @param windowed   whether the far desktop is drawn in a window of the near one, else over the whole screen
     * @param drives     whether the near computer's disk is seen on the far one as a share for as long as it lasts
     * @param transfer   whether the far computer's disk is seen on the near one, as TeamPeeker's File transfer sees it
     */
    public record Session(UUID player, String playerName, IHostAddress far, int slot, IHostAddress via,
                          String fromGiven, String from, RemoteProtocol protocol, long since, boolean windowed,
                          boolean drives, boolean transfer) {

        /** Whether it is from a pair of augmented reality glasses, which no computer is behind. */
        public boolean fromGlasses() {
            return via.equals(far);
        }
    }
}
