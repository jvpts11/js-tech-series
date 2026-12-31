/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.operation.payload.NetworkMapPayload;
import dev.jstech.computers.operation.payload.NetworkNodeInfo;
import dev.jstech.computers.wireless.WirelessStandard;
import dev.jstech.core.client.machine.MachineArt;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import org.jetbrains.annotations.Nullable;

/**
 * The Map as a floor plan: the machines of one floor where they truly stand, north up, with the land's own numbers
 * along the edges, how far the Wi-Fi reaches and where the player is. Machines that would lie on one another are drawn
 * as one stack with their number, which a click spreads out.
 */
final class NetMapFloor {

    private final NetManagerModel model;
    private final NetMapPage map;
    private final Set<String> opened = new HashSet<>();
    /* The floor shown, by its height; every one when none is chosen. */
    @Nullable
    private Integer height;
    private List<Integer> floors = List.of();

    private static final int EDGE = 20;
    private static final int TOP = 10;
    private static final int TILE = 18;
    private static final int CHUNK = 16;
    /* Machines whose floors lie within this many blocks stand on one. */
    private static final int STOREY = 5;
    private static final int MOST_FLOORS = 4;
    /* The largest a block is drawn of itself, in pixels: machines side by side then stand apart. */
    private static final double LARGEST = 16.0;
    private static final int RING_DOTS = 100;
    /* How strongly an access point's reach is laid over the ground, in 255ths. */
    private static final int REACH_ALPHA = 0x1C;
    private static final String[] PLAYER = {"...X...", "..XXX..", "..XXX..", ".XXXXX.", ".XX.XX.", "XX...XX"};
    private static final String[] ARROW = {"..X..", ".XXX.", "XXXXX", "..X..", "..X.."};

    NetMapFloor(final NetManagerModel model, final NetMapPage map) {
        this.model = model;
        this.map = map;
    }

    /** Shows the floor the machine {@code id} stands on. */
    void lookAt(final String id) {
        final NetworkMapPayload places = this.map.places();
        if (places != null) {
            for (final NetworkMapPayload.Node node : places.nodes()) {
                if (node.id().equals(id) && node.pos() != NetworkMapPayload.NO_PLACE && this.floors.size() > 1) {
                    this.height = floorOf(BlockPos.getY(node.pos()), this.floors);
                }
            }
        }
    }

    /** The floors to choose from, as many as {@code room} holds. */
    void heights(final PagePen pen, final int x, final int y, final int room) {
        if (this.floors.size() < 2) {
            return;
        }
        int at = x;
        for (final int floor : this.floors.subList(0, Math.min(MOST_FLOORS, this.floors.size()))) {
            final String name = PagePen.say(NetManagerTexts.AT_HEIGHT.with(floor));
            if (at + pen.smallW(name) + 13 > x + room) {
                return;
            }
            at = pen.chip("map.floor." + floor, at, y, name, this.height != null && this.height == floor,
                    () -> this.height = this.height != null && this.height == floor ? null : floor);
        }
    }

    void render(final PagePen pen, final int x, final int y, final int w, final int h) {
        final NetworkMapPayload places = this.map.places();
        final List<Mark> all = this.marks(places);
        if (all.isEmpty()) {
            pen.small(PagePen.say(NetworkManagerTexts.LOADING), x + 8, y + 8, pen.dim());
            return;
        }
        this.floors = floorsOf(all);
        if (this.height != null && !this.floors.contains(this.height)) {
            this.height = null;
        }
        final List<Mark> shown = all.stream().filter(mark -> this.height == null
                || floorOf(mark.y(), this.floors) == this.height).toList();
        final Frame frame = this.frame(shown, x, y, w, h);
        this.edges(pen, frame, x, y, w, h);
        this.reaches(pen, frame, shown);
        this.cables(pen, frame, shown);
        for (final Map.Entry<String, List<Mark>> pile : piles(shown, frame).entrySet()) {
            this.pile(pen, frame, pile.getKey(), pile.getValue());
        }
        this.player(pen, frame, x, y, w, h);
        this.map.card(pen, x, y, w, h);
    }

