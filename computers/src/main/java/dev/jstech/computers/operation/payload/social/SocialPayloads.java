/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.social;

import dev.jstech.computers.blockentity.IServerHost;
import dev.jstech.computers.client.os.MessengerLink;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.messenger.MessengerSessions;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.MessengerAct;
import dev.jstech.computers.operation.payload.MessengerActionPayload;
import dev.jstech.computers.operation.payload.MessengerDeskPayload;
import dev.jstech.computers.operation.payload.MessengerFoundPayload;
import dev.jstech.computers.operation.payload.MessengerPicturePayload;
import dev.jstech.computers.operation.payload.MessengerStatePayload;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.jetbrains.annotations.Nullable;

import static dev.jstech.computers.operation.payload.terminal.TerminalHosts.niHost;

/**
 * The payloads behind the two programs where the other end is another player: the Messenger and the source repository.
 *
 * <p>Both services run on a server mounted in a rack, and both are reached through whichever computer the player
 * happens to be sitting at. The service belongs to that machine: somebody mounted it, installed the software and
 * switched it on, and pulling the server takes the accounts, the conversations and the source with it. What the network
 * gives is only the way to reach it from anywhere on it.
 */
public final class SocialPayloads {

    private SocialPayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, MessengerActionPayload.TYPE, MessengerActionPayload.STREAM_CODEC,
                ComputerAccess.machine(MessengerActionPayload::hostPos), SocialPayloads::handleMessenger);
        // A computer's windows or a telephone's app have it open: whichever they are, the link between them takes it.
        registrar.playToClient(MessengerStatePayload.TYPE, MessengerStatePayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> MessengerLink.accept(payload)));
        registrar.playToClient(MessengerFoundPayload.TYPE, MessengerFoundPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> MessengerLink.accept(payload)));
        registrar.playToClient(MessengerPicturePayload.TYPE, MessengerPicturePayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> MessengerLink.accept(payload)));
        registrar.playToClient(MessengerDeskPayload.TYPE, MessengerDeskPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> MessengerLink.accept(payload)));
        KnotPayloads.register(registrar);
    }

    private static void handleMessenger(final MessengerActionPayload payload, final ServerPlayer player,
                                        final ServerLevel level) {
        final MessengerAct act = MessengerAct.byId(payload.act());
        if (act != null) {
            MessengerActions.act(callerAt(player, level, payload.hostPos(), payload.monitorPos()), act, payload.room(),
                    payload.words());
        }
    }

    /* The player at that computer: the one a block or a notebook is, or the server a rack's screen acts on. */
    private static MessengerCaller callerAt(final ServerPlayer player, final ServerLevel level,
                                            final IHostAddress hostPos, final IHostAddress monitorPos) {
        final IComputerTerminalHost terminal = niHost(player, level, hostPos, monitorPos);
        final MessengerPlace place = terminal == null ? null : MessengerPlace.on(level, terminal.networkUuid());
        final Object found = Hosts.at(level, hostPos);
        final IServerHost holder = found instanceof IServerHost server && server.shownRow() >= 0 ? server : null;
        final String machine = holder == null
                ? hostPos.asText() : holder.getBlockPos().asLong() + ":" + holder.shownRow();
        final MessengerSessions.Seat seat = new MessengerSessions.Seat(player.getUUID(), machine);
        return new MessengerCaller(player, level, place, seat, terminal == null ? "" : terminal.hostname(),
                computerOf(found, holder), null, place != null && MessengerActions.atServer(place, seat));
    }

    @Nullable
    private static IOsHost computerOf(@Nullable final Object found, @Nullable final IServerHost holder) {
        if (holder != null) {
            return holder.unitHost(holder.shownRow());
        }
        return found instanceof IOsHost computer ? computer : null;
    }
}
