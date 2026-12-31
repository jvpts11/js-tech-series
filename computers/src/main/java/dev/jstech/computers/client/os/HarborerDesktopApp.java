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
import dev.jstech.computers.operation.payload.desktop.HarborPayload;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.TypedText;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.ToIntFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * Harborer Desktop (computers/docs/design/virtual-machines.md): the machine's containers in a window. The cards count
 * what runs and stopped and what they hold of the machine's memory; each row shows a container's status, its ports,
 * its share of the processors as it moved, and stops, starts or removes it; under the list the chosen one's log, its
 * settings, its figures and its files. The Registry runs a new container of any image on the network registry.
 */
@PaletteHolder
@TextHolder
public final class HarborerDesktopApp implements IDesktopApp {

    private final IHostAddress host;
    /* Each container's share of the processors, the last readings, for its line in the list. */
    private final Map<String, Deque<Integer>> history = new HashMap<>();
    private final Every sampling = new Every(SAMPLE_GAP_MS);
    private List<HarborPayload.Row> rows = List.of();
    private List<HarborPayload.ImageRow> images = List.of();
    private List<HarborPayload.ImageRow> registry = List.of();
    /* The first image drawn of a page with more than it has room for. */
    private int first;
    private List<String> logs = List.of();
    private int ramMb;
    private String selected = "";
    private String said = "";
    private final TypedText search = new TypedText(MOST_SOUGHT);
    private boolean searching;
    private Page page = Page.CONTAINERS;
    private Tab tab = Tab.LOGS;
    private long askedAt = Long.MIN_VALUE / 2;
    private int lastX;
    private int lastY;
    private int lastW;
    private int lastH;
    private OsSkin skin = OsSkin.fallback();
    private final AppIcons icons = new AppIcons("harborer_desktop");

