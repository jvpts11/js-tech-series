/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.diagram.network;

import dev.jstech.computers.diagram.Drawing;
import dev.jstech.computers.diagram.Drawing.Line;
import dev.jstech.computers.diagram.Drawing.Shape;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/**
 * A drawing of a network: its machines, gathered in boxes, and the runs of cable between them, the real ones and the
 * ones only drawn; which machines are left off when a run is cut, and the shortest new run that would keep them on
 * (computers/docs/design/programs.md). Pure.
 */
public final class NetworkDrawing {

    public static final String MACHINE = "machine";
    /** A place where cables meet, which is not drawn. */
    public static final String MEETING = "meeting";
    /** Machines kept together: a rack's, or those that do the same. */
    public static final String BOX = "box";
    /** Another network, past a gateway. */
    public static final String CLOUD = "cloud";
    public static final String NOTE = "note";

    /** What a machine is known by on its network. */
    public static final String NODE = "node";
    public static final String NAME = "name";
    /** What kind of machine it is, by the number the network tells it by. */
    public static final String KIND = "kind";
    public static final String ERA = "era";
    /** Where it stands: three numbers. */
    public static final String PLACE = "place";
    /** The box a machine or a network is in, by its shape's number. */
    public static final String IN = "in";
    /** Whether a box is one machine alone, drawn with no box round it. */
    public static final String ALONE = "alone";
    /** Whether a machine or a run is only drawn: nobody built it. */
    public static final String DRAWN = "drawn";
    /** The item one only drawn is built with. */
    public static final String ITEM = "item";
    /** The services it runs, and how many items it keeps. */
    public static final String SERVES = "serves";
    public static final String KEEPS = "keeps";
    /** What goes through it, in items a tick. */
    public static final String TRAFFIC = "traffic";

    /** The runs: a real one, and one only drawn. What a line says: its cable and how many blocks. */
    public static final String RUN = "run";
    /** The number a Mainframe's kind goes by. */
    public static final int MAINFRAME = 0;

    /** How wide a machine's name is written, which its box makes room for. */
    public static final String WIDE = "wide";

    /** How large a machine is drawn, with its name under it. */
    public static final int CELL_W = 44;
    public static final int CELL_H = 28;
    private static final int BOX_TOP = 11;
    /* The widest a machine may be for its name, and the room for the lines under a row of machines and of boxes. */
    private static final int WIDEST = 92;
    private static final int UNDER_ONE = 26;
    private static final int UNDER_BOXES = 42;
    private static final int LEFT = 8;
    private static final int GAP = 14;
    private static final int ACROSS = 4;

    private NetworkDrawing() {
    }

    /** The cable of a run, by its name, or empty for none. */
    public static String cable(final Line run) {
        return run.says().contains(" ") ? run.says().substring(0, run.says().indexOf(' ')) : run.says();
    }

    /** How many blocks a run is. */
    public static int blocks(final Line run) {
        try {
            return Integer.parseInt(run.says().substring(run.says().indexOf(' ') + 1));
        } catch (final NumberFormatException none) {
            return 0;
        }
    }

    public static Line run(final int from, final int to, final String cable, final int blocks, final boolean drawn) {
        return new Line(from, to, drawn ? DRAWN : RUN, cable + " " + blocks);
    }

    @Nullable
    public static Shape mainframe(final Drawing drawing) {
        return drawing.of(MACHINE).stream().filter(one -> (int) one.number(KIND, -1) == MAINFRAME).findFirst()
                .orElse(null);
    }

    /** What is in a box: its machines, and the networks past it. */
    public static List<Shape> in(final Drawing drawing, final Shape box) {
        final String id = Integer.toString(box.id());
        // By when they came in: the one touched last is on top of the others, and must not change places for it.
        return drawing.shapes().stream().filter(one -> one.says(IN).equals(id))
                .sorted(Comparator.comparingInt(Shape::id)).toList();
    }

    @Nullable
    public static Shape boxOf(final Drawing drawing, final Shape machine) {
        return drawing.shape((int) machine.number(IN, -1));
    }

    // what falls

    /** The machines the Mainframe no longer reaches with those runs cut; none in a drawing with no Mainframe. */
    public static List<Shape> off(final Drawing drawing, final Collection<Line> cut) {
        final Shape root = mainframe(drawing);
        if (root == null) {
            return List.of();
        }
        final Set<Integer> reached = ways(drawing, root, cut).keySet();
        return drawing.of(MACHINE).stream().filter(one -> one != root && !reached.contains(one.id())
                && connected(drawing, one)).toList();
    }

    /* Whether any cable leads to a machine at all: one on the air, or only drawn, falls with none. */
    private static boolean connected(final Drawing drawing, final Shape machine) {
        return drawing.lines().stream().anyMatch(one -> one.from() == machine.id() || one.to() == machine.id());
    }

