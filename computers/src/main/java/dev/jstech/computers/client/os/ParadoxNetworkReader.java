/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.diagram.Drawing;
import dev.jstech.computers.diagram.Drawing.Line;
import dev.jstech.computers.diagram.Drawing.Shape;
import dev.jstech.computers.diagram.network.NetworkDrawing;
import dev.jstech.computers.operation.payload.NetworkMapPayload;
import dev.jstech.computers.operation.payload.NetworkNodeInfo;
import dev.jstech.computers.operation.payload.NetworkPulsePayload;
import dev.jstech.computers.operation.payload.paradox.ParadoxNetworkPayload;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;

/**
 * Puts a network as it stands on a drawing of it: what is there comes in or is brought up to date, what is gone goes,
 * and what the player drew and nobody built stays.
 */
final class ParadoxNetworkReader {

    /** What a box is for: a rack, by its name after this; one machine alone, by its id; or one of the others. */
    static final String RACK = "rack:";
    static final String ALONE = "alone:";
    static final String CRAFTING = "crafting";
    static final String DESKS = "desks";
    static final String OUTSIDE = "outside";
    static final String AIR = "air";
    static final String SERVERS = "servers";
    static final String ROLE = "role";
    static final String GATEWAY = "gateway";
    static final String CRAFTS = "crafts";
    /* An item is four of what a disk is measured in. */
    private static final long MB_AN_ITEM = 4L;

    private ParadoxNetworkReader() {
    }

    static void take(final Drawing drawing, final ParadoxNetworkPayload now) {
        final Map<String, Shape> known = new HashMap<>();
        drawing.of(NetworkDrawing.MACHINE).stream().filter(one -> one.says(NetworkDrawing.DRAWN).isEmpty())
                .forEach(one -> known.put(one.says(NetworkDrawing.NODE), one));
        List.copyOf(drawing.lines()).stream().filter(one -> one.kind().equals(NetworkDrawing.RUN))
                .forEach(drawing::part);
        List.copyOf(drawing.of(NetworkDrawing.MEETING)).forEach(drawing::remove);
        List.copyOf(drawing.of(NetworkDrawing.CLOUD)).forEach(drawing::remove);
        final Map<String, NetworkPulsePayload.Row> rows = new HashMap<>();
        now.pulse().rows().forEach(one -> rows.put(one.id(), one));
        final Map<String, Long> places = new HashMap<>();
        now.map().nodes().forEach(one -> places.put(one.id(), one.pos()));
        final Map<String, Shape> ends = new HashMap<>();
        final Map<String, String> racks = racks(now.room().racks());
        for (final NetworkNodeInfo node : now.told().nodes()) {
            if (node.kind() != NetworkNodeInfo.KIND_SUPERCOMPUTER_NODE) {
                final Shape kept = known.remove(node.id());
                final Shape machine = kept == null ? drawing.add(NetworkDrawing.MACHINE, 0, 0) : kept;
                tell(machine, node, rows.get(node.id()), places.getOrDefault(node.id(), NetworkMapPayload.NO_PLACE),
                        now.pulse().services());
                final Shape box = box(drawing, role(node.kind(), rows.get(node.id()), node.id()));
                final String rack = racks.get(machine.says(NetworkDrawing.NAME));
                if (rack != null) {
                    box.say(NetworkDrawing.NAME, rack);
                }
                machine.say(NetworkDrawing.IN, Integer.toString(box.id()));
                ends.put(node.id(), machine);
            }
        }
        known.values().forEach(drawing::remove);
        for (final NetworkMapPayload.Peer peer : now.map().peers()) {
            drawing.add(NetworkDrawing.CLOUD, 0, 0).say(NetworkDrawing.NAME, peer.name())
                    .say(GATEWAY, peer.gateway())
                    .say(NetworkDrawing.IN, Integer.toString(box(drawing, OUTSIDE).id()));
        }
        for (final ParadoxNetworkPayload.Run run : now.runs()) {
            drawing.join(NetworkDrawing.run(end(drawing, ends, run.from()).id(), end(drawing, ends, run.to()).id(),
                    run.link(), run.blocks(), false));
        }
        drawing.choose(CRAFTS, Integer.toString(now.room().crafts()));
        tidy(drawing);
    }

    /** What a rack is called: its own name, or for one with none a letter, by its place among the racks there are. */
    static String rackName(final ParadoxNetworkPayload.Rack rack, final int place) {
        return rack.name().isEmpty() ? PagePen.say(ParadoxNetworkTexts.NEW_RACK.with(ParadoxNetworkPage.letter(place)))
                : rack.name();
    }

