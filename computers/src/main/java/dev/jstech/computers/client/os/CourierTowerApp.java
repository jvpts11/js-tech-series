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
import dev.jstech.computers.operation.payload.desktop.TowerPayload;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.ToIntFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Courier Tower (computers/docs/design/programs.md): the jobs Courier ran from this machine. The last job's page shows
 * its template, inventory, when it started and how long it ran, each machine with how it came out and the output line
 * by line; under them the last twenty jobs, tall for long ones and red for failed ones. Templates runs a playbook
 * again over its inventory; Hosts lists every machine a job reached.
 */
@PaletteHolder
@TextHolder
public final class CourierTowerApp implements IDesktopApp {

    private final IHostAddress host;
    private List<TowerPayload.Job> jobs = List.of();
    private List<TowerPayload.Line> output = List.of();
    private Page page = Page.JOBS;
    private boolean showOutput = true;
    private long askedAt = Long.MIN_VALUE / 2;
    private int lastX;
    private int lastY;
    private int lastW;

    private static final Set<CourierTowerApp> OPEN = new HashSet<>();
    private static final int HEAD_H = 16;
    private static final int SIDE_W = 74;
    private static final long ASK_EVERY = 40L;
    /** Courier Tower's colours. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/courier_tower",
            new Colours(0xFF151F2B, 0xFF1E2B3A, 0xFFE8EDF2, 0xFFF3F5F8, 0xFFFFFFFF, 0xFF1C2430, 0xFF6B7684,
                    0xFF3A9A5B, 0xFFE0A030, 0xFFD5483E, 0xFF0F1722, 0xFF8FD3FF, 0xFF2C6FB7));

    private static final TextKey TITLE = TextKey.of("jsc.courier_tower.title", "Courier Tower");
    private static final TextKey DASHBOARD = TextKey.of("jsc.courier_tower.dashboard", "Dashboard");
    private static final TextKey JOBS = TextKey.of("jsc.courier_tower.jobs", "Jobs");
    private static final TextKey TEMPLATES = TextKey.of("jsc.courier_tower.templates", "Templates");
    private static final TextKey SCHEDULES = TextKey.of("jsc.courier_tower.schedules", "Schedules");
    private static final TextKey INVENTORIES = TextKey.of("jsc.courier_tower.inventories", "Inventories");
    private static final TextKey HOSTS = TextKey.of("jsc.courier_tower.hosts", "Hosts");
    private static final TextKey PROJECTS = TextKey.of("jsc.courier_tower.projects", "Projects");
    private static final TextKey JOB_CRUMB = TextKey.of("jsc.courier_tower.job_crumb", "Jobs / %s");
    private static final TextKey SUCCESSFUL = TextKey.of("jsc.courier_tower.successful", "Successful");
    private static final TextKey FAILED = TextKey.of("jsc.courier_tower.failed", "Failed");
    private static final TextKey DETAILS = TextKey.of("jsc.courier_tower.details", "Details");
    private static final TextKey OUTPUT = TextKey.of("jsc.courier_tower.output", "Output");
    private static final TextKey TEMPLATE = TextKey.of("jsc.courier_tower.template", "Template");
    private static final TextKey INVENTORY = TextKey.of("jsc.courier_tower.inventory", "Inventory");
    private static final TextKey STARTED = TextKey.of("jsc.courier_tower.started", "Started");
    private static final TextKey RAN_FOR = TextKey.of("jsc.courier_tower.ran_for", "Ran for");
    private static final TextKey RAN = TextKey.of("jsc.courier_tower.ran", "%s min %s s");
    private static final TextKey LAST_JOBS = TextKey.of("jsc.courier_tower.last_jobs", "The last %s jobs");
    private static final TextKey NO_JOBS = TextKey.of("jsc.courier_tower.no_jobs",
            "No jobs yet: run courier-play PLAYBOOK -i INVENTORY in a terminal.");
    private static final TextKey LAUNCH = TextKey.of("jsc.courier_tower.launch", "Launch");
    private static final TextKey TOTALS = TextKey.of("jsc.courier_tower.totals",
            "%s jobs: %s successful, %s failed, over %s machines");
    private static final TextKey NO_SCHEDULES = TextKey.of("jsc.courier_tower.no_schedules",
            "Jobs run when they are launched, from Templates or a terminal.");
    private static final TextKey NO_PROJECTS = TextKey.of("jsc.courier_tower.no_projects",
            "The playbooks live in this machine's own files.");
    /* The colour of each way a machine came out, and of each kind of output line. */
    private static final Map<String, ToIntFunction<Colours>> STATUS_COLOURS = Map.of("ok", Colours::good,
            "changed", Colours::warn, "failed", Colours::bad, "unreachable", Colours::bad);
    private static final Map<String, ToIntFunction<Colours>> LINE_COLOURS = Map.of("head", Colours::paper,
            "ok", Colours::good, "changed", Colours::warn, "failed", Colours::bad, "unreachable", Colours::bad,
            "note", Colours::note);

