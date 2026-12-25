/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.client.os.netmap.NetworkMapCache;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.netmap.MapTree;
import dev.jstech.computers.operation.payload.NetworkMapPayload;
import dev.jstech.computers.operation.payload.NetworkNodeInfo;
import dev.jstech.computers.operation.payload.NodeLink;
import dev.jstech.computers.operation.payload.RequestNetworkMapPayload;
import dev.jstech.computers.client.glasses.GlassesClient;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.UiComponent;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.guide.TextTable;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * The Network Manager's Map: the network's machines as icons by kind, each in a ring for its state, on a dark grid;
 * the cables from each to what it hangs from, by family, with dots running along them for its traffic, green to red
 * by use; laid out as a Hierarchy or as a Floor plan; datacenter sections and optical routers as groups that open;
 * federated networks as clouds past their gateways; and beside it a search, the picked machine's details and the
 * legend, a minimap, Fit and the zoom.
 */
final class NetworkMapView extends UiComponent {

    private final IMapSource source;
    /** The groups the player opened or closed, against what each comes up as. */
    private final Set<String> turned = new HashSet<>();
    /** The groups open in this frame. */
    private Set<String> open = Set.of();
    private final List<Spot> spots = new ArrayList<>();
    private final StringBuilder search = new StringBuilder();
    private boolean floorPlan;
    private boolean searching;
    private @Nullable String picked;
    private double zoom = 1.0;
    private double panX;
    private double panY;
    private boolean panning;
    private double lastX;
    private double lastY;
    private final Every asking = Every.startingNow(ASK_MS);

    static final int SIDE_W = 146;
    static final int BAR_H = 14;
    static final int STATUS_H = 11;
    private static final int ICON = 20;
    private static final int MARGIN = 26;
    private static final int GRID = 16;
    private static final int MINI_W = 64;
    private static final int MINI_H = 40;
    private static final long ASK_MS = 1_000L;
    /** The most machines a network has for its groups to come up open; past that each comes up closed. */
    private static final int MOST_OPENED = 40;
    private static final double MOST_ZOOM = 4.0;
    private static final double LEAST_ZOOM = 0.3;
    private static final String PEER = "peer:";

    NetworkMapView(final IMapSource source) {
        this.source = source;
    }

    /** Lays the Map out as a Floor plan, or as a Hierarchy. */
    void floorPlan(final boolean plan) {
        this.floorPlan = plan;
        this.zoom = 1.0;
        this.panX = 0;
        this.panY = 0;
    }

    boolean floorPlan() {
        return this.floorPlan;
    }

    /** Opens or closes the group {@code id}. */
    void toggle(final String id) {
        if (!this.turned.remove(id)) {
            this.turned.add(id);
        }
    }

    /** The machine picked, by its node id, or null. */
    @Nullable
    String picked() {
        return this.picked;
    }

