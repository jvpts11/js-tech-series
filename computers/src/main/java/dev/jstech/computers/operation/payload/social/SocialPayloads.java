/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.social;

import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.blockentity.ServerServices;
import dev.jstech.computers.client.os.MessengerApp;
import dev.jstech.computers.client.os.MessengerKeptDialog;
import dev.jstech.computers.client.portable.PortableApps;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.MessengerActionPayload;
import dev.jstech.computers.operation.payload.MessengerKeptPayload;
import dev.jstech.computers.operation.payload.MessengerStatePayload;
import dev.jstech.computers.portable.PortableMessenger;
import dev.jstech.computers.program.MessengerLog;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.text.TextBounds;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

import static dev.jstech.computers.operation.payload.terminal.TerminalHosts.niHost;

/**
 * The payloads behind the two programs where the other end is another player: the messenger and the
 * source repository.
 *
 * <p>Both services run on a server mounted in a rack, and both are reached through whichever computer the
 * player happens to be sitting at. The service belongs to that machine: somebody mounted it, installed the
 * software and switched it on, and pulling the server takes the conversations and the source with it. What
 * the network gives is only the way to reach it from anywhere on the network.
 */
public final class SocialPayloads {

    private SocialPayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, MessengerActionPayload.TYPE, MessengerActionPayload.STREAM_CODEC,
                ComputerAccess.machine(MessengerActionPayload::hostPos), SocialPayloads::handleMessenger);
        registrar.playToClient(MessengerStatePayload.TYPE, MessengerStatePayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(SocialPayloads::handleMessengerState));
        registrar.playToClient(MessengerKeptPayload.TYPE, MessengerKeptPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(SocialPayloads::handleMessengerKept));
        KnotPayloads.register(registrar);
    }

    /* The messenger */

    private static void handleMessenger(final MessengerActionPayload payload, final ServerPlayer player,
                                        final ServerLevel level) {
        final ServerServices.Host host = serviceFor(player, level, payload.hostPos(), payload.monitorPos(),
                Programs.MESSENGER_SERVICE);
        // The window is at the service's own server when the machine it is on is that very unit of that rack.
        final boolean atServer = host != null && host.holder().shownRow() == host.slot()
                && IHostAddress.of(host.holder().getBlockPos()).equals(payload.hostPos());
        if (payload.action() >= MessengerActionPayload.KEPT) {
            if (atServer) {
                keep(player, level, host, payload.action(), payload.room());
            }
            return;
        }
        talk(player, level, host, payload.action(), payload.room(), payload.text(), atServer, false);
    }

    /*
     * The kept conversations, at the service's own server: listed, one deleted or all of them. Whoever is at that
     * server may, there being no accounts yet to keep it to an administrator; the deletion reaches every Messenger
     * through the same path as anything said.
     */
    private static void keep(final ServerPlayer player, final ServerLevel level, final ServerServices.Host host,
                             final int action, final String room) {
        final KeptConversations kept = KeptConversations.at(level, host);
        if (kept == null) {
            // The service went from under the list: it is told there is nothing kept, rather than left waiting.
            PacketDistributor.sendToPlayer(player, new MessengerKeptPayload(List.of(), 0L));
            return;
        }
        if (action == MessengerActionPayload.DELETE) {
            kept.delete(room);
        } else if (action == MessengerActionPayload.DELETE_ALL) {
            kept.deleteAll();
        }
        final List<MessengerKeptPayload.Kept> rows = new ArrayList<>();
        for (final MessengerLog.Conversation conversation : kept.list()) {
            if (rows.size() == MessengerKeptPayload.MOST) {
                break;
            }
            rows.add(new MessengerKeptPayload.Kept(
                    TextBounds.clip(conversation.room(), MessengerKeptPayload.MOST_LETTERS),
                    TextBounds.clip(String.join(", ", conversation.names()), MessengerKeptPayload.MOST_LETTERS),
                    conversation.lines(), conversation.bytes(), kept.clockAt(conversation.lastAt())));
        }
        PacketDistributor.sendToPlayer(player, new MessengerKeptPayload(rows, kept.status().bytes()));
    }

    /**
     * What {@code player} did in the Messenger that {@code host} runs, or that none does: looked at {@code room},
     * said {@code text} in it, nudged it or left; one of {@link MessengerActionPayload}'s actions. A computer's window
     * and a portable's app speak to the service alike.
     */
    public static void talk(final ServerPlayer player, final ServerLevel level,
                            @Nullable final ServerServices.Host host, final int action, final String asked,
                            final String text) {
        talk(player, level, host, action, asked, text, false, true);
    }

    /*
     * The same, {@code atServer} whether the window is at the service's own server; a portable is at none, and keeps
     * what a computer window of the same player said of it, so a pocket Messenger does not take the Kept button away.
     */
    private static void talk(final ServerPlayer player, final ServerLevel level,
                             @Nullable final ServerServices.Host host, final int action, final String asked,
                             final String text, final boolean atServer, final boolean portable) {
        final MessengerLog log = host == null ? null : host.holder().messengerAt(host.slot());
        if (log == null) {
            /*
             * No server on this network is running it, or the one that was has stopped. The window is told so
             * rather than left waiting, and it puts its own compose box beyond use: a message typed into a service
             * that does not exist has nowhere at all to go, and letting it look sent would be the worst of the
             * answers.
             */
            PacketDistributor.sendToPlayer(player, new MessengerStatePayload(
                    new MessengerStatePayload.Service(false, "", 0L, 0, false),
                    List.of(), List.of(MessengerLog.LOBBY), MessengerLog.LOBBY, List.of()));
            return;
        }
        final String who = player.getGameProfile().getName();
        // A private room asked for by somebody who is not one of its two is the lobby for them.
        final String named = asked.isBlank() ? MessengerLog.LOBBY : asked;
        final String room = MessengerLog.mayEnter(named, who) ? named : MessengerLog.LOBBY;
        final long now = level.getGameTime();
        // Anybody who has gone quiet is let go of first, so the weight below is of who is really there.
        log.forgetIdle(now);
        if (action == MessengerActionPayload.LEAVE) {
            log.disconnect(who);
            return; // nothing to draw for a window that is closing
        }
        log.connect(who, room, now, portable ? log.atServer(who) : atServer);
        final MessengerLog.Message said = switch (action) {
            case MessengerActionPayload.SAY -> log.say(room, who, text, now, false);
            case MessengerActionPayload.NUDGE -> log.say(room, who, "", now, true);
            default -> null;
        };
        /*
         * Somebody speaking is told to everybody, because a conversation nobody else sees arrive is not a
         * conversation. Somebody merely looking is answered alone: every window asks every couple of
         * seconds, and telling all of them each time would be a packet for every pair of people watching.
         */
        if (said != null) {
            host.changed(); // what was said rides on the Server item, so it is written down at once
            tellEveryone(level, host, log);
            // Whoever is not in that room hears of it on their telephone.
            PortableMessenger.said(level, host.machine().networkUuid(), log, said);
            if (action == MessengerActionPayload.SAY) {
                JscEvents.award(player, JscEvents.MESSAGE_SENT);
            }
        } else {
            PacketDistributor.sendToPlayer(player, stateOf(host, room, log, who));
        }
    }

    /**
     * Sends the state to every player on the server who has this network's messenger open.
     *
     * <p>Each of them is sent the room they are actually looking at, not the room that was just spoken in.
     * Sending everybody the same room moved their window into a conversation they had not opened, so one
     * person saying something in the lobby pulled everybody else out of whatever they were reading.
     *
     * <p>Somebody who has left the game is dropped here rather than being left counted for ever. The
     * window says goodbye when it closes, but a client that crashed or a player who logged out never got
     * to, and the service's memory cost would climb with people who are not there any more.
     */
    static void tellEveryone(final ServerLevel level, final ServerServices.Host host, final MessengerLog log) {
        for (final String who : log.connected()) {
            final ServerPlayer other = level.getServer().getPlayerList().getPlayerByName(who);
            if (other == null) {
                log.disconnect(who);
            } else {
                PacketDistributor.sendToPlayer(other, stateOf(host, log.roomOf(who), log, who));
            }
        }
    }

    private static MessengerStatePayload stateOf(final ServerServices.Host host, final String room,
                                                 final MessengerLog log, final String viewer) {
        final List<MessengerStatePayload.Line> lines = new ArrayList<>();
        final List<String> connected = log.connected();
        for (final MessengerLog.Message message : log.room(room, MessengerStatePayload.MAX_LINES)) {
            lines.add(new MessengerStatePayload.Line(message.from(), message.text(), message.nudge(),
                    connected.contains(message.from())));
        }
        final List<String> rooms = log.roomsFor(viewer);
        return new MessengerStatePayload(
                new MessengerStatePayload.Service(true,
                        TextBounds.clip(host.name(), MessengerStatePayload.Service.MAX_HOST),
                        log.historyBytes(), log.ramMb(), log.atServer(viewer),
                        TextBounds.clip(networkName(host), MessengerStatePayload.Service.MAX_HOST)),
                names(connected), names(rooms), TextBounds.clip(room, MessengerStatePayload.MAX_NAME_LETTERS), lines);
    }

    /* The network the service runs on, by the name it was given, or by its short id while it has none. */
    private static String networkName(final ServerServices.Host host) {
        final NetworkUuid network = host.holder().networkUuid();
        if (network == null || !(host.holder().getLevel() instanceof ServerLevel level)) {
            return "";
        }
        return NetworkNames.of(level.getServer(), network).orElse(ShortId.of(network.asString()));
    }

    /** As many names as the packet lists, each as long as it carries one. */
    private static List<String> names(final List<String> values) {
        final List<String> out = new ArrayList<>(Math.min(values.size(), MessengerStatePayload.MAX_NAMES));
        for (final String value : values) {
            if (out.size() >= MessengerStatePayload.MAX_NAMES) {
                break;
            }
            out.add(TextBounds.clip(value, MessengerStatePayload.MAX_NAME_LETTERS));
        }
        return out;
    }

    private static void handleMessengerState(final MessengerStatePayload payload, final Player player) {
        // A computer's window or a portable's app has it open: whichever it is shows it.
        MessengerApp.accept(payload);
        PortableApps.take(payload);
    }

    private static void handleMessengerKept(final MessengerKeptPayload payload, final Player player) {
        MessengerKeptDialog.accept(payload);
    }

    /* Shared */

    /**
     * The server on the player's network that is running {@code program}, or null when none is.
     *
     * <p>The service runs somewhere else than the computer in front of the player, which is what makes it
     * worth having: two players at two different machines reach the same one. Null is a complete answer,
     * and the window shows it as the service not being there.
     */
    @Nullable
    private static ServerServices.Host serviceFor(final ServerPlayer player, final ServerLevel level,
                                                  final IHostAddress hostPos, final IHostAddress monitorPos,
                                                  final ResourceLocation program) {
        final IComputerTerminalHost terminal = niHost(player, level, hostPos, monitorPos);
        return terminal == null ? null
                : ServerServices.find(level, terminal.networkUuid(), program);
    }
}