    /* The rack each server is in, by the server's name. */
    private static Map<String, String> racks(final List<ParadoxNetworkPayload.Rack> all) {
        final Map<String, String> out = new HashMap<>();
        for (int i = 0; i < all.size(); i++) {
            final String name = rackName(all.get(i), i);
            all.get(i).rows().stream().filter(one -> !one.name().isEmpty()).forEach(one -> out.put(one.name(), name));
        }
        return out;
    }

    /** Takes out the boxes nothing is in, but a rack somebody drew, and whatever has lost its box. */
    static void tidy(final Drawing drawing) {
        List.copyOf(drawing.shapes()).stream().filter(one -> (one.type().equals(NetworkDrawing.MACHINE)
                || one.type().equals(NetworkDrawing.CLOUD)) && NetworkDrawing.boxOf(drawing, one) == null)
                .forEach(drawing::remove);
        List.copyOf(drawing.of(NetworkDrawing.BOX)).stream().filter(one -> one.says(NetworkDrawing.DRAWN).isEmpty()
                && NetworkDrawing.in(drawing, one).isEmpty()).forEach(drawing::remove);
    }

    private static void tell(final Shape machine, final NetworkNodeInfo node, final NetworkPulsePayload.Row row,
                             final long place, final List<NetworkPulsePayload.Service> services) {
        machine.say(NetworkDrawing.NODE, node.id())
                .say(NetworkDrawing.NAME, row == null || row.hostname().isEmpty() ? node.name() : row.hostname())
                .say(NetworkDrawing.KIND, Integer.toString(node.kind()))
                .say(NetworkDrawing.ERA, row == null ? "" : row.era())
                .say(NetworkDrawing.TRAFFIC, row == null ? "" : Integer.toString(row.traffic()))
                .say(NetworkDrawing.PLACE, place == NetworkMapPayload.NO_PLACE ? "" : written(BlockPos.of(place)))
                .say(NetworkDrawing.KEEPS, node.kind() != NetworkNodeInfo.KIND_SERVER ? "" : Long.toString(Math.max(0L,
                        node.storageTotalMb() - node.storageFreeMb()) / MB_AN_ITEM))
                .list(NetworkDrawing.SERVES, services.stream().filter(one -> one.running()
                        && one.node().equals(node.id())).map(NetworkPulsePayload.Service::name).distinct().toList());
    }

    static String written(final BlockPos at) {
        return at.getX() + " " + at.getY() + " " + at.getZ();
    }

    /** What box a machine of that kind goes in. */
    static String role(final int kind, final NetworkPulsePayload.Row row, final String id) {
        if (row != null && !row.rack().isEmpty()) {
            return RACK + row.rack();
        }
        return switch (kind) {
            case NetworkNodeInfo.KIND_MAINFRAME, NetworkNodeInfo.KIND_SUBFRAME -> ALONE + id;
            case NetworkNodeInfo.KIND_SERVER -> SERVERS;
            case NetworkNodeInfo.KIND_CRAFTING, NetworkNodeInfo.KIND_SUPERCOMPUTER,
                 NetworkNodeInfo.KIND_CLUSTER_MANAGEMENT -> CRAFTING;
            case NetworkNodeInfo.KIND_ACCESS_POINT, NetworkNodeInfo.KIND_PDA, NetworkNodeInfo.KIND_SMARTPHONE,
                 NetworkNodeInfo.KIND_TABLET -> AIR;
            case NetworkNodeInfo.KIND_WAN_GATEWAY -> OUTSIDE;
            default -> DESKS;
        };
    }

    /** The box for that, drawn when there is none yet. */
    static Shape box(final Drawing drawing, final String role) {
        return drawing.of(NetworkDrawing.BOX).stream().filter(one -> one.says(ROLE).equals(role)).findFirst()
                .orElseGet(() -> drawing.add(NetworkDrawing.BOX, 0, 0).say(ROLE, role)
                        .say(NetworkDrawing.NAME, role.startsWith(RACK) ? role.substring(RACK.length()) : "")
                        .say(NetworkDrawing.ALONE, role.startsWith(ALONE) ? "1" : ""));
    }

    private static Shape end(final Drawing drawing, final Map<String, Shape> ends, final String id) {
        return ends.computeIfAbsent(id, none -> drawing.add(NetworkDrawing.MEETING, 0, 0)
                .say(NetworkDrawing.NODE, id));
    }

    /** Whether a line says a run between those two machines. */
    static boolean between(final Line line, final Shape one, final Shape other) {
        return line.from() == one.id() && line.to() == other.id() || line.from() == other.id()
                && line.to() == one.id();
    }
}