    @Override
    public void render(final GuiGraphics g, final UiContext ctx) {
        final IHostAddress host = this.source.host();
        if (host != null && this.asking.due()) {
            PacketDistributor.sendToServer(new RequestNetworkMapPayload(host));
        }
        this.spots.clear();
        this.source.clearDrawn();
        final Font font = ctx.font();
        final NetworkMapPalette.Colours c = NetworkMapPalette.get();
        final int mapX = x();
        final int mapY = y() + BAR_H;
        final int mapW = Math.max(40, width() - SIDE_W - 3);
        final int mapH = Math.max(30, height() - BAR_H - STATUS_H - 1);
        final NetworkMapPayload data = host == null ? null : NetworkMapCache.of(host);
        final Map<String, NetworkNodeInfo> nodes = new HashMap<>();
        for (final NetworkNodeInfo node : this.source.nodes()) {
            nodes.put(node.id(), node);
        }
        final List<MapTree.Item> items = items(this.source.nodes(), data);
        this.open = opened(data);
        final Map<String, double[]> places = this.floorPlan ? MapTree.floorPlan(items, this.open)
                : MapTree.hierarchy(items, this.open);
        final double[] fit = MapTree.fit(places.values(), mapW, mapH, MARGIN);
        final Map<String, int[]> at = new HashMap<>();
        for (final Map.Entry<String, double[]> place : places.entrySet()) {
            final double sx = fit[1] + place.getValue()[0] * fit[0];
            final double sy = fit[2] + place.getValue()[1] * fit[0];
            at.put(place.getKey(), new int[] {(int) Math.round(mapX + mapW / 2.0 + (sx - mapW / 2.0) * this.zoom
                    + this.panX), (int) Math.round(mapY + mapH / 2.0 + (sy - mapH / 2.0) * this.zoom + this.panY)});
        }
        this.toolbar(g, ctx, font);
        g.fill(mapX, mapY, mapX + mapW, mapY + mapH, c.ground());
        final Map<String, NetworkMapPayload.Node> extras = extras(data);
        Draw.pushScissor(g, mapX, mapY, mapX + mapW, mapY + mapH);
        try {
            this.grid(g, c, mapX, mapY, mapW, mapH);
            final Map<String, MapTree.Item> byId = new HashMap<>();
            for (final MapTree.Item item : items) {
                byId.put(item.id(), item);
            }
            for (final Map.Entry<String, int[]> placed : at.entrySet()) {
                final MapTree.Item item = byId.get(placed.getKey());
                final int[] from = item == null ? null : at.get(item.parent());
                if (from != null) {
                    final NetworkNodeInfo node = nodes.get(item.id());
                    final NetworkMapPayload.Node extra = extras.get(item.id());
                    this.cable(g, c, from, placed.getValue(), node == null ? null : node.link(),
                            extra == null ? 0 : extra.load());
                }
            }
            for (final Map.Entry<String, int[]> placed : at.entrySet()) {
                this.thing(g, font, c, placed.getKey(), placed.getValue(), nodes, extras, data);
            }
        } finally {
            Draw.popScissor(g);
        }
        // Only once something lies out of the view: with all of it in sight the minimap would only cover a corner.
        if (at.values().stream().anyMatch(p -> p[0] < mapX || p[1] < mapY || p[0] >= mapX + mapW
                || p[1] >= mapY + mapH)) {
            this.minimap(g, c, at, mapX + mapW - MINI_W - 4, mapY + mapH - MINI_H - 4, mapX, mapY, mapW, mapH);
        }
        this.side(g, ctx, font, x() + width() - SIDE_W, y() + BAR_H, SIDE_W, mapH, nodes, extras);
        this.status(g, ctx, font, data, nodes.size());
    }

    @Override
    public boolean mouseClicked(final double mx, final double my, final int button) {
        if (!contains(mx, my)) {
            this.searching = false;
            return false;
        }
        for (int i = this.spots.size() - 1; i >= 0; i--) {
            final Spot spot = this.spots.get(i);
            if (mx >= spot.x() && mx < spot.x() + spot.w() && my >= spot.y() && my < spot.y() + spot.h()) {
                spot.action().run();
                return true;
            }
        }
        this.searching = false;
        this.panning = true;
        this.lastX = mx;
        this.lastY = my;
        return true;
    }

    @Override
    public boolean mouseDragged(final double mx, final double my, final int button) {
        if (!this.panning) {
            return false;
        }
        this.panX += mx - this.lastX;
        this.panY += my - this.lastY;
        this.lastX = mx;
        this.lastY = my;
        return true;
    }

    @Override
    public boolean mouseReleased(final double mx, final double my, final int button) {
        final boolean was = this.panning;
        this.panning = false;
        return was;
    }

    @Override
    public boolean mouseScrolled(final double mx, final double my, final double delta) {
        if (!contains(mx, my)) {
            return false;
        }
        this.zoom = Math.max(LEAST_ZOOM, Math.min(MOST_ZOOM, this.zoom * (delta > 0 ? 1.12 : 1.0 / 1.12)));
        return true;
    }

    @Override
    public boolean charTyped(final char c) {
        if (!this.searching || c < ' ') {
            return false;
        }
        if (this.search.length() < 32) {
            this.search.append(c);
        }
        return true;
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (!this.searching) {
            return false;
        }
        if (key == GLFW.GLFW_KEY_BACKSPACE && !this.search.isEmpty()) {
            this.search.setLength(this.search.length() - 1);
        } else if (key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_ENTER) {
            this.searching = false;
        }
        return true;
    }

    @Override
    public boolean takesTyping() {
        return this.searching;
    }

