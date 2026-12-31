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
import dev.jstech.computers.diagram.network.NetworkDrawing.Help;
import dev.jstech.computers.diagram.network.NetworkDrawing.Way;
import dev.jstech.computers.diagram.network.NetworkRoutes;
import dev.jstech.computers.operation.payload.NetworkNodeInfo;
import dev.jstech.computers.operation.payload.paradox.ParadoxNetworkPayload;
import dev.jstech.computers.operation.payload.paradox.RequestParadoxNetworkPayload;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.jstechseries.network.DataLine;
import dev.jstech.core.jstechseries.network.DataLink;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.jetbrains.annotations.Nullable;

/** A drawing of a network: its machines and its cables, read or drawn, and what falls when one of them is cut. */
final class ParadoxNetworkPage extends ParadoxPage {

    private List<Way> ways = List.of();
    private boolean trying;
    @Nullable
    private Line cut;
    /** What that cut leaves off, and the shortest run that would keep it on. */
    private List<Shape> off = List.of();
    private Set<Integer> offIds = Set.of();
    @Nullable
    private Help help;
    private boolean asked;
    private long readAt;
    private static final int EDGE = 7;
    private static final int LEGEND_H = 13;
    private static final int ANY_BLOCKS = 16;
    private static final int LONG_ENOUGH = 90;
    private static final int NEAR = 5;
    private static final int PLATE = 16;
    private static final long MINUTE_MS = 60_000L;
    private static final double PERCENT = 100.0;

    ParadoxNetworkPage(final ParadoxApp app, final Drawing drawing, final String path) {
        super(app, drawing, path);
        this.changed();
    }

    // the network's

    /** Has the network the computer is on read, and drawn or brought up to date. */
    void read() {
        this.asked = true;
        this.app().session().send(new RequestParadoxNetworkPayload(this.app().session().host()));
    }

    void told(final ParadoxNetworkPayload now) {
        if (!this.asked) {
            return;
        }
        this.asked = false;
        this.readAt = System.currentTimeMillis();
        this.change(() -> {
            final boolean first = this.drawing().of(NetworkDrawing.BOX).isEmpty();
            final Set<Integer> known = NetworkDrawing.ids(this.drawing().of(NetworkDrawing.BOX));
            ParadoxNetworkReader.take(this.drawing(), now);
            if (this.drawing().title().isBlank()) {
                this.drawing().title(now.told().networkName().isBlank() ? now.told().networkId()
                        : now.told().networkName());
            }
            this.measure();
            if (first) {
                NetworkDrawing.arrange(this.drawing(), this.across());
            } else {
                NetworkDrawing.fill(this.drawing());
                this.drawing().of(NetworkDrawing.BOX).stream().filter(one -> !known.contains(one.id())).forEach(one -> {
                    final int[] at = this.drawing().free(one.w(), one.h(), this.across());
                    one.move(at[0], at[1]);
                });
            }
        });
    }

    @Override
    void example(final String part) {
        if (part.equals("cut")) {
            this.tryIt();
            // The rack's own cable, wherever it stands among them.
            for (int i = 0; i < this.ways.size() && this.off.stream().noneMatch(one -> one.says(NetworkDrawing.NAME)
                    .equals("web-01")); i++) {
                this.another();
            }
        }
    }

    private int across() {
        return Math.max(300, this.board()[2]);
    }

    /* Each machine as wide as its name, for its box to make room. */
    private void measure() {
        for (final Shape one : this.drawing().shapes()) {
            if (one.type().equals(NetworkDrawing.MACHINE) || one.type().equals(NetworkDrawing.CLOUD)) {
                one.say(NetworkDrawing.WIDE, Integer.toString(Math.round(this.app().wide(one.says(
                        NetworkDrawing.NAME)))));
            }
        }
    }

    @Override
    void changed() {
        ParadoxNetworkReader.tidy(this.drawing());
        this.measure();
        NetworkDrawing.fill(this.drawing());
        this.ways = NetworkDrawing.ways(this.drawing());
        if (this.cut != null && !this.drawing().lines().contains(this.cut)) {
            this.cut = null;
        }
        this.cutNow(this.cut);
    }

    @Override
    void moved(final Shape shape, final int x, final int y) {
        final Shape box = shape.type().equals(NetworkDrawing.NOTE) || shape.type().equals(NetworkDrawing.BOX) ? shape
                : NetworkDrawing.boxOf(this.drawing(), shape);
        if (box != null) {
            box.move(box.x() + x, box.y() + y);
            NetworkDrawing.fill(this.drawing());
        }
    }

    // what if

    private void cutNow(@Nullable final Line now) {
        this.cut = now;
        this.off = now == null ? List.of() : NetworkDrawing.off(this.drawing(), List.of(now));
        this.offIds = NetworkDrawing.ids(this.off);
        this.help = this.off.isEmpty() ? null : NetworkDrawing.help(this.drawing(), this.off);
    }

    /** The cables whose cut leaves the most off first, each once. */
    private List<Line> cuts() {
        final Map<Line, Integer> out = new LinkedHashMap<>();
        this.ways.stream().filter(one -> !one.drawn()).map(one -> NetworkDrawing.cutFor(this.drawing(), one)).forEach(
                one -> out.computeIfAbsent(one, line -> NetworkDrawing.off(this.drawing(), List.of(line)).size()));
        return out.entrySet().stream().sorted(Map.Entry.<Line, Integer>comparingByValue().reversed())
                .map(Map.Entry::getKey).toList();
    }

    private void tryIt() {
        this.trying = !this.trying;
        this.pick(null);
        final List<Line> all = this.trying ? this.cuts() : List.of();
        if (this.trying && all.isEmpty()) {
            this.trying = false;
            this.app().tell(PagePen.say(ParadoxNetworkTexts.NO_CABLE));
        }
        this.cutNow(all.isEmpty() ? null : all.getFirst());
    }

