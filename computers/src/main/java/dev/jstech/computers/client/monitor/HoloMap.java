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
import dev.jstech.core.client.gui.viewport.KeptScenePaint;
import dev.jstech.core.client.gui.viewport.ViewportScene;
import dev.jstech.core.text.GameText;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * A network's Map as a volume: every machine as the block it is, on one of three floors, what leads out of the network
 * over all, the Mainframe in the middle among what serves with it and whoever uses it below ({@link HoloMapLayout}),
 * each with its name under it and a line of light to what it hangs from. Made once for the Map as it was last told,
 * and drawn from what was made until it changes.
 */
final class HoloMap implements AutoCloseable {

    /** What is light alone: the floor, the lines, the rings, the boxes of what is no block. */
    private final ViewportScene light = new ViewportScene();
    private final KeptScenePaint lightPaint = new KeptScenePaint();
    /* The kinds of machine it shows, each made once and kept from one telling of the Map to the next. */
    private final Map<Kind, HoloMachine> kinds = new HashMap<>();
    private final List<Drawn> machines = new ArrayList<>();
    private final List<HoloLabel> labels = new ArrayList<>();
    private double @Nullable [] box;
    private double letters;
    private @Nullable NetworkMapPayload madeOf;
    private List<NetworkNodeInfo> namedBy = List.of();

    /* The floors, the top one first. */
    private static final int OUT = 0;
    private static final int MIDDLE = 1;
    private static final int FOOT = 2;
    private static final int FLOORS = 3;
    /* Past this many of a kind on a floor they stand as one, with how many they are. */
    private static final int MOST_OF_A_KIND = 12;
    /* How much larger than its like the Mainframe is, and how wide and tall a thing with no block is drawn. */
    private static final double MAINFRAME_LARGER = 1.15;
    private static final double BLANK = 0.8;
    /* The ring round the Mainframe's foot, which its lines come to, and the sides it is drawn with. */
    private static final double RING_X = 1.05;
    private static final double RING_Z = 0.95;
    private static final int RING_SIDES = 32;
    /* A letter's size in blocks at the full width, a name's row in the font's pixels, and how far under it stands. */
    private static final float LETTER = 0.012F;
    private static final int NAME_ROW = 11;
    private static final double NAME_UNDER = 0.05;
    private static final int LEAST_NAMED = 24;
    /* The width of a projection, in blocks, from which its names are whole letters, and the least they become. */
    private static final double FULL_AT = 3.0;
    private static final double LEAST_LETTER = 0.5;

    /**
     * Takes the Map and its machines' names in, for a room that wide, tall and deep in blocks, making the volume anew
     * only when either changed.
     */
    void take(@Nullable final NetworkMapPayload map, final List<NetworkNodeInfo> nodes, final double wide,
              final double tall, final double deep) {
        if (map == null || map.equals(this.madeOf) && nodes.equals(this.namedBy)) {
            return;
        }
        this.madeOf = map;
        this.namedBy = List.copyOf(nodes);
        this.light.clear();
        this.labels.clear();
        this.machines.clear();
        this.box = null;
        this.make(map, wide, tall, deep);
        this.light.touched();
        // A kind no machine is of any more is let go.
        this.kinds.entrySet().removeIf(kind -> {
            final boolean gone = this.machines.stream().noneMatch(one -> one.as() == kind.getValue());
            if (gone) {
                kind.getValue().close();
            }
            return gone;
        });
    }

    List<Drawn> machines() {
        return this.machines;
    }

    ViewportScene light() {
        return this.light;
    }

    KeptScenePaint lightPaint() {
        return this.lightPaint;
    }

    List<HoloLabel> labels() {
        return this.labels;
    }

    /** The size of its names' letters, in the volume's own units. */
    float letters() {
        return (float) this.letters;
    }

    /** The room the volume takes, its low corner and its high one; null for a Map with nothing on it. */
    double @Nullable [] box() {
        return this.box;
    }