    /** The longest its search takes, past any name of an image or a container. */
    private static final int MOST_SOUGHT = 64;
    private static final Set<HarborerDesktopApp> OPEN = new HashSet<>();
    private static final int HEAD_H = 18;
    private static final int SIDE_W = 74;
    private static final int ROW_H = 18;
    /* A container's picture at the head of its row, and the row's buttons. */
    private static final int ICON = 16;
    private static final int BUTTON = 9;
    private static final int CARD_H = 24;
    private static final int HISTORY = 24;
    /* How soon after a sample the next may be taken: short of the second between two of this window's own. */
    private static final long SAMPLE_GAP_MS = 750L;
    private static final long ASK_EVERY = 20L;
    private static final long KILOBYTE = 1_024L;
    private static final long MEGABYTE = KILOBYTE * KILOBYTE;
    /** Harborer Desktop's colours. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/harborer_desktop",
            new Colours(0xFF0E2A4A, 0xFFFFFFFF, 0xFF1C2430, 0xFF6B7684, 0xFFF4F6F9, 0xFFE2E6EC, 0xFF2D7FF9,
                    0xFF2E9E5B, 0xFFDDF3E4, 0xFFE8EAEE, 0xFFC8433A, 0xFF101826, 0xFF9FE0A8, 0xFF8EB8FF,
                    0xFF1E4F86));

    private static final TextKey TITLE = TextKey.of("jsc.harborer_desktop.title", "Harborer Desktop");
    private static final TextKey SEARCH = TextKey.of("jsc.harborer_desktop.search",
            "Search containers, images, volumes");
    private static final TextKey CONTAINERS = TextKey.of("jsc.harborer_desktop.containers", "Containers");
    private static final TextKey IMAGES = TextKey.of("jsc.harborer_desktop.images", "Images");
    private static final TextKey VOLUMES = TextKey.of("jsc.harborer_desktop.volumes", "Volumes");
    private static final TextKey BUILDS = TextKey.of("jsc.harborer_desktop.builds", "Builds");
    private static final TextKey REGISTRY = TextKey.of("jsc.harborer_desktop.registry", "Registry");
    private static final TextKey RUNNING = TextKey.of("jsc.harborer_desktop.running", "Running");
    private static final TextKey STOPPED = TextKey.of("jsc.harborer_desktop.stopped", "Stopped");
    private static final TextKey MEMORY = TextKey.of("jsc.harborer_desktop.memory", "Memory");
    private static final TextKey MEMORY_OF = TextKey.of("jsc.harborer_desktop.memory_of", "%s of %s");
    private static final TextKey NAME = TextKey.of("jsc.harborer_desktop.name", "Name");
    private static final TextKey STATUS = TextKey.of("jsc.harborer_desktop.status", "Status");
    private static final TextKey PORTS = TextKey.of("jsc.harborer_desktop.ports", "Ports");
    private static final TextKey CPU = TextKey.of("jsc.harborer_desktop.cpu", "CPU");
    private static final TextKey EXITED = TextKey.of("jsc.harborer_desktop.exited", "Exited");
    private static final TextKey LOGS = TextKey.of("jsc.harborer_desktop.logs", "Logs");
    private static final TextKey INSPECT = TextKey.of("jsc.harborer_desktop.inspect", "Inspect");
    private static final TextKey STATS = TextKey.of("jsc.harborer_desktop.stats", "Stats");
    private static final TextKey FILES = TextKey.of("jsc.harborer_desktop.files", "Files");
    private static final TextKey ENGINE = TextKey.of("jsc.harborer_desktop.engine", "Engine running");
    private static final TextKey ENGINE_FIGURES = TextKey.of("jsc.harborer_desktop.engine_figures", "RAM %s  CPU %s");
    private static final TextKey NO_CONTAINERS = TextKey.of("jsc.harborer_desktop.no_containers",
            "No containers yet: run one from the Registry, or with harborer run in a terminal.");
    private static final TextKey NO_VOLUMES = TextKey.of("jsc.harborer_desktop.no_volumes",
            "The containers here keep nothing outside themselves, so there are no volumes.");
    private static final TextKey NO_BUILDS = TextKey.of("jsc.harborer_desktop.no_builds_yet",
            "Nothing built here yet: harborer build makes an image from a Harborfile.");
    private static final TextKey RUN = TextKey.of("jsc.harborer_desktop.run", "Run");
    private static final TextKey SIZE_MADE = TextKey.of("jsc.harborer_desktop.weight_made", "%s, made %s days ago");
    private static final TextKey INSPECT_LINE = TextKey.of("jsc.harborer_desktop.inspect_line",
            "Image %s, limit %s MB, ports %s");
    private static final TextKey STATS_LINE = TextKey.of("jsc.harborer_desktop.stats_line",
            "CPU %s, memory %s MB of %s MB");
    private static final TextKey FILES_LINE = TextKey.of("jsc.harborer_desktop.files_line",
            "/app  /etc  /var/log: the image's own; the system underneath is this machine's.");
    private static final TextKey PICK = TextKey.of("jsc.harborer_desktop.pick", "Choose a container to see it here.");

    public HarborerDesktopApp(final IHostAddress host) {
        this.host = host;
        OPEN.add(this);
        ask("");
    }

    /** The machine's answer: each open Harborer Desktop of that machine takes it. */
    public static void accept(final HarborPayload payload) {
        for (final HarborerDesktopApp app : List.copyOf(OPEN)) {
            if (app.host.equals(payload.hostPos())) {
                app.take(payload);
            }
        }
    }

    @Override
    public String title() {
        return GameText.resolve(TITLE);
    }

    @Override
    public int defaultWidth() {
        return 400;
    }