    private void another() {
        final List<Line> all = this.cuts();
        if (!all.isEmpty()) {
            this.cutNow(all.get((all.indexOf(this.cut) + 1) % all.size()));
        }
    }

    /* The cable a new run would be of: the one that was cut, or the first of its age that reaches and need not turn. */
    @Nullable
    private DataLink linkFor(final Help now) {
        final DataLink was = this.ways.stream().filter(one -> one.runs().contains(this.cut)).map(Way::cable)
                .map(DataLink::byName).filter(one -> one != null).findFirst().orElse(null);
        if (was == null) {
            return null;
        }
        final int[] from = NetworkDrawing.place(now.from());
        final int[] to = NetworkDrawing.place(now.to());
        final int turns = from == null || to == null ? 0 : (from[0] == to[0] ? 0 : 1) + (from[1] == to[1] ? 0 : 1)
                + (from[2] == to[2] ? 0 : 1);
        return Stream.of(was, new DataLink(DataLine.ACCESS, was.era()), new DataLink(DataLine.BACKBONE, was.era()))
                .filter(one -> one.exists() && one.range() >= now.blocks() && (!one.straight() || turns < 2))
                .findFirst().orElse(was);
    }

    private void addHelp() {
        final Help now = this.help;
        final DataLink link = now == null ? null : this.linkFor(now);
        if (link != null) {
            final Line kept = this.cut;
            this.change(() -> this.drawing().join(NetworkDrawing.run(now.from().id(), now.to().id(),
                    link.serializedName(), now.blocks(), true)));
            this.cutNow(kept);
        }
    }

    // drawing it

    private String nameOf(final Shape box) {
        final TextKey name = switch (box.says(ParadoxNetworkReader.ROLE)) {
            case ParadoxNetworkReader.CRAFTING -> ParadoxNetworkTexts.CRAFTING;
            case ParadoxNetworkReader.DESKS -> ParadoxNetworkTexts.DESKS;
            case ParadoxNetworkReader.OUTSIDE -> ParadoxNetworkTexts.OUTSIDE;
            case ParadoxNetworkReader.AIR -> ParadoxNetworkTexts.ON_THE_AIR;
            case ParadoxNetworkReader.SERVERS -> ParadoxNetworkTexts.SERVERS;
            default -> null;
        };
        return name == null ? box.says(NetworkDrawing.NAME) : PagePen.say(name);
    }

    @Override
    void shapes(final ParadoxPen pen) {
        final List<Shape> boxes = this.drawing().of(NetworkDrawing.BOX);
        this.cables(pen, boxes);
        for (final Shape box : boxes) {
            this.box(pen, box);
        }
        for (final Shape cloud : this.drawing().of(NetworkDrawing.CLOUD)) {
            this.cloud(pen, cloud);
        }
        for (final Shape machine : this.drawing().of(NetworkDrawing.MACHINE)) {
            this.machine(pen, machine);
        }
        this.drawing().of(NetworkDrawing.NOTE).forEach(pen::note);
        final Shape picked = this.picked();
        if (picked != null) {
            pen.picked(picked.x(), picked.y(), picked.w(), picked.h());
        }
        if (boxes.isEmpty()) {
            pen.text(PagePen.say(ParadoxTexts.NOTHING_HERE), 8, 30, pen.colours().dim(), ShellPen.SMALL);
        }
    }

    /* What one line of words stands on: the longest of the lines that share a cable and a way out of a machine. */
    private record Label(String words, float x, float y, float along, int colour) {
    }

    private void cables(final ParadoxPen pen, final List<Shape> boxes) {
        final ParadoxPalette.Colours c = pen.colours();
        final Map<String, Label> labels = new LinkedHashMap<>();
        final List<float[]> cuts = new ArrayList<>();
        for (final Way way : this.ways) {
            if (way.drawn()) {
                continue;
            }
            final DataLink link = DataLink.byName(way.cable());
            final float[] line = NetworkRoutes.of(way.parent(), way.box(), boxes);
            if (this.trying && this.cut != null && way.runs().contains(this.cut)) {
                pen.path(line, c.bad(), 2, 5, 4);
                cuts.add(line);
                continue;
            }
            final int colour = ParadoxMachines.colour(link);
            pen.path(line, colour, ParadoxMachines.thick(link), 0, 0);
            if (link != null) {
                final float[] at = NetworkRoutes.label(line);
                final String key = way.parent().id() + way.cable() + (line[0] == line[2] ? "" : line[0] < line[2]
                        ? ">" : "<");
                final Label now = new Label(this.words(way, link, at[2]), at[0], at[1], at[2], colour);
                labels.merge(key, now, (one, other) -> one.along() >= other.along() ? one : other);
            }
        }
        for (final Line run : this.drawing().lines()) {
            if (run.kind().equals(NetworkDrawing.DRAWN)) {
                this.drawnRun(pen, run.from(), run.to(), NetworkDrawing.cable(run), boxes);
            }
        }
        if (this.trying && this.help != null) {
            final DataLink link = this.linkFor(this.help);
            this.drawnRun(pen, this.help.from().id(), this.help.to().id(), link == null ? ""
                    : link.serializedName(), boxes);
        }
        labels.values().forEach(one -> pen.label(one.words(), one.x(), one.y(), one.colour()));
        for (final float[] line : cuts) {
            final float[] at = NetworkRoutes.label(line);
            pen.rect(at[0] - 7.5F, at[1] - 7, 15, 14, c.paper());
            pen.frame(at[0] - 7.5F, at[1] - 7, 15, 14, c.bad(), ShellPen.THIN);
            pen.glyphMid(ParadoxSigns.CUT, at[0], at[1], c.bad());
        }
    }