    /* The things the Map shows: its nodes where the computer says they stand, its groups, its federated networks. */
    private static List<MapTree.Item> items(final List<NetworkNodeInfo> nodes, @Nullable final NetworkMapPayload data) {
        final Map<String, NetworkMapPayload.Node> extras = extras(data);
        String main = "";
        for (final NetworkNodeInfo node : nodes) {
            if (node.kind() == NetworkNodeInfo.KIND_MAINFRAME) {
                main = node.id();
            }
        }
        final List<MapTree.Item> items = new ArrayList<>();
        for (final NetworkNodeInfo node : nodes) {
            final NetworkMapPayload.Node extra = extras.get(node.id());
            final boolean placed = extra != null && extra.pos() != NetworkMapPayload.NO_PLACE;
            final String parent = node.id().equals(main) ? "" : extra == null || extra.parent().isEmpty() ? main
                    : extra.parent();
            items.add(new MapTree.Item(node.id(), parent, false, placed, placed ? BlockPos.getX(extra.pos()) : 0,
                    placed ? BlockPos.getZ(extra.pos()) : 0));
        }
        if (data != null) {
            for (final NetworkMapPayload.Group group : data.groups()) {
                items.add(new MapTree.Item(group.id(), group.parent(), true, true, BlockPos.getX(group.pos()),
                        BlockPos.getZ(group.pos())));
            }
            for (final NetworkMapPayload.Peer peer : data.peers()) {
                items.add(new MapTree.Item(PEER + peer.name(), peer.gateway().isEmpty() ? main : peer.gateway(), false,
                        false, 0, 0));
            }
        }
        return items;
    }

    /* The groups open now: every one while the Map has room for all its machines, else none, but for those turned. */
    private Set<String> opened(@Nullable final NetworkMapPayload data) {
        final Set<String> out = new HashSet<>();
        if (data != null) {
            final boolean roomForAll = data.nodes().size() <= MOST_OPENED;
            for (final NetworkMapPayload.Group group : data.groups()) {
                if (roomForAll != this.turned.contains(group.id())) {
                    out.add(group.id());
                }
            }
        }
        return out;
    }

    /* The machines that hang from the group: a section's servers as the network counts them, a router's as they are. */
    private static int machinesOf(final NetworkMapPayload data, final NetworkMapPayload.Group group) {
        if (group.kind() == NetworkMapPayload.GROUP_SECTION) {
            return group.count();
        }
        int count = 0;
        for (final NetworkMapPayload.Node node : data.nodes()) {
            if (node.parent().equals(group.id())) {
                count++;
            }
        }
        return count;
    }

    private static Map<String, NetworkMapPayload.Node> extras(@Nullable final NetworkMapPayload data) {
        final Map<String, NetworkMapPayload.Node> extras = new HashMap<>();
        if (data != null) {
            for (final NetworkMapPayload.Node node : data.nodes()) {
                extras.put(node.id(), node);
            }
        }
        return extras;
    }

    /* Hierarchy and Floor plan, Fit and the zoom, along the top. */
    private void toolbar(final GuiGraphics g, final UiContext ctx, final Font font) {
        int bx = x();
        bx = this.toggle(g, ctx, font, bx, NetworkMapTexts.HIERARCHY, !this.floorPlan, () -> this.floorPlan(false));
        bx = this.toggle(g, ctx, font, bx + 2, NetworkMapTexts.FLOOR_PLAN, this.floorPlan, () -> this.floorPlan(true));
        bx = this.toggle(g, ctx, font, bx + 8, NetworkMapTexts.FIT, false, () -> {
            this.zoom = 1.0;
            this.panX = 0;
            this.panY = 0;
        });
        // The search, over the side panel; the zoom before it only where it fits whole, which a narrow window may not.
        final int sx = x() + width() - SIDE_W;
        final String zoom = GameText.resolve(NetworkMapTexts.ZOOM.with(Math.round(this.zoom * 100)));
        if (bx + 8 + font.width(zoom) <= sx - 4) {
            Draw.text(g, font, zoom, bx + 8, y() + 3, ctx.skin().dim());
        }
        g.fill(sx, y() + 1, x() + width(), y() + BAR_H - 1, ctx.skin().fieldBg());
        Draw.outline(g, sx, y() + 1, SIDE_W, BAR_H - 2, this.searching ? ctx.skin().accent() : ctx.skin().edge());
        final String words = this.search.isEmpty() && !this.searching ? GameText.resolve(NetworkMapTexts.SEARCH)
                : this.search + (this.searching ? "_" : "");
        Draw.text(g, font, font.plainSubstrByWidth(words, SIDE_W - 6), sx + 3, y() + 3,
                this.search.isEmpty() ? ctx.skin().dim() : ctx.skin().text());
        this.spots.add(new Spot(sx, y(), SIDE_W, BAR_H, () -> this.searching = true));
    }

