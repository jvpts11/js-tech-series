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
import dev.jstech.computers.operation.payload.desktop.VmCommandPayload;
import dev.jstech.computers.operation.payload.desktop.VmTablePayload;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.CountText;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The Solaris Container Manager in the Sun Java Web Console (computers/docs/design/virtual-machines.md): the host and
 * its zones in a tree, each zone with its state, CPU shares and use, memory cap and use, Boot and Halt for the chosen
 * one, and the processors' use by zone over the last game hour, stacked. It reads and changes the zones zoneadm does.
 */
@PaletteHolder
@TextHolder
public final class ContainerManagerApp implements IDesktopApp {

    private final IHostAddress host;
    private final Consumer<VmTablePayload> listener = this::onTable;
    /* Each zone's CPU, a sample a second, the oldest first; the first three zones drawn. */
    private final Deque<int[]> history = new ArrayDeque<>();
    private VmTablePayload table;
    /* What the last button came to, or why it did nothing. */
    private Text said = Text.EMPTY;
    private int tab = 1;
    private int chosen;
    private long askedAt = Long.MIN_VALUE;
    private OsSkin skin = OsSkin.fallback();
    private final AppIcons icons = new AppIcons("container_manager");
    private final SunWebBrowser browser = new SunWebBrowser(this, "container_manager", this::tabs, () -> this.tab,
            at -> this.tab = at, this::ask);
    private int lastX;
    private int lastY;
    private int lastW;