    @Override
    public int defaultHeight() {
        return 270;
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        lastX = x;
        lastY = y;
        lastW = width;
        lastH = height;
        poll();
        final Colours c = PALETTE.get();
        g.fill(x, y, x + width, y + height, c.page());
        g.fill(x, y, x + width, y + HEAD_H, c.head());
        Draw.text(g, font, GameText.resolve(TITLE), x + 6, y + 5, c.paper());
        final int searchX = x + 100;
        g.fill(searchX, y + 3, x + width - 8, y + HEAD_H - 3, c.searchBg());
        if (search.isEmpty() && !searching) {
            Draw.text(g, font, Texts.clip(font, GameText.resolve(SEARCH), width - 116), searchX + 4, y + 5,
                    c.searchInk());
        } else {
            search.draw(g, font, searchX + 4, y + 5, width - 116, c.searchInk(), searching && TypedText.blinks());
        }
        renderSide(g, font, c, x, y + HEAD_H, height - HEAD_H);
        final int mx = x + SIDE_W + 6;
        final int mw = width - SIDE_W - 12;
        page.renderer.render(this, g, font, c, mx, y + HEAD_H + 4, mw, height - HEAD_H - 8);
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        searching = mouseY < lastY + HEAD_H && mouseX >= lastX + 100;
        if (mouseY < lastY + HEAD_H) {
            return;
        }
        if (mouseX < lastX + SIDE_W) {
            final int index = (int) Math.floor((mouseY - lastY - HEAD_H - 6) / 14.0);
            if (index >= 0 && index < Pages.ALL.size()) {
                page = Pages.ALL.get(index);
                first = 0;
            }
            return;
        }
        if (page == Page.CONTAINERS) {
            clickContainers(mouseX, mouseY);
        } else {
            // Floored, so a click on the heading over the first Run is no image, never the first.
            final int index = (int) Math.floor((mouseY - lastY - HEAD_H - 20) / ROW_H);
            final List<HarborPayload.ImageRow> shown = imagesShown();
            if (index >= 0 && index < roomForImages() && first + index < shown.size()
                    && mouseX >= lastX + lastW - 50) {
                ask("run:" + shown.get(first + index).ref());
            }
        }
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        first = Math.clamp(first - (int) Math.signum(delta), 0, Math.max(0, imagesShown().size() - roomForImages()));
        return true;
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (!searching) {
            return false;
        }
        if (!search.press(key, modifiers) && (key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_ENTER)) {
            searching = false;
        }
        return true;
    }

    @Override
    public boolean charTyped(final char ch) {
        if (!searching || ch < ' ') {
            return false;
        }
        search.type(ch);
        return true;
    }

    @Override
    public boolean takesTyping() {
        return searching;
    }

    @Override
    public boolean wantsEscape() {
        return searching;
    }

    @Override
    public void shares(final SharedFields fields) {
        fields.one("page", () -> this.page, told -> this.page = told, Page.values())
                .one("tab", () -> this.tab, told -> this.tab = told, Tab.values())
                .text("container", () -> this.selected, told -> this.selected = told)
                .text("search", this.search::text, this.search::follow)
                .number("first", () -> this.first, told -> this.first = Math.max(0, told));
    }

    @Override
    public void onClosed() {
        OPEN.remove(this);
    }

    private void take(final HarborPayload payload) {
        rows = payload.rows();
        images = payload.images();
        registry = payload.registry();
        logs = payload.logs();
        ramMb = payload.ramMb();
        if (!payload.said().isEmpty()) {
            said = payload.said();
        }
        // One sample a second whoever asked, so a second window on this machine does not double the pace.
        if (history.isEmpty() || sampling.due()) {
            for (final HarborPayload.Row row : rows) {
                final Deque<Integer> line = history.computeIfAbsent(row.name(), key -> new ArrayDeque<>());
                line.addLast(row.cpuTenths());
                while (line.size() > HISTORY) {
                    line.removeFirst();
                }
            }
        }
        if (selected.isEmpty() && !rows.isEmpty()) {
            selected = rows.getFirst().name();
        }
    }

    private void poll() {
        final Minecraft minecraft = Minecraft.getInstance();
        final long now = minecraft.level == null ? 0L : minecraft.level.getGameTime();
        if (now - askedAt >= ASK_EVERY) {
            askedAt = now;
            ask("");
        }
    }

    private void ask(final String action) {
        PacketDistributor.sendToServer(HarborPayload.asking(host, action, selected));
    }

