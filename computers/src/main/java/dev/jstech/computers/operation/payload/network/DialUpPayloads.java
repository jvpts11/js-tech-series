/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.network;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.client.os.DialUpNetworkingApp;
import dev.jstech.computers.dialup.DialUpCall;
import dev.jstech.computers.dialup.DialUpCalls;
import dev.jstech.computers.dialup.DialUpConnection;
import dev.jstech.computers.dialup.DialUpServer;
import dev.jstech.computers.dialup.DialUpState;
import dev.jstech.computers.dialup.InstalledModem;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.PayloadNumbers;
import dev.jstech.computers.wan.PortSettings;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Dial-Up Networking on the server (computers/docs/design/internet.md): what it shows, and what is done in it: a
 * connection made, dialled, hung up or taken away, and how the modem answers set.
 */
@TextHolder
public final class DialUpPayloads {

    private static final TextKey FULL = TextKey.of("jsc.dialup.full", "No more connections fit: delete one first");
    /* How many words dialling takes: the connection's place, the user name, the password, keep it, the number. */
    private static final int DIAL_ARGS = 5;

    private DialUpPayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, DialUpPayload.Request.TYPE, DialUpPayload.Request.STREAM_CODEC,
                ComputerAccess.machineOrFace(DialUpPayload.Request::hostPos),
                (payload, player, level) -> tell(player, level, payload.hostPos(), Text.EMPTY));
        ComputerAccess.accept(registrar, DialUpPayload.Act.TYPE, DialUpPayload.Act.STREAM_CODEC,
                ComputerAccess.machine(DialUpPayload.Act::hostPos), DialUpPayloads::handleAct);
        registrar.playToClient(DialUpPayload.TYPE, DialUpPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> DialUpNetworkingApp.accept(payload)));
    }

    /** What Dial-Up Networking on {@code computer} shows. */
    public static DialUpPayload collect(final ServerLevel level, final AbstractComputerBlockEntity computer,
                                        final Text notice) {
        final InstalledModem modem = computer.modem();
        final DialUpState state = computer.console().dialUp();
        final List<DialUpPayload.Connection> connections = new ArrayList<>();
        for (final DialUpConnection connection : state.connections()) {
            connections.add(new DialUpPayload.Connection(connection.name(), connection.number(), connection.user(),
                    !connection.password().isEmpty()));
        }
        final DialUpServer server = state.server();
        // A password the far end did not accept is heard of after the modems agree, when nothing was just asked.
        final Text said = notice.isEmpty() ? state.takeRefusal(level.getGameTime()) : notice;
        return new DialUpPayload(Hosts.addressOf(computer), modem == null ? "" : modem.model().shown(),
                modem == null ? "" : modem.model().port(), modem == null ? "" : modem.number(), connections,
                call(level, computer), new DialUpPayload.Answer(server.allow(), !server.password().isEmpty(),
                server.rights().bits()), said);
    }

    private static DialUpPayload.Call call(final ServerLevel level, final AbstractComputerBlockEntity computer) {
        final Optional<DialUpCall> found = DialUpCalls.of(level).callOf(computer.getBlockPos());
        if (found.isEmpty()) {
            return DialUpPayload.Call.NONE;
        }
        final DialUpCall call = found.get();
        final long now = level.getGameTime();
        return new DialUpPayload.Call(call.up() ? DialUpPayload.UP : DialUpPayload.DIALLING,
                call.caller().equals(computer.getBlockPos()), DialUpCalls.farName(level, call, computer.getBlockPos()),
                DialUpCalls.farNumber(call, computer.getBlockPos()), call.model().bitsPerSecond(),
                call.model().lagMs(), call.up() ? now - call.upAt() : now - call.dialledAt(),
                call.model().connectTicks());
    }

    private static void handleAct(final DialUpPayload.Act payload, final ServerPlayer player,
                                  final ServerLevel level) {
        if (!(Hosts.at(level, payload.hostPos()) instanceof AbstractComputerBlockEntity computer)) {
            return;
        }
        final Text notice = act(level, computer, payload.verb(), payload.args()).orElse(Text.EMPTY);
        computer.setChanged();
        tell(player, level, payload.hostPos(), notice);
    }

    /* Does {@code verb} on {@code computer}; why it was refused, if it was. */
    private static Optional<Text> act(final ServerLevel level, final AbstractComputerBlockEntity computer,
                                      final String verb, final List<String> args) {
        final DialUpState state = computer.console().dialUp();
        final String first = args.isEmpty() ? "" : args.getFirst();
        return switch (verb) {
            case "new" -> state.add(new DialUpConnection(DialUpConnection.NEW_NAME, "", "", ""))
                    ? Optional.empty() : Optional.of(FULL.text());
            case "dial" -> args.size() < DIAL_ARGS ? Optional.empty() : dial(level, computer, state, args);
            case "hangup" -> {
                DialUpCalls.of(level).hangUp(level, computer.getBlockPos(), DialUpCalls.hungUp());
                yield Optional.empty();
            }
            case "delete" -> {
                state.remove(number(first));
                yield Optional.empty();
            }
            case "answer" -> {
                state.setServer(state.server().allowing("1".equals(first))
                        .withRights(PortSettings.of(args.size() > 1 ? Math.max(0, number(args.get(1))) : 0)));
                yield Optional.empty();
            }
            case "password" -> {
                state.setServer(state.server().withPassword(first));
                yield Optional.empty();
            }
            case "drop" -> {
                DialUpCalls.of(level).hangUp(level, computer.getBlockPos(), DialUpCalls.callerDropped());
                yield Optional.empty();
            }
            default -> Optional.empty();
        };
    }

    /* Keeps what the Connect To dialog says on its connection, then dials it. */
    private static Optional<Text> dial(final ServerLevel level, final AbstractComputerBlockEntity computer,
                                       final DialUpState state, final List<String> args) {
        final int place = number(args.getFirst());
        final List<DialUpConnection> connections = state.connections();
        if (place < 0 || place >= connections.size()) {
            return Optional.empty();
        }
        final DialUpConnection was = connections.get(place);
        final String typed = args.get(2);
        // An empty password field on a connection that keeps one dials with the kept one.
        final String password = typed.isEmpty() ? was.password() : typed;
        final boolean keep = "1".equals(args.get(3));
        state.set(place, new DialUpConnection(was.name(), args.get(4), args.get(1), keep ? password : ""));
        return DialUpCalls.of(level).dial(level, computer, args.get(4), password);
    }

    private static void tell(final ServerPlayer player, final ServerLevel level, final IHostAddress hostPos,
                             final Text notice) {
        if (Hosts.at(level, hostPos) instanceof AbstractComputerBlockEntity computer) {
            PacketDistributor.sendToPlayer(player, collect(level, computer, notice));
        }
    }

    /* A number the window typed, or -1 when it is none. */
    private static int number(final String typed) {
        return PayloadNumbers.of(typed, -1);
    }
}
