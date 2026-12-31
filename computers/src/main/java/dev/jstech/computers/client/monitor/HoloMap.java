/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.monitor;

import dev.jstech.computers.monitor.HoloMapLayout;
import dev.jstech.computers.operation.payload.NetworkMapPayload;
import dev.jstech.computers.operation.payload.NetworkNodeInfo;
import dev.jstech.core.client.gui.viewport.CellLook;
import dev.jstech.core.client.gui.viewport.KeptScenePaint;
import dev.jstech.core.client.gui.viewport.ViewportScene;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * A network's Map as a volume: every machine as the block it is, where it stands among the others, at the height of
 * what it does for the network, the Mainframe over all, those that lend to it and the servers under it and the
 * computers on the floor; a thread of light down from each, and the cables along the floor with what runs through
 * them. Made once for the Map as it was last told, and drawn from what was made until it changes.
 */
final class HoloMap implements AutoCloseable {

    /** The machines as they are, and what is light alone: the floor, the threads, the cables, the boxes. */
    private final ViewportScene machines = new ViewportScene();
    private final ViewportScene light = new ViewportScene();
    private final KeptScenePaint machinesPaint = new KeptScenePaint();
    private final KeptScenePaint lightPaint = new KeptScenePaint();
    private final List<HoloLabel> labels = new ArrayList<>();
    private double @Nullable [] box;
    private @Nullable NetworkMapPayload madeOf;
    private List<NetworkNodeInfo> namedBy = List.of();

    /* The heights machines stand at, in blocks over the floor, by what they do. */
    private static final int OVER_ALL = 6;
    private static final int LENDING = 4;
    private static final int SERVING = 3;
    private static final int LINKING = 2;
    private static final double OVER_FLOOR = 0.05;
    private static final double PULSE_AT = 0.1;
    private static final double NAME_OVER = 0.45;

    /** Takes the Map and its machines' names in, making the volume anew only when either changed. */
    void take(@Nullable final NetworkMapPayload map, final List<NetworkNodeInfo> nodes) {
        if (map == null || map.equals(this.madeOf) && nodes.equals(this.namedBy)) {
            return;
        }
        this.madeOf = map;
        this.namedBy = List.copyOf(nodes);
        this.machines.clear();
        this.light.clear();
        this.labels.clear();
        this.box = null;
        this.make(map);
        this.machines.touched();
        this.light.touched();
    }

    ViewportScene machines() {
        return this.machines;
    }

    ViewportScene light() {
        return this.light;
    }

    KeptScenePaint machinesPaint() {
        return this.machinesPaint;
    }

    KeptScenePaint lightPaint() {
        return this.lightPaint;
    }

    List<HoloLabel> labels() {
        return this.labels;
    }

    /** The room the volume takes, its low corner and its high one; null for a Map with nothing on it. */
    double @Nullable [] box() {
        return this.box;
    }

    @Override
    public void close() {
        this.machinesPaint.close();
        this.lightPaint.close();
    }

    private void make(final NetworkMapPayload map) {
        final Map<String, int[]> places = places(map);
        final Map<String, NetworkNodeInfo> byId = new HashMap<>();
        for (final NetworkNodeInfo node : this.namedBy) {
            byId.put(node.id(), node);
        }
        final double[] room = {Double.MAX_VALUE, 0, Double.MAX_VALUE, -Double.MAX_VALUE, 0, -Double.MAX_VALUE};
        final Map<Long, HoloLabel> named = new HashMap<>();
        for (final NetworkMapPayload.Node node : map.nodes()) {
            final int[] at = places.get(node.id());
            if (at == null) {
                continue;
            }
            final NetworkNodeInfo info = byId.get(node.id());
            final int up = heightOf(info);
            final double tall = up + this.stand(node, info, at, up);
            this.cable(node, at, up, places.get(node.parent()));
            final boolean wantsLooking = node.state() == NetworkMapPayload.STATE_BUSY
                    || node.state() == NetworkMapPayload.STATE_DOWN;
            if (info != null) {
                // A rack's servers stand in one place: it is named by the first of them that wants looking at.
                final HoloLabel label = new HoloLabel(at[0] + 0.5, tall + NAME_OVER, at[1] + 0.5, info.displayName(),
                        wantsLooking ? HoloColours.alert() | 0xFF << 24 : HoloColours.ink(), wantsLooking ? 1
                        : info.kind() == NetworkNodeInfo.KIND_MAINFRAME ? 0 : 2);
                named.merge(BlockPos.asLong(at[0], up, at[1]), label, (was, now) -> now.rank() < was.rank() ? now
                        : was);
            }
            room[0] = Math.min(room[0], at[0] - 1);
            room[2] = Math.min(room[2], at[1] - 1);
            room[3] = Math.max(room[3], at[0] + 2);
            room[4] = Math.max(room[4], tall + 1);
            room[5] = Math.max(room[5], at[1] + 2);
        }
        if (room[0] > room[3]) {
            return;
        }
        this.labels.addAll(named.values());
        this.light.floor(new ViewportScene.Floor((int) room[0], (int) room[2], (int) room[3], (int) room[5], 0));
        this.box = room;
    }

