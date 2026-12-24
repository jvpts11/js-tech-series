/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.client.os.FramesFirewallApp;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.internet.Firewall;
import dev.jstech.computers.internet.PortForward;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.PayloadNumbers;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.jetbrains.annotations.Nullable;

/**
 * The Frames Firewall window's payloads (computers/docs/design/internet.md): its firewall asked for and sent, and what
 * is done in it applied to the firewall the computer's system keeps, the same one netsh sets.
 */
@TextHolder
public final class FirewallPayloads {

    private static final TextKey TOO_MANY = TextKey.of("jsc.firewall.too_many_rules",
            "The rule was not added: a firewall holds at most %s rules");
    /** How many words putting a rule in place takes: its place and its seven fields. */
    private static final int RULE_ARGS = 8;

    private FirewallPayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, FirewallPayload.Request.TYPE, FirewallPayload.Request.STREAM_CODEC,
                ComputerAccess.machineOrFace(FirewallPayload.Request::hostPos),
                (payload, player, level) -> tell(player, level, payload.hostPos()));
        ComputerAccess.accept(registrar, FirewallPayload.Act.TYPE, FirewallPayload.Act.STREAM_CODEC,
                ComputerAccess.machine(FirewallPayload.Act::hostPos), FirewallPayloads::handleAct);
        registrar.playToClient(FirewallPayload.TYPE, FirewallPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> FramesFirewallApp.accept(payload)));
    }

    private static void handleAct(final FirewallPayload.Act payload, final ServerPlayer player,
                                  final ServerLevel level) {
        final ComputerConsoleState console = consoleAt(level, payload.hostPos());
        if (console == null) {
            return;
        }
        if ("put".equals(payload.verb()) && !payload.args().isEmpty() && number(payload.args().getFirst(), -1) < 0
                && !console.firewall().hasRoomFor(1)) {
            // A new rule with no room for it would be dropped without a word, its owner thinking the port closed.
            player.displayClientMessage(GameText.component(TOO_MANY.with(Firewall.MOST_RULES)), false);
        }
        act(console.firewall(), payload.verb(), payload.args()).ifPresent(now -> {
            console.setFirewall(now);
            if (Hosts.at(level, payload.hostPos()) instanceof IOsHost machine) {
                machine.setChanged();
            }
        });
        tell(player, level, payload.hostPos());
    }

    /* The firewall after {@code verb}, or empty when it changes nothing. */
    private static Optional<Firewall> act(final Firewall firewall, final String verb, final List<String> args) {
        final String first = args.isEmpty() ? "" : args.getFirst();
        return switch (verb) {
            case "put" -> args.size() < RULE_ARGS ? Optional.empty() : rule(args)
                    .map(rule -> firewall.with(number(first, -1), rule));
            case "remove" -> Optional.of(firewall.without(number(first, -1)));
            case "turn" -> {
                final int index = number(first, -1);
                yield index < 0 || index >= firewall.rules().size() || args.size() < 2 ? Optional.empty()
                        : Optional.of(firewall.with(index,
                                firewall.rules().get(index).turned("on".equals(args.get(1)))));
            }
            case "state" -> Optional.of(firewall.turned("on".equals(first)));
            case "policy" -> args.size() < 2 ? Optional.empty() : Firewall.Direction.byId(first).flatMap(way ->
                    Firewall.Action.byId(args.get(1)).map(action -> firewall.withPolicy(way, action)));
            default -> Optional.empty();
        };
    }

    /* A rule from its words after its place: name, way, protocol, port, action, profile, on or off. */
    private static Optional<Firewall.Rule> rule(final List<String> args) {
        final String name = Firewall.name(args.get(1));
        final Optional<Firewall.Direction> way = Firewall.Direction.byId(args.get(2));
        final int port = number(args.get(4), -1);
        final Optional<Firewall.Action> action = Firewall.Action.byId(args.get(5));
        final Optional<Firewall.Profile> profile = Firewall.Profile.byId(args.get(6));
        if (name.isEmpty() || way.isEmpty() || action.isEmpty() || profile.isEmpty() || port < 0
                || port > PortForward.LAST_PORT) {
            return Optional.empty();
        }
        return Optional.of(new Firewall.Rule(name, way.get(), FirewallPayload.protocolOf(args.get(3)), port,
                action.get(), profile.get(), "on".equals(args.get(7))));
    }

    private static int number(final String typed, final int otherwise) {
        return PayloadNumbers.of(typed, otherwise);
    }

    @Nullable
    private static ComputerConsoleState consoleAt(final ServerLevel level, final IHostAddress host) {
        return Hosts.at(level, host) instanceof IOsHost machine ? machine.console() : null;
    }

    private static void tell(final ServerPlayer player, final ServerLevel level, final IHostAddress host) {
        final ComputerConsoleState console = consoleAt(level, host);
        if (console != null) {
            PacketDistributor.sendToPlayer(player, FirewallPayload.of(host, console.firewall()));
        }
    }
}
