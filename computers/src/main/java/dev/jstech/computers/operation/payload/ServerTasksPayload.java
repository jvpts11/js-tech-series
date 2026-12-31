/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.machine.ServerRoles;
import dev.jstech.core.text.TextBounds;
import dev.jstech.core.text.TextCodecs;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: how a Frames server stands, for the window it opens on: what it does for others, and how each of
 * the things to be set on a new server is set now.
 *
 * @param hostPos  the computer
 * @param name     its hostname
 * @param roles    what it does, as {@link ServerRoles} reads it
 * @param facts    how it is set
 * @param mirror   the Mirror answering it, empty when none does
 * @param showNext whether the window is still wanted at the next start
 */
public record ServerTasksPayload(IHostAddress hostPos, String name, List<ServerRoles.Role> roles, Facts facts,
                                 String mirror, boolean showNext) implements CustomPacketPayload {

    private static final int MOST_NAME = 128;

    public static final CustomPacketPayload.Type<ServerTasksPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "server_tasks"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ServerTasksPayload> STREAM_CODEC = StreamCodec.of(
            ServerTasksPayload::encode, ServerTasksPayload::decode);

    public ServerTasksPayload {
        roles = List.copyOf(roles);
    }

    @Override
    public CustomPacketPayload.Type<ServerTasksPayload> type() {
        return TYPE;
    }

    private static void encode(final RegistryFriendlyByteBuf buf, final ServerTasksPayload told) {
        IHostAddress.write(buf, told.hostPos());
        name(buf, told.name());
        buf.writeVarInt(told.roles().size());
        for (final ServerRoles.Role role : told.roles()) {
            name(buf, role.program());
            TextCodecs.STREAM_CODEC.encode(buf, role.title());
            TextCodecs.STREAM_CODEC.encode(buf, role.fact());
            name(buf, role.keeper());
        }
        final Facts facts = told.facts();
        name(buf, facts.address());
        buf.writeBoolean(facts.fixed());
        name(buf, facts.domain());
        buf.writeBoolean(facts.remote());
        buf.writeBoolean(facts.firewall());
        buf.writeVarInt(facts.rules());
        name(buf, told.mirror());
        buf.writeBoolean(told.showNext());
    }

    private static ServerTasksPayload decode(final RegistryFriendlyByteBuf buf) {
        final IHostAddress host = IHostAddress.read(buf);
        final String called = buf.readUtf(MOST_NAME);
        final int count = buf.readVarInt();
        final List<ServerRoles.Role> roles = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            roles.add(new ServerRoles.Role(buf.readUtf(MOST_NAME), TextCodecs.STREAM_CODEC.decode(buf),
                    TextCodecs.STREAM_CODEC.decode(buf), buf.readUtf(MOST_NAME)));
        }
        final Facts facts = new Facts(buf.readUtf(MOST_NAME), buf.readBoolean(), buf.readUtf(MOST_NAME),
                buf.readBoolean(), buf.readBoolean(), buf.readVarInt());
        return new ServerTasksPayload(host, called, roles, facts, buf.readUtf(MOST_NAME), buf.readBoolean());
    }

    private static void name(final RegistryFriendlyByteBuf buf, final String words) {
        buf.writeUtf(TextBounds.clip(words, MOST_NAME), MOST_NAME);
    }

    /**
     * How the machine is set.
     *
     * @param address  its address on its network, empty while it is on none
     * @param fixed    whether that is one set on it, rather than given by the network
     * @param domain   the first name its network gave itself, empty when it has none
     * @param remote   whether it can be worked from another computer
     * @param firewall whether its firewall is on
     * @param rules    how many rules that has
     */
    public record Facts(String address, boolean fixed, String domain, boolean remote, boolean firewall, int rules) {
    }

    /** Client to server: the window asks the computer at {@code hostPos} how it stands. */
    public record Request(IHostAddress hostPos) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Request> TYPE = new CustomPacketPayload.Type<>(
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "request_server_tasks"));

        public static final StreamCodec<RegistryFriendlyByteBuf, Request> STREAM_CODEC = StreamCodec.composite(
                IHostAddress.STREAM_CODEC, Request::hostPos, Request::new);

        @Override
        public CustomPacketPayload.Type<Request> type() {
            return TYPE;
        }
    }
}