    /* The pages down the left with their counts, and the engine at the foot. */
    private void renderSide(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                            final int h) {
        g.fill(x, y, x + SIDE_W, y + h, c.paper());
        g.fill(x + SIDE_W, y, x + SIDE_W + 1, y + h, c.line());
        for (int i = 0; i < Pages.ALL.size(); i++) {
            final Page one = Pages.ALL.get(i);
            final int ry = y + 6 + i * 14;
            if (one == page) {
                g.fill(x + 2, ry - 2, x + SIDE_W - 2, ry + 11, c.chosen());
                g.fill(x + 2, ry - 2, x + 3, ry + 11, c.accent());
            }
            Draw.text(g, font, Texts.clip(font, GameText.resolve(one.label), SIDE_W - 26), x + 7, ry,
                    one == page ? c.accent() : c.ink());
            final int count = one.count(this);
            if (count >= 0) {
                final String n = String.valueOf(count);
                Draw.text(g, font, n, x + SIDE_W - 6 - font.width(n), ry, c.dim());
            }
        }
        int held = 0;
        int cpu = 0;
        for (final HarborPayload.Row row : rows) {
            held += row.heldMb();
            cpu += row.cpuTenths();
        }
        g.fill(x + 6, y + h - 22, x + 10, y + h - 18, running() > 0 ? c.good() : c.dim());
        Draw.text(g, font, Texts.clip(font, GameText.resolve(ENGINE), SIDE_W - 16), x + 13, y + h - 24, c.ink());
        Draw.text(g, font, Texts.clip(font, GameText.resolve(ENGINE_FIGURES.with(size(held), percent(cpu))),
                SIDE_W - 8), x + 4, y + h - 12, c.dim());
    }

    /* The cards, the list of containers and the chosen one's tabs. */
    private void renderContainers(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                                  final int w, final int h) {
        Draw.text(g, font, GameText.resolve(CONTAINERS), x, y, c.ink());
        final int cardW = (w - 8) / 3;
        int held = 0;
        for (final HarborPayload.Row row : rows) {
            held += row.heldMb();
        }
        card(g, font, c, x, y + 12, cardW, GameText.resolve(RUNNING), String.valueOf(running()), c.good());
        card(g, font, c, x + cardW + 4, y + 12, cardW, GameText.resolve(STOPPED),
                String.valueOf(rows.size() - running()), c.dim());
        card(g, font, c, x + 2 * (cardW + 4), y + 12, cardW, GameText.resolve(MEMORY),
                GameText.resolve(MEMORY_OF.with(size(held), size(ramMb))), c.accent());
        final int barX = x + 2 * (cardW + 4) + 4;
        g.fill(barX, y + 12 + CARD_H - 5, barX + cardW - 8, y + 12 + CARD_H - 3, c.line());
        g.fill(barX, y + 12 + CARD_H - 5, barX + (cardW - 8) * Math.min(held, Math.max(1, ramMb))
                / Math.max(1, ramMb), y + 12 + CARD_H - 3, c.accent());
        final int tableY = y + 12 + CARD_H + 4;
        g.fill(x, tableY, x + w, tableY + 10, c.line());
        Draw.text(g, font, GameText.resolve(NAME), x + 16, tableY + 1, c.dim());
        Draw.text(g, font, GameText.resolve(STATUS), x + w * 38 / 100, tableY + 1, c.dim());
        Draw.text(g, font, GameText.resolve(PORTS), x + w * 54 / 100, tableY + 1, c.dim());
        Draw.text(g, font, GameText.resolve(CPU), x + w * 70 / 100, tableY + 1, c.dim());
        final List<HarborPayload.Row> shown = shown();
        if (shown.isEmpty()) {
            Draw.text(g, font, Texts.clip(font, GameText.resolve(NO_CONTAINERS), w - 4), x + 2, tableY + 14, c.dim());
        }
        final int tabsY = y + h - 62;
        final int most = Math.max(0, (tabsY - tableY - 12) / ROW_H);
        for (int i = 0; i < shown.size() && i < most; i++) {
            renderRow(g, font, c, shown.get(i), x, tableY + 11 + i * ROW_H, w);
        }
        int tx = x;
        for (final Tab one : Tab.values()) {
            final String label = GameText.resolve(one.label);
            Draw.text(g, font, label, tx, tabsY, one == tab ? c.accent() : c.ink());
            if (one == tab) {
                g.fill(tx, tabsY + 9, tx + font.width(label), tabsY + 10, c.accent());
            }
            tx += font.width(label) + 12;
        }
        Draw.text(g, font, selected, x + w - font.width(selected), tabsY, c.dim());
        final int boxY = tabsY + 12;
        g.fill(x, boxY, x + w, y + h, c.console());
        final HarborPayload.Row row = row(selected);
        final List<String> lines = row == null ? List.of(GameText.resolve(PICK)) : tab.lines.apply(this, row);
        for (int i = 0; i < lines.size() && boxY + 3 + i * 9 < y + h - 8; i++) {
            Draw.text(g, font, Texts.clip(font, lines.get(i), w - 8), x + 4, boxY + 3 + i * 9,
                    i == lines.size() - 1 && tab == Tab.LOGS ? c.logNew() : c.logInk());
        }
        if (!said.isEmpty()) {
            Draw.text(g, font, Texts.clip(font, said, w - font.width(selected) - 140), x + 150, tabsY, c.dim());
        }
    }