    private int toggle(final GuiGraphics g, final UiContext ctx, final Font font, final int bx,
                       final TextKey label, final boolean lit, final Runnable action) {
        final String word = GameText.resolve(label);
        final int bw = font.width(word) + 8;
        g.fill(bx, y() + 1, bx + bw, y() + BAR_H - 1, lit ? ctx.skin().listHover() : ctx.skin().fieldBg());
        Draw.outline(g, bx, y() + 1, bw, BAR_H - 2, lit ? ctx.skin().accent() : ctx.skin().edge());
        Draw.text(g, font, word, bx + 4, y() + 3, ctx.skin().text());
        this.spots.add(new Spot(bx, y(), bw, BAR_H, action));
        return bx + bw;
    }

    private void grid(final GuiGraphics g, final NetworkMapPalette.Colours c, final int mx, final int my,
                      final int mw, final int mh) {
        final int step = Math.max(6, (int) Math.round(GRID * this.zoom));
        final int offX = Math.floorMod((int) Math.round(this.panX), step);
        final int offY = Math.floorMod((int) Math.round(this.panY), step);
        for (int gx = mx + offX; gx < mx + mw; gx += step) {
            g.fill(gx, my, gx + 1, my + mh, c.grid());
        }
        for (int gy = my + offY; gy < my + mh; gy += step) {
            g.fill(mx, gy, mx + mw, gy + 1, c.grid());
        }
    }

    /* A cable from what a thing hangs from to it, in its family's colour, with its traffic's dots running along it. */
    private void cable(final GuiGraphics g, final NetworkMapPalette.Colours c, final int[] from, final int[] to,
                       @Nullable final NodeLink link, final int load) {
        final NetworkLinkDrawing.Style style = link == null || link.dataLink() == null
                ? new NetworkLinkDrawing.Style(c.dim(), 1, false) : NetworkLinkDrawing.style(link, this.source.era());
        line(g, from[0], from[1], to[0], to[1], style.colour(), style.thickness(), style.dashed());
        if (link != null && !link.up()) {
            return;
        }
        final int dots = 1 + load / 34;
        final double phase = (Util.getMillis() % 2400L) / 2400.0;
        final int ink = load >= 80 ? c.down() : load >= 50 ? c.busy() : c.up();
        for (int i = 0; i < dots; i++) {
            final double t = (phase + i / (double) dots) % 1.0;
            final int dx = (int) Math.round(to[0] + (from[0] - to[0]) * t);
            final int dy = (int) Math.round(to[1] + (from[1] - to[1]) * t);
            g.fill(dx - 1, dy - 1, dx + 2, dy + 2, ink);
        }
    }