    /* Every machine with a place in the world, with where that is. */
    private List<Mark> marks(@Nullable final NetworkMapPayload places) {
        final List<Mark> out = new ArrayList<>();
        if (places == null) {
            return out;
        }
        for (final NetworkMapPayload.Node node : places.nodes()) {
            final NetManagerModel.Machine machine = this.model.machine(node.id());
            if (machine != null && node.pos() != NetworkMapPayload.NO_PLACE) {
                out.add(new Mark(machine, BlockPos.getX(node.pos()), BlockPos.getY(node.pos()),
                        BlockPos.getZ(node.pos())));
            }
        }
        return out;
    }

    /* The heights machines stand at, those within a storey told as one, the one with the most first. */
    private static List<Integer> floorsOf(final List<Mark> marks) {
        final TreeMap<Integer, Integer> counts = new TreeMap<>();
        marks.forEach(mark -> counts.merge(mark.y(), 1, Integer::sum));
        final Map<Integer, Integer> floors = new LinkedHashMap<>();
        int floor = Integer.MIN_VALUE;
        for (final Map.Entry<Integer, Integer> at : counts.entrySet()) {
            if (floor == Integer.MIN_VALUE || at.getKey() - floor >= STOREY) {
                floor = at.getKey();
            }
            floors.merge(floor, at.getValue(), Integer::sum);
        }
        return floors.entrySet().stream().sorted(Map.Entry.<Integer, Integer>comparingByValue().reversed())
                .map(Map.Entry::getKey).toList();
    }

    private static int floorOf(final int y, final List<Integer> floors) {
        int best = floors.getFirst();
        for (final int floor : floors) {
            if (floor <= y && y - floor < STOREY) {
                return floor;
            }
            best = Math.abs(floor - y) < Math.abs(best - y) ? floor : best;
        }
        return best;
    }

    /* How the land lies in the box: the middle of what is shown at its middle, at whole or halved blocks a pixel. */
    private Frame frame(final List<Mark> marks, final int x, final int y, final int w, final int h) {
        int west = Integer.MAX_VALUE;
        int east = Integer.MIN_VALUE;
        int north = Integer.MAX_VALUE;
        int south = Integer.MIN_VALUE;
        for (final Mark mark : marks) {
            west = Math.min(west, mark.x());
            east = Math.max(east, mark.x());
            north = Math.min(north, mark.z());
            south = Math.max(south, mark.z());
        }
        final double fit = Math.min((w - EDGE - 60.0) / Math.max(1, east - west),
                (h - TOP - 60.0) / Math.max(1, south - north));
        final double each = Math.min(LARGEST, fit) * this.map.zoom();
        return new Frame((west + east) / 2.0 + 0.5, (north + south) / 2.0 + 0.5,
                x + EDGE + (w - EDGE) / 2.0 + this.map.panX(), y + TOP + (h - TOP) / 2.0 + this.map.panY(), each);
    }

    /* A line to every chunk, or to every few when they lie close, with its place written along the edges. */
    private void edges(final PagePen pen, final Frame frame, final int x, final int y, final int w, final int h) {
        int step = CHUNK;
        while (step * frame.each() < 40) {
            step *= 2;
        }
        final int line = PagePen.mix(pen.page(), pen.line(), 0.7);
        final int firstX = Math.floorDiv((int) Math.floor(frame.blockX(x + EDGE)), step) * step;
        for (int block = firstX; frame.px(block) < x + w; block += step) {
            final int at = frame.px(block);
            if (at >= x + EDGE) {
                pen.fill(at, y + TOP, 1, h - TOP, line);
                pen.small(String.valueOf(block), at + 2, y + 2, pen.dim());
            }
        }
        final int firstZ = Math.floorDiv((int) Math.floor(frame.blockZ(y + TOP)), step) * step;
        for (int block = firstZ; frame.pz(block) < y + h; block += step) {
            final int at = frame.pz(block);
            if (at >= y + TOP) {
                pen.fill(x + EDGE, at, w - EDGE, 1, line);
                pen.small(String.valueOf(block), x + 2, at + 2, pen.dim());
            }
        }
        final int length = (int) Math.round(step * frame.each());
        final int foot = y + h - 8;
        pen.fill(x + w - 12 - length, foot, length, 2, pen.ink());
        pen.fill(x + w - 12 - length, foot - 2, 1, 6, pen.ink());
        pen.fill(x + w - 13, foot - 2, 1, 6, pen.ink());
        pen.smallMid(PagePen.say(NetManagerTexts.BLOCKS.with(step)), x + w - 12 - length / 2, foot - 10, pen.dim());
        pen.fill(x + w - 26, y + 14, 18, 24, pen.page());
        pen.outline(x + w - 26, y + 14, 18, 24, pen.line());
        pen.smallMid(PagePen.say(NetManagerTexts.NORTH), x + w - 17, y + 17, pen.ink());
        pen.glyph(ARROW, x + w - 19, y + 27, NetManagerPalette.get().bad());
    }