    private void renderRow(final GuiGraphics g, final Font font, final Colours c, final HarborPayload.Row row,
                           final int x, final int y, final int w) {
        if (row.name().equals(selected)) {
            g.fill(x, y, x + w, y + ROW_H - 1, c.chosen());
        }
        g.fill(x, y + ROW_H - 1, x + w, y + ROW_H, c.line());
        // The container, greyed out once it has stopped, as the desktop app shows one that exited.
        final String look = skin.iconSet();
        icons.draw(g, "container", look, x, y + 1, ICON);
        if (!row.running()) {
            Draw.disabled(g, x, y + 1, ICON, ICON);
        }
        Draw.text(g, font, Texts.clip(font, row.name(), w * 36 / 100 - ICON - 2), x + ICON + 2, y + 1, c.ink());
        Draw.text(g, font, Texts.clip(font, row.image(), w * 36 / 100 - ICON - 2), x + ICON + 2, y + 9, c.dim());
        final String status = row.running() ? GameText.resolve(RUNNING) : GameText.resolve(EXITED)
                + " (" + row.exitCode() + ")";
        final int sx = x + w * 38 / 100;
        g.fill(sx - 2, y + 3, sx + font.width(status) + 2, y + 14, row.running() ? c.goodBg() : c.line());
        Draw.text(g, font, status, sx, y + 5, row.running() ? c.good() : c.dim());
        if (!row.ports().isEmpty()) {
            final int px = x + w * 54 / 100;
            Draw.text(g, font, row.ports(), px, y + 5, c.accent());
            g.fill(px, y + 14, px + font.width(row.ports()), y + 15, c.accent());
        }
        final int cx = x + w * 70 / 100;
        if (row.running()) {
            final Deque<Integer> line = history.getOrDefault(row.name(), new ArrayDeque<>());
            int i = 0;
            for (final int tenths : line) {
                final int bar = Math.min(10, 1 + tenths / 40);
                g.fill(cx + i, y + 14 - bar, cx + i + 1, y + 14, c.accent());
                i++;
            }
            Draw.text(g, font, percent(row.cpuTenths()), cx + HISTORY + 3, y + 5, c.ink());
        } else {
            Draw.text(g, font, "-", cx, y + 5, c.dim());
        }
        // The row's buttons: stop while it runs, start once it has stopped, and remove.
        icons.draw(g, row.running() ? "stop" : "start", look, x + w - 26, y + 4, BUTTON);
        icons.draw(g, "remove", look, x + w - 13, y + 4, BUTTON);
    }

