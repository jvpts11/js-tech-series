/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.desktop.NetworkViewPayload;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Pakard's Serviceward Manager (computers/docs/design/operating-systems.md): the cluster in a tree, its nodes and its
 * packages each with a light; the packages with their status, where each runs and its switching; and the events, a
 * node falling and its packages moving to the next node, as this window saw them happen.
 */
@PaletteHolder
@TextHolder
public final class ServicewardApp implements IMenuedApp {

    private final IHostAddress host;
    private final Consumer<NetworkViewPayload> listener = this::onView;
    private final List<String[]> events = new ArrayList<>();
    private NetworkViewPayload view;
    private long askedAt = Long.MIN_VALUE;
    private OsSkin skin = OsSkin.fallback();
    private final ProgramMenus menus = new ProgramMenus(this, "serviceward").file(FILE, List::of)
            .add(VIEW, () -> List.of(ProgramMenus.refresh(this::ask),
                    ProgramMenus.item(CLEAR_EVENTS, !this.events.isEmpty(), this.events::clear))).help(HELP);

    private static final int MENU_H = ProgramMenus.HEIGHT;
    private static final int TREE_W = 128;
    private static final int ROW_H = 11;
    private static final int MOST_EVENTS = 16;
    private static final long ASK_EVERY_TICKS = 40L;
    /** Serviceward's colours: up, moved, down. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/serviceward",
            new Colours(0xFF2E8A3A, 0xFFC8902E, 0xFFB83A30));

    private static final TextKey TITLE = TextKey.of("jsc.serviceward.title", "Serviceward Manager");
    private static final TextKey FILE = TextKey.of("jsc.serviceward.file", "File");
    private static final TextKey VIEW = TextKey.of("jsc.serviceward.view", "View");
    private static final TextKey CLEAR_EVENTS = TextKey.of("jsc.serviceward.clear_events", "Clear the events");
    private static final TextKey HELP = TextKey.of("jsc.serviceward.help", "Help");
    private static final TextKey CLUSTERS = TextKey.of("jsc.serviceward.clusters", "Clusters");
    private static final TextKey PACKAGES = TextKey.of("jsc.serviceward.packages", "Packages");
    private static final TextKey PACKAGES_OF = TextKey.of("jsc.serviceward.packages_of", "Packages of %s");
    private static final TextKey PACKAGE = TextKey.of("jsc.serviceward.package", "Package");
    private static final TextKey STATUS = TextKey.of("jsc.serviceward.status", "Status");
    private static final TextKey RUNNING_ON = TextKey.of("jsc.serviceward.running_on", "Running on");
    private static final TextKey SWITCHING = TextKey.of("jsc.serviceward.switching", "Switching");
    private static final TextKey ENABLED = TextKey.of("jsc.serviceward.enabled", "enabled");
    private static final TextKey UP = TextKey.of("jsc.serviceward.up", "up");
    private static final TextKey MOVED = TextKey.of("jsc.serviceward.moved", "up, moved");
    private static final TextKey DOWN = TextKey.of("jsc.serviceward.down", "down");
    private static final TextKey EVENTS = TextKey.of("jsc.serviceward.events", "Events");
    private static final TextKey NODE_DOWN = TextKey.of("jsc.serviceward.node_down", "Node %s stopped answering.");
    private static final TextKey NODE_UP = TextKey.of("jsc.serviceward.node_up", "Node %s answers again.");
    private static final TextKey HALTED = TextKey.of("jsc.serviceward.halted", "Package %s halted on %s.");
    private static final TextKey STARTED = TextKey.of("jsc.serviceward.started", "Package %s started on %s.");
    private static final TextKey GOES_ON = TextKey.of("jsc.serviceward.goes_on",
            "Its Operations go on from where they were.");
    private static final TextKey NO_CLUSTER = TextKey.of("jsc.serviceward.no_cluster",
            "This server defines no cluster: cmapplyconf <cluster> <node> <node> makes one.");

    public ServicewardApp(final IHostAddress host) {
        this.host = host;
        NetworkViews.listen(listener);
        ask();
    }

    @Override
    public String title() {
        return GameText.resolve(TITLE);
    }

    @Override
    public int defaultWidth() {
        return 440;
    }

    @Override
    public int defaultHeight() {
        return 240;
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        final Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.getGameTime() - askedAt >= ASK_EVERY_TICKS) {
            ask();
        }
        g.fill(x, y, x + width, y + height, skin.windowBg());
        page(g, font, x, y, width, height);
        menus.render(g, new UiContext(skin, font, mouseX, mouseY, partialTick), x, y, width, height);
    }

    @Override
    public ProgramMenus menus() {
        return menus;
    }

    /* The cluster's tree, its packages and its events. */
    private void page(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                      final int height) {
        final int top = y + MENU_H + 2;
        skin.field(g, x + 2, top, TREE_W, y + height - top - 2, false);
        if (view == null) {
            return;
        }
        if (view.packages().isEmpty() && clusterNodes().isEmpty()) {
            Draw.text(g, font, Texts.clip(font, GameText.resolve(NO_CLUSTER), width - TREE_W - 16), x + TREE_W + 8,
                    top + 4, skin.dim());
            return;
        }
        renderTree(g, font, x + 2, top);
        renderPackages(g, font, x + TREE_W + 6, top, width - TREE_W - 8);
        renderEvents(g, font, x + TREE_W + 6, top + ROW_H * 6 + 16, width - TREE_W - 8, y + height - 2);
    }