    /* A machine, a group or a federated network: its icon in its ring, its name, and its second line. */
    private void thing(final GuiGraphics g, final Font font, final NetworkMapPalette.Colours c, final String id,
                       final int[] at, final Map<String, NetworkNodeInfo> nodes,
                       final Map<String, NetworkMapPayload.Node> extras, @Nullable final NetworkMapPayload data) {
        final int ix = at[0] - ICON / 2;
        final int iy = at[1] - ICON / 2;
        final NetworkNodeInfo node = nodes.get(id);
        String name;
        String second = "";
        int ring = c.up();
        MapGlyphs.Kind kind;
        if (node != null) {
            name = node.displayName();
            final NetworkMapPayload.Node extra = extras.get(id);
            ring = extra == null ? (node.online() ? c.up() : c.off()) : switch (extra.state()) {
                case NetworkMapPayload.STATE_BUSY -> c.busy();
                case NetworkMapPayload.STATE_DOWN -> c.down();
                case NetworkMapPayload.STATE_OFF -> c.off();
                default -> c.up();
            };
            kind = MapGlyphs.of(node.kind());
        } else if (id.startsWith(PEER)) {
            name = id.substring(PEER.length());
            second = GameText.resolve(NetworkMapTexts.FEDERATED);
            kind = MapGlyphs.Kind.CLOUD;
        } else {
            final NetworkMapPayload.Group group = groupOf(data, id);
            final boolean section = group != null && group.kind() == NetworkMapPayload.GROUP_SECTION;
            name = GameText.resolve(section ? NetworkMapTexts.DATACENTER.with(group.name())
                    : NetworkMapTexts.ROUTER.text());
            kind = section ? MapGlyphs.Kind.SECTION : MapGlyphs.Kind.ROUTER;
            if (group != null) {
                second = GameText.resolve((this.open.contains(id) ? NetworkMapTexts.OPENED : NetworkMapTexts.CLOSED)
                        .with(machinesOf(data, group)));
            }
        }
        final boolean matches = this.search.isEmpty() || name.toLowerCase(Locale.ROOT)
                .contains(this.search.toString().toLowerCase(Locale.ROOT));
        if (id.equals(this.picked)) {
            Draw.outline(g, ix - 3, iy - 3, ICON + 6, ICON + 6, c.picked());
        }
        g.fill(ix, iy, ix + ICON, iy + ICON, c.iconFill());
        Draw.outline(g, ix, iy, ICON, ICON, matches ? ring : c.off());
        Draw.outline(g, ix + 1, iy + 1, ICON - 2, ICON - 2, matches ? ring : c.off());
        MapGlyphs.draw(g, kind, ix + 5, iy + 5, matches ? c.ink() : c.dim(), c.iconFill());
        if (node != null && node.nameConflict()) {
            Draw.outline(g, ix - 2, iy - 2, ICON + 4, ICON + 4, c.down());
        }
        Draw.text(g, font, name, at[0] - font.width(name) / 2, iy + ICON + 2, matches ? c.ink() : c.dim());
        if (!second.isEmpty()) {
            Draw.text(g, font, second, at[0] - font.width(second) / 2, iy + ICON + 11, c.dim());
        }
        if (node != null) {
            this.source.nodeDrawn(ix, iy, ICON, ICON, node);
            this.spots.add(new Spot(ix, iy, ICON, ICON, () -> this.picked = id));
        } else if (!id.startsWith(PEER)) {
            this.spots.add(new Spot(ix, iy, ICON, ICON, () -> this.toggle(id)));
        }
    }

    @Nullable
    private static NetworkMapPayload.Group groupOf(@Nullable final NetworkMapPayload data, final String id) {
        if (data != null) {
            for (final NetworkMapPayload.Group group : data.groups()) {
                if (group.id().equals(id)) {
                    return group;
                }
            }
        }
        return null;
    }

    /* The whole Map small in a corner, and the part of it the view shows framed. */
    private void minimap(final GuiGraphics g, final NetworkMapPalette.Colours c, final Map<String, int[]> at,
                         final int mx, final int my, final int viewX, final int viewY, final int viewW,
                         final int viewH) {
        g.fill(mx, my, mx + MINI_W, my + MINI_H, c.minimap());
        Draw.outline(g, mx, my, MINI_W, MINI_H, c.grid());
        if (at.isEmpty()) {
            return;
        }
        final List<double[]> points = new ArrayList<>();
        for (final int[] p : at.values()) {
            points.add(new double[] {p[0], p[1]});
        }
        points.add(new double[] {viewX, viewY});
        points.add(new double[] {viewX + viewW, viewY + viewH});
        final double[] fit = MapTree.fit(points, MINI_W, MINI_H, 3);
        for (final int[] p : at.values()) {
            final int px = mx + (int) Math.round(fit[1] + p[0] * fit[0]);
            final int py = my + (int) Math.round(fit[2] + p[1] * fit[0]);
            g.fill(px, py, px + 2, py + 2, c.ink());
        }
        final int fx = mx + (int) Math.round(fit[1] + viewX * fit[0]);
        final int fy = my + (int) Math.round(fit[2] + viewY * fit[0]);
        Draw.outline(g, fx, fy, Math.max(4, (int) Math.round(viewW * fit[0])),
                Math.max(4, (int) Math.round(viewH * fit[0])), c.picked());
    }

