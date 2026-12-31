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
import dev.jstech.computers.operation.payload.desktop.HelmViewPayload;
import dev.jstech.computers.os.harbor.HarborImages;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.ToIntFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The Helmsman Dashboard (computers/docs/design/virtual-machines.md): a cluster's health at a glance. Rings count the
 * deployments, pods and replica sets that are whole, a line follows the cluster's processors; under them the
 * deployments with their pods, the nodes with their load, a silent node in red, and the events as they happened.
 * The other pages list the nodes, the pods (where each runs and where it moved from) and the services.
 */
@PaletteHolder
@TextHolder
public final class HelmsmanDashboardApp implements IDesktopApp {

    private final IHostAddress host;
    private final Deque<Integer> cpuHistory = new ArrayDeque<>();
    private final Every sampling = new Every(SAMPLE_GAP_MS);
    private HelmViewPayload view;
    private Page page = Page.DEPLOYMENTS;
    private long askedAt = Long.MIN_VALUE / 2;
    private int lastX;
    private int lastY;

    private static final Set<HelmsmanDashboardApp> OPEN = new HashSet<>();
    private static final int HEAD_H = 18;
    private static final int SIDE_W = 74;
    private static final int CARD_H = 42;
    private static final int HISTORY = 40;
    /* How soon after a sample the next may be taken: short of the second between two of this window's own. */
    private static final long SAMPLE_GAP_MS = 750L;
    private static final long ASK_EVERY = 20L;
    /** The dashboard's colours. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/helmsman_dashboard",
            new Colours(0xFF326CE5, 0xFFFFFFFF, 0xFF1C2430, 0xFF6B7684, 0xFFF0F3F8, 0xFFDCE2EA, 0xFF2D6BE0,
                    0xFF2BA84A, 0xFFD9453B, 0xFFE59A2B, 0xFFE6EEFC, 0xFF5A86EC));

    private static final TextKey TITLE = TextKey.of("jsc.helmsman_dashboard.title", "Helmsman");
    private static final TextKey SEARCH = TextKey.of("jsc.helmsman_dashboard.search", "Search");
    private static final TextKey NAMESPACE = TextKey.of("jsc.helmsman_dashboard.namespace", "namespace: default");
    private static final TextKey CLUSTER = TextKey.of("jsc.helmsman_dashboard.cluster", "CLUSTER");
    private static final TextKey WORKLOADS = TextKey.of("jsc.helmsman_dashboard.workloads", "WORKLOADS");
    private static final TextKey NETWORK = TextKey.of("jsc.helmsman_dashboard.network", "NETWORK");
    private static final TextKey NODES = TextKey.of("jsc.helmsman_dashboard.nodes", "Nodes");
    private static final TextKey NAMESPACES = TextKey.of("jsc.helmsman_dashboard.namespaces", "Namespaces");
    private static final TextKey DEPLOYMENTS = TextKey.of("jsc.helmsman_dashboard.deployments", "Deployments");
    private static final TextKey PODS = TextKey.of("jsc.helmsman_dashboard.pods", "Pods");
    private static final TextKey JOBS = TextKey.of("jsc.helmsman_dashboard.jobs", "Jobs");
    private static final TextKey SERVICES = TextKey.of("jsc.helmsman_dashboard.services", "Services");
    private static final TextKey REPLICA_SETS = TextKey.of("jsc.helmsman_dashboard.replica_sets", "Replica sets");
    private static final TextKey CLUSTER_CPU = TextKey.of("jsc.helmsman_dashboard.cluster_cpu", "Cluster CPU");
    private static final TextKey EVENTS = TextKey.of("jsc.helmsman_dashboard.events", "Events");
    private static final TextKey NAME = TextKey.of("jsc.helmsman_dashboard.name", "Name");
    private static final TextKey IMAGE = TextKey.of("jsc.helmsman_dashboard.image", "Image");
    private static final TextKey AGE = TextKey.of("jsc.helmsman_dashboard.age", "Age");
    private static final TextKey NODE = TextKey.of("jsc.helmsman_dashboard.node", "Node");
    private static final TextKey MOVED_FROM = TextKey.of("jsc.helmsman_dashboard.moved_from", "moved from %s");
    private static final TextKey NOT_READY = TextKey.of("jsc.helmsman_dashboard.not_ready",
            "NotReady, silent %s min");
    private static final TextKey CPU = TextKey.of("jsc.helmsman_dashboard.cpu", "CPU");
    private static final TextKey MEM = TextKey.of("jsc.helmsman_dashboard.mem", "Mem");
    /* The width of a node's name on the overview, before its load bars. */
    private static final int NODE_NAME_W = 44;
    private static final TextKey PORT = TextKey.of("jsc.helmsman_dashboard.port", "port %s, %s pods behind it");
    private static final TextKey NO_PORT = TextKey.of("jsc.helmsman_dashboard.no_port", "no port: works inside");
    private static final TextKey ONE_NAMESPACE = TextKey.of("jsc.helmsman_dashboard.one_namespace",
            "default: every deployment of this cluster lives here.");
    private static final TextKey NO_JOBS = TextKey.of("jsc.helmsman_dashboard.no_jobs",
            "No jobs: this cluster keeps deployments running.");
    private static final TextKey NO_CLUSTER = TextKey.of("jsc.helmsman_dashboard.no_cluster",
            "This machine is no control plane yet: run helmsman init in a terminal, then helmsman join for each node.");
    /* What an event's bar is coloured by its kind. */
    private static final Map<String, ToIntFunction<Colours>> EVENT_COLOURS = Map.of(
            "down", Colours::bad, "moved", Colours::warn, "ready", Colours::good, "changed", Colours::accent);