    @Override
    public void close() {
        this.kinds.values().forEach(HoloMachine::close);
        this.kinds.clear();
        this.lightPaint.close();
    }

    private void make(final NetworkMapPayload map, final double wide, final double tall, final double deep) {
        final List<List<Thing>> floors = this.things(map);
        if (floors.stream().allMatch(List::isEmpty)) {
            return;
        }
        final double letter = LETTER * Math.clamp(wide / FULL_AT, LEAST_LETTER, 1.0);
        final HoloMapLayout.Floors stood = HoloMapLayout.stand(floors.get(OUT).size(), floors.get(MIDDLE).size(),
                floors.get(FOOT).size(), wide, tall, deep, letter * NAME_ROW);
        this.letters = letter / stood.scale();
        final int room = (int) ((HoloMapLayout.SLOT - 0.15) / this.letters);
        final Map<String, Placed> places = new HashMap<>();
        final List<Placed> all = new ArrayList<>();
        Placed main = null;
        int next = 0;
        for (final List<Thing> floor : floors) {
            for (final Thing thing : floor) {
                // Whoever looks stands at the volume's low side in depth.
                final HoloMapLayout.Stand at = stood.stands().get(next++);
                final Placed placed = this.place(thing, new HoloMapLayout.Stand(-at.x(), at.y(), -at.z()));
                all.add(placed);
                thing.ids().forEach(id -> places.put(id, placed));
                main = thing.kind() == NetworkNodeInfo.KIND_MAINFRAME ? placed : main;
            }
        }
        for (final Placed placed : all) {
            this.tie(placed, places.get(placed.thing().parent()), main);
            this.name(placed, room);
        }
        if (main != null) {
            this.ring(main);
        }
        final double half = Math.max(stood.wide(), 2 * HoloMapLayout.SLOT) / 2.0;
        final int side = (int) Math.ceil(half);
        final int out = (int) Math.ceil(HoloMapLayout.DEEP / 2.0);
        this.light.floor(new ViewportScene.Floor(-side, -out, side, out, 0));
        this.box = new double[] {-half, 0.0, -HoloMapLayout.DEEP / 2.0, half, stood.tall(), HoloMapLayout.DEEP / 2.0};
    }

    /* Stands a thing in its place: as its block, or as a box of light when it is none or not known. */
    private Placed place(final Thing thing, final HoloMapLayout.Stand at) {
        final BlockState state = thing.block() == 0 ? null : Block.stateById(thing.block());
        final double larger = thing.kind() == NetworkNodeInfo.KIND_MAINFRAME ? MAINFRAME_LARGER : 1.0;
        final Placed placed;
        if (state == null || state.isAir()) {
            placed = new Placed(thing, at, BLANK, BLANK, BLANK);
            this.light.box(around(placed, 0.0, thing.wrong() ? HoloColours.alert() : HoloColours.cast(), true));
            return placed;
        }
        final HoloMachine machine = this.kinds.computeIfAbsent(new Kind(state, thing.off()),
                kind -> new HoloMachine(kind.state(), kind.off()));
        this.machines.add(new Drawn(machine, at.x(), at.y(), at.z(), larger));
        placed = new Placed(thing, at, machine.wide() * larger, machine.tall() * larger, machine.deep() * larger);
        if (thing.wrong()) {
            this.light.box(around(placed, 0.06, HoloColours.alert(), false));
        }
        return placed;
    }