    private void drawnRun(final ParadoxPen pen, final int from, final int to, final String cable,
                          final List<Shape> boxes) {
        final Shape one = this.drawing().shape(from);
        final Shape other = this.drawing().shape(to);
        final Shape box = one == null ? null : NetworkDrawing.boxOf(this.drawing(), one);
        final Shape there = other == null ? null : NetworkDrawing.boxOf(this.drawing(), other);
        if (box == null || there == null || box == there) {
            return;
        }
        // Where a real cable goes already it is drawn beside it, and its name off the other's.
        final boolean twice = this.ways.stream().anyMatch(way -> !way.drawn() && (way.box() == box
                && way.parent() == there || way.box() == there && way.parent() == box));
        final float[] line = NetworkRoutes.beside(NetworkRoutes.of(box, there, boxes), twice ? 5 : 0);
        final DataLink link = DataLink.byName(cable);
        pen.path(line, pen.colours().good(), 2, 5, 3);
        if (link != null) {
            final float[] at = twice ? NetworkRoutes.uprightLabel(line) : NetworkRoutes.label(line);
            pen.label(PagePen.say(ParadoxNetworkTexts.NEW_CABLE.with(ParadoxMachines.name(link))), at[0], at[1],
                    pen.colours().good());
        }
    }

    private String words(final Way way, final DataLink link, final float along) {
        final String name = ParadoxMachines.name(link);
        final double traffic = this.traffic(way.box(), new LinkedHashSet<>());
        final int used = (int) Math.min(PERCENT, Math.round(traffic * PERCENT / Math.max(1L, link.throughput())));
        return used <= 0 ? name : PagePen.say((along > LONG_ENOUGH ? ParadoxNetworkTexts.USED
                : ParadoxNetworkTexts.USED_SHORT).with(name, used + "%"));
    }

    /* What goes through a box's cable: its own machines', and those of the boxes that hang from it. */
    private double traffic(final Shape box, final Set<Integer> seen) {
        double out = 0;
        if (seen.add(box.id())) {
            for (final Shape one : NetworkDrawing.in(this.drawing(), box)) {
                out += one.number(NetworkDrawing.TRAFFIC, 0);
            }
            for (final Way way : this.ways) {
                out += way.parent() == box ? this.traffic(way.box(), seen) : 0;
            }
        }
        return out;
    }

    private boolean fallen(final Shape box) {
        final List<Shape> all = NetworkDrawing.in(this.drawing(), box).stream()
                .filter(one -> one.type().equals(NetworkDrawing.MACHINE)).toList();
        return this.trying && !all.isEmpty() && all.stream().allMatch(one -> this.offIds.contains(one.id()));
    }

    private void box(final ParadoxPen pen, final Shape box) {
        if (!box.says(NetworkDrawing.ALONE).isEmpty()) {
            return;
        }
        final ParadoxPalette.Colours c = pen.colours();
        final ParadoxPalette.Kinds k = ParadoxPalette.kinds();
        final boolean bad = this.fallen(box);
        final boolean drawn = box.says(NetworkDrawing.DRAWN).equals("1");
        final int edge = bad ? c.bad() : drawn ? c.good() : k.boxLine();
        pen.rect(box.x(), box.y(), box.w(), box.h(), bad ? ParadoxPalette.wires().fallen() : drawn ? c.goodSoft()
                : k.box());
        pen.frame(box.x(), box.y(), box.w(), box.h(), edge, ShellPen.THIN);
        pen.text(pen.cut(this.nameOf(box), box.w() - 8, ShellPen.SMALL), box.x() + 4, box.y() + 3,
                bad || drawn ? edge : k.boxInk(), ShellPen.SMALL);
    }

    private void machine(final ParadoxPen pen, final Shape machine) {
        final ParadoxPalette.Colours c = pen.colours();
        final Shape box = NetworkDrawing.boxOf(this.drawing(), machine);
        final boolean drawn = machine.says(NetworkDrawing.DRAWN).equals("1");
        final int middle = machine.x() + machine.w() / 2;
        final String name = pen.cut(machine.says(NetworkDrawing.NAME), machine.w() - 1, ShellPen.SMALL);
        if (box != null && !box.says(NetworkDrawing.ALONE).isEmpty()) {
            // Its name stands on the cable under it.
            final float wide = pen.wide(name, ShellPen.SMALL) + 6;
            pen.rect(middle - wide / 2, machine.y() + PLATE, wide, 11, c.canvas());
        }
        MachinePictures.draw(pen.graphics(), middle - 8, machine.y(), (int) machine.number(NetworkDrawing.KIND, 0),
                machine.says(NetworkDrawing.ERA), pen.page().skin());
        pen.textMid(name, middle, machine.y() + PLATE + 2, this.trying && this.offIds.contains(machine.id())
                ? c.bad() : drawn ? c.good() : c.ink(), ShellPen.SMALL);
    }

    private void cloud(final ParadoxPen pen, final Shape cloud) {
        final int middle = cloud.x() + cloud.w() / 2;
        final String by = cloud.says(ParadoxNetworkReader.GATEWAY);
        final Shape gateway = by.isEmpty() ? null : this.drawing().of(NetworkDrawing.MACHINE).stream()
                .filter(one -> one.says(NetworkDrawing.NODE).equals(by)).findFirst().orElse(null);
        if (gateway != null && gateway.y() == cloud.y()) {
            pen.path(new float[] {gateway.x() + gateway.w() / 2.0F + 9, cloud.y() + 8, middle - 9, cloud.y() + 8},
                    ParadoxPalette.wires().fibre(), 1.4F, 3, 2);
        }
        MachinePictures.cloud(pen.graphics(), middle - 8, cloud.y(), pen.page().skin());
        pen.textMid(pen.cut(cloud.says(NetworkDrawing.NAME), cloud.w() - 1, ShellPen.SMALL), middle,
                cloud.y() + PLATE + 2, pen.colours().ink(), ShellPen.SMALL);
    }