    public HelmsmanDashboardApp(final IHostAddress host) {
        this.host = host;
        OPEN.add(this);
        PacketDistributor.sendToServer(HelmViewPayload.asking(host));
    }

    /** The control plane's answer: each open dashboard of that machine takes it. */
    public static void accept(final HelmViewPayload payload) {
        for (final HelmsmanDashboardApp app : List.copyOf(OPEN)) {
            if (app.host.equals(payload.hostPos())) {
                app.view = payload;
                // One sample a second whoever asked, so a second dashboard on this machine does not double the pace.
                if (!app.cpuHistory.isEmpty() && !app.sampling.due()) {
                    continue;
                }
                app.cpuHistory.addLast(payload.cpuPercent());
                while (app.cpuHistory.size() > HISTORY) {
                    app.cpuHistory.removeFirst();
                }
            }
        }
    }

    @Override
    public String title() {
        return GameText.resolve(TITLE);
    }

    @Override
    public int defaultWidth() {
        return 410;
    }

    @Override
    public int defaultHeight() {
        return 270;
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        lastX = x;
        lastY = y;
        poll();
        final Colours c = PALETTE.get();
        g.fill(x, y, x + width, y + height, c.page());
        g.fill(x, y, x + width, y + HEAD_H, c.head());
        Draw.text(g, font, GameText.resolve(TITLE), x + 6, y + 5, c.paper());
        g.fill(x + 70, y + 3, x + width - 110, y + HEAD_H - 3, c.headLight());
        Draw.text(g, font, GameText.resolve(SEARCH), x + 74, y + 5, c.paper());
        Draw.text(g, font, GameText.resolve(NAMESPACE), x + width - 104, y + 5, c.paper());
        renderSide(g, font, c, x, y + HEAD_H, height - HEAD_H);
        final int mx = x + SIDE_W + 5;
        final int mw = width - SIDE_W - 10;
        if (view == null || view.nodes().isEmpty()) {
            Draw.text(g, font, Texts.clip(font, GameText.resolve(NO_CLUSTER), mw), mx, y + HEAD_H + 8, c.dim());
            return;
        }
        page.renderer.render(this, g, font, c, mx, y + HEAD_H + 4, mw, height - HEAD_H - 8);
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (mouseX >= lastX + SIDE_W || mouseY < lastY + HEAD_H) {
            return;
        }
        for (final Page one : Page.values()) {
            final int ry = lastY + HEAD_H + one.row;
            if (mouseY >= ry - 2 && mouseY < ry + 11) {
                page = one;
            }
        }
    }

    @Override
    public void shares(final SharedFields fields) {
        fields.one("page", () -> this.page, told -> this.page = told, Page.values());
    }

    @Override
    public void onClosed() {
        OPEN.remove(this);
    }

    private void poll() {
        final Minecraft minecraft = Minecraft.getInstance();
        final long now = minecraft.level == null ? 0L : minecraft.level.getGameTime();
        if (now - askedAt >= ASK_EVERY) {
            askedAt = now;
            PacketDistributor.sendToServer(HelmViewPayload.asking(host));
        }
    }

