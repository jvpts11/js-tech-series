/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.host.IHostAddress;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * The Helmsman Dashboard's talk with its control plane: asked, answered with the cluster's nodes, deployments, pods,
 * events and how busy it is.
 *
 * @param hostPos     the control plane
 * @param ask         whether this is the window asking
 * @param nodes       the nodes
 * @param deployments the deployments
 * @param pods        the pods
 * @param events      what happened, oldest first
 * @param cpuPercent  how busy the cluster is as a whole
 */
public record HelmViewPayload(IHostAddress hostPos, boolean ask, List<Node> nodes, List<Deployment> deployments,
                              List<Pod> pods, List<Event> events, int cpuPercent) implements CustomPacketPayload {

    private static final int MAX = 48;
    private static final int TEXT = 64;

    public static final CustomPacketPayload.Type<HelmViewPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "helm_view"));

    public static final StreamCodec<RegistryFriendlyByteBuf, HelmViewPayload> STREAM_CODEC =
            StreamCodec.of(HelmViewPayload::write, HelmViewPayload::read);

    public HelmViewPayload {
        nodes = List.copyOf(nodes.subList(0, Math.min(MAX, nodes.size())));
        deployments = List.copyOf(deployments.subList(0, Math.min(MAX, deployments.size())));
        pods = List.copyOf(pods.subList(0, Math.min(MAX, pods.size())));
        events = List.copyOf(events.subList(Math.max(0, events.size() - MAX), events.size()));
    }

    /** The window asking. */
    public static HelmViewPayload asking(final IHostAddress hostPos) {
        return new HelmViewPayload(hostPos, true, List.of(), List.of(), List.of(), List.of(), 0);
    }

    @Override
    public CustomPacketPayload.Type<HelmViewPayload> type() {
        return TYPE;
    }

    /** A node: its name, whether it answers, whether it is the control plane, its load, and how long it is silent. */
    public record Node(String name, boolean ready, boolean controlPlane, int cpuPercent, int memPercent,
                       int silentMinutes) {
    }

    /** A deployment: its name, image, the copies it asks and runs, and its age. */
    public record Deployment(String name, String image, int replicas, int ready, String age) {
    }

    /** A pod: its name, its deployment, its node, the node it moved from, and whether it runs. */
    public record Pod(String name, String deployment, String node, String movedFrom, boolean ready) {
    }

    /** An event: its time of day, its kind and its words. */
    public record Event(String clock, String kind, String words) {
    }

    private static void write(final RegistryFriendlyByteBuf buf, final HelmViewPayload p) {
        IHostAddress.STREAM_CODEC.encode(buf, p.hostPos());
        buf.writeBoolean(p.ask());
        buf.writeVarInt(p.nodes().size());
        for (final Node n : p.nodes()) {
            buf.writeUtf(clip(n.name()), TEXT);
            buf.writeBoolean(n.ready());
            buf.writeBoolean(n.controlPlane());
            buf.writeVarInt(n.cpuPercent());
            buf.writeVarInt(n.memPercent());
            buf.writeVarInt(n.silentMinutes());
        }
        buf.writeVarInt(p.deployments().size());
        for (final Deployment d : p.deployments()) {
            buf.writeUtf(clip(d.name()), TEXT);
            buf.writeUtf(clip(d.image()), TEXT);
            buf.writeVarInt(d.replicas());
            buf.writeVarInt(d.ready());
            buf.writeUtf(clip(d.age()), TEXT);
        }
        buf.writeVarInt(p.pods().size());
        for (final Pod pod : p.pods()) {
            buf.writeUtf(clip(pod.name()), TEXT);
            buf.writeUtf(clip(pod.deployment()), TEXT);
            buf.writeUtf(clip(pod.node()), TEXT);
            buf.writeUtf(clip(pod.movedFrom()), TEXT);
            buf.writeBoolean(pod.ready());
        }
        buf.writeVarInt(p.events().size());
        for (final Event e : p.events()) {
            buf.writeUtf(clip(e.clock()), TEXT);
            buf.writeUtf(clip(e.kind()), TEXT);
            buf.writeUtf(clip(e.words()), TEXT);
        }
        buf.writeVarInt(p.cpuPercent());
    }

    private static HelmViewPayload read(final RegistryFriendlyByteBuf buf) {
        final IHostAddress hostPos = IHostAddress.STREAM_CODEC.decode(buf);
        final boolean ask = buf.readBoolean();
        final int nodeCount = Math.max(0, Math.min(buf.readVarInt(), MAX));
        final List<Node> nodes = new ArrayList<>(nodeCount);
        for (int i = 0; i < nodeCount; i++) {
            nodes.add(new Node(buf.readUtf(TEXT), buf.readBoolean(), buf.readBoolean(), buf.readVarInt(),
                    buf.readVarInt(), buf.readVarInt()));
        }
        final int deploymentCount = Math.max(0, Math.min(buf.readVarInt(), MAX));
        final List<Deployment> deployments = new ArrayList<>(deploymentCount);
        for (int i = 0; i < deploymentCount; i++) {
            deployments.add(new Deployment(buf.readUtf(TEXT), buf.readUtf(TEXT), buf.readVarInt(), buf.readVarInt(),
                    buf.readUtf(TEXT)));
        }
        final int podCount = Math.max(0, Math.min(buf.readVarInt(), MAX));
        final List<Pod> pods = new ArrayList<>(podCount);
        for (int i = 0; i < podCount; i++) {
            pods.add(new Pod(buf.readUtf(TEXT), buf.readUtf(TEXT), buf.readUtf(TEXT), buf.readUtf(TEXT),
                    buf.readBoolean()));
        }
        final int eventCount = Math.max(0, Math.min(buf.readVarInt(), MAX));
        final List<Event> events = new ArrayList<>(eventCount);
        for (int i = 0; i < eventCount; i++) {
            events.add(new Event(buf.readUtf(TEXT), buf.readUtf(TEXT), buf.readUtf(TEXT)));
        }
        return new HelmViewPayload(hostPos, ask, nodes, deployments, pods, events, buf.readVarInt());
    }

    private static String clip(final String text) {
        return text.length() > TEXT ? text.substring(0, TEXT) : text;
    }
}