    private void clickContainers(final double mouseX, final double mouseY) {
        final int y = lastY + HEAD_H + 4;
        final int x = lastX + SIDE_W + 6;
        final int w = lastW - SIDE_W - 12;
        final int h = lastH - HEAD_H - 8;
        final int tableY = y + 12 + CARD_H + 4;
        final int tabsY = y + h - 62;
        if (mouseY >= tabsY && mouseY < tabsY + 10) {
            final Font font = Minecraft.getInstance().font;
            int tx = x;
            for (final Tab one : Tab.values()) {
                final int tw = font.width(GameText.resolve(one.label));
                if (mouseX >= tx && mouseX < tx + tw + 6) {
                    tab = one;
                }
                tx += tw + 12;
            }
            return;
        }
        final int index = (int) ((mouseY - tableY - 11) / ROW_H);
        final List<HarborPayload.Row> shown = shown();
        // Only the rows the table draws: one past them is under the console, and a click there removes nothing.
        final int most = Math.max(0, (tabsY - tableY - 12) / ROW_H);
        if (mouseY < tableY + 11 || index < 0 || index >= shown.size() || index >= most) {
            return;
        }
        final HarborPayload.Row row = shown.get(index);
        if (mouseX >= x + w - 12) {
            ask("rm:" + row.name());
        } else if (mouseX >= x + w - 26 && mouseX < x + w - 16) {
            ask((row.running() ? "stop:" : "start:") + row.name());
        } else {
            selected = row.name();
            ask("");
        }
    }

    /* The images of the page shown: the machine's own, those built on it, or those there are to run. */
    private List<HarborPayload.ImageRow> imagesShown() {
        return page == Page.IMAGES ? images : page == Page.REGISTRY ? registry
                : page == Page.BUILDS ? images.stream().filter(HarborPayload.ImageRow::own).toList() : List.of();
    }

    /* How many of them the page has room for. */
    private int roomForImages() {
        return Math.max(1, (lastH - HEAD_H - 8 - 32) / ROW_H);
    }

    private void renderImages(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                              final int w, final int h) {
        final List<HarborPayload.ImageRow> shown = imagesShown();
        if (page == Page.BUILDS && shown.isEmpty()) {
            renderNote(g, font, c, x, y, w, BUILDS, NO_BUILDS);
            return;
        }
        Draw.text(g, font, GameText.resolve(page.label), x, y, c.ink());
        final int room = roomForImages();
        first = Math.clamp(first, 0, Math.max(0, shown.size() - room));
        for (int i = 0; i < room && first + i < shown.size(); i++) {
            final HarborPayload.ImageRow image = shown.get(first + i);
            final int ry = y + 16 + i * ROW_H;
            g.fill(x, ry + ROW_H - 1, x + w, ry + ROW_H, c.line());
            Draw.text(g, font, image.ref(), x + 4, ry + 1, c.ink());
            Draw.text(g, font, GameText.resolve(SIZE_MADE.with(weight(image.bytes()), image.madeDays())), x + 4,
                    ry + 9, c.dim());
            final String run = GameText.resolve(RUN);
            g.fill(x + w - 40, ry + 3, x + w - 4, ry + 14, c.accent());
            Draw.text(g, font, run, x + w - 22 - font.width(run) / 2, ry + 5, c.paper());
        }
        if (!said.isEmpty()) {
            Draw.text(g, font, Texts.clip(font, said, w), x, y + 20 + Math.min(room, shown.size()) * ROW_H, c.dim());
        }
    }

    private static String weight(final long bytes) {
        return bytes >= MEGABYTE ? bytes / MEGABYTE + " MB" : bytes >= KILOBYTE ? bytes / KILOBYTE + " kB"
                : bytes + " B";
    }

    private static void renderNote(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                                   final int w, final TextKey title, final TextKey note) {
        Draw.text(g, font, GameText.resolve(title), x, y, c.ink());
        Draw.text(g, font, Texts.clip(font, GameText.resolve(note), w), x, y + 16, c.dim());
    }

    private static void card(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                             final int w, final String label, final String value, final int colour) {
        g.fill(x, y, x + w, y + CARD_H, c.paper());
        Draw.outline(g, x, y, w, CARD_H, c.line());
        Draw.text(g, font, Texts.clip(font, label, w - 6), x + 3, y + 3, c.dim());
        Draw.text(g, font, Texts.clip(font, value, w - 6), x + 3, y + 12, colour);
    }

    private List<HarborPayload.Row> shown() {
        if (search.isEmpty()) {
            return rows;
        }
        final String wanted = search.text().toLowerCase(Locale.ROOT);
        return rows.stream().filter(r -> r.name().contains(wanted) || r.image().contains(wanted)).toList();
    }