    public CourierTowerApp(final IHostAddress host) {
        this.host = host;
        OPEN.add(this);
        PacketDistributor.sendToServer(TowerPayload.asking(host, ""));
    }

    /** The machine's answer: each open Tower of that machine takes it. */
    public static void accept(final TowerPayload payload) {
        for (final CourierTowerApp app : List.copyOf(OPEN)) {
            if (app.host.equals(payload.hostPos())) {
                app.jobs = payload.jobs();
                app.output = payload.output();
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
        lastW = width;
        poll();
        final Colours c = PALETTE.get();
        g.fill(x, y, x + width, y + height, c.page());
        g.fill(x, y, x + width, y + HEAD_H, c.head());
        Draw.text(g, font, GameText.resolve(TITLE), x + 6, y + 4, c.paper());
        final String user = Minecraft.getInstance().player == null ? ""
                : Minecraft.getInstance().player.getGameProfile().getName();
        Draw.text(g, font, user, x + width - 6 - font.width(user), y + 4, c.note());
        g.fill(x, y + HEAD_H, x + SIDE_W, y + height, c.side());
        for (final Page one : Page.values()) {
            final int ry = y + HEAD_H + 6 + one.row * 14;
            if (one == page) {
                g.fill(x, ry - 3, x + SIDE_W, ry + 11, c.head());
                g.fill(x, ry - 3, x + 2, ry + 11, c.accent());
            }
            Draw.text(g, font, Texts.clip(font, GameText.resolve(one.label), SIDE_W - 10), x + 7, ry, c.paper());
        }
        page.renderer.render(this, g, font, c, x + SIDE_W + 6, y + HEAD_H + 4, width - SIDE_W - 12,
                height - HEAD_H - 8);
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (mouseX < lastX + SIDE_W) {
            final int row = (int) Math.floor((mouseY - lastY - HEAD_H - 3) / 14.0);
            for (final Page one : Page.values()) {
                if (one.row == row) {
                    page = one;
                }
            }
            return;
        }
        if (page == Page.JOBS) {
            final int tabsY = lastY + HEAD_H + 4 + 24;
            if (mouseY >= tabsY && mouseY < tabsY + 10) {
                showOutput = mouseX >= lastX + SIDE_W + 50;
            }
        } else if (page == Page.TEMPLATES_PAGE) {
            final List<TowerPayload.Job> latest = latestByTemplate();
            // Floored, so a click above the first template is no template, never the first.
            final int index = (int) Math.floor((mouseY - lastY - HEAD_H - 20) / 18.0);
            if (index >= 0 && index < latest.size() && mouseX >= lastX + lastW - 56) {
                PacketDistributor.sendToServer(TowerPayload.asking(host, "launch:" + latest.get(index).number()));
            }
        }
    }

    @Override
    public void shares(final SharedFields fields) {
        fields.one("page", () -> this.page, told -> this.page = told, Page.values())
                .on("output", () -> this.showOutput, told -> this.showOutput = told);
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
            PacketDistributor.sendToServer(TowerPayload.asking(host, ""));
        }
    }

    /* The last job: its heading, its details, its machines and its output, and the last twenty jobs. */
    private void renderJob(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                           final int w, final int h) {
        if (jobs.isEmpty()) {
            Draw.text(g, font, Texts.clip(font, GameText.resolve(NO_JOBS), w), x, y + 4, c.dim());
            return;
        }
        final TowerPayload.Job job = jobs.getLast();
        Draw.text(g, font, GameText.resolve(JOB_CRUMB.with(job.number())), x, y, c.dim());
        Draw.text(g, font, Texts.clip(font, job.template(), w - 70), x, y + 10, c.ink());
        final String badge = GameText.resolve(job.failed() ? FAILED : SUCCESSFUL);
        final int bw = font.width(badge) + 8;
        g.fill(x + w - bw, y + 8, x + w, y + 19, job.failed() ? c.bad() : c.good());
        Draw.text(g, font, badge, x + w - bw + 4, y + 10, c.paper());
        final int tabsY = y + 24;
        Draw.text(g, font, GameText.resolve(DETAILS), x, tabsY, showOutput ? c.dim() : c.accent());
        Draw.text(g, font, GameText.resolve(OUTPUT), x + 50, tabsY, showOutput ? c.accent() : c.dim());
        g.fill(showOutput ? x + 50 : x, tabsY + 9, (showOutput ? x + 50 : x)
                + font.width(GameText.resolve(showOutput ? OUTPUT : DETAILS)), tabsY + 10, c.accent());
        final int boxY = tabsY + 14;
        final int chartH = 40;
        final int boxH = h - (boxY - y) - chartH - 6;
        final int leftW = showOutput ? w * 45 / 100 : w;
        g.fill(x, boxY, x + leftW, boxY + boxH / 2 - 2, c.card());
        final String[][] rows = {
            {GameText.resolve(TEMPLATE), job.template()}, {GameText.resolve(INVENTORY), leaf(job.inventory())},
            {GameText.resolve(STARTED), job.started()},
            {GameText.resolve(RAN_FOR), GameText.resolve(RAN.with(job.seconds() / 60, job.seconds() % 60))}};
        // The values start past the widest label, in whatever language the labels are read in.
        int labelW = 0;
        for (final String[] row : rows) {
            labelW = Math.max(labelW, font.width(row[0]));
        }
        final int vx = x + 4 + labelW + 6;
        for (int i = 0; i < rows.length; i++) {
            Draw.text(g, font, rows[i][0], x + 4, boxY + 4 + i * 10, c.dim());
            Draw.text(g, font, Texts.clip(font, rows[i][1], x + leftW - vx - 4), vx, boxY + 4 + i * 10, c.ink());
        }
        final int hostsY = boxY + boxH / 2 + 2;
        g.fill(x, hostsY, x + leftW, boxY + boxH, c.card());
        final Map<String, Integer> counts = new LinkedHashMap<>();
        for (final TowerPayload.Host hostResult : job.hosts()) {
            counts.merge(hostResult.status(), 1, Integer::sum);
        }
        int bx = x + 4;
        for (final Map.Entry<String, Integer> e : counts.entrySet()) {
            final int part = (leftW - 8) * e.getValue() / Math.max(1, job.hosts().size());
            g.fill(bx, hostsY + 4, bx + part, hostsY + 8, STATUS_COLOURS.getOrDefault(e.getKey(), Colours::dim)
                    .applyAsInt(c));
            bx += part;
        }
        for (int i = 0; i < job.hosts().size() && hostsY + 12 + (i + 1) * 10 < boxY + boxH; i++) {
            final TowerPayload.Host hostResult = job.hosts().get(i);
            final int ry = hostsY + 12 + i * 10;
            Draw.text(g, font, hostResult.name(), x + 4, ry, c.ink());
            final int sw = font.width(hostResult.status()) + 6;
            g.fill(x + leftW - sw - 4, ry - 1, x + leftW - 4, ry + 8,
                    STATUS_COLOURS.getOrDefault(hostResult.status(), Colours::dim).applyAsInt(c));
            Draw.text(g, font, hostResult.status(), x + leftW - sw - 1, ry, c.paper());
        }
        if (showOutput) {
            final int ox = x + leftW + 4;
            g.fill(ox, boxY, x + w, boxY + boxH, c.console());
            for (int i = 0; i < output.size() && boxY + 3 + (i + 1) * 9 < boxY + boxH; i++) {
                final TowerPayload.Line line = output.get(i);
                Draw.text(g, font, String.valueOf(i + 1), ox + 3, boxY + 3 + i * 9, c.dim());
                Draw.text(g, font, Texts.clip(font, line.text(), x + w - ox - 20), ox + 17, boxY + 3 + i * 9,
                        LINE_COLOURS.getOrDefault(line.kind(), Colours::paper).applyAsInt(c));
            }
        }
        final int chartY = y + h - chartH;
        g.fill(x, chartY, x + w, y + h, c.card());
        final List<TowerPayload.Job> last = jobs.subList(Math.max(0, jobs.size() - 20), jobs.size());
        Draw.text(g, font, GameText.resolve(LAST_JOBS.with(last.size())), x + 4, chartY + 3, c.ink());
        int longest = 1;
        for (final TowerPayload.Job one : last) {
            longest = Math.max(longest, one.seconds());
        }
        final int barW = Math.max(3, (w - 8) / 20 - 2);
        for (int i = 0; i < last.size(); i++) {
            final int bar = Math.max(2, 22 * last.get(i).seconds() / longest);
            final int lx = x + 4 + i * (barW + 2);
            g.fill(lx, y + h - 3 - bar, lx + barW, y + h - 3, last.get(i).failed() ? c.bad() : c.good());
        }
    }

    private void renderDashboard(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                                 final int w, final int h) {
        int failed = 0;
        final Set<String> machines = new LinkedHashSet<>();
        for (final TowerPayload.Job job : jobs) {
            failed += job.failed() ? 1 : 0;
            job.hosts().forEach(hostResult -> machines.add(hostResult.name()));
        }
        Draw.text(g, font, GameText.resolve(DASHBOARD), x, y, c.ink());
        Draw.text(g, font, Texts.clip(font, GameText.resolve(TOTALS.with(jobs.size(), jobs.size() - failed, failed,
                machines.size())), w), x, y + 14, c.dim());
    }

    private void renderTemplates(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                                 final int w, final int h) {
        Draw.text(g, font, GameText.resolve(TEMPLATES), x, y, c.ink());
        final List<TowerPayload.Job> latest = latestByTemplate();
        for (int i = 0; i < latest.size(); i++) {
            final TowerPayload.Job job = latest.get(i);
            final int ry = y + 16 + i * 18;
            g.fill(x, ry, x + w, ry + 16, c.card());
            Draw.text(g, font, Texts.clip(font, job.template(), w - 70), x + 4, ry + 1, c.ink());
            Draw.text(g, font, Texts.clip(font, leaf(job.playbook()) + "  -i " + leaf(job.inventory()), w - 70),
                    x + 4, ry + 8, c.dim());
            final String launch = GameText.resolve(LAUNCH);
            g.fill(x + w - 50, ry + 3, x + w - 4, ry + 13, c.accent());
            Draw.text(g, font, launch, x + w - 27 - font.width(launch) / 2, ry + 4, c.paper());
        }
    }

    private void renderHosts(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                             final int w, final int h) {
        Draw.text(g, font, GameText.resolve(HOSTS), x, y, c.ink());
        final Map<String, String> last = new LinkedHashMap<>();
        for (final TowerPayload.Job job : jobs) {
            job.hosts().forEach(hostResult -> last.put(hostResult.name(), hostResult.status()));
        }
        int ry = y + 16;
        for (final Map.Entry<String, String> e : last.entrySet()) {
            Draw.text(g, font, e.getKey(), x + 4, ry, c.ink());
            Draw.text(g, font, e.getValue(), x + w / 2, ry, STATUS_COLOURS.getOrDefault(e.getValue(), Colours::dim)
                    .applyAsInt(c));
            ry += 11;
        }
    }

    private void renderInventories(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                                   final int w, final int h) {
        Draw.text(g, font, GameText.resolve(INVENTORIES), x, y, c.ink());
        final Set<String> seen = new LinkedHashSet<>();
        jobs.forEach(job -> seen.add(job.inventory()));
        int ry = y + 16;
        for (final String inventory : seen) {
            Draw.text(g, font, Texts.clip(font, inventory, w - 8), x + 4, ry, c.ink());
            ry += 11;
        }
    }

    private static void renderNote(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                                   final int w, final TextKey title, final TextKey note) {
        Draw.text(g, font, GameText.resolve(title), x, y, c.ink());
        Draw.text(g, font, Texts.clip(font, GameText.resolve(note), w), x, y + 14, c.dim());
    }

    /* The newest job of each template, in the order the templates were first run. */
    private List<TowerPayload.Job> latestByTemplate() {
        final Map<String, TowerPayload.Job> latest = new LinkedHashMap<>();
        jobs.forEach(job -> latest.put(job.template(), job));
        return new ArrayList<>(latest.values());
    }

    private static String leaf(final String path) {
        final int slash = path.lastIndexOf('/');
        return slash < 0 ? path : path.substring(slash + 1);
    }

    /* What a page draws. */
    @FunctionalInterface
    private interface IPageRenderer {
        void render(CourierTowerApp app, GuiGraphics g, Font font, Colours c, int x, int y, int w, int h);
    }

    /* The pages down the left, each its row and what it draws. */
    private enum Page {
        DASHBOARD_PAGE(DASHBOARD, 0, CourierTowerApp::renderDashboard),
        JOBS(CourierTowerApp.JOBS, 1, CourierTowerApp::renderJob),
        TEMPLATES_PAGE(TEMPLATES, 2, CourierTowerApp::renderTemplates),
        SCHEDULES_PAGE(SCHEDULES, 3, (app, g, font, c, x, y, w, h) -> renderNote(g, font, c, x, y, w, SCHEDULES,
                NO_SCHEDULES)),
        INVENTORIES_PAGE(INVENTORIES, 4, CourierTowerApp::renderInventories),
        HOSTS_PAGE(HOSTS, 5, CourierTowerApp::renderHosts),
        PROJECTS_PAGE(PROJECTS, 6, (app, g, font, c, x, y, w, h) -> renderNote(g, font, c, x, y, w, PROJECTS,
                NO_PROJECTS));

        private final TextKey label;
        private final int row;
        private final IPageRenderer renderer;

        Page(final TextKey label, final int row, final IPageRenderer renderer) {
            this.label = label;
            this.row = row;
            this.renderer = renderer;
        }
    }

    /** Courier Tower's colours. */
    public record Colours(int side, int head, int line, int page, int paper, int ink, int dim, int good, int warn,
                          int bad, int console, int note, int accent) {

        /** A card's ground: the page's white. */
        public int card() {
            return paper;
        }
    }
}
