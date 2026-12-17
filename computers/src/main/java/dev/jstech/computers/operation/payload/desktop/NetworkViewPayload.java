/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.text.TextBounds;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * A machine's view of its network for Pakard's monitoring tools: asked by OverView or Serviceward, answered with the
 * network's nodes and how each stands, and the cluster's packages where the machine defines one.
 *
 * @param hostPos  the asking machine
 * @param ask      whether this is the window asking
 * @param name     the cluster's name, or the network's for OverView
 * @param nodes    the nodes
 * @param packages the cluster's packages, none for OverView
 */
public record NetworkViewPayload(IHostAddress hostPos, boolean ask, String name, List<Node> nodes,
                                 List<Package> packages) implements CustomPacketPayload {

    private static final int MAX = 32;
    private static final int TEXT_MAX = 96;

    public static final CustomPacketPayload.Type<NetworkViewPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "network_view"));

    public static final StreamCodec<RegistryFriendlyByteBuf, NetworkViewPayload> STREAM_CODEC =
            StreamCodec.of(NetworkViewPayload::write, NetworkViewPayload::read);

    public NetworkViewPayload {
        nodes = List.copyOf(nodes.subList(0, Math.min(MAX, nodes.size())));
        packages = List.copyOf(packages.subList(0, Math.min(MAX, packages.size())));
    }

    /** The window asking. */
    public static NetworkViewPayload asking(final IHostAddress hostPos) {
        return new NetworkViewPayload(hostPos, true, "", List.of(), List.of());
    }

    @Override
    public CustomPacketPayload.Type<NetworkViewPayload> type() {
        return TYPE;
    }

    /** How a node stands, as OverView colours it; sent by its id, so the order it is declared in is free. */
    public enum Status {
        NORMAL("normal"), WARNING("warning"), MAJOR("major"), CRITICAL("critical");

        private final String id;

        Status(final String id) {
            this.id = id;
        }

        /** The status sent as {@code id}, normal for one this side does not know. */
        static Status byId(final String id) {
            for (final Status status : values()) {
                if (status.id.equals(id)) {
                    return status;
                }
            }
            return NORMAL;
        }
    }

    /** One node: its name, whether it is the network's core, how it stands, and what OverView says of it. */
    public record Node(String name, boolean core, Status status, String message) {
    }

    /** One package of a cluster: its service, the node running it (empty for none), its first node. */
    public record Package(String service, String on, String first) {
    }

    private static void write(final RegistryFriendlyByteBuf buf, final NetworkViewPayload p) {
        IHostAddress.STREAM_CODEC.encode(buf, p.hostPos());
        buf.writeBoolean(p.ask());
        // Cut to what the other side reads: a longer name or message would fail the write and drop the player.
        buf.writeUtf(TextBounds.clip(p.name(), TEXT_MAX), TEXT_MAX);
        buf.writeVarInt(p.nodes().size());
        for (final Node node : p.nodes()) {
            buf.writeUtf(TextBounds.clip(node.name(), TEXT_MAX), TEXT_MAX);
            buf.writeBoolean(node.core());
            buf.writeUtf(node.status().id, TEXT_MAX);
            buf.writeUtf(TextBounds.clip(node.message(), TEXT_MAX), TEXT_MAX);
        }
        buf.writeVarInt(p.packages().size());
        for (final Package pkg : p.packages()) {
            buf.writeUtf(TextBounds.clip(pkg.service(), TEXT_MAX), TEXT_MAX);
            buf.writeUtf(TextBounds.clip(pkg.on(), TEXT_MAX), TEXT_MAX);
            buf.writeUtf(TextBounds.clip(pkg.first(), TEXT_MAX), TEXT_MAX);
        }
    }

    private static NetworkViewPayload read(final RegistryFriendlyByteBuf buf) {
        final IHostAddress hostPos = IHostAddress.STREAM_CODEC.decode(buf);
        final boolean ask = buf.readBoolean();
        final String name = buf.readUtf(TEXT_MAX);
        final int nodeCount = Math.max(0, Math.min(buf.readVarInt(), MAX));
        final List<Node> nodes = new ArrayList<>(nodeCount);
        for (int i = 0; i < nodeCount; i++) {
            nodes.add(new Node(buf.readUtf(TEXT_MAX), buf.readBoolean(), Status.byId(buf.readUtf(TEXT_MAX)),
                    buf.readUtf(TEXT_MAX)));
        }
        final int pkgCount = Math.max(0, Math.min(buf.readVarInt(), MAX));
        final List<Package> packages = new ArrayList<>(pkgCount);
        for (int i = 0; i < pkgCount; i++) {
            packages.add(new Package(buf.readUtf(TEXT_MAX), buf.readUtf(TEXT_MAX), buf.readUtf(TEXT_MAX)));
        }
        return new NetworkViewPayload(hostPos, ask, name, nodes, packages);
    }
}