    @Override
    void over(final ParadoxPen pen, final int x, final int y, final int w, final int h) {
        final ParadoxPalette.Colours c = pen.colours();
        final Map<String, Integer> all = new LinkedHashMap<>();
        for (final Way way : this.ways) {
            final DataLink link = DataLink.byName(way.cable());
            if (link != null) {
                all.putIfAbsent(ParadoxMachines.name(link), ParadoxMachines.colour(link));
            }
        }
        final int whole = all.size();
        if (this.trying) {
            all.put(PagePen.say(ParadoxNetworkTexts.CUT), c.bad());
        }
        if (this.trying && this.help != null || this.drawing().lines().stream()
                .anyMatch(one -> one.kind().equals(NetworkDrawing.DRAWN))) {
            all.put(PagePen.say(ParadoxNetworkTexts.DRAWN), c.good());
        }
        if (all.isEmpty()) {
            return;
        }
        float wide = 4;
        for (final String name : all.keySet()) {
            wide += 21 + pen.wide(name, ShellPen.SMALL);
        }
        // At the foot, on the left unless a box is there and none is on the right.
        final float top = y + h - 21;
        final float right = x + w - wide - 8;
        final float left = this.covers(x + 8, top, wide) && !this.covers(right, top, wide) ? right : x + 8;
        pen.rect(left, top, wide, LEGEND_H, c.paper());
        pen.frame(left, top, wide, LEGEND_H, c.rule(), ShellPen.THIN);
        float at = left + 6;
        int place = 0;
        for (final Map.Entry<String, Integer> one : all.entrySet()) {
            pen.path(new float[] {at, top + 6.6F, at + 10, top + 6.6F}, one.getValue(), 2, place < whole ? 0 : 3,
                    place < whole ? 0 : 2);
            pen.text(one.getKey(), at + 13, top + 3.4F, c.dim(), ShellPen.SMALL);
            at += 21 + pen.wide(one.getKey(), ShellPen.SMALL);
            place++;
        }
    }

    /* Whether the legend would lie on a box there, as the canvas is slid and grown now. */
    private boolean covers(final float left, final float top, final float wide) {
        return this.drawing().of(NetworkDrawing.BOX).stream().map(this::middleOf).anyMatch(one -> one[0] > left - 30
                && one[0] < left + wide + 30 && one[1] > top - 21 && one[1] < top + LEGEND_H + 21);
    }

    // picking

    @Override
    @Nullable
    Shape at(final double x, final double y) {
        Shape box = null;
        for (final Shape one : this.drawing().shapes()) {
            if (x >= one.x() && x < one.x() + one.w() && y >= one.y() && y < one.y() + one.h()) {
                if (!one.type().equals(NetworkDrawing.BOX)) {
                    return one;
                }
                box = one;
            }
        }
        if (box == null && this.trying) {
            final List<Shape> boxes = this.drawing().of(NetworkDrawing.BOX);
            this.ways.stream().filter(one -> !one.drawn()).map(one -> Map.entry(one, NetworkRoutes.away(
                            NetworkRoutes.of(one.parent(), one.box(), boxes), x, y)))
                    .filter(one -> one.getValue() < NEAR).min(Comparator.comparingDouble(Map.Entry::getValue))
                    .ifPresent(one -> this.cutNow(NetworkDrawing.cutFor(this.drawing(), one.getKey())));
        }
        return box;
    }

    @Override
    List<ContextMenu.Item> itemsOf(final Shape shape) {
        final List<ContextMenu.Item> out = new ArrayList<>();
        for (final Line run : this.drawing().lines()) {
            if (run.kind().equals(NetworkDrawing.DRAWN) && (run.from() == shape.id() || run.to() == shape.id())) {
                final Shape other = this.drawing().shape(run.from() == shape.id() ? run.to() : run.from());
                final DataLink link = DataLink.byName(NetworkDrawing.cable(run));
                if (other != null && link != null) {
                    out.add(new ContextMenu.Item(PagePen.say(ParadoxNetworkTexts.TAKE_OUT.with(
                            ParadoxMachines.name(link), other.says(NetworkDrawing.NAME))), true,
                            () -> this.change(() -> this.drawing().part(run))));
                }
            }
        }
        return out;
    }

    // the panel

    @Override
    int sideWidth() {
        return 118;
    }

    @Override
    void side(final ParadoxPen pen, final UiContext ctx, final int x, final int y, final int w, final int h) {
        final Shape picked = this.picked();
        final int left = x + EDGE;
        final int wide = w - 2 * EDGE;
        if (picked != null && picked.type().equals(NetworkDrawing.NOTE)) {
            this.noteSide(pen, ctx, picked, left, y, wide);
        } else if (picked != null && picked.type().equals(NetworkDrawing.MACHINE)) {
            this.machineSide(pen, ctx, picked, left, y, wide, h);
        } else if (picked != null && picked.says(NetworkDrawing.DRAWN).equals("1")) {
            pen.bold(pen.cutBold(this.nameOf(picked), wide, ShellPen.WORDS), left, y + 6, pen.page().ink(),
                    ShellPen.WORDS);
            this.named(pen, ctx, picked, left, y + 22, wide);
        } else if (this.trying) {
            this.fallenSide(pen, left, y, wide, h);
        } else {
            this.networkSide(pen, left, y, wide, h);
        }
    }