    /* Stands a machine at its height, as its block or as a box of light when its block is not known; how tall it is. */
    private double stand(final NetworkMapPayload.Node node, @Nullable final NetworkNodeInfo info, final int[] at,
                         final int up) {
        final BlockState state = node.block() == 0 ? null : Block.stateById(node.block());
        final double tall = info == null ? 1.0 : switch (info.kind()) {
            case NetworkNodeInfo.KIND_MAINFRAME, NetworkNodeInfo.KIND_SUBFRAME, NetworkNodeInfo.KIND_SERVER,
                    NetworkNodeInfo.KIND_SUPERCOMPUTER_NODE -> 3.0;
            default -> 1.0;
        };
        final boolean wrong = node.state() == NetworkMapPayload.STATE_BUSY
                || node.state() == NetworkMapPayload.STATE_DOWN;
        if (state == null || state.isAir()) {
            this.light.box(new ViewportScene.Box(at[0] + 0.1, up, at[1] + 0.1, at[0] + 0.9, up + tall, at[1] + 0.9,
                    wrong ? HoloColours.alert() : HoloColours.cast(), true, null));
        } else if (this.machines.cell(at[0], up, at[1]) == null) {
            this.machines.put(at[0], up, at[1], state, node.state() == NetworkMapPayload.STATE_OFF ? CellLook.GHOST
                    : CellLook.NORMAL);
        }
        if (wrong) {
            this.machines.pick(at[0], up, at[1], true);
        }
        return tall;
    }

    /* The thread down from the machine, and its cable along the floor to what it hangs from, as cables are laid. */
    private void cable(final NetworkMapPayload.Node node, final int[] at, final int up, final int @Nullable [] parent) {
        final int cast = HoloColours.cast();
        final double x = at[0] + 0.5;
        final double z = at[1] + 0.5;
        if (up > 0) {
            this.light.line(new ViewportScene.Line(x, 0, z, x, up, z, cast));
        }
        if (parent == null) {
            return;
        }
        final double px = parent[0] + 0.5;
        final double pz = parent[1] + 0.5;
        this.light.line(new ViewportScene.Line(x, OVER_FLOOR, z, px, OVER_FLOOR, z, cast));
        this.light.line(new ViewportScene.Line(px, OVER_FLOOR, z, px, OVER_FLOOR, pz, cast));
        if (node.load() > 0) {
            this.light.pulse(new ViewportScene.Pulse(new double[] {x, up, z, x, PULSE_AT, z, px, PULSE_AT, z, px,
                PULSE_AT, pz}, 1.5 + node.load() / 25.0, node.id().hashCode() % 7, HoloColours.pulse()));
        }
    }

    private static int heightOf(@Nullable final NetworkNodeInfo info) {
        return info == null ? 0 : switch (info.kind()) {
            case NetworkNodeInfo.KIND_MAINFRAME -> OVER_ALL;
            case NetworkNodeInfo.KIND_SUBFRAME, NetworkNodeInfo.KIND_SUPERCOMPUTER -> LENDING;
            case NetworkNodeInfo.KIND_SERVER, NetworkNodeInfo.KIND_SUPERCOMPUTER_NODE,
                    NetworkNodeInfo.KIND_CLUSTER_MANAGEMENT, NetworkNodeInfo.KIND_CRAFTING -> SERVING;
            case NetworkNodeInfo.KIND_WAN_GATEWAY, NetworkNodeInfo.KIND_ACCESS_POINT -> LINKING;
            default -> 0;
        };
    }

    /* The cell each machine and group stands over, by its id: as in the world, the long ways between drawn in. */
    private static Map<String, int[]> places(final NetworkMapPayload map) {
        final List<String> ids = new ArrayList<>();
        final List<BlockPos> at = new ArrayList<>();
        for (final NetworkMapPayload.Node node : map.nodes()) {
            if (node.pos() != NetworkMapPayload.NO_PLACE) {
                ids.add(node.id());
                at.add(BlockPos.of(node.pos()));
            }
        }
        for (final NetworkMapPayload.Group group : map.groups()) {
            ids.add(group.id());
            at.add(BlockPos.of(group.pos()));
        }
        final double[] across = HoloMapLayout.drawnIn(at.stream().mapToDouble(BlockPos::getX).toArray());
        final double[] deep = HoloMapLayout.drawnIn(at.stream().mapToDouble(BlockPos::getZ).toArray());
        final Map<String, int[]> places = new HashMap<>();
        for (int i = 0; i < across.length; i++) {
            places.put(ids.get(i), new int[] {(int) Math.round(across[i]), (int) Math.round(deep[i])});
        }
        return places;
    }
}
