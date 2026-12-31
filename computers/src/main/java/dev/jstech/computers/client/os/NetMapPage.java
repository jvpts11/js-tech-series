/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.client.os.netmap.NetworkMapCache;
import dev.jstech.computers.operation.payload.NetworkMapPayload;
import dev.jstech.computers.operation.payload.RequestNetworkMapPayload;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.jstechseries.network.DataLink;
import dev.jstech.core.text.TextKey;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.Util;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The Map's three ways to see a network: its machines in cards round the Mainframe, where they truly stand, and how
 * the index lies on its frames. The three draw a machine and a cable alike and share one legend; the dots that run
 * along a cable are its traffic.
 */
final class NetMapPage implements INetPage {

    private final NetManagerModel model;
    private final INetManager manager;
    private final SearchBox search = new SearchBox("find_on_map", NetManagerTexts.FIND_MACHINE);
    private final Every asking = Every.startingNow(ASK_MS);
    private final NetMapHierarchy hierarchy;
    private final NetMapFloor floor;
    private final NetMapIndex index;
    /* Where each machine was drawn this frame, on the map's own ground and in the window. */
    private final Map<String, int[]> drawn = new HashMap<>();
    private final Map<String, int[]> seen = new HashMap<>();
    private View view = View.HIERARCHY;
    private double zoom = 1.0;
    private double panX;
    private double panY;
    private boolean panning;
    private double lastX;
    private double lastY;

    static final int TOP = 25;
    static final int LEGEND_H = 15;
    private static final long ASK_MS = 1_000L;
    private static final double MOST_ZOOM = 4.0;
    private static final double LEAST_ZOOM = 0.4;
    /* What the view is told of in, to whoever else has the window. */
    private static final double THOUSAND = 1000.0;
    private static final int GRID = 12;
    /* How long a dot takes from one end of a cable to the other. */
    private static final long LAP_MS = 2_400L;

    NetMapPage(final NetManagerModel model, final INetManager manager) {
        this.model = model;
        this.manager = manager;
        this.hierarchy = new NetMapHierarchy(model, this);
        this.floor = new NetMapFloor(model, this);
        this.index = new NetMapIndex(model, this);
    }

    /** What is told of where the machines stand; null until the server answers. */
    @Nullable
    NetworkMapPayload places() {
        return NetworkMapCache.of(this.model.host());
    }

    double zoom() {
        return this.zoom;
    }

    double panX() {
        return this.panX;
    }

    double panY() {
        return this.panY;
    }

    SearchBox finder() {
        return this.search;
    }

    /** The middle of a machine as it was last drawn, by its id, or null for one that is not in sight. */
    int @Nullable [] pointOf(final String id) {
        return this.seen.get(id);
    }

    /** Shows the machine {@code id} where it stands. */
    void showOnFloor(final String id) {
        this.model.pick(id);
        this.see(View.FLOOR);
        this.floor.lookAt(id);
    }

    void see(final View which) {
        this.view = which;
        this.fit();
    }

    void showIndex() {
        this.see(View.INDEX);
    }

    @Override
    public SearchBox search() {
        return this.view == View.HIERARCHY ? this.search : null;
    }

    /** The view, and where on the land it looks and from how near, in thousandths. */
    @Override
    public void shares(final SharedFields fields, final String page) {
        fields.one(page + "view", () -> this.view, this::see, View.values())
                .number(page + "zoom", () -> (int) Math.round(this.zoom * THOUSAND),
                        told -> this.zoom = Math.clamp(told / THOUSAND, LEAST_ZOOM, MOST_ZOOM))
                .number(page + "pan_x", () -> (int) Math.round(this.panX * THOUSAND),
                        told -> this.panX = told / THOUSAND)
                .number(page + "pan_y", () -> (int) Math.round(this.panY * THOUSAND),
                        told -> this.panY = told / THOUSAND)
                .text(page + "sought", this.search::words, this.search::show);
    }

    @Override
    public boolean scrolled(final int notches) {
        if (this.view != View.INDEX) {
            this.zoom = Math.max(LEAST_ZOOM, Math.min(MOST_ZOOM, this.zoom * (notches > 0 ? 1.12 : 1.0 / 1.12)));
        }
        return true;
    }

    /** The left button went down over the land: from here the map follows the pointer. */
    boolean grab(final double mx, final double my) {
        this.panning = this.view != View.INDEX;
        this.lastX = mx;
        this.lastY = my;
        return this.panning;
    }

    boolean drag(final double mx, final double my) {
        if (!this.panning) {
            return false;
        }
        this.panX += mx - this.lastX;
        this.panY += my - this.lastY;
        this.lastX = mx;
        this.lastY = my;
        return true;
    }