    private void named(final ParadoxPen pen, final UiContext ctx, final Shape shape, final int x, final int y,
                       final int w) {
        pen.section(x, y, w, PagePen.say(ParadoxTexts.NAME), null);
        this.app().field(pen, ctx, "shape.name", shape.says(NetworkDrawing.NAME), x, y + 8, w, words ->
                this.change(() -> shape.say(NetworkDrawing.NAME, words.strip())));
    }

    private void pair(final ParadoxPen pen, final int x, final int y, final int w, final String name,
                      final String value, final int colour) {
        final String said = pen.cut(value, w - 24, ShellPen.SMALL);
        pen.text(pen.cut(name, w - 4 - pen.wide(said, ShellPen.SMALL), ShellPen.SMALL), x, y, pen.page().ink(),
                ShellPen.SMALL);
        pen.textTo(said, x + w, y, colour, ShellPen.SMALL);
    }

    private void picture(final ParadoxPen pen, final Shape machine, final int x, final int y) {
        MachinePictures.large(pen.graphics(), x, y, (int) machine.number(NetworkDrawing.KIND, 0),
                machine.says(NetworkDrawing.ERA), pen.page().skin(), 0.67F);
    }

    private void fallenSide(final ParadoxPen pen, final int x, final int y, final int w, final int h) {
        final ParadoxPalette.Colours c = pen.colours();
        final PagePen page = pen.page();
        pen.bold(PagePen.say(ParadoxNetworkTexts.IF_CUT), x, y + 6, c.bad(), ShellPen.WORDS);
        pen.section(x, y + 21, w, PagePen.say(ParadoxNetworkTexts.OFF_THE_NETWORK), null);
        final int most = Math.max(3, (h - 212) / 13 + 3);
        final int shown = this.off.size() > most ? most - 1 : this.off.size();
        int at = y + 28;
        for (int i = 0; i < shown; i++) {
            this.picture(pen, this.off.get(i), x, at);
            pen.text(pen.cut(this.off.get(i).says(NetworkDrawing.NAME), w - 15, ShellPen.SMALL), x + 15, at + 2.4F,
                    page.ink(), ShellPen.SMALL);
            at += 13;
        }
        if (this.off.isEmpty()) {
            for (final String line : pen.lines(PagePen.say(ParadoxNetworkTexts.NOBODY_OFF), w)) {
                pen.text(line, x, at + 2.4F, page.ink(), ShellPen.SMALL);
                at += 10;
            }
        } else if (shown < this.off.size()) {
            pen.text(PagePen.say(ParadoxNetworkTexts.AND_MORE.with(this.off.size() - shown)), x + 15, at + 2.4F,
                    page.dim(), ShellPen.SMALL);
            at += 13;
        }
        at = Math.max(at + 5, y + 72);
        pen.section(x, at, w, PagePen.say(ParadoxNetworkTexts.WHAT_STOPS), null);
        at += 9;
        final Map<String, String> stops = this.stops();
        for (final Map.Entry<String, String> one : stops.entrySet()) {
            this.pair(pen, x, at, w, one.getKey(), one.getValue(), c.bad());
            at += 11;
        }
        if (stops.isEmpty()) {
            pen.text(PagePen.say(ParadoxNetworkTexts.NOTHING_STOPS), x, at, c.good(), ShellPen.SMALL);
            at += 11;
        }
        at = Math.max(at + 7, y + 132);
        final int tall = Math.min(Math.max(58, 20 + pen.lines(this.helps(), w - 10).size() * 10), y + h - 43 - at);
        if (tall > 20) {
            pen.rect(x, at, w, tall, ParadoxPalette.wires().help());
            pen.frame(x, at, w, tall, c.good(), ShellPen.THIN);
            pen.text(PagePen.say(ParadoxNetworkTexts.WOULD_HELP), x + 5, at + 4, c.good(), ShellPen.SMALL);
            float line = at + 16;
            for (final String words : pen.lines(this.helps(), w - 10)) {
                if (line + 8 <= at + tall) {
                    pen.text(words, x + 5, line, page.ink(), ShellPen.SMALL);
                    line += 10;
                }
            }
        }
        if (this.help == null) {
            page.buttonOff(x, y + h - 37, w, PagePen.say(ParadoxNetworkTexts.ADD_IT));
        } else {
            page.button("add.help", x, y + h - 37, w, PagePen.say(ParadoxNetworkTexts.ADD_IT), false, this::addHelp);
        }
        page.button("another", x, y + h - 20, w, PagePen.say(ParadoxNetworkTexts.TRY_ANOTHER), false, this::another);
    }

    private String helps() {
        final DataLink link = this.help == null ? null : this.linkFor(this.help);
        if (this.help == null || link == null) {
            return PagePen.say(this.off.isEmpty() ? ParadoxNetworkTexts.HELPED : ParadoxNetworkTexts.NO_HELP);
        }
        return PagePen.say(ParadoxNetworkTexts.HELPS.of(this.help.blocks(), this.help.blocks(),
                ParadoxMachines.name(link), this.help.from().says(NetworkDrawing.NAME)));
    }

