/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.internet.Firewall;
import dev.jstech.computers.internet.PortProtocol;
import dev.jstech.core.text.TextBounds;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: a computer's firewall, for the Frames Firewall window (computers/docs/design/internet.md): whether
 * it is on, its two policies, and its rules.
 *
 * @param hostPos the computer
 * @param on      whether the firewall is on
 * @param blocksIn  whether what no rule matches coming in is blocked
 * @param blocksOut whether what no rule matches going out is blocked
 * @param rules   the rules, in the order they decide
 */
public record FirewallPayload(IHostAddress hostPos, boolean on, boolean blocksIn, boolean blocksOut,
                              List<Rule> rules) implements CustomPacketPayload {

    /** The longest text a field carries. */
    public static final int MOST_TEXT = 64;
    /** The most words one action carries: a rule's place and its seven fields. */
    public static final int MOST_ARGS = 8;

    public static final CustomPacketPayload.Type<FirewallPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "firewall"));

    /**
     * A rule as the window shows it.
     *
     * @param name      its name
     * @param inbound   whether it is for packets coming in
     * @param protocol  tcp, udp, or empty for both
     * @param port      its port, 0 for every port
     * @param allows    whether it lets them through
     * @param profile   all, private or public
     * @param on        whether it is in force
     */
    public record Rule(String name, boolean inbound, String protocol, int port, boolean allows, String profile,
                       boolean on) {

        public static final StreamCodec<RegistryFriendlyByteBuf, Rule> STREAM_CODEC = StreamCodec.of(
                (buf, rule) -> {
                    buf.writeUtf(rule.name(), MOST_TEXT);
                    buf.writeBoolean(rule.inbound());
                    buf.writeUtf(rule.protocol(), MOST_TEXT);
                    buf.writeVarInt(rule.port());
                    buf.writeBoolean(rule.allows());
                    buf.writeUtf(rule.profile(), MOST_TEXT);
                    buf.writeBoolean(rule.on());
                },
                buf -> new Rule(buf.readUtf(MOST_TEXT), buf.readBoolean(), buf.readUtf(MOST_TEXT), buf.readVarInt(),
                        buf.readBoolean(), buf.readUtf(MOST_TEXT), buf.readBoolean()));

        public Rule {
            name = TextBounds.clip(name, MOST_TEXT);
            protocol = TextBounds.clip(protocol, MOST_TEXT);
            profile = TextBounds.clip(profile, MOST_TEXT);
        }

        /** The firewall's rule {@code rule}, as the window shows it. */
        public static Rule of(final Firewall.Rule rule) {
            return new Rule(rule.name(), rule.direction() == Firewall.Direction.IN,
                    rule.protocol() == null ? "" : rule.protocol().id(), rule.port(),
                    rule.action() == Firewall.Action.ALLOW, rule.profile().id(), rule.on());
        }
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, FirewallPayload> STREAM_CODEC = StreamCodec.composite(
            IHostAddress.STREAM_CODEC, FirewallPayload::hostPos,
            ByteBufCodecs.BOOL, FirewallPayload::on,
            ByteBufCodecs.BOOL, FirewallPayload::blocksIn,
            ByteBufCodecs.BOOL, FirewallPayload::blocksOut,
            Rule.STREAM_CODEC.apply(ByteBufCodecs.list(Firewall.MOST_RULES)), FirewallPayload::rules,
            FirewallPayload::new);

    public FirewallPayload {
        rules = List.copyOf(rules.size() > Firewall.MOST_RULES ? rules.subList(0, Firewall.MOST_RULES) : rules);
    }

    /** {@code firewall} of the computer at {@code host}, as the window shows it. */
    public static FirewallPayload of(final IHostAddress host, final Firewall firewall) {
        final List<Rule> rules = new ArrayList<>();
        for (final Firewall.Rule rule : firewall.rules()) {
            rules.add(Rule.of(rule));
        }
        return new FirewallPayload(host, firewall.on(), firewall.inbound() == Firewall.Action.BLOCK,
                firewall.outbound() == Firewall.Action.BLOCK, rules);
    }

    /** The protocol a rule's word names, or null for both. */
    public static PortProtocol protocolOf(final String word) {
        return PortProtocol.byId(word).orElse(null);
    }

    @Override
    public CustomPacketPayload.Type<FirewallPayload> type() {
        return TYPE;
    }

    /**
     * Client to server: the Frames Firewall window of the computer at {@code hostPos} asks for its firewall.
     *
     * @param hostPos the computer
     */
    public record Request(IHostAddress hostPos) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Request> TYPE = new CustomPacketPayload.Type<>(
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "request_firewall"));

        public static final StreamCodec<RegistryFriendlyByteBuf, Request> STREAM_CODEC = StreamCodec.composite(
                IHostAddress.STREAM_CODEC, Request::hostPos, Request::new);

        @Override
        public CustomPacketPayload.Type<Request> type() {
            return TYPE;
        }
    }

    /**
     * Client to server: something done in the Frames Firewall window: a rule put in place ({@code put index name in|out
     * tcp|udp|any port allow|block all|private|public on|off}, index -1 for a new one), one taken out ({@code remove
     * index}), one turned on or off ({@code turn index on|off}), the firewall turned on or off ({@code state on|off}),
     * or a policy set ({@code policy in|out allow|block}).
     *
     * @param hostPos the computer
     * @param verb    what is done
     * @param args    its words
     */
    public record Act(IHostAddress hostPos, String verb, List<String> args) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Act> TYPE = new CustomPacketPayload.Type<>(
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "act_firewall"));

        public static final StreamCodec<RegistryFriendlyByteBuf, Act> STREAM_CODEC = StreamCodec.composite(
                IHostAddress.STREAM_CODEC, Act::hostPos,
                ByteBufCodecs.stringUtf8(MOST_TEXT), Act::verb,
                ByteBufCodecs.stringUtf8(MOST_TEXT).apply(ByteBufCodecs.list(MOST_ARGS)), Act::args,
                Act::new);

        public Act {
            verb = TextBounds.clip(verb, MOST_TEXT);
            args = args.stream().limit(MOST_ARGS).map(a -> TextBounds.clip(a, MOST_TEXT)).toList();
        }

        @Override
        public CustomPacketPayload.Type<Act> type() {
            return TYPE;
        }
    }
}