    private static final int ROW_H = 12;
    /* A zone's picture in the tree. */
    private static final int ZONE_ICON = 10;
    private static final int TREE_W = 76;
    private static final int SAMPLES = 50;
    private static final long ASK_EVERY_TICKS = 20L;
    /** The zones' colours in the graph and the bars: global, then the zones in turn. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/container_manager",
            new Colours(0xFFA49CC8, 0xFF5B6FC4, 0xFFC8902E, 0xFF3C9A5A, 0xFF8A8A8A));

    private static final TextKey TITLE = TextKey.of("jsc.container_manager.title",
            "Solaris Container Manager - Mozilla");
    private static final TextKey NAME = TextKey.of("jsc.container_manager.name", "Solaris Container Manager");
    private static final TextKey TAB_HOSTS = TextKey.of("jsc.container_manager.tab_hosts", "Hosts");
    private static final TextKey TAB_CONTAINERS = TextKey.of("jsc.container_manager.tab_containers", "Containers");
    private static final TextKey TAB_ALARMS = TextKey.of("jsc.container_manager.tab_alarms", "Open Alarms");
    private static final TextKey HEADING = TextKey.of("jsc.container_manager.heading",
            "Zones on %s: %s, the CPU shared by shares");
    private static final TextKey ZONE = TextKey.of("jsc.container_manager.zone", "Zone");
    private static final TextKey STATE = TextKey.of("jsc.container_manager.state", "State");
    private static final TextKey SHARES = TextKey.of("jsc.container_manager.shares", "Shares");
    private static final TextKey CPU_USED = TextKey.of("jsc.container_manager.cpu_used", "CPU used");
    private static final TextKey MEMORY_CAP = TextKey.of("jsc.container_manager.memory_cap", "Memory cap");
    private static final TextKey MEMORY_USED = TextKey.of("jsc.container_manager.memory_used", "Memory used");
    private static final TextKey GRAPH = TextKey.of("jsc.container_manager.graph", "CPU by zone, the last hour");
    private static final TextKey BOOT = TextKey.of("jsc.container_manager.boot", "Boot");
    private static final TextKey HALT = TextKey.of("jsc.container_manager.halt", "Halt");
    private static final TextKey INSTALL = TextKey.of("jsc.container_manager.install", "Install");
    private static final TextKey NO_ZONES = TextKey.of("jsc.container_manager.no_zones",
            "Zones need Solarix 10 or later.");
    private static final CountText HOSTS_LINE = new CountText(
            TextKey.of("jsc.container_manager.hosts_line.one",
                    "%s: %s cores, %s MB of memory, %s zone besides the global one."),
            TextKey.of("jsc.container_manager.hosts_line.many",
                    "%s: %s cores, %s MB of memory, %s zones besides the global one."));
    private static final TextKey CHOOSE_ZONE = TextKey.of("jsc.container_manager.choose_zone",
            "Choose a zone in the list first: the global zone starts and stops with the machine.");
    private static final TextKey NO_ALARMS = TextKey.of("jsc.container_manager.no_alarms", "No open alarms.");
    private static final TextKey HOT_ALARM = TextKey.of("jsc.container_manager.hot_alarm",
            "Zone %s: CPU at %s%% of the processors' busy share.");

    public ContainerManagerApp(final IHostAddress host) {
        this.host = host;
        VmTables.listen(listener);
        ask();
    }

    @Override
    public String title() {
        return GameText.resolve(TITLE);
    }

    @Override
    public int defaultWidth() {
        return 420;
    }

    @Override
    public int defaultHeight() {
        return 260;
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
        final Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.getGameTime() - askedAt >= ASK_EVERY_TICKS) {
            ask();
        }
        g.fill(x, y, x + width, y + height, skin.windowBg());
        final String hostName = table == null || table.host().isEmpty() ? SunWebConsole.hostOf(host) : table.host();
        browser.head(g, font, skin, x, y, width, hostName, "scm", GameText.resolve(NAME));
        page(g, font, x, y, width, height, hostName);
        browser.menus(g, new UiContext(skin, font, mouseX, mouseY, partialTick), x, y, width, height);
    }

    /* The tab in front, on the console's page. */
    private void page(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                      final int height, final String hostName) {
        final SunWebConsole.Colours web = SunWebConsole.colours(skin);
        final int top = y + SunWebConsole.HEAD_H + 2;
        g.fill(x + 2, top, x + width - 2, y + height - 2, web.page());
        if (table == null || table.hypervisor().isEmpty()) {
            Draw.text(g, font, table == null ? "" : GameText.resolve(NO_ZONES), x + 8, top + 6, skin.dim());
            return;
        }
        if (tab == 0) {
            final int zones = table.rows().size() - 1;
            Draw.text(g, font, Texts.clip(font, GameText.resolve(HOSTS_LINE.of(zones, hostName, table.hostCores(),
                    table.hostMb(), zones)), width - 16), x + 8, top + 6, skin.text());
        } else if (tab == 2) {
            renderAlarms(g, font, x, top, width);
        } else {
            renderZones(g, font, web, x, top, width, y + height - 4, hostName);
        }
        final String words = GameText.resolve(said);
        if (!words.isEmpty()) {
            Texts.small(g, font, Texts.clip(font, words, Texts.smallFits(width - 12)), x + 6, y + height - 9,
                    skin.dim());
        }
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (browser.clicked(mouseX, mouseY, button) || table == null || tab != 1) {
            return;
        }
        final Font font = Minecraft.getInstance().font;
        final int top = lastY + SunWebConsole.HEAD_H + 2;
        final int treeRow = (int) Math.floor((mouseY - top - 16) / ROW_H);
        if (mouseX < lastX + TREE_W && treeRow >= 0 && treeRow < table.rows().size()) {
            chosen = treeRow;
            return;
        }
        // A row of the table chooses its zone as the tree does; its first row is the headings'.
        final int tableRow = (int) Math.floor((mouseY - top - 20) / ROW_H) - 1;
        if (mouseX >= lastX + TREE_W && mouseY >= top + 20 && tableRow >= 0 && tableRow < table.rows().size()) {
            chosen = tableRow;
            return;
        }
        final int buttonsY = top + 4;
        if (mouseY >= buttonsY && mouseY < buttonsY + 12 && chosen < table.rows().size()) {
            int bx = lastX + lastW - 8;
            for (final TextKey label : List.of(HALT, BOOT, INSTALL)) {
                final int bw = SunWebConsole.buttonWidth(font, GameText.resolve(label));
                bx -= bw;
                if (mouseX >= bx && mouseX < bx + bw && chosen <= 0) {
                    said = CHOOSE_ZONE.text();
                    return;
                }
                if (mouseX >= bx && mouseX < bx + bw) {
                    said = Text.EMPTY;
                    final String verb = label == BOOT ? "zones:boot" : label == HALT ? "zones:halt" : "zones:install";
                    PacketDistributor.sendToServer(new VmCommandPayload(host, verb, table.rows().get(chosen).name(),
                            "", 0, -1));
                    return;
                }
                bx -= 4;
            }
        }
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        return browser.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public boolean wantsEscape() {
        return browser.menuOpen();
    }

    @Override
    public void shares(final SharedFields fields) {
        fields.number("tab", () -> this.tab, told -> this.tab = told)
                .number("chosen", () -> this.chosen, told -> this.chosen = told);
    }

    @Override
    public void onClosed() {
        VmTables.forget(listener);
    }

    private List<String> tabs() {
        return List.of(GameText.resolve(TAB_HOSTS), GameText.resolve(TAB_CONTAINERS), GameText.resolve(TAB_ALARMS));
    }

    private void ask() {
        final Minecraft mc = Minecraft.getInstance();
        askedAt = mc.level == null ? 0L : mc.level.getGameTime();
        PacketDistributor.sendToServer(new VmCommandPayload(host, VmTablePayload.ZONES, "", "", 0, -1));
    }

    private void onTable(final VmTablePayload payload) {
        if (!payload.hostPos().equals(host) || !VmTablePayload.ZONES.equals(payload.hypervisor())
                && !payload.hypervisor().isEmpty()) {
            return;
        }
        this.table = payload;
        // The table comes every second and only the answer to a button says anything: it stays until the next one.
        if (!GameText.resolve(payload.said()).isEmpty()) {
            this.said = payload.said();
        }
        final int[] sample = new int[Math.min(4, payload.rows().size())];
        for (int i = 0; i < sample.length; i++) {
            sample[i] = payload.rows().get(i).cpuPercent();
        }
        history.addLast(sample);
        while (history.size() > SAMPLES) {
            history.removeFirst();
        }
        chosen = Math.min(chosen, Math.max(0, payload.rows().size() - 1));
    }

    /* The Containers page: the tree, the zones' table with Boot and Halt, the stacked graph. */
    private void renderZones(final GuiGraphics g, final Font font, final SunWebConsole.Colours web, final int x,
                             final int top, final int width, final int bottom, final String hostName) {
        final Colours c = PALETTE.get();
        g.fill(x + 2, top, x + TREE_W, bottom, web.page());
        g.fill(x + TREE_W, top, x + TREE_W + 1, bottom, web.edge());
        Draw.text(g, font, hostName, x + 8, top + 4, skin.text());
        for (int i = 0; i < table.rows().size(); i++) {
            final int ry = top + 16 + i * ROW_H;
            if (i == chosen) {
                g.fill(x + 6, ry - 1, x + TREE_W - 3, ry + ROW_H - 1, web.chosenTab());
            }
            icons.draw(g, "zone", skin.iconSet(), x + 10, ry - 1, ZONE_ICON);
            Draw.text(g, font, Texts.clip(font, table.rows().get(i).name(), TREE_W - 28), x + 22, ry, skin.text());
        }
        final int px = x + TREE_W + 6;
        final int pw = width - TREE_W - 12;
        int bx = x + width - 8;
        for (final TextKey label : List.of(HALT, BOOT, INSTALL)) {
            final String words = GameText.resolve(label);
            bx -= SunWebConsole.buttonWidth(font, words);
            SunWebConsole.button(g, font, bx, top + 4, words, label == BOOT);
            bx -= 4;
        }
        // The heading keeps to what the buttons leave of the line.
        Draw.text(g, font, Texts.clip(font, GameText.resolve(HEADING.with(hostName, table.rows().size())),
                bx - px - 2), px, top + 6, skin.text());
        final int tableY = top + 20;
        final int[] cols = {px + 4, px + pw * 15 / 100, px + pw * 33 / 100, px + pw * 44 / 100, px + pw * 66 / 100,
            px + pw * 82 / 100};
        g.fill(px, tableY, px + pw, tableY + ROW_H, web.rowAlt());
        Draw.outline(g, px, tableY, pw, ROW_H * (table.rows().size() + 1), web.edge());
        final TextKey[] heads = {ZONE, STATE, SHARES, CPU_USED, MEMORY_CAP, MEMORY_USED};
        for (int i = 0; i < heads.length; i++) {
            Texts.small(g, font, GameText.resolve(heads[i]), cols[i], tableY + 3, skin.text());
        }
        for (int i = 0; i < table.rows().size(); i++) {
            final VmTablePayload.Row row = table.rows().get(i);
            final int ry = tableY + ROW_H * (i + 1);
            if (i == chosen) {
                g.fill(px + 1, ry, px + pw - 1, ry + ROW_H, web.chosenTab());
            }
            Draw.text(g, font, Texts.clip(font, row.name(), cols[1] - cols[0] - 2), cols[0], ry + 2, skin.text());
            g.fill(cols[1], ry + 3, cols[1] + 6, ry + 9, row.running() ? web.good() : c.idle());
            Draw.text(g, font, Texts.clip(font, row.system(), cols[2] - cols[1] - 10), cols[1] + 8, ry + 2,
                    skin.text());
            Draw.text(g, font, String.valueOf(row.vcpus()), cols[2], ry + 2, skin.text());
            bar(g, web, cols[3], ry + 3, cols[4] - cols[3] - 8, row.cpuPercent() / 100.0, zoneColour(c, i));
            Draw.text(g, font, row.memoryMb() <= 0 ? "-" : memory(row.memoryMb()), cols[4], ry + 2, skin.text());
            final double used = !row.running() ? 0.0 : row.memoryMb() <= 0 ? 0.3
                    : Math.min(1.0, table.keptMb() / (double) row.memoryMb());
            bar(g, web, cols[5], ry + 3, px + pw - cols[5] - 6, used, used > 0.7 ? web.warn() : web.good());
        }
        final int graphY = tableY + ROW_H * (table.rows().size() + 1) + 6;
        Draw.text(g, font, GameText.resolve(GRAPH), px, graphY, skin.text());
        int lx = px + pw;
        for (int i = Math.min(3, table.rows().size()) - 1; i >= 0; i--) {
            final String name = table.rows().get(i).name();
            lx -= font.width(name);
            Draw.text(g, font, name, lx, graphY, skin.text());
            g.fill(lx - 8, graphY + 1, lx - 2, graphY + 7, zoneColour(c, i));
            lx -= 12;
        }
        stack(g, web, c, px, graphY + 10, pw, bottom - graphY - 22);
    }

    private void renderAlarms(final GuiGraphics g, final Font font, final int x, final int top, final int width) {
        int ry = top + 6;
        for (final VmTablePayload.Row row : table.rows()) {
            if (row.cpuPercent() >= 80) {
                Draw.text(g, font, Texts.clip(font, GameText.resolve(HOT_ALARM.with(row.name(), row.cpuPercent())),
                        width - 16), x + 8, ry, skin.text());
                ry += ROW_H;
            }
        }
        if (ry == top + 6) {
            Draw.text(g, font, GameText.resolve(NO_ALARMS), x + 8, ry, skin.dim());
        }
    }

    private void bar(final GuiGraphics g, final SunWebConsole.Colours web, final int x, final int y, final int w,
                     final double frac, final int fill) {
        g.fill(x, y, x + w, y + 6, web.rowAlt());
        Draw.outline(g, x, y, w, 6, web.edge());
        g.fill(x + 1, y + 1, x + 1 + (int) ((w - 2) * Math.max(0.0, Math.min(1.0, frac))), y + 5, fill);
    }

    /* The zones' CPU stacked, a column a second, the newest at the right. */
    private void stack(final GuiGraphics g, final SunWebConsole.Colours web, final Colours c, final int x,
                       final int y, final int w, final int h) {
        if (h < 8) {
            return;
        }
        g.fill(x, y, x + w, y + h, web.page());
        Draw.outline(g, x, y, w, h, web.edge());
        final List<int[]> samples = new ArrayList<>(history);
        final int columnW = Math.max(1, (w - 2) / SAMPLES);
        for (int s = 0; s < samples.size(); s++) {
            final int cx = x + w - 1 - (samples.size() - s) * columnW;
            int base = y + h - 1;
            for (int layer = 0; layer < samples.get(s).length && layer < 3; layer++) {
                final int layerH = (h - 2) * samples.get(s)[layer] / 200;
                g.fill(cx, base - layerH, cx + columnW, base, zoneColour(c, layer));
                base -= layerH;
            }
        }
    }

    private static int zoneColour(final Colours c, final int index) {
        final int[] colours = {c.global(), c.first(), c.second(), c.third()};
        return colours[index % colours.length];
    }

    private static String memory(final int mb) {
        return mb % 1_024 == 0 ? mb / 1_024 + " GB" : mb + " MB";
    }

    /** The Container Manager's colours. */
    public record Colours(int global, int first, int second, int third, int idle) {
    }
}