    /* What nobody can count on while it is cut: up to two services, what is kept out of reach, the crafts. */
    private Map<String, String> stops() {
        final Map<String, String> out = new LinkedHashMap<>();
        long items = 0;
        boolean holds = false;
        for (final Shape one : this.off) {
            for (final String service : one.list(NetworkDrawing.SERVES)) {
                if (out.size() < 2) {
                    out.put(service, PagePen.say(ParadoxNetworkTexts.NO_ANSWERS));
                }
            }
            items += (long) one.number(NetworkDrawing.KEEPS, 0);
            holds |= (int) one.number(NetworkDrawing.KIND, -1) == NetworkNodeInfo.KIND_CRAFTING;
        }
        if (items > 0) {
            out.put(PagePen.say(ParadoxNetworkTexts.OUT_OF_REACH), PagePen.say(ParadoxNetworkTexts.ITEMS.of(items,
                    ParadoxThings.number(items))));
        }
        final int crafts = Integer.parseInt(this.drawing().choice(ParadoxNetworkReader.CRAFTS, "0"));
        if (crafts > 0 && (holds || items > 0)) {
            out.put(PagePen.say(ParadoxNetworkTexts.CRAFTS), PagePen.say(ParadoxNetworkTexts.WAITING.with(crafts)));
        }
        return out;
    }

    private void machineSide(final ParadoxPen pen, final UiContext ctx, final Shape machine, final int x, final int y,
                             final int w, final int h) {
        final PagePen page = pen.page();
        this.picture(pen, machine, x, y + 5);
        pen.bold(pen.cutBold(machine.says(NetworkDrawing.NAME), w - 15, ShellPen.WORDS), x + 15, y + 6, page.ink(),
                ShellPen.WORDS);
        int at = y + 24;
        if (machine.says(NetworkDrawing.DRAWN).equals("1")) {
            this.named(pen, ctx, machine, x, at, w);
            at += 28;
            pen.section(x, at, w, PagePen.say(ParadoxNetworkTexts.TO_MAKE), null);
            this.need(pen, machine.says(NetworkDrawing.ITEM), "1", x, at + 7, w);
            return;
        }
        this.pair(pen, x, at, w, PagePen.say(ParadoxNetworkTexts.GOES_THROUGH), PagePen.say(
                ParadoxNetworkTexts.PER_TICK.with(ParadoxThings.number(machine.number(NetworkDrawing.TRAFFIC, 0)))),
                page.dim());
        at += 11;
        if (machine.number(NetworkDrawing.KEEPS, 0) > 0) {
            this.pair(pen, x, at, w, PagePen.say(ParadoxNetworkTexts.KEPT), this.items(machine.number(
                    NetworkDrawing.KEEPS, 0)), page.dim());
            at += 11;
        }
        final List<String> services = machine.list(NetworkDrawing.SERVES);
        if (!services.isEmpty()) {
            pen.section(x, at + 5, w, PagePen.say(ParadoxNetworkTexts.SERVES), null);
            at += 14;
            for (final String one : services) {
                if (at < y + h - 12) {
                    pen.text(pen.cut(one, w, ShellPen.SMALL), x, at, page.ink(), ShellPen.SMALL);
                    at += 11;
                }
            }
        }
    }

    private String items(final double many) {
        return PagePen.say(ParadoxNetworkTexts.ITEMS.of(Math.round(many), ParadoxThings.number(many)));
    }

    private void networkSide(final ParadoxPen pen, final int x, final int y, final int w, final int h) {
        final PagePen page = pen.page();
        final List<Shape> machines = this.drawing().of(NetworkDrawing.MACHINE);
        final int blocks = this.drawing().lines().stream().mapToInt(NetworkDrawing::blocks).sum();
        pen.bold(PagePen.say(ParadoxNetworkTexts.THIS_NETWORK), x, y + 6, page.ink(), ShellPen.WORDS);
        pen.section(x, y + 21, w, PagePen.say(ParadoxNetworkTexts.WHAT_IT_HAS), null);
        this.pair(pen, x, y + 30, w, PagePen.say(ParadoxNetworkTexts.MACHINES), Integer.toString(machines.size()),
                page.dim());
        this.pair(pen, x, y + 41, w, PagePen.say(ParadoxNetworkTexts.CABLES), PagePen.say(
                ParadoxNetworkTexts.BLOCKS.of(blocks, ParadoxThings.number(blocks))), page.dim());
        this.pair(pen, x, y + 52, w, PagePen.say(ParadoxNetworkTexts.KEPT), this.items(machines.stream()
                .mapToDouble(one -> one.number(NetworkDrawing.KEEPS, 0)).sum()), page.dim());
        pen.section(x, y + 70, w, PagePen.say(ParadoxNetworkTexts.TO_MAKE), null);
        final Map<String, Integer> needs = this.needs();
        int at = y + 77;
        for (final Map.Entry<String, Integer> one : needs.entrySet()) {
            if (at + 12 < y + h - 40) {
                this.need(pen, one.getKey(), ParadoxThings.number(one.getValue()), x, at, w);
                at += 12;
            }
        }
        if (needs.isEmpty()) {
            pen.text(pen.cut(PagePen.say(ParadoxNetworkTexts.ALL_BUILT), w, ShellPen.SMALL), x, at + 2, page.dim(),
                    ShellPen.SMALL);
        }
        page.button("read.network", x, y + h - 37, w, PagePen.say(ParadoxNetworkTexts.READ_NETWORK), false,
                this::read);
        if (needs.isEmpty()) {
            page.buttonOff(x, y + h - 20, w, PagePen.say(ParadoxNetworkTexts.BUILD_IT));
        } else {
            page.button("build.it", x, y + h - 20, w, PagePen.say(ParadoxNetworkTexts.BUILD_IT), true, this::build);
        }
    }

    private void need(final ParadoxPen pen, final String item, final String many, final int x, final int y,
                      final int w) {
        pen.item(ParadoxThings.stack(item), x, y, ParadoxThings.SIDE);
        pen.text(pen.cut(ParadoxThings.itemName(item), w - 17 - pen.wide(many, ShellPen.SMALL), ShellPen.SMALL),
                x + 14, y + 2.6F, pen.page().ink(), ShellPen.SMALL);
        pen.textTo(many, x + w, y + 2.6F, pen.page().ink(), ShellPen.SMALL);
    }

