/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.network;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.block.MonitorBlock;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.internet.NetworkDns;
import dev.jstech.computers.menu.DesktopMenu;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.remote.RemoteConnect;
import dev.jstech.computers.remote.RemoteLocks;
import dev.jstech.computers.remote.RemoteSessions;
import dev.jstech.computers.remote.TeamPeeker;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Whether a remote session under way may go on (computers/docs/design/programs.md). What let it in when it connected
 * can change while it lasts: the far computer's owner stops allowing it or takes its player off the list, the computer
 * goes down, or the cable between the two is cut. The session then ends, and its player is told.
 *
 * <p>Used on the server's thread only.
 */
public final class RemoteSessionWatch {

    /* When each player's session was last looked at, with that session, so a new one is looked at anew. */
    private static final Map<UUID, Looked> LOOKED = new HashMap<>();
    /* How long a look holds, in ticks: the far computer's settings are a file on its disk, not read for each click. */
    private static final long LOOK_EVERY = 100L;
    /* The program whose host side lets PC Elsewhere's sessions in. */
    private static final String PC_ELSEWHERE = JsComputers.MODID + ":pc_elsewhere";

    private RemoteSessionWatch() {
    }

    /**
     * Whether {@code player}'s session still stands, looked at again once every few seconds while it is used. One that
     * no longer does is ended here.
     */
    public static boolean goesOn(final Player player) {
        final RemoteSessions.Session session = RemoteSessions.of(player.getUUID()).orElse(null);
        if (session == null) {
            return false;
        }
        if (!(player.level() instanceof ServerLevel level)) {
            return true;
        }
        final long now = level.getGameTime();
        final Looked last = LOOKED.get(player.getUUID());
        if (last != null && last.session() == session && now >= last.at() && now - last.at() < LOOK_EVERY) {
            return true;
        }
        if (!allowed(level, session)) {
            end(level, session);
            return false;
        }
        LOOKED.put(player.getUUID(), new Looked(session, now));
        return true;
    }

    /** Ends at once every session the computer at {@code far} no longer allows, its owner having just said who may. */
    public static void accessChanged(final ServerLevel level, final IHostAddress far) {
        for (final RemoteSessions.Session session : RemoteSessions.on(far)) {
            if (!allowed(level, session)) {
                end(level, session);
            }
        }
    }

    /* Whether the far computer runs, still lets that player in that way, and is still reached from the near one. */
    private static boolean allowed(final ServerLevel level, final RemoteSessions.Session session) {
        if (!(Hosts.loaded(level, session.far()) instanceof IOsHost far) || !far.isRunning()) {
            return false;
        }
        final ComputerConsoleState console = far.console();
        if (console == null) {
            return false;
        }
        final boolean letIn = switch (session.protocol()) {
            case TEAMPEEKER -> far.block() instanceof AbstractComputerBlockEntity machine
                    && TeamPeeker.installedOn(machine);
            case PC_ELSEWHERE -> console.settings().remoteAllowed() && console.isInstalled(PC_ELSEWHERE);
            case RDP, VNC -> console.settings().remoteAllowed()
                    && RemoteConnect.accessTo(level, far).admits(session.playerName(), session.protocol());
        };
        return letIn && reached(level, session, far);
    }

    /* Whether the two computers are on one network still, or on two that a federation joins; glasses are on neither. */
    private static boolean reached(final ServerLevel level, final RemoteSessions.Session session, final IOsHost far) {
        if (session.fromGlasses()) {
            return true;
        }
        final NetworkUuid here = Hosts.loaded(level, session.via()) instanceof IOsHost near ? near.networkUuid() : null;
        final NetworkUuid there = far.networkUuid();
        return here != null && there != null
                && (here.equals(there) || NetworkDns.reached(level, here).contains(there));
    }

    /* Ends the session: its player is told and, over the whole screen, brought back to the computer they are at. */
    private static void end(final ServerLevel level, final RemoteSessions.Session session) {
        LOOKED.remove(session.player());
        RemoteSessions.end(session.player());
        final ServerPlayer player = level.getServer().getPlayerList().getPlayer(session.player());
        if (player != null) {
            PacketDistributor.sendToPlayer(player, new RemotePayload.Ended(session.far()));
            if (!session.windowed() && player.containerMenu instanceof DesktopMenu menu) {
                if (session.fromGlasses()) {
                    player.closeContainer();
                } else {
                    MonitorBlock.openBootTarget(player, player.serverLevel(), menu.screenAddress(), session.via());
                }
            }
        }
        RemoteLocks.tellWatchers(level, session.far());
    }

    /** A session looked at, and when. */
    private record Looked(RemoteSessions.Session session, long at) {
    }
}