    private void renderSide(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                            final int h) {
        g.fill(x, y, x + SIDE_W, y + h, c.paper());
        Draw.text(g, font, GameText.resolve(CLUSTER), x + 5, y + 4, c.dim());
        Draw.text(g, font, GameText.resolve(WORKLOADS), x + 5, y + 44, c.dim());
        Draw.text(g, font, GameText.resolve(NETWORK), x + 5, y + 98, c.dim());
        for (final Page one : Page.values()) {
            final int ry = y + one.row;
            if (one == page) {
                g.fill(x + 2, ry - 2, x + SIDE_W - 2, ry + 11, c.chosen());
                g.fill(x + 2, ry - 2, x + 3, ry + 11, c.accent());
            }
            Draw.text(g, font, Texts.clip(font, GameText.resolve(one.label), SIDE_W - 12), x + 8, ry,
                    one == page ? c.accent() : c.ink());
        }
    }

    private void renderOverview(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                                final int w, final int h) {
        final int cardW = (w - 12) / 4;
        int wholeDeployments = 0;
        int podsReady = 0;
        int podsWanted = 0;
        for (final HelmViewPayload.Deployment d : view.deployments()) {
            wholeDeployments += d.ready() == d.replicas() ? 1 : 0;
            podsReady += d.ready();
            podsWanted += d.replicas();
        }
        final int sets = view.deployments().size();
        ringCard(g, font, c, x, y, cardW, wholeDeployments, sets, GameText.resolve(DEPLOYMENTS));
        ringCard(g, font, c, x + cardW + 4, y, cardW, podsReady, podsWanted, GameText.resolve(PODS));
        ringCard(g, font, c, x + 2 * (cardW + 4), y, cardW, wholeDeployments, sets, GameText.resolve(REPLICA_SETS));
        final int cx = x + 3 * (cardW + 4);
        g.fill(cx, y, cx + cardW, y + CARD_H, c.paper());
        Draw.text(g, font, Texts.clip(font, GameText.resolve(CLUSTER_CPU), cardW - 6), cx + 3, y + 3, c.ink());
        Draw.text(g, font, view.cpuPercent() + " %", cx + 3, y + 13, c.accent());
        int i = 0;
        for (final int cpu : cpuHistory) {
            final int bar = Math.max(1, cpu * 14 / 100);
            final int bx = cx + 3 + i * (cardW - 6) / HISTORY;
            g.fill(bx, y + CARD_H - 3 - bar, bx + Math.max(1, (cardW - 6) / HISTORY), y + CARD_H - 3, c.headLight());
            i++;
        }
        final int tableY = y + CARD_H + 4;
        final int tableH = 12 + Math.max(1, view.deployments().size()) * 11 + 4;
        g.fill(x, tableY, x + w, tableY + tableH, c.paper());
        Draw.text(g, font, GameText.resolve(DEPLOYMENTS), x + 4, tableY + 2, c.ink());
        for (int k = 0; k < view.deployments().size(); k++) {
            final HelmViewPayload.Deployment d = view.deployments().get(k);
            final int ry = tableY + 13 + k * 11;
            g.fill(x + 4, ry + 2, x + 8, ry + 6, d.ready() == d.replicas() ? c.good() : c.warn());
            Draw.text(g, font, Texts.clip(font, d.name(), w / 4 - 12), x + 11, ry, c.ink());
            final int barX = x + w / 4;
            final int barW = w / 5;
            g.fill(barX, ry + 3, barX + barW, ry + 5, c.line());
            g.fill(barX, ry + 3, barX + barW * d.ready() / Math.max(1, d.replicas()), ry + 5, c.good());
            Draw.text(g, font, d.ready() + "/" + d.replicas(), barX + barW + 3, ry, c.ink());
            Draw.text(g, font, Texts.clip(font, d.image(), w / 4), x + w * 58 / 100, ry, c.ink());
            Draw.text(g, font, d.age(), x + w - 22, ry, c.ink());
        }
        final int lowY = tableY + tableH + 4;
        final int half = (w - 4) / 2;
        g.fill(x, lowY, x + half, y + h, c.paper());
        g.fill(x + half + 4, lowY, x + w, y + h, c.paper());
        Draw.text(g, font, GameText.resolve(NODES), x + 4, lowY + 2, c.ink());
        int ny = lowY + 14;
        for (final HelmViewPayload.Node n : view.nodes()) {
            if (ny > y + h - 10) {
                break;
            }
            g.fill(x + 4, ny + 2, x + 8, ny + 6, n.ready() ? c.good() : c.bad());
            // The name keeps a column of its own, clipped, so a long host name never runs into the bars.
            Draw.text(g, font, Texts.clip(font, n.name(), NODE_NAME_W), x + 11, ny, c.ink());
            final int bars = x + 11 + NODE_NAME_W + 4;
            if (!n.ready()) {
                Draw.text(g, font, Texts.clip(font, GameText.resolve(NOT_READY.with(n.silentMinutes())),
                        x + half - bars - 4), bars, ny, c.bad());
                ny += 12;
                continue;
            }
            loadBar(g, font, c, bars, ny - 1, x + half - bars - 6, GameText.resolve(CPU), n.cpuPercent());
            loadBar(g, font, c, bars, ny + 7, x + half - bars - 6, GameText.resolve(MEM), n.memPercent());
            ny += 19;
        }
        final int ex = x + half + 8;
        Draw.text(g, font, GameText.resolve(EVENTS), ex, lowY + 2, c.ink());
        final List<HelmViewPayload.Event> events = view.events();
        final int rows = Math.max(0, (y + h - lowY - 16) / 11);
        for (int k = 0; k < rows && k < events.size(); k++) {
            final HelmViewPayload.Event e = events.get(events.size() - 1 - k);
            final int ry = lowY + 14 + k * 11;
            g.fill(ex, ry - 1, ex + 2, ry + 8, EVENT_COLOURS.getOrDefault(e.kind(), Colours::accent).applyAsInt(c));
            Draw.text(g, font, e.clock(), ex + 5, ry, c.dim());
            Draw.text(g, font, Texts.clip(font, e.words(), w - half - 50), ex + 34, ry, c.ink());
        }
    }