    /* The run each place is reached by, going out from the Mainframe; its own has none. */
    private static Map<Integer, Line> ways(final Drawing drawing, final Shape root, final Collection<Line> cut) {
        final Map<Integer, List<Line>> at = new HashMap<>();
        for (final Line line : drawing.lines()) {
            if (!cut.contains(line)) {
                at.computeIfAbsent(line.from(), none -> new ArrayList<>()).add(line);
                at.computeIfAbsent(line.to(), none -> new ArrayList<>()).add(line);
            }
        }
        final Map<Integer, Line> out = new LinkedHashMap<>();
        final Deque<Integer> next = new ArrayDeque<>(List.of(root.id()));
        out.put(root.id(), null);
        while (!next.isEmpty()) {
            final int here = next.poll();
            for (final Line line : at.getOrDefault(here, List.of())) {
                final int there = line.from() == here ? line.to() : line.from();
                if (!out.containsKey(there)) {
                    out.put(there, line);
                    next.add(there);
                }
            }
        }
        return out;
    }

    /**
     * How a box hangs from another, as the drawing shows it: one line for all the cable between them.
     *
     * @param box    the box farther from the Mainframe
     * @param parent the one before it
     * @param cable  the cable at its end
     * @param blocks how long the way is
     * @param runs   the runs of the way, from the box's end
     * @param drawn  whether some of it is only drawn
     */
    public record Way(Shape box, Shape parent, String cable, int blocks, List<Line> runs, boolean drawn) {
    }

    /** Every box's way to the one before it, on the shortest way to the Mainframe: by real cable where there is any. */
    public static List<Way> ways(final Drawing drawing) {
        final Shape root = mainframe(drawing);
        if (root == null) {
            return List.of();
        }
        final List<Way> out = new ArrayList<>(ways(drawing, root, ways(drawing, root, drawing.lines().stream()
                .filter(one -> one.kind().equals(DRAWN)).toList())));
        final Set<Integer> there = new HashSet<>();
        out.forEach(one -> there.add(one.box().id()));
        ways(drawing, root, ways(drawing, root, List.of())).stream().filter(one -> !there.contains(one.box().id()))
                .forEach(out::add);
        return out;
    }

    private static List<Way> ways(final Drawing drawing, final Shape root, final Map<Integer, Line> ways) {
        final List<Way> out = new ArrayList<>();
        for (final Shape box : drawing.of(BOX)) {
            final Shape first = in(drawing, box).stream().filter(one -> ways.get(one.id()) != null)
                    .min((one, other) -> Integer.compare(far(ways, one.id()), far(ways, other.id()))).orElse(null);
            if (first == null || box == boxOf(drawing, root)) {
                continue;
            }
            final List<Line> runs = new ArrayList<>();
            int at = first.id();
            Shape parent = null;
            while (parent == null && ways.get(at) != null) {
                final Line line = ways.get(at);
                runs.add(line);
                at = line.from() == at ? line.to() : line.from();
                final Shape there = drawing.shape(at);
                final Shape theirs = there == null || !there.type().equals(MACHINE) ? null : boxOf(drawing, there);
                parent = theirs == null || theirs == box ? null : theirs;
            }
            if (parent != null) {
                out.add(new Way(box, parent, runs.stream().map(NetworkDrawing::cable).filter(one -> !one.isEmpty())
                        .findFirst().orElse(""), runs.stream().mapToInt(NetworkDrawing::blocks).sum(),
                        List.copyOf(runs), runs.stream().anyMatch(one -> one.kind().equals(DRAWN))));
            }
        }
        return out;
    }

    private static int far(final Map<Integer, Line> ways, final int from) {
        int out = 0;
        int at = from;
        while (ways.get(at) != null && out < ways.size()) {
            final Line line = ways.get(at);
            at = line.from() == at ? line.to() : line.from();
            out++;
        }
        return out;
    }

    /** The run to cut for a box to fall whole: the nearest to it whose cut leaves all its machines off. */
    public static Line cutFor(final Drawing drawing, final Way way) {
        final List<Shape> machines = in(drawing, way.box()).stream().filter(one -> one.type().equals(MACHINE)
                && connected(drawing, one)).toList();
        for (final Line run : way.runs()) {
            if (blocks(run) > 0 && off(drawing, List.of(run)).containsAll(machines)) {
                return run;
            }
        }
        return way.runs().stream().filter(one -> blocks(one) > 0).findFirst().orElse(way.runs().getFirst());
    }

    /**
     * A new run that would keep on what a cut leaves off.
     *
     * @param from   the machine still on that it begins at
     * @param to     the one left off that it goes to
     * @param blocks how many blocks of cable it takes
     */
    public record Help(Shape from, Shape to, int blocks) {
    }