    void letGo() {
        this.panning = false;
    }

    @Override
    public void render(final PagePen pen, final int x, final int y, final int w, final int h) {
        if (!OffscreenDesktop.drawingFace() && this.asking.due()) {
            PacketDistributor.sendToServer(new RequestNetworkMapPayload(this.model.host()));
        }
        this.drawn.clear();
        this.seen.clear();
        int at = x + 8;
        for (final View each : View.values()) {
            at = pen.chip("map." + each.id, at, y + 6, PagePen.say(each.title), this.view == each,
                    () -> this.see(each));
        }
        final int bodyH = h - TOP - (this.view == View.INDEX ? 0 : LEGEND_H);
        ground(pen, x, y + TOP, w, bodyH);
        Draw.pushScissor(pen.graphics(), x, y + TOP, x + w, y + TOP + bodyH);
        try {
            switch (this.view) {
                case HIERARCHY -> this.hierarchy.render(pen, x, y + TOP, w, bodyH);
                case FLOOR -> this.floor.render(pen, x, y + TOP, w, bodyH);
                case INDEX -> this.index.render(pen, x, y + TOP, w, bodyH);
            }
        } finally {
            Draw.popScissor(pen.graphics());
        }
        if (this.view == View.INDEX) {
            final String said = this.index.said();
            pen.smallTo(pen.cut(said, x + w - 8 - at), x + w - 8, y + 9, pen.dim());
            return;
        }
        this.controls(pen, x, y, w, at);
        this.legend(pen, x, y + h - LEGEND_H, w);
    }

    /* The search, or the floors, then Fit and the zoom, along the right. */
    private void controls(final PagePen pen, final int x, final int y, final int w, final int after) {
        pen.button("map.closer", x + w - 22, y + 6, 14, "+", false, () -> this.scrolled(1));
        pen.smallMid(PagePen.say(NetManagerTexts.PERCENT.with(Math.round(this.zoom * 100))), x + w - 36, y + 9,
                pen.ink());
        pen.button("map.further", x + w - 63, y + 6, 14, "-", false, () -> this.scrolled(-1));
        pen.button("map.fit", x + w - 92, y + 6, 26, PagePen.say(NetManagerTexts.FIT), false, this::fit);
        final int room = x + w - 97 - after;
        if (this.view == View.HIERARCHY) {
            if (room > 40) {
                this.search.render(pen, x + w - 97 - Math.min(78, room - 4), y + 6, Math.min(78, room - 4));
            }
        } else {
            this.floor.heights(pen, after + 4, y + 6, room);
        }
    }

    private void legend(final PagePen pen, final int x, final int y, final int w) {
        final NetManagerPalette.Colours c = NetManagerPalette.get();
        pen.fill(x, y, w, LEGEND_H, pen.soft());
        pen.fill(x, y, w, 1, pen.line());
        final String right = this.view == View.FLOOR ? PagePen.say(NetManagerTexts.CLICK_A_STACK)
                : this.hierarchy.said();
        final int end = x + w - 12 - pen.smallW(right);
        pen.smallTo(right, x + w - 8, y + 4, pen.dim());
        int at = x + 8;
        final TextKey[] cables = {NetManagerTexts.FIBRE, NetManagerTexts.HBW, NetManagerTexts.ETHERNET,
            NetManagerTexts.WIFI};
        final Cable[] looks = {new Cable(c.fibre(), 3, false), new Cable(c.hbw(), 2, false),
            new Cable(c.ethernet(), 1, false), new Cable(c.air(), 1, true)};
        for (int i = 0; i < cables.length; i++) {
            final String name = PagePen.say(cables[i]);
            if (at + 26 + pen.smallW(name) > end) {
                return;
            }
            run(pen, new int[][] {{at, y + 7}, {at + 14, y + 7}}, looks[i]);
            pen.small(name, at + 18, y + 4, pen.dim());
            at += 26 + pen.smallW(name);
        }
        final TextKey[] states = {NetManagerTexts.UP, NetManagerTexts.BUSY, NetManagerTexts.DOWN};
        final int[] tones = {c.good(), c.warn(), c.bad()};
        for (int i = 0; i < states.length; i++) {
            final String name = PagePen.say(states[i]);
            if (at + 14 + pen.smallW(name) > end) {
                return;
            }
            pen.fill(at, y + 5, 4, 4, tones[i]);
            pen.small(name, at + 7, y + 4, pen.dim());
            at += 14 + pen.smallW(name);
        }
    }

    private void fit() {
        this.zoom = 1.0;
        this.panX = 0.0;
        this.panY = 0.0;
    }