    @Nullable
    private HarborPayload.Row row(final String name) {
        for (final HarborPayload.Row row : rows) {
            if (row.name().equals(name)) {
                return row;
            }
        }
        return null;
    }

    private int running() {
        int n = 0;
        for (final HarborPayload.Row row : rows) {
            n += row.running() ? 1 : 0;
        }
        return n;
    }

    private static String size(final int mb) {
        return mb >= 1_024 ? mb / 1_024 + "." + mb % 1_024 * 10 / 1_024 + " GB" : mb + " MB";
    }

    private static String percent(final int tenths) {
        return tenths / 10 + "." + tenths % 10 + "%";
    }

    /* What a page draws. */
    @FunctionalInterface
    private interface IPageRenderer {
        void render(HarborerDesktopApp app, GuiGraphics g, Font font, Colours c, int x, int y, int w, int h);
    }

    /* What a tab says of a container. */
    @FunctionalInterface
    private interface ITabLines {
        List<String> apply(HarborerDesktopApp app, HarborPayload.Row row);
    }

    /* The pages down the left: what each draws and the count beside it, -1 for none. */
    private enum Page {
        CONTAINERS(HarborerDesktopApp.CONTAINERS, HarborerDesktopApp::renderContainers, app -> app.rows.size()),
        IMAGES(HarborerDesktopApp.IMAGES, HarborerDesktopApp::renderImages, app -> app.images.size()),
        VOLUMES(HarborerDesktopApp.VOLUMES, (app, g, font, c, x, y, w, h) -> renderNote(g, font, c, x, y, w,
                HarborerDesktopApp.VOLUMES, NO_VOLUMES), app -> 0),
        BUILDS(HarborerDesktopApp.BUILDS, HarborerDesktopApp::renderImages, app -> (int) app.images.stream()
                .filter(HarborPayload.ImageRow::own).count()),
        REGISTRY(HarborerDesktopApp.REGISTRY, HarborerDesktopApp::renderImages, app -> -1);

        private final TextKey label;
        private final IPageRenderer renderer;
        private final ToIntFunction<HarborerDesktopApp> count;

        Page(final TextKey label, final IPageRenderer renderer, final ToIntFunction<HarborerDesktopApp> count) {
            this.label = label;
            this.renderer = renderer;
            this.count = count;
        }

        int count(final HarborerDesktopApp app) {
            return count.applyAsInt(app);
        }
    }

    /*
     * The pages down the left, in their order. Held apart and made on first use, so loading the window's words on a
     * server, where the language generator reads them, never makes the pages and the drawing they point at.
     */
    private static final class Pages {

        private static final List<Page> ALL = List.of(Page.values());

        private Pages() {
        }
    }

    /* The tabs under the list, each what it says of the chosen container. */
    private enum Tab {
        LOGS(HarborerDesktopApp.LOGS, (app, row) -> app.logs),
        INSPECT(HarborerDesktopApp.INSPECT, (app, row) -> List.of(GameText.resolve(INSPECT_LINE.with(row.image(),
                row.limitMb(), row.ports().isEmpty() ? "-" : row.ports())))),
        STATS(HarborerDesktopApp.STATS, (app, row) -> List.of(GameText.resolve(STATS_LINE.with(
                percent(row.cpuTenths()), row.heldMb(), row.limitMb())))),
        FILES(HarborerDesktopApp.FILES, (app, row) -> List.of(GameText.resolve(FILES_LINE)));

        private final TextKey label;
        private final ITabLines lines;

        Tab(final TextKey label, final ITabLines lines) {
            this.label = label;
            this.lines = lines;
        }
    }

    /** Harborer Desktop's colours. */
    public record Colours(int head, int paper, int ink, int dim, int page, int line, int accent, int good, int goodBg,
                          int chosen, int bad, int console, int logInk, int logNew, int searchBg) {

        /** The search field's words: the header's light ink. */
        public int searchInk() {
            return logNew;
        }
    }
}