    /* The line from a machine to what it hangs from, the Mainframe when that is nothing on the Map, and its pulses. */
    private void tie(final Placed placed, @Nullable final Placed parent, @Nullable final Placed main) {
        final Placed to = parent == null || parent == placed ? main : parent;
        if (to == null || to == placed) {
            return;
        }
        final double[] from = {placed.at().x(), 0.0, placed.at().z()};
        final double[] end = {to.at().x(), 0.0, to.at().z()};
        final double rise = placed.at().y() - to.at().y();
        // From the head of what stands lower, from under the name of what stands higher, from the side of its like.
        from[1] = rise > 1.0 ? placed.at().y() - NAME_ROW * this.letters - NAME_UNDER : rise < -1.0
                ? placed.at().y() + placed.tall() : placed.at().y();
        end[1] = rise > 1.0 ? to.at().y() + to.tall() : to.at().y();
        if (to == main && rise <= 1.0) {
            final double angle = Math.atan2((from[2] - end[2]) / RING_Z, (from[0] - end[0]) / RING_X);
            end[0] += Math.cos(angle) * RING_X;
            end[2] += Math.sin(angle) * RING_Z;
        }
        this.light.line(new ViewportScene.Line(from[0], from[1], from[2], end[0], end[1], end[2], HoloColours.cast()));
        if (placed.thing().load() > 0) {
            this.light.pulse(new ViewportScene.Pulse(new double[] {from[0], from[1], from[2], end[0], end[1], end[2]},
                    1.5 + placed.thing().load() / 25.0, placed.thing().ids().getFirst().hashCode() % 7,
                    HoloColours.pulse()));
        }
    }

    /* A thing's name under it, as much of it as its place has room for; in a volume too small for names, only some. */
    private void name(final Placed placed, final int room) {
        final Thing thing = placed.thing();
        final boolean told = thing.wrong() || thing.kind() == NetworkNodeInfo.KIND_MAINFRAME;
        if (thing.name().isEmpty() || room < LEAST_NAMED && !told) {
            return;
        }
        this.labels.add(new HoloLabel(placed.at().x(), placed.at().y() - NAME_UNDER,
                placed.at().z() - placed.deep() / 2.0, HoloWords.cut(thing.name(), Math.max(room, LEAST_NAMED)),
                thing.wrong() ? HoloColours.alert() | 0xFF << 24 : HoloColours.ink(), told ? 0 : 1));
    }

    private void ring(final Placed main) {
        for (int i = 0; i < RING_SIDES; i++) {
            final double from = 2 * Math.PI * i / RING_SIDES;
            final double to = 2 * Math.PI * (i + 1) / RING_SIDES;
            this.light.line(new ViewportScene.Line(main.at().x() + Math.cos(from) * RING_X, main.at().y(),
                    main.at().z() + Math.sin(from) * RING_Z, main.at().x() + Math.cos(to) * RING_X, main.at().y(),
                    main.at().z() + Math.sin(to) * RING_Z, HoloColours.cast()));
        }
    }

    private static ViewportScene.Box around(final Placed placed, final double past, final int colour,
                                            final boolean filled) {
        return new ViewportScene.Box(placed.at().x() - placed.wide() / 2.0 - past, placed.at().y(),
                placed.at().z() - placed.deep() / 2.0 - past, placed.at().x() + placed.wide() / 2.0 + past,
                placed.at().y() + placed.tall() + past, placed.at().z() + placed.deep() / 2.0 + past, colour, filled,
                null);
    }