    /* The side panel: the picked machine's details, then the legend. */
    private void side(final GuiGraphics g, final UiContext ctx, final Font font, final int sx, final int sy,
                      final int sw, final int sh, final Map<String, NetworkNodeInfo> nodes,
                      final Map<String, NetworkMapPayload.Node> extras) {
        g.fill(sx, sy, sx + sw, sy + sh, ctx.skin().windowBg());
        int ly = sy + 4;
        final NetworkNodeInfo node = this.picked == null ? null : nodes.get(this.picked);
        if (node == null) {
            Draw.text(g, font, GameText.resolve(NetworkMapTexts.PICK), sx + 4, ly, ctx.skin().dim());
            ly += 12;
        } else {
            final NetworkMapPayload.Node extra = extras.get(node.id());
            Draw.text(g, font, node.displayName(), sx + 4, ly, ctx.skin().text(), ctx.skin().windowBg(), 1.4F);
            ly += 15;
            ly = this.fact(g, ctx, font, sx, ly, NetworkMapTexts.ADDRESS, extra == null || extra.ipv4().isEmpty() ? "-"
                    : extra.ipv4(), ctx.skin().text());
            final int state = extra == null ? (node.online() ? NetworkMapPayload.STATE_UP : NetworkMapPayload.STATE_OFF)
                    : extra.state();
            final NetworkMapPalette.Colours c = NetworkMapPalette.get();
            ly = this.fact(g, ctx, font, sx, ly, NetworkMapTexts.STATE, GameText.resolve(switch (state) {
                case NetworkMapPayload.STATE_BUSY -> NetworkMapTexts.RUNNING_BUSY;
                case NetworkMapPayload.STATE_DOWN -> NetworkMapTexts.DOWN;
                case NetworkMapPayload.STATE_OFF -> NetworkMapTexts.OFF;
                default -> NetworkMapTexts.RUNNING;
            }), state == NetworkMapPayload.STATE_UP ? ctx.skin().text() : state == NetworkMapPayload.STATE_BUSY
                    ? c.busy() : c.down());
            if (extra != null) {
                ly = this.fact(g, ctx, font, sx, ly, NetworkMapTexts.CPU,
                        GameText.resolve(NetworkMapTexts.PERCENT.with(extra.load())), ctx.skin().text());
                if (extra.ramTotalMb() > 0) {
                    ly = this.fact(g, ctx, font, sx, ly, NetworkMapTexts.MEMORY, GameText.resolve(
                            NetworkMapTexts.PERCENT.with(Math.round(100.0 * extra.ramUsedMb() / extra.ramTotalMb()))),
                            ctx.skin().text());
                }
            }
            final String link = NetworkLinkDrawing.words(node.link());
            if (!link.isEmpty()) {
                ly = this.fact(g, ctx, font, sx, ly, NetworkMapTexts.LINK, extra == null ? link
                        : GameText.resolve(NetworkMapTexts.LINK_USE.with(link, extra.load())),
                        NetworkLinkDrawing.wordsColour(node.link()));
            }
            // On a holographic monitor, the machine drawn part by part instead of the Map.
            final boolean shown = node.id().equals(this.source.partsShown());
            final String parts = GameText.resolve(shown ? NetworkMapTexts.BACK_TO_MAP : NetworkMapTexts.PART_BY_PART);
            Draw.text(g, font, parts, sx + 4, ly, ctx.skin().accent());
            final String id = node.id();
            this.spots.add(new Spot(sx + 2, ly - 1, font.width(parts) + 4, 10,
                    () -> this.source.showParts(shown ? null : id)));
            ly += 11;
            // Offered to whoever has a pair of augmented reality glasses on them, worn or carried.
            if (GlassesClient.carried()) {
                final String lead = GameText.resolve(NetworkMapTexts.LEAD_GLASSES);
                Draw.text(g, font, lead, sx + 4, ly, ctx.skin().accent());
                this.spots.add(new Spot(sx + 2, ly - 1, font.width(lead) + 4, 10, () -> GlassesClient.leadTo(id)));
                ly += 11;
            }
        }
        g.fill(sx + 2, ly + 2, sx + sw - 2, ly + 3, ctx.skin().edge());
        ly += 6;
        Draw.text(g, font, GameText.resolve(NetworkMapTexts.LEGEND), sx + 4, ly, ctx.skin().text());
        ly += 10;
        final NetworkLinkDrawing.Legend legend = NetworkLinkDrawing.legend(font, this.source.nodes(),
                this.source.era());
        if (legend.width() > 0) {
            // The lines under the panel's own Legend, with no box of their own.
            ly += NetworkLinkDrawing.drawLegendRows(g, font, legend, sx + 6, ly, ctx.skin().text(),
                    ctx.skin().windowBg()) + 4;
        }
        final NetworkMapPalette.Colours c = NetworkMapPalette.get();
        int tx = sx + 4;
        Draw.text(g, font, GameText.resolve(NetworkMapTexts.TRAFFIC), tx, ly, ctx.skin().text());
        tx += font.width(GameText.resolve(NetworkMapTexts.TRAFFIC)) + 6;
        for (final int[] dot : new int[][] {{c.up(), 0}, {c.busy(), 1}, {c.down(), 2}}) {
            g.fill(tx, ly + 3, tx + 3, ly + 6, dot[0]);
            final String word = GameText.resolve(dot[1] == 0 ? NetworkMapTexts.LOW : dot[1] == 1 ? NetworkMapTexts.BUSY
                    : NetworkMapTexts.FULL);
            Draw.text(g, font, word, tx + 5, ly, ctx.skin().dim());
            tx += font.width(word) + 10;
        }
        ly += 11;
        for (final TextKey note : List.of(NetworkMapTexts.RINGS, NetworkMapTexts.HINT)) {
            final List<String> parts = TextTable.wrap(GameText.resolve(note), sw - 8, font::width);
            // A note there is no room for whole is left out, never cut in its middle.
            if (ly + parts.size() * 9 > sy + sh) {
                break;
            }
            for (final String part : parts) {
                Draw.text(g, font, part, sx + 4, ly, ctx.skin().dim());
                ly += 9;
            }
            ly += 2;
        }
    }