    /* How far each Access Point reaches: a tint over the land with a dotted edge. */
    private void reaches(final PagePen pen, final Frame frame, final List<Mark> marks) {
        final int colour = NetManagerPalette.get().air();
        for (final Mark mark : marks) {
            if (mark.machine().node().kind() != NetworkNodeInfo.KIND_ACCESS_POINT || !mark.machine().up()) {
                continue;
            }
            final double radius = WirelessStandard.byName(mark.machine().node().detail()).reachBlocks()
                    * frame.each();
            final int cx = frame.px(mark.x());
            final int cz = frame.pz(mark.z());
            for (int row = (int) -radius; row <= radius; row++) {
                final int half = (int) Math.sqrt(Math.max(0.0, radius * radius - (double) row * row));
                pen.fill(cx - half, cz + row, 2 * half, 1, MachineArt.alpha(colour, REACH_ALPHA));
            }
            for (int i = 0; i < RING_DOTS; i += 2) {
                final double turn = 2 * Math.PI * i / RING_DOTS;
                pen.fill(cx + (int) Math.round(Math.cos(turn) * radius), cz + (int) Math.round(Math.sin(turn) * radius),
                        2, 2, colour);
            }
        }
    }

    /* Each machine's cable to the Mainframe, along the land's own lines; the air is told by the reach alone. */
    private void cables(final PagePen pen, final Frame frame, final List<Mark> marks) {
        Mark main = null;
        for (final Mark mark : marks) {
            if (mark.machine().node().kind() == NetworkNodeInfo.KIND_MAINFRAME) {
                main = mark;
            }
        }
        if (main == null) {
            return;
        }
        final int mx = frame.px(main.x());
        final int mz = frame.pz(main.z());
        for (final Mark mark : marks) {
            if (mark == main || mark.machine().node().link().wifi() != null) {
                continue;
            }
            final int[][] run = {{mx, mz}, {frame.px(mark.x()), mz}, {frame.px(mark.x()), frame.pz(mark.z())}};
            final NetMapPage.Cable cable = NetMapPage.cableOf(mark.machine());
            NetMapPage.run(pen, run, cable);
            NetMapPage.flow(pen, run, cable, mark.machine().row() == null ? 0
                    : NetMapPage.dotsOf(mark.machine().row().traffic()));
        }
    }

    /* Machines whose tiles would cover one another, together under the first one's id. */
    private static Map<String, List<Mark>> piles(final List<Mark> marks, final Frame frame) {
        final Map<String, List<Mark>> out = new LinkedHashMap<>();
        for (final Mark mark : marks) {
            String home = mark.machine().id();
            for (final Map.Entry<String, List<Mark>> pile : out.entrySet()) {
                final Mark first = pile.getValue().getFirst();
                if (Math.abs(frame.px(first.x()) - frame.px(mark.x())) < TILE + 2
                        && Math.abs(frame.pz(first.z()) - frame.pz(mark.z())) < TILE + 2) {
                    home = pile.getKey();
                    break;
                }
            }
            out.computeIfAbsent(home, any -> new ArrayList<>()).add(mark);
        }
        return out;
    }