    // what is only drawn

    /** Each item what is drawn takes, and how many: its racks, its machines and the cable of its runs. */
    private Map<String, Integer> needs() {
        final Map<String, Integer> out = new LinkedHashMap<>(this.drawnMachines());
        for (final Line run : this.drawing().lines()) {
            final DataLink link = run.kind().equals(NetworkDrawing.DRAWN) ? DataLink.byName(NetworkDrawing.cable(run))
                    : null;
            if (link != null) {
                out.merge(ParadoxMachines.item(link), NetworkDrawing.blocks(run), Integer::sum);
            }
        }
        out.remove("");
        return out;
    }

    private Map<String, Integer> drawnMachines() {
        final Map<String, Integer> out = new LinkedHashMap<>();
        this.drawing().shapes().stream().filter(one -> one.says(NetworkDrawing.DRAWN).equals("1"))
                .sorted(Comparator.comparing(one -> !one.type().equals(NetworkDrawing.BOX)))
                .map(one -> one.says(NetworkDrawing.ITEM)).filter(one -> !one.isEmpty())
                .forEach(one -> out.merge(one, 1, Integer::sum));
        return out;
    }

    private void build() {
        final Map<String, Integer> machines = this.drawnMachines();
        final Map<String, Integer> needs = new LinkedHashMap<>(ParadoxStructures.blocks(machines));
        this.needs().forEach((item, many) -> {
            if (!machines.containsKey(item)) {
                needs.merge(item, many, Integer::sum);
            }
        });
        this.app().show(new ParadoxMissingDialog(this.app(), this.title(), needs, machines));
    }

    /* The age of what is drawn next: the Mainframe's, or the most common one. */
    private String age() {
        final Shape main = NetworkDrawing.mainframe(this.drawing());
        return main == null || main.says(NetworkDrawing.ERA).isEmpty() ? "standard"
                : ParadoxMachines.ageOf(main.says(NetworkDrawing.ERA));
    }

    private List<ContextMenu.Item> computers() {
        final String age = this.age();
        return ParadoxMachines.COMPUTERS.stream().map(one -> {
            final String item = ParadoxMachines.item(one.base(), age);
            return new ContextMenu.Item(ParadoxThings.itemName(item), true, () -> this.add(one, item));
        }).toList();
    }

    private void add(final ParadoxMachines.Kind kind, final String item) {
        final Shape near = this.picked();
        this.change(() -> {
            final Shape rack = near == null ? null : near.type().equals(NetworkDrawing.BOX) ? near
                    : NetworkDrawing.boxOf(this.drawing(), near);
            final Map<String, Integer> names = new HashMap<>();
            this.drawing().of(NetworkDrawing.MACHINE).forEach(one -> names.put(one.says(NetworkDrawing.NAME), 1));
            int number = 1;
            final String base = kind.base().replace("_computer", "");
            while (names.containsKey(base + "-" + number)) {
                number++;
            }
            final Shape made = this.drawing().add(NetworkDrawing.MACHINE, 0, 0)
                    .say(NetworkDrawing.NAME, base + "-" + number)
                    .say(NetworkDrawing.KIND, Integer.toString(kind.kind()))
                    .say(NetworkDrawing.ERA, "jsc:" + ParadoxMachines.ageOf(item)).say(NetworkDrawing.ITEM, item)
                    .say(NetworkDrawing.DRAWN, "1");
            final boolean mounts = kind.kind() == NetworkNodeInfo.KIND_SERVER && rack != null
                    && rack.says(ParadoxNetworkReader.ROLE).startsWith(ParadoxNetworkReader.RACK);
            this.put(made, mounts ? rack : ParadoxNetworkReader.box(this.drawing(), ParadoxNetworkReader.role(
                    kind.kind(), null, "drawn." + made.id())));
            this.pick(made);
        });
        this.app().fields().enter("shape.name");
    }

    /* Puts a machine in its box, which finds itself a free place when it is new. */
    private void put(final Shape machine, final Shape box) {
        machine.say(NetworkDrawing.IN, Integer.toString(box.id()));
        final boolean fresh = box.w() == 0;
        NetworkDrawing.fill(this.drawing());
        if (fresh) {
            this.place(box);
        }
    }

    private void place(final Shape box) {
        final int w = box.w();
        final int h = box.h();
        // Out of the way first, not to stand in its own.
        box.move(-w, -h);
        final int[] at = this.drawing().free(w, h, this.across());
        box.move(at[0], at[1]);
        NetworkDrawing.fill(this.drawing());
    }

    private void addRack() {
        this.change(() -> {
            int number = this.drawing().of(NetworkDrawing.BOX).stream().filter(one -> one.says(
                    ParadoxNetworkReader.ROLE).startsWith(ParadoxNetworkReader.RACK)).toList().size();
            String name = PagePen.say(ParadoxNetworkTexts.NEW_RACK.with(letter(number)));
            while (this.racked(name)) {
                name = PagePen.say(ParadoxNetworkTexts.NEW_RACK.with(letter(++number)));
            }
            final Shape box = ParadoxNetworkReader.box(this.drawing(), ParadoxNetworkReader.RACK + name)
                    .say(NetworkDrawing.DRAWN, "1")
                    .say(NetworkDrawing.ITEM,ParadoxMachines.item(ParadoxMachines.SERVER_RACK, this.age()));
            NetworkDrawing.fill(this.drawing());
            this.place(box);
            this.pick(box);
        });
    }

    private boolean racked(final String name) {
        return this.drawing().of(NetworkDrawing.BOX).stream().anyMatch(one -> one.says(NetworkDrawing.NAME)
                .equals(name));
    }