    private int fact(final GuiGraphics g, final UiContext ctx, final Font font, final int sx, final int ly,
                     final TextKey label, final String value, final int ink) {
        Draw.text(g, font, GameText.resolve(label), sx + 4, ly, ctx.skin().dim());
        Draw.text(g, font, font.plainSubstrByWidth(value, SIDE_W - 60), sx + 56, ly, ink);
        return ly + 10;
    }

    /* The line along the foot: the network, its machines and its closed groups; the layout on the right. */
    private void status(final GuiGraphics g, final UiContext ctx, final Font font,
                        @Nullable final NetworkMapPayload data, final int machines) {
        final int sy = y() + height() - STATUS_H;
        g.fill(x(), sy, x() + width(), y() + height(), ctx.skin().windowBg());
        g.fill(x(), sy, x() + width(), sy + 1, ctx.skin().edge());
        int closed = 0;
        if (data != null) {
            for (final NetworkMapPayload.Group group : data.groups()) {
                closed += this.open.contains(group.id()) ? 0 : 1;
            }
        }
        Draw.text(g, font, GameText.resolve(NetworkMapTexts.STATUS_LINE.with(this.source.networkName(), machines,
                closed)), x() + 3, sy + 2, ctx.skin().dim());
        final String layout = GameText.resolve(NetworkMapTexts.LAYOUT_LINE.with((this.floorPlan
                ? NetworkMapTexts.FLOOR_PLAN : NetworkMapTexts.HIERARCHY).text()));
        Draw.text(g, font, layout, x() + width() - font.width(layout) - 3, sy + 2, ctx.skin().dim());
    }

    /* A straight line {@code thick} pixels wide, dashed when asked. */
    static void line(final GuiGraphics g, final int x1, final int y1, final int x2, final int y2, final int ink,
                     final int thick, final boolean dashed) {
        final int steps = Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1));
        for (int i = 0; i <= steps; i++) {
            if (dashed && (i / 3) % 2 == 1) {
                continue;
            }
            final int px = steps == 0 ? x1 : x1 + (x2 - x1) * i / steps;
            final int py = steps == 0 ? y1 : y1 + (y2 - y1) * i / steps;
            g.fill(px, py, px + Math.max(1, thick), py + Math.max(1, thick), ink);
        }
    }

    /** What the Map draws from: the Network Manager it is a tab of. */
    interface IMapSource {

        /** The computer the Network Manager runs on, or null before it knows. */
        @Nullable
        IHostAddress host();

        /** The network's machines, as the node list gives them. */
        List<NetworkNodeInfo> nodes();

        /** The network's name. */
        String networkName();

        /** The era of the network's cables, for their colours. */
        @Nullable
        Era era();

        /** Forgets where the machines were drawn, for a new frame's hover cards. */
        void clearDrawn();

        /** A machine was drawn there, for its hover card. */
        void nodeDrawn(int x, int y, int w, int h, NetworkNodeInfo node);

        /** Shows the machine {@code id} part by part on a holographic monitor, or the Map again for null. */
        void showParts(@Nullable String id);

        /** The machine shown part by part, or null. */
        @Nullable
        String partsShown();
    }

    /* A place a click lands on and what it does. */
    private record Spot(int x, int y, int w, int h, Runnable action) {
    }
}