    private void pile(final PagePen pen, final Frame frame, final String id, final List<Mark> marks) {
        final Mark first = marks.getFirst();
        final int px = frame.px(first.x());
        final int pz = frame.pz(first.z());
        if (marks.size() == 1) {
            this.tile(pen, px, pz, first.machine());
            this.label(pen, px, pz, nameOf(first.machine()));
            pen.spot("map.machine." + first.machine().id(), px - 9, pz - 9, TILE, TILE,
                    () -> this.map.press(first.machine().id()));
            return;
        }
        if (this.opened.contains(id)) {
            // Spread out in a grid round where they stand, a press on the frame gathering them again.
            final int across = (int) Math.ceil(Math.sqrt(marks.size()));
            final int down = (marks.size() + across - 1) / across;
            final int wide = across * 44 + 6;
            final int high = down * 34 + 6;
            pen.fill(px - wide / 2, pz - high / 2, wide, high, pen.page());
            pen.outline(px - wide / 2, pz - high / 2, wide, high, pen.accent());
            pen.spot("map.stack." + id, px - wide / 2, pz - high / 2, wide, high, () -> this.opened.remove(id));
            for (int i = 0; i < marks.size(); i++) {
                final NetManagerModel.Machine machine = marks.get(i).machine();
                final int tx = px - wide / 2 + 25 + i % across * 44;
                final int tz = pz - high / 2 + 13 + i / across * 34;
                this.tile(pen, tx, tz, machine);
                pen.smallMid(pen.cut(nameOf(machine), 42), tx, tz + 11, pen.ink());
                pen.spot("map.machine." + machine.id(), tx - 9, tz - 9, TILE, TILE,
                        () -> this.map.press(machine.id()));
            }
            return;
        }
        final int colour = NetManagerPalette.kind(first.machine().node().kind());
        for (int back = 2; back > 0; back--) {
            pen.fill(px - 9 + back * 2, pz - 9 - back * 2, TILE, TILE, pen.page());
            pen.outline(px - 9 + back * 2, pz - 9 - back * 2, TILE, TILE, colour);
        }
        this.tile(pen, px, pz, first.machine());
        final NetDevicesPage.Group group = NetDevicesPage.Group.of(first.machine().node().kind());
        this.label(pen, px, pz, PagePen.say(NetManagerTexts.STACK_OF.with(group.title(), marks.size())));
        pen.spot("map.stack." + id, px - 9, pz - 13, TILE + 4, TILE + 4, () -> this.opened.add(id));
    }

    private void tile(final PagePen pen, final int x, final int z, final NetManagerModel.Machine machine) {
        final int colour = NetManagerPalette.kind(machine.node().kind());
        final boolean picked = machine.id().equals(this.model.picked());
        if (picked) {
            pen.fill(x - 12, z - 12, TILE + 6, TILE + 6, PagePen.mix(colour, pen.page(), 0.5));
        }
        pen.fill(x - 9, z - 9, TILE, TILE, pen.page());
        pen.outline(x - 9, z - 9, TILE, TILE, colour);
        MachinePictures.draw(pen.graphics(), x - 8, z - 8, machine.node().kind(), machine.era(), pen.skin());
        pen.fill(x + 5, z + 5, 4, 4, NetMapPage.tone(machine));
        this.map.drawn(pen, machine, x, z);
    }

    private void label(final PagePen pen, final int x, final int z, final String words) {
        final int wide = pen.smallW(words) + 6;
        pen.fill(x - wide / 2, z + 11, wide, 10, pen.page());
        pen.outline(x - wide / 2, z + 11, wide, 10, pen.line());
        pen.smallMid(words, x, z + 13, pen.ink());
    }

    private void player(final PagePen pen, final Frame frame, final int x, final int y, final int w, final int h) {
        final LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        final int px = frame.px(player.getBlockX());
        final int pz = frame.pz(player.getBlockZ());
        if (px < x + EDGE || px > x + w - 12 || pz < y + TOP || pz > y + h - 8) {
            return;
        }
        final int colour = NetManagerPalette.get().bad();
        pen.glyph(PLAYER, px - 3, pz - 3, colour);
        pen.small(PagePen.say(NetManagerTexts.YOU), px + 7, pz - 3, colour);
    }

    private static String nameOf(final NetManagerModel.Machine machine) {
        return machine.hostname().isEmpty() ? machine.name() : machine.hostname();
    }

    private record Mark(NetManagerModel.Machine machine, int x, int y, int z) {
    }

    /* Where the land lies in the box: the block at its middle, that middle, and how large a block is. */
    private record Frame(double middleX, double middleZ, double atX, double atZ, double each) {

        int px(final double block) {
            return (int) Math.round(this.atX + (block + 0.5 - this.middleX) * this.each);
        }

        int pz(final double block) {
            return (int) Math.round(this.atZ + (block + 0.5 - this.middleZ) * this.each);
        }

        double blockX(final int pixel) {
            return this.middleX + (pixel - this.atX) / this.each;
        }

        double blockZ(final int pixel) {
            return this.middleZ + (pixel - this.atZ) / this.each;
        }
    }
}