    private void renderNodes(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                             final int w, final int h) {
        Draw.text(g, font, GameText.resolve(NODES), x, y, c.ink());
        int ry = y + 14;
        for (final HelmViewPayload.Node n : view.nodes()) {
            g.fill(x, ry - 2, x + w, ry + 20, c.paper());
            g.fill(x + 4, ry + 2, x + 8, ry + 6, n.ready() ? c.good() : c.bad());
            Draw.text(g, font, Texts.clip(font, n.name() + (n.controlPlane() ? "  control-plane" : ""), w / 2 - 16),
                    x + 11, ry, c.ink());
            if (n.ready()) {
                loadBar(g, font, c, x + w / 2, ry - 1, w / 2 - 6, GameText.resolve(CPU), n.cpuPercent());
                loadBar(g, font, c, x + w / 2, ry + 8, w / 2 - 6, GameText.resolve(MEM), n.memPercent());
            } else {
                Draw.text(g, font, GameText.resolve(NOT_READY.with(n.silentMinutes())), x + w / 2, ry, c.bad());
            }
            ry += 24;
            if (ry > y + h - 20) {
                break;
            }
        }
    }

    private void renderPods(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                            final int w, final int h) {
        Draw.text(g, font, GameText.resolve(NAME), x + 4, y, c.dim());
        Draw.text(g, font, GameText.resolve(NODE), x + w * 55 / 100, y, c.dim());
        int ry = y + 12;
        for (final HelmViewPayload.Pod p : view.pods()) {
            if (ry > y + h - 10) {
                break;
            }
            g.fill(x, ry - 1, x + w, ry + 10, c.paper());
            g.fill(x + 4, ry + 2, x + 8, ry + 6, p.ready() ? c.good() : c.bad());
            Draw.text(g, font, Texts.clip(font, p.name(), w * 55 / 100 - 14), x + 11, ry, c.ink());
            Draw.text(g, font, p.node().isEmpty() ? "-" : p.node(), x + w * 55 / 100, ry, c.ink());
            if (!p.movedFrom().isEmpty()) {
                Draw.text(g, font, Texts.clip(font, GameText.resolve(MOVED_FROM.with(p.movedFrom())), w * 30 / 100),
                        x + w * 70 / 100, ry, c.warn());
            }
            ry += 12;
        }
    }