    /*
     * What stands on each floor. A rack stands once, however many servers are in it, named by the first of them that
     * wants looking at; and more than a dozen of one kind in one place of the network stand as one, with their count.
     */
    private List<List<Thing>> things(final NetworkMapPayload map) {
        final Map<String, NetworkNodeInfo> byId = new HashMap<>();
        this.namedBy.forEach(node -> byId.put(node.id(), node));
        final Map<String, Thing> byPlace = new LinkedHashMap<>();
        for (final NetworkMapPayload.Node node : map.nodes()) {
            final NetworkNodeInfo info = byId.get(node.id());
            final boolean wrong = node.state() == NetworkMapPayload.STATE_BUSY
                    || node.state() == NetworkMapPayload.STATE_DOWN;
            byPlace.merge(node.pos() == NetworkMapPayload.NO_PLACE ? node.id() : Long.toString(node.pos()),
                    new Thing(List.of(node.id()), info == null ? NetworkNodeInfo.KIND_PC : info.kind(),
                            info == null ? "" : info.displayName(), node.parent(), node.block(), wrong,
                            node.state() == NetworkMapPayload.STATE_OFF, node.load()), Thing::with);
        }
        final Map<String, List<Thing>> gathered = new LinkedHashMap<>();
        byPlace.values().stream().sorted(Comparator.comparingInt((Thing thing) -> order(thing.kind()))
                .thenComparing(Thing::name)).forEach(thing -> gathered.computeIfAbsent(thing.kind() + " "
                + thing.parent(), any -> new ArrayList<>()).add(thing));
        final List<List<Thing>> floors = new ArrayList<>();
        for (int floor = 0; floor < FLOORS; floor++) {
            floors.add(new ArrayList<>());
        }
        gathered.values().forEach(like -> {
            final List<Thing> on = floors.get(floorOf(like.getFirst().kind()));
            if (like.size() > MOST_OF_A_KIND) {
                on.add(like.stream().reduce(Thing::with).orElseThrow().named(GameText.resolve(PartsTexts.COUNTED.with(
                        like.getFirst().name(), like.size()))));
            } else {
                on.addAll(like);
            }
        });
        map.peers().forEach(peer -> floors.get(OUT).add(new Thing(List.of("peer " + peer.name()),
                NetworkNodeInfo.KIND_WAN_GATEWAY, peer.name(), peer.gateway(), 0, false, false, 0)));
        return floors;
    }

    private static int floorOf(final int kind) {
        return switch (kind) {
            case NetworkNodeInfo.KIND_WAN_GATEWAY -> OUT;
            case NetworkNodeInfo.KIND_MAINFRAME, NetworkNodeInfo.KIND_SUBFRAME, NetworkNodeInfo.KIND_SUPERCOMPUTER,
                    NetworkNodeInfo.KIND_SUPERCOMPUTER_NODE, NetworkNodeInfo.KIND_SERVER,
                    NetworkNodeInfo.KIND_CLUSTER_MANAGEMENT, NetworkNodeInfo.KIND_CRAFTING -> MIDDLE;
            default -> FOOT;
        };
    }

    /* The Mainframe first, for the very middle, then what lends to it, then the servers, and the rest as they come. */
    private static int order(final int kind) {
        return switch (kind) {
            case NetworkNodeInfo.KIND_MAINFRAME -> 0;
            case NetworkNodeInfo.KIND_SUBFRAME -> 1;
            case NetworkNodeInfo.KIND_SUPERCOMPUTER -> 2;
            case NetworkNodeInfo.KIND_SERVER -> 3;
            default -> 4 + kind;
        };
    }

    /**
     * A machine as it is drawn.
     *
     * @param as     its kind
     * @param x      the middle of its foot
     * @param y      its foot's height
     * @param z      the middle of its foot, in depth
     * @param larger how much larger than its like it is drawn
     */
    record Drawn(HoloMachine as, double x, double y, double z, double larger) {
    }

    /* A kind of machine: its block, and whether it is off, which draws it pale. */
    private record Kind(BlockState state, boolean off) {
    }

    /* A thing on its place, and the room it takes there. */
    private record Placed(Thing thing, HoloMapLayout.Stand at, double wide, double tall, double deep) {
    }

    /* A machine, or several that stand as one. */
    private record Thing(List<String> ids, int kind, String name, String parent, int block, boolean wrong, boolean off,
                         int load) {

        /* The two as one thing: named by the one that wants looking at, working as hard as the harder. */
        Thing with(final Thing other) {
            final List<String> both = new ArrayList<>(this.ids);
            both.addAll(other.ids);
            final Thing first = other.wrong && !this.wrong ? other : this;
            return new Thing(List.copyOf(both), this.kind, first.name, this.parent, this.block,
                    this.wrong || other.wrong, this.off && other.off, Math.max(this.load, other.load));
        }

        Thing named(final String other) {
            return new Thing(this.ids, this.kind, other, this.parent, this.block, this.wrong, this.off, this.load);
        }
    }
}