    /** A machine on the map: its picture on a tile edged in its kind's colour, its state in a corner, its name under. */
    void node(final PagePen pen, final int middle, final int y, final NetManagerModel.Machine machine,
              final int nameRoom) {
        final int colour = NetManagerPalette.kind(machine.node().kind());
        final boolean picked = machine.id().equals(this.model.picked());
        final boolean found = this.search.finds(machine.name(), machine.hostname(), machine.address());
        if (picked) {
            pen.fill(middle - 13, y - 2, 26, 26, PagePen.mix(colour, pen.page(), 0.6));
        }
        pen.fill(middle - 11, y, 22, 22, pen.page());
        pen.outline(middle - 11, y, 22, 22, found ? colour : pen.line());
        pen.fill(middle - 11, y, 22, 2, found ? colour : pen.line());
        MachinePictures.draw(pen.graphics(), middle - 8, y + 4, machine.node().kind(), machine.era(), pen.skin());
        pen.fill(middle + 6, y + 17, 5, 5, pen.page());
        pen.fill(middle + 7, y + 18, 4, 4, tone(machine));
        final String name = machine.hostname().isEmpty() ? machine.name() : machine.hostname();
        pen.smallMid(pen.cut(name, nameRoom), middle, y + 25, found ? pen.ink() : pen.dim());
        if (machine.node().nameConflict()) {
            pen.outline(middle - 13, y - 2, 26, 26, NetManagerPalette.get().bad());
        }
        this.drawn(pen, machine, middle, y + 11);
        pen.spot("map.machine." + machine.id(), middle - 11, y, 22, 32, () -> this.press(machine.id()));
    }

    /** The machine was drawn with its middle there: what the pointer is asked against, and a test. */
    void drawn(final PagePen pen, final NetManagerModel.Machine machine, final int x, final int y) {
        this.drawn.put(machine.id(), new int[] {x, y});
        this.seen.put(machine.id(), pen.inWindow(x, y));
    }

    /** The first press picks a machine; the next, on the one picked, opens all that is known of it. */
    void press(final String id) {
        if (id.equals(this.model.picked())) {
            this.manager.go(NetPage.DEVICES);
        } else {
            this.model.pick(id);
        }
    }

    /** The card of what the pointer is on, beside it and inside the map's box. */
    void card(final PagePen pen, final int x, final int y, final int w, final int h) {
        for (final Map.Entry<String, int[]> at : this.drawn.entrySet()) {
            final int[] p = at.getValue();
            final NetManagerModel.Machine machine = pen.over(p[0] - 11, p[1] - 11, 22, 22)
                    ? this.model.machine(at.getKey()) : null;
            if (machine == null) {
                continue;
            }
            final NetManagerPalette.Colours c = NetManagerPalette.get();
            final String link = NetworkLinkWords.of(machine.node().link());
            final boolean tells = machine.cpu() >= 0;
            final int wide = Math.max(92, 16 + pen.strongW(machine.name()));
            final int high = tells ? 44 : 26;
            final int cx = Math.max(x + 2, Math.min(x + w - wide - 2, p[0] + 15));
            final int cy = Math.max(y + 2, Math.min(y + h - high - 2, p[1] - 10));
            pen.fill(cx, cy, wide, high, c.card());
            pen.outline(cx, cy, wide, high, pen.accent());
            pen.strong(pen.cut(machine.name(), wide), cx + 6, cy + 4, c.cardInk());
            pen.fill(cx + wide - 10, cy + 5, 5, 5, tone(machine));
            int line = cy + 14;
            if (tells) {
                line = cardLine(pen, cx, line, wide, PagePen.say(NetManagerTexts.CPU),
                        PagePen.say(NetManagerTexts.PERCENT.with(machine.cpu())));
                line = cardLine(pen, cx, line, wide, PagePen.say(NetManagerTexts.MEMORY),
                        PagePen.say(NetManagerTexts.PERCENT.with(machine.memory())));
            }
            cardLine(pen, cx, line, wide, PagePen.say(NetManagerTexts.LINK), pen.cut(link, wide - 40));
            return;
        }
    }

    private static int cardLine(final PagePen pen, final int x, final int y, final int w, final String name,
                                final String value) {
        final NetManagerPalette.Colours c = NetManagerPalette.get();
        pen.small(name, x + 6, y, c.cardDim());
        pen.smallTo(value, x + w - 6, y, c.cardInk());
        return y + PagePen.LINE_H;
    }

    /** What a machine's state is drawn in: down in red, busy in amber, up in green. */
    static int tone(final NetManagerModel.Machine machine) {
        final NetManagerPalette.Colours c = NetManagerPalette.get();
        return !machine.up() ? c.bad() : machine.cpu() >= 70 ? c.warn() : c.good();
    }