    @Override
    public void onClosed() {
        NetworkViews.forget(listener);
    }

    private void ask() {
        final Minecraft mc = Minecraft.getInstance();
        askedAt = mc.level == null ? 0L : mc.level.getGameTime();
        PacketDistributor.sendToServer(NetworkViewPayload.asking(host));
    }

    /* A new view: what changed since the last one becomes events, a node falling and its packages moving. */
    private void onView(final NetworkViewPayload payload) {
        if (!payload.hostPos().equals(host)) {
            return;
        }
        final NetworkViewPayload was = view;
        view = payload;
        if (was == null) {
            return;
        }
        for (final NetworkViewPayload.Node node : payload.nodes()) {
            final NetworkViewPayload.Node before = nodeNamed(was, node.name());
            final boolean down = node.status() == NetworkViewPayload.Status.CRITICAL;
            if (before != null && (before.status() == NetworkViewPayload.Status.CRITICAL) != down) {
                event(down ? GameText.resolve(NODE_DOWN.with(node.name()))
                        : GameText.resolve(NODE_UP.with(node.name())), down ? 2 : 0);
            }
        }
        for (final NetworkViewPayload.Package pkg : payload.packages()) {
            final NetworkViewPayload.Package before = packageNamed(was, pkg.service());
            if (before == null || before.on().equals(pkg.on())) {
                continue;
            }
            // It halts where it ran and starts where it runs: down, it runs nowhere, and has no node to name.
            if (!before.on().isEmpty()) {
                event(GameText.resolve(HALTED.with(name(pkg.service()), before.on())), 1);
            }
            if (!pkg.on().isEmpty()) {
                event(GameText.resolve(STARTED.with(name(pkg.service()), pkg.on())), 0);
                event(GameText.resolve(GOES_ON), 0);
            }
        }
    }

    private void event(final String words, final int level) {
        final Minecraft mc = Minecraft.getInstance();
        final long day = mc.level == null ? 0L : (mc.level.getDayTime() + 6_000L) % 24_000L;
        events.add(new String[] {String.format(Locale.ROOT, "%02d:%02d", day / 1_000L, day % 1_000L * 60L / 1_000L),
            String.valueOf(level), words});
        while (events.size() > MOST_EVENTS) {
            events.removeFirst();
        }
    }

    private List<NetworkViewPayload.Node> clusterNodes() {
        final List<NetworkViewPayload.Node> out = new ArrayList<>();
        for (final NetworkViewPayload.Node node : view.nodes()) {
            for (final NetworkViewPayload.Package pkg : view.packages()) {
                if (pkg.first().equals(node.name()) || pkg.on().equals(node.name())) {
                    out.add(node);
                    break;
                }
            }
        }
        return out;
    }