    /** The shortest one, or null where nobody knows where the machines stand. */
    @Nullable
    public static Help help(final Drawing drawing, final List<Shape> off) {
        Help best = null;
        for (final Shape on : drawing.of(MACHINE)) {
            if (off.contains(on) || place(on) == null || on.says(DRAWN).equals("1")) {
                continue;
            }
            for (final Shape lost : off) {
                final int[] one = place(on);
                final int[] other = place(lost);
                if (other != null) {
                    final int blocks = Math.max(1, Math.abs(one[0] - other[0]) + Math.abs(one[1] - other[1])
                            + Math.abs(one[2] - other[2]) - 1);
                    if (best == null || blocks < best.blocks()) {
                        best = new Help(on, lost, blocks);
                    }
                }
            }
        }
        return best;
    }

    /** Where a machine stands, or null for one that says nowhere. */
    public static int @Nullable [] place(final Shape machine) {
        final String[] parts = machine.says(PLACE).split(" ");
        try {
            return parts.length < 3 ? null : new int[] {Integer.parseInt(parts[0]), Integer.parseInt(parts[1]),
                Integer.parseInt(parts[2])};
        } catch (final NumberFormatException none) {
            return null;
        }
    }

    // where it all goes

    /** Gives each box the size its machines take and puts them in it. */
    public static void fill(final Drawing drawing) {
        for (final Shape box : drawing.of(BOX)) {
            final List<Shape> all = in(drawing, box);
            final boolean alone = !box.says(ALONE).isEmpty();
            final int across = all.size() <= ACROSS ? Math.max(1, all.size())
                    : Math.min(2 * ACROSS, Math.max(ACROSS, (int) Math.ceil(Math.sqrt(all.size()))));
            final int rows = Math.max(1, (all.size() + across - 1) / across);
            final int cell = (int) all.stream().mapToDouble(one -> one.number(WIDE, 0) + 5).max().orElse(0);
            final int wide = Math.max(CELL_W, Math.min(WIDEST, cell));
            box.size(across * wide + (alone ? 0 : 6), rows * CELL_H + (alone ? 0 : BOX_TOP + 3));
            for (int i = 0; i < all.size(); i++) {
                all.get(i).size(wide, CELL_H);
                all.get(i).move(box.x() + (alone ? 0 : 3) + i % across * wide,
                        box.y() + (alone ? 0 : BOX_TOP) + i / across * CELL_H);
            }
        }
    }

    /** Lays the boxes out: the Mainframe's on top, those that hang from it in the row under it, and so on. */
    public static void arrange(final Drawing drawing, final int across) {
        fill(drawing);
        final Shape root = mainframe(drawing);
        final Shape top = root == null ? null : boxOf(drawing, root);
        final Map<Integer, Integer> deep = new HashMap<>();
        final List<Way> ways = ways(drawing);
        if (top != null) {
            deep.put(top.id(), 0);
        }
        for (int round = 0; round <= ways.size(); round++) {
            for (final Way way : ways) {
                if (deep.containsKey(way.parent().id())) {
                    deep.putIfAbsent(way.box().id(), deep.get(way.parent().id()) + 1);
                }
            }
        }
        final int last = deep.values().stream().mapToInt(Integer::intValue).max().orElse(0) + 1;
        int y = LEFT;
        for (int level = 0; level <= last; level++) {
            final int now = level;
            final List<Shape> row = drawing.of(BOX).stream()
                    .filter(one -> deep.getOrDefault(one.id(), last) == now).toList();
            y = row(row, y, across);
        }
        fill(drawing);
    }

    private static int row(final List<Shape> all, final int top, final int across) {
        int y = top;
        List<Shape> line = new ArrayList<>();
        final List<List<Shape>> lines = new ArrayList<>();
        int wide = 0;
        for (final Shape box : all) {
            if (!line.isEmpty() && wide + box.w() + GAP > across - 2 * LEFT) {
                lines.add(line);
                line = new ArrayList<>();
                wide = 0;
            }
            line.add(box);
            wide += box.w() + GAP;
        }
        if (!line.isEmpty()) {
            lines.add(line);
        }
        for (final List<Shape> one : lines) {
            final int whole = one.stream().mapToInt(Shape::w).sum();
            final int spare = Math.max(GAP, (across - whole) / (one.size() + 1));
            int x = Math.max(LEFT, spare);
            int tall = 0;
            for (final Shape box : one) {
                box.move(x, y);
                x += box.w() + spare;
                tall = Math.max(tall, box.h());
            }
            y += tall + (tall <= CELL_H ? UNDER_ONE : UNDER_BOXES);
        }
        return y;
    }

    /** The machines a set of shapes are, each once. */
    public static Set<Integer> ids(final Collection<Shape> all) {
        final Set<Integer> out = new HashSet<>();
        all.forEach(one -> out.add(one.id()));
        return out;
    }
}
