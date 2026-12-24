/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.remote;

import dev.jstech.computers.block.MonitorBlock;
import dev.jstech.computers.blockentity.AbstractServerHostBlockEntity;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.menu.DesktopMenu;
import dev.jstech.computers.operation.payload.network.RemotePayload;
import java.util.Optional;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The far monitor while an RDP session is on its computer (computers/docs/design/programs.md): it shows Frames' lock
 * screen, saying who is on it, from where and since when, and signing in there ends the session, as on a real one.
 * A VNC session locks nothing: both see and use the same screen.
 */
public final class RemoteLocks {

    private RemoteLocks() {
    }

    /** How the monitor of the computer at {@code far} stands: locked by whom, or free. */
    public static RemotePayload.Lock lockOf(final IHostAddress far) {
        final Optional<RemoteSessions.Session> locking = RemoteSessions.locking(far);
        if (locking.isEmpty()) {
            return RemotePayload.Lock.free(far);
        }
        final RemoteSessions.Session session = locking.get();
        return new RemotePayload.Lock(far, true, session.playerName(), session.fromGiven(), session.from(),
                session.since());
    }

    /**
     * Tells every player at the monitor of the computer at {@code far}, besides the one on it remotely, how it stands
     * now: a session that starts locks it before them, one that ends frees it.
     */
    public static void tellWatchers(final ServerLevel level, final IHostAddress far) {
        final RemotePayload.Lock lock = lockOf(far);
        for (final ServerPlayer player : level.players()) {
            if (player.containerMenu instanceof DesktopMenu menu && far.equals(menu.hostAddress())
                    && !RemoteSessions.allows(player, far)) {
                PacketDistributor.sendToPlayer(player, lock);
            }
        }
    }

    /** Tells {@code player}, who opened the desktop or looks at the face of the computer at {@code far}, its lock. */
    public static void tell(final ServerPlayer player, final IHostAddress far) {
        if (!RemoteSessions.allows(player, far)) {
            PacketDistributor.sendToPlayer(player, lockOf(far));
        }
    }

    /**
     * Someone signed in at the locked monitor of the computer at {@code far}: the session on it ends, the one who was
     * on it is told and, over the whole screen, brought back to the computer they connected from.
     */
    public static void signIn(final ServerLevel level, final IHostAddress far) {
        final Optional<RemoteSessions.Session> locking = RemoteSessions.locking(far);
        if (locking.isEmpty()) {
            return;
        }
        cut(level, locking.get());
    }

    /**
     * The rack at {@code far} shows its server {@code slot} now, as its KVM was turned to it or another session brought
     * it up: the sessions to the one it showed before end, since what they show and change would be this one's, whose
     * owner may let nobody in.
     */
    public static void channelMoved(final ServerLevel level, final IHostAddress far, final int slot) {
        for (final RemoteSessions.Session session : RemoteSessions.on(far)) {
            if (session.slot() >= 0 && session.slot() != slot) {
                cut(level, session);
            }
        }
    }

    /** Ends {@code session}: its player is told and, over the whole screen, brought back to where they are. */
    public static void cut(final ServerLevel level, final RemoteSessions.Session session) {
        RemoteSessions.end(session.player());
        final ServerPlayer remote = level.getServer().getPlayerList().getPlayer(session.player());
        if (remote != null) {
            PacketDistributor.sendToPlayer(remote, new RemotePayload.Ended(session.far()));
            if (!session.windowed() && remote.containerMenu instanceof DesktopMenu menu) {
                if (session.fromGlasses()) {
                    // There is no computer behind a pair of glasses to go back to.
                    remote.closeContainer();
                } else {
                    MonitorBlock.openBootTarget(remote, remote.serverLevel(), menu.screenAddress(), session.via());
                }
            }
        }
        tellWatchers(level, session.far());
    }

    /** Ends the sessions to a rack's server whose rack shows another now, however it came to show it. */
    static void watchChannels(final MinecraftServer server) {
        for (final RemoteSessions.Session session : RemoteSessions.onRacks()) {
            final ServerPlayer player = server.getPlayerList().getPlayer(session.player());
            if (player != null && Hosts.loaded(player.serverLevel(), session.far())
                    instanceof AbstractServerHostBlockEntity cabinet && cabinet.activeChannel() != session.slot()) {
                cut(player.serverLevel(), session);
            }
        }
    }
}