    /** How the cable a machine is on is drawn: fibre the thickest, the air in dashes. */
    static Cable cableOf(final NetManagerModel.Machine machine) {
        final NetManagerPalette.Colours c = NetManagerPalette.get();
        if (machine.node().link().wifi() != null) {
            return new Cable(c.air(), 1, true);
        }
        final DataLink link = machine.node().link().dataLink();
        if (link == null) {
            return new Cable(c.ethernet(), 1, false);
        }
        // A straight one is fibre; the other backbones and the compute fabric are what HBW is; the rest reach a desk.
        return link.straight() ? new Cable(c.fibre(), 3, false) : switch (link.line()) {
            case BACKBONE, HPC, LONG_DISTANCE -> new Cable(c.hbw(), 2, false);
            case ACCESS, CRAFTING -> new Cable(c.ethernet(), 1, false);
        };
    }

    /** A cable through those points, each of its runs straight across or straight down. */
    static void run(final PagePen pen, final int[][] points, final Cable cable) {
        final int half = cable.thick() / 2;
        for (int i = 1; i < points.length; i++) {
            final int x = Math.min(points[i - 1][0], points[i][0]);
            final int y = Math.min(points[i - 1][1], points[i][1]);
            final int w = Math.abs(points[i][0] - points[i - 1][0]);
            final int h = Math.abs(points[i][1] - points[i - 1][1]);
            if (!cable.dashed()) {
                pen.fill(x - half, y - half, w + cable.thick(), h + cable.thick(), cable.colour());
                continue;
            }
            for (int dot = 0; dot <= Math.max(w, h); dot += 5) {
                pen.fill(w >= h ? x + dot : x - half, w >= h ? y - half : y + dot,
                        w >= h ? Math.min(3, w - dot + 1) : 1, w >= h ? 1 : Math.min(3, h - dot + 1), cable.colour());
            }
        }
    }

    /** The traffic on a cable: {@code dots} that go from its first point to its last and come round again. */
    static void flow(final PagePen pen, final int[][] points, final Cable cable, final int dots) {
        int whole = 0;
        for (int i = 1; i < points.length; i++) {
            whole += Math.abs(points[i][0] - points[i - 1][0]) + Math.abs(points[i][1] - points[i - 1][1]);
        }
        final double phase = (Util.getMillis() % LAP_MS) / (double) LAP_MS;
        final int size = cable.thick() > 1 ? 3 : 2;
        final int colour = PagePen.mix(cable.colour(), pen.ink(), 0.35);
        for (int d = 0; d < dots; d++) {
            double left = (phase + (double) d / dots) % 1.0 * whole;
            for (int i = 1; i < points.length; i++) {
                final int run = Math.abs(points[i][0] - points[i - 1][0])
                        + Math.abs(points[i][1] - points[i - 1][1]);
                if (left <= run && run > 0) {
                    final int px = (int) Math.round(points[i - 1][0] + (points[i][0] - points[i - 1][0]) * left / run);
                    final int py = (int) Math.round(points[i - 1][1] + (points[i][1] - points[i - 1][1]) * left / run);
                    pen.fill(px - size / 2, py - size / 2, size, size, colour);
                    break;
                }
                left -= run;
            }
        }
    }

    /** How many dots a cable carries: one while it is quiet, more the more goes along it. */
    static int dotsOf(final int traffic) {
        return traffic <= 0 ? 0 : traffic < 16 ? 1 : traffic < 128 ? 2 : traffic < 1_024 ? 3 : 4;
    }

    private static void ground(final PagePen pen, final int x, final int y, final int w, final int h) {
        pen.fill(x, y, w, h, PagePen.mix(pen.page(), pen.soft(), 0.5));
        final int dot = PagePen.mix(pen.page(), pen.line(), 0.7);
        for (int gy = y + GRID / 2; gy < y + h; gy += GRID) {
            for (int gx = x + GRID / 2; gx < x + w; gx += GRID) {
                pen.fill(gx, gy, 1, 1, dot);
            }
        }
        pen.fill(x, y, w, 1, pen.line());
    }

    /** The ways to see the network. */
    enum View {

        HIERARCHY("hierarchy", NetManagerTexts.HIERARCHY),
        FLOOR("floor", NetManagerTexts.FLOOR_PLAN),
        INDEX("index", NetManagerTexts.INDEX);

        private final String id;
        private final TextKey title;

        View(final String id, final TextKey title) {
            this.id = id;
            this.title = title;
        }
    }

    /** How a cable is drawn. */
    record Cable(int colour, int thick, boolean dashed) {
    }
}