    private void renderTree(final GuiGraphics g, final Font font, final int x, final int top) {
        final Colours c = PALETTE.get();
        int ry = top + 3;
        Draw.text(g, font, GameText.resolve(CLUSTERS), x + 4, ry, skin.text());
        ry += ROW_H;
        g.fill(x + 10, ry + 2, x + 15, ry + 7, c.up());
        Draw.text(g, font, Texts.clip(font, view.name(), TREE_W - 24), x + 18, ry, skin.text());
        ry += ROW_H;
        for (final NetworkViewPayload.Node node : clusterNodes()) {
            final boolean down = node.status() == NetworkViewPayload.Status.CRITICAL;
            g.fill(x + 18, ry + 2, x + 23, ry + 7, down ? c.down() : c.up());
            Draw.text(g, font, Texts.clip(font, node.name(), TREE_W - 32), x + 26, ry, skin.text());
            ry += ROW_H;
        }
        Draw.text(g, font, GameText.resolve(PACKAGES), x + 10, ry, skin.text());
        ry += ROW_H;
        for (final NetworkViewPayload.Package pkg : view.packages()) {
            g.fill(x + 18, ry + 2, x + 23, ry + 7, colourOf(c, pkg));
            Draw.text(g, font, Texts.clip(font, name(pkg.service()), TREE_W - 32), x + 26, ry, skin.text());
            ry += ROW_H;
        }
    }

    private void renderPackages(final GuiGraphics g, final Font font, final int x, final int top, final int w) {
        final Colours c = PALETTE.get();
        Draw.text(g, font, GameText.resolve(PACKAGES_OF.with(view.name())), x, top + 1, skin.text());
        skin.field(g, x, top + 11, w, ROW_H * 5 + 2, false);
        final int[] cols = {x + 4, x + w * 30 / 100, x + w * 55 / 100, x + w * 78 / 100};
        final TextKey[] heads = {PACKAGE, STATUS, RUNNING_ON, SWITCHING};
        g.fill(x + 1, top + 12, x + w - 1, top + 12 + ROW_H, skin.panelBg());
        for (int i = 0; i < heads.length; i++) {
            Draw.text(g, font, GameText.resolve(heads[i]), cols[i], top + 13, skin.text());
        }
        int ry = top + 13 + ROW_H;
        for (final NetworkViewPayload.Package pkg : view.packages()) {
            final TextKey status = pkg.on().isEmpty() ? DOWN : pkg.on().equals(pkg.first()) ? UP : MOVED;
            Draw.text(g, font, Texts.clip(font, name(pkg.service()), cols[1] - cols[0] - 4), cols[0], ry, skin.text());
            Draw.text(g, font, GameText.resolve(status), cols[1], ry, colourOf(c, pkg));
            Draw.text(g, font, pkg.on().isEmpty() ? "-" : pkg.on(), cols[2], ry, skin.text());
            Draw.text(g, font, GameText.resolve(ENABLED), cols[3], ry, skin.text());
            ry += ROW_H;
        }
    }

    private void renderEvents(final GuiGraphics g, final Font font, final int x, final int top, final int w,
                              final int bottom) {
        final Colours c = PALETTE.get();
        Draw.text(g, font, GameText.resolve(EVENTS), x, top, skin.text());
        skin.field(g, x, top + 10, w, bottom - top - 10, false);
        int ry = top + 13;
        for (final String[] event : events) {
            if (ry > bottom - 9) {
                break;
            }
            Draw.text(g, font, event[0], x + 4, ry, skin.dim());
            final int level = Integer.parseInt(event[1]);
            g.fill(x + 34, ry + 1, x + 39, ry + 6, level == 2 ? c.down() : level == 1 ? c.moved() : c.up());
            Draw.text(g, font, Texts.clip(font, event[2], w - 48), x + 43, ry, skin.text());
            ry += ROW_H;
        }
    }

    private static int colourOf(final Colours c, final NetworkViewPayload.Package pkg) {
        return pkg.on().isEmpty() ? c.down() : pkg.on().equals(pkg.first()) ? c.up() : c.moved();
    }

    private static NetworkViewPayload.Node nodeNamed(final NetworkViewPayload v, final String name) {
        for (final NetworkViewPayload.Node node : v.nodes()) {
            if (node.name().equals(name)) {
                return node;
            }
        }
        return null;
    }

    private static NetworkViewPayload.Package packageNamed(final NetworkViewPayload v, final String service) {
        for (final NetworkViewPayload.Package pkg : v.packages()) {
            if (pkg.service().equals(service)) {
                return pkg;
            }
        }
        return null;
    }

    /* A package's name: its service's id without its namespace. */
    private static String name(final String service) {
        final int colon = service.indexOf(':');
        return colon < 0 ? service : service.substring(colon + 1);
    }

    /** Serviceward's colours. */
    public record Colours(int up, int moved, int down) {
    }
}