    /** What the racks are called by, one after the other: a letter, and a number past the last. */
    static String letter(final int number) {
        return (char) ('A' + number % 26) + (number < 26 ? "" : Integer.toString(number / 26));
    }

    private List<ContextMenu.Item> lines() {
        final List<ContextMenu.Item> out = new ArrayList<>();
        for (final DataLine line : List.of(DataLine.ACCESS, DataLine.BACKBONE, DataLine.LONG_DISTANCE)) {
            final DataLink link = new DataLink(line, HardwareEra.seriesNamed(this.age()));
            if (link.exists()) {
                out.add(new ContextMenu.Item(ParadoxMachines.name(link), true, () ->
                        this.link(link.serializedName())));
            }
        }
        return out;
    }

    @Nullable
    private Shape endOf(final Shape shape) {
        return shape.type().equals(NetworkDrawing.MACHINE) ? shape : shape.type().equals(NetworkDrawing.BOX)
                ? NetworkDrawing.in(this.drawing(), shape).stream().filter(one -> one.type()
                        .equals(NetworkDrawing.MACHINE)).findFirst().orElse(null) : null;
    }

    @Override
    void linked(final String kind, final Shape from, final Shape to) {
        final Shape one = this.endOf(from);
        final Shape other = this.endOf(to);
        if (one != null && other != null && one != other) {
            final int[] at = NetworkDrawing.place(one);
            final int[] there = NetworkDrawing.place(other);
            final int blocks = at == null || there == null ? ANY_BLOCKS : Math.max(1, Math.abs(at[0] - there[0])
                    + Math.abs(at[1] - there[1]) + Math.abs(at[2] - there[2]) - 1);
            this.change(() -> this.drawing().join(NetworkDrawing.run(one.id(), other.id(), kind, blocks, true)));
        }
    }

    // what its tools do

    @Override
    String[] sign() {
        return ParadoxSigns.RACK;
    }

    @Override
    List<Tool> tools() {
        return List.of(
                new Tool("computer", ParadoxSigns.COMPUTER, ParadoxNetworkTexts.COMPUTER, false, false, () ->
                        this.app().dropAt("tool.computer", this.computers())),
                new Tool("rack", ParadoxSigns.RACK, ParadoxNetworkTexts.RACK, false, false, this::addRack),
                new Tool("cable", ParadoxSigns.CABLE, ParadoxNetworkTexts.CABLE, false, !this.linking().isEmpty(),
                        () -> this.app().dropAt("tool.cable", this.lines())),
                new Tool("note", ParadoxSigns.NOTE, ParadoxTexts.NOTE, false, false, this::addNote),
                Tool.APART,
                new Tool("read", ParadoxSigns.READ, ParadoxNetworkTexts.READ_NETWORK, false, false, this::read),
                new Tool("whatif", ParadoxSigns.CUT, ParadoxNetworkTexts.WHAT_IF, false, this.trying, this::tryIt),
                new Tool("build", ParadoxSigns.BUILD, ParadoxTexts.BUILD, false, false, this::build));
    }

    @Override
    void arranged() {
        this.change(() -> NetworkDrawing.arrange(this.drawing(), (int) (this.across() / this.zoom())));
    }

    @Override
    String says() {
        return this.trying ? PagePen.say(ParadoxNetworkTexts.TRYING) : PagePen.say(ParadoxNetworkTexts.STANDS.of(
                this.drawing().of(NetworkDrawing.MACHINE).size()));
    }

    @Override
    boolean troubled() {
        return this.trying && !this.off.isEmpty();
    }

    @Override
    String unit() {
        if (this.readAt == 0L) {
            return PagePen.say(ParadoxNetworkTexts.BY_HAND);
        }
        final long minutes = (System.currentTimeMillis() - this.readAt) / MINUTE_MS;
        return minutes == 0 ? PagePen.say(ParadoxNetworkTexts.READ_NOW)
                : PagePen.say(ParadoxNetworkTexts.READ_AGO.of(minutes));
    }

    @Override
    List<ContextMenu.Item> planItems() {
        return List.of(ParadoxApp.item(ParadoxNetworkTexts.WHAT_IF, "", !this.ways.isEmpty(), this::tryIt),
                ParadoxApp.item(ParadoxNetworkTexts.TRY_ANOTHER, "", this.trying, this::another),
                ParadoxApp.item(ParadoxNetworkTexts.BUILD_IT, "", !this.needs().isEmpty(), this::build));
    }

    @Override
    List<ContextMenu.Item> serverItems() {
        return List.of(ParadoxApp.item(ParadoxNetworkTexts.READ_NETWORK, "", true, this::read));
    }

    @Override
    String listed() {
        final StringBuilder out = new StringBuilder();
        for (final Shape box : this.drawing().of(NetworkDrawing.BOX)) {
            final boolean alone = !box.says(NetworkDrawing.ALONE).isEmpty();
            if (!alone) {
                out.append(this.nameOf(box)).append('\n');
            }
            NetworkDrawing.in(this.drawing(), box).forEach(one -> out.append(alone ? "" : "  ")
                    .append(one.says(NetworkDrawing.NAME)).append('\n'));
        }
        final Map<String, Integer> cables = new LinkedHashMap<>();
        this.drawing().lines().forEach(one -> cables.merge(NetworkDrawing.cable(one), NetworkDrawing.blocks(one),
                Integer::sum));
        out.append('\n');
        cables.forEach((cable, blocks) -> {
            final DataLink link = DataLink.byName(cable);
            if (link != null) {
                out.append(ParadoxMachines.name(link)).append(": ").append(PagePen.say(
                        ParadoxNetworkTexts.BLOCKS.of(blocks))).append('\n');
            }
        });
        return out.toString();
    }
}