    private void renderServices(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                                final int w, final int h) {
        Draw.text(g, font, GameText.resolve(SERVICES), x, y, c.ink());
        int ry = y + 14;
        for (final HelmViewPayload.Deployment d : view.deployments()) {
            g.fill(x, ry - 1, x + w, ry + 10, c.paper());
            Draw.text(g, font, d.name(), x + 4, ry, c.ink());
            final int port = HarborImages.find(d.image()).map(HarborImages.Image::port).orElse(0);
            final String ports = GameText.resolve(port > 0 ? PORT.with(port, d.ready()) : NO_PORT.text());
            Draw.text(g, font, Texts.clip(font, ports, w * 6 / 10), x + w * 35 / 100, ry, c.dim());
            ry += 12;
        }
    }

    private static void renderNote(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                                   final int w, final TextKey title, final TextKey note) {
        Draw.text(g, font, GameText.resolve(title), x, y, c.ink());
        Draw.text(g, font, Texts.clip(font, GameText.resolve(note), w), x, y + 16, c.dim());
    }

    /* A card with a ring of what is whole of what is asked, the count in its middle. */
    private static void ringCard(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                                 final int w, final int whole, final int asked, final String label) {
        g.fill(x, y, x + w, y + CARD_H, c.paper());
        final int cx = x + w / 2;
        final int cy = y + 16;
        final int radius = 12;
        final double share = asked == 0 ? 1.0 : whole / (double) asked;
        for (int step = 0; step < 96; step++) {
            final double angle = step / 96.0 * Math.PI * 2 - Math.PI / 2;
            final int px = cx + (int) Math.round(Math.cos(angle) * radius);
            final int py = cy + (int) Math.round(Math.sin(angle) * radius);
            g.fill(px - 1, py - 1, px + 2, py + 2, step / 96.0 < share ? c.good() : c.bad());
        }
        final String count = whole + "/" + asked;
        Draw.text(g, font, count, cx - font.width(count) / 2, cy - 4, c.ink());
        Draw.text(g, font, Texts.clip(font, label, w - 4), cx - Math.min(font.width(label), w - 4) / 2, y + CARD_H - 10,
                c.dim());
    }

    private static void loadBar(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                                final int w, final String label, final int percent) {
        Draw.text(g, font, label, x, y, c.dim());
        final int bx = x + 22;
        final int bw = Math.max(10, w - 48);
        g.fill(bx, y + 3, bx + bw, y + 6, c.line());
        g.fill(bx, y + 3, bx + bw * Math.min(100, percent) / 100, y + 6, c.accent());
        Draw.text(g, font, percent + "%", bx + bw + 3, y, c.dim());
    }

    /* What a page draws. */
    @FunctionalInterface
    private interface IPageRenderer {
        void render(HelmsmanDashboardApp app, GuiGraphics g, Font font, Colours c, int x, int y, int w, int h);
    }

    /* The pages down the left, each at its row under its heading, and what it draws. */
    private enum Page {
        NODES(HelmsmanDashboardApp.NODES, 16, HelmsmanDashboardApp::renderNodes),
        NAMESPACES(HelmsmanDashboardApp.NAMESPACES, 28, (app, g, font, c, x, y, w, h) -> renderNote(g, font, c, x, y,
                w, HelmsmanDashboardApp.NAMESPACES, ONE_NAMESPACE)),
        DEPLOYMENTS(HelmsmanDashboardApp.DEPLOYMENTS, 56, HelmsmanDashboardApp::renderOverview),
        PODS(HelmsmanDashboardApp.PODS, 68, HelmsmanDashboardApp::renderPods),
        JOBS(HelmsmanDashboardApp.JOBS, 80, (app, g, font, c, x, y, w, h) -> renderNote(g, font, c, x, y, w,
                HelmsmanDashboardApp.JOBS, NO_JOBS)),
        SERVICES(HelmsmanDashboardApp.SERVICES, 110, HelmsmanDashboardApp::renderServices);

        private final TextKey label;
        private final int row;
        private final IPageRenderer renderer;

        Page(final TextKey label, final int row, final IPageRenderer renderer) {
            this.label = label;
            this.row = row;
            this.renderer = renderer;
        }
    }

    /** The dashboard's colours. */
    public record Colours(int head, int paper, int ink, int dim, int page, int line, int accent, int good, int bad,
                          int warn, int chosen, int headLight) {
    }
}
