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
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.ToIntFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Pakard's OverView Network Node Manager (computers/docs/design/operating-systems.md): the network as a map, its core
 * on top and every other node below it on the backbone, each coloured by how it stands; and the Alarm Browser, every
 * node that is not well with its severity, when it was seen and what is wrong.
 */
@PaletteHolder
@TextHolder
public final class OverViewApp implements IMenuedApp {

    private final IHostAddress host;
    private final Consumer<NetworkViewPayload> listener = this::onView;
    private NetworkViewPayload view;
    private long seenAt;
    private long askedAt = Long.MIN_VALUE;
    private OsSkin skin = OsSkin.fallback();
    private final AppIcons icons = new AppIcons("overview");
    /* Performance and Tools open the system's own programs for them, where it has them. */
    private final ProgramMenus menus = new ProgramMenus(this, "overview")
            .file(MAP, () -> List.of(ProgramMenus.refresh(this::ask)))
            .add(PERFORMANCE, () -> List.of(ProgramMenus.opens("glanceplus")))
            .add(TOOLS, () -> List.of(ProgramMenus.opens("sam"), ProgramMenus.opens("serviceward"))).help(HELP);

    private static final int MENU_H = ProgramMenus.HEIGHT;
    private static final int NODE = 18;
    /* What a node is, in ink on its square. */
    private static final int GLYPH = 12;
    private static final int ROW_H = 10;
    private static final long ASK_EVERY_TICKS = 40L;
    /** OverView's colours: the map's ground, the backbone, each status, the node's inner face. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/overview",
            new Colours(0xFFE8E2D0, 0xFF3A3A40, 0xFF2E8A3A, 0xFFE0A030, 0xFFC88A20, 0xFFB83A30, 0xFF3A3A44));

    private static final TextKey TITLE = TextKey.of("jsc.overview.title", "OverView Network Node Manager: Root");
    private static final TextKey MAP = TextKey.of("jsc.overview.map", "Map");
    private static final TextKey PERFORMANCE = TextKey.of("jsc.overview.performance", "Performance");
    private static final TextKey TOOLS = TextKey.of("jsc.overview.tools", "Tools");
    private static final TextKey HELP = TextKey.of("jsc.overview.help", "Help");
    private static final TextKey PATH = TextKey.of("jsc.overview.path", "Root > %s");
    private static final TextKey NODES_SHOWN = TextKey.of("jsc.overview.nodes_shown", "%s of %s nodes on the map");
    private static final TextKey ALARMS = TextKey.of("jsc.overview.alarms", "Alarm Browser: %s alarms");
    private static final TextKey SEVERITY = TextKey.of("jsc.overview.severity", "Severity");
    private static final TextKey TIME = TextKey.of("jsc.overview.time", "Time");
    private static final TextKey NODE_HEAD = TextKey.of("jsc.overview.node", "Node");
    private static final TextKey MESSAGE = TextKey.of("jsc.overview.message", "Message");
    private static final TextKey NORMAL = TextKey.of("jsc.overview.normal", "Normal");
    private static final TextKey WARNING = TextKey.of("jsc.overview.warning", "Warning");
    private static final TextKey MAJOR = TextKey.of("jsc.overview.major", "Major");
    private static final TextKey CRITICAL = TextKey.of("jsc.overview.critical", "Critical");
    /* Each status's word. */
    private static final Map<NetworkViewPayload.Status, TextKey> WORDS = new EnumMap<>(Map.of(
            NetworkViewPayload.Status.NORMAL, NORMAL, NetworkViewPayload.Status.WARNING, WARNING,
            NetworkViewPayload.Status.MAJOR, MAJOR, NetworkViewPayload.Status.CRITICAL, CRITICAL));
    /* Each status's colour, from the palette. */
    private static final Map<NetworkViewPayload.Status, ToIntFunction<Colours>> COLOURS = new EnumMap<>(Map.of(
            NetworkViewPayload.Status.NORMAL, Colours::normal, NetworkViewPayload.Status.WARNING, Colours::warning,
            NetworkViewPayload.Status.MAJOR, Colours::major, NetworkViewPayload.Status.CRITICAL, Colours::critical));

    public OverViewApp(final IHostAddress host) {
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
        return 250;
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

    /* The map, and the Alarm Browser under it. */
    private void page(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                      final int height) {
        final Colours c = PALETTE.get();
        final int mapTop = y + MENU_H + 2;
        final int mapH = (height - MENU_H) * 55 / 100;
        g.fill(x + 2, mapTop, x + width - 2, mapTop + mapH, skin.isDark() ? skin.fieldBg() : c.ground());
        Draw.outline(g, x + 2, mapTop, width - 4, mapH, skin.edge());
        if (view == null) {
            return;
        }
        final int drawn = drawMap(g, font, c, x + 2, mapTop, width - 4, mapH);
        // A network with more nodes than the map has room for says how many of them are on it.
        final String count = drawn < view.machines()
                ? GameText.resolve(NODES_SHOWN.with(drawn, view.machines())) : "";
        final int countX = x + width - 6 - font.width(count);
        Draw.text(g, font, count, countX, mapTop + 3, skin.text());
        Draw.text(g, font, Texts.clip(font, GameText.resolve(PATH.with(view.name())), countX - x - 12), x + 6,
                mapTop + 3, skin.text());
        final int browserY = mapTop + mapH + 2;
        final List<NetworkViewPayload.Node> alarms = new ArrayList<>();
        for (final NetworkViewPayload.Node node : view.nodes()) {
            if (node.status() != NetworkViewPayload.Status.NORMAL) {
                alarms.add(node);
            }
        }
        Draw.text(g, font, GameText.resolve(ALARMS.with(alarms.size())), x + 4, browserY + 1, skin.text());
        skin.field(g, x + 2, browserY + 11, width - 4, y + height - browserY - 13, false);
        final int[] cols = {x + 6, x + width * 22 / 100, x + width * 36 / 100, x + width * 52 / 100};
        final TextKey[] heads = {SEVERITY, TIME, NODE_HEAD, MESSAGE};
        g.fill(x + 3, browserY + 12, x + width - 3, browserY + 12 + ROW_H, skin.panelBg());
        for (int i = 0; i < heads.length; i++) {
            Draw.text(g, font, GameText.resolve(heads[i]), cols[i], browserY + 13, skin.text());
        }
        int ry = browserY + 13 + ROW_H;
        for (final NetworkViewPayload.Node node : alarms) {
            if (ry > y + height - 10) {
                break;
            }
            g.fill(cols[0], ry + 1, cols[0] + 6, ry + 7, colour(c, node.status()));
            Draw.text(g, font, GameText.resolve(WORDS.get(node.status())), cols[0] + 9, ry, skin.text());
            Draw.text(g, font, clock(seenAt), cols[1], ry, skin.text());
            Draw.text(g, font, Texts.clip(font, node.name(), cols[3] - cols[2] - 4), cols[2], ry, skin.text());
            Draw.text(g, font, Texts.clip(font, node.message(), x + width - cols[3] - 6), cols[3], ry, skin.text());
            ry += ROW_H;
        }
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

    private void onView(final NetworkViewPayload payload) {
        if (payload.hostPos().equals(host)) {
            this.view = payload;
            final Minecraft mc = Minecraft.getInstance();
            seenAt = mc.level == null ? 0L : mc.level.getDayTime();
        }
    }

    /*
     * The core on top, the others in a row below it, each joined to the backbone in its status's colour: as many as
     * the row has room for, and how many nodes it drew in all.
     */
    private int drawMap(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                        final int w, final int h) {
        NetworkViewPayload.Node core = null;
        final List<NetworkViewPayload.Node> others = new ArrayList<>();
        for (final NetworkViewPayload.Node node : view.nodes()) {
            if (node.core() && core == null) {
                core = node;
            } else {
                others.add(node);
            }
        }
        final int coreX = x + w / 2 - NODE / 2;
        final int coreY = y + 14;
        final int busY = coreY + NODE + 12;
        final int rowY = y + h - NODE - 16;
        if (core != null) {
            drawNode(g, font, c, core, coreX, coreY);
            g.fill(coreX + NODE / 2, coreY + NODE, coreX + NODE / 2 + 1, busY, c.backbone());
        }
        final int shown = Math.min(others.size(), Math.max(1, (w - 10) / (NODE + 34)));
        final int drawn = core == null ? shown : shown + 1;
        if (shown == 0) {
            return drawn;
        }
        final int step = (w - 20) / shown;
        final int firstX = x + 10 + step / 2 - NODE / 2;
        g.fill(firstX + NODE / 2, busY, firstX + NODE / 2 + step * (shown - 1) + 1, busY + 1, c.backbone());
        for (int i = 0; i < shown; i++) {
            final NetworkViewPayload.Node node = others.get(i);
            final int nx = firstX + i * step;
            g.fill(nx + NODE / 2, busY, nx + NODE / 2 + 1, rowY, node.status() == NetworkViewPayload.Status.NORMAL
                    ? c.backbone() : colour(c, node.status()));
            drawNode(g, font, c, node, nx, rowY);
        }
        return drawn;
    }

    private void drawNode(final GuiGraphics g, final Font font, final Colours c, final NetworkViewPayload.Node node,
                          final int x, final int y) {
        // The square takes the node's state colour, as the map paints it; on it, what the node is: the backbone's
        // switch at the core, a computer elsewhere.
        g.fill(x, y, x + NODE, y + NODE, colour(c, node.status()));
        icons.draw(g, node.core() ? "switch" : "computer", skin.iconSet(), x + (NODE - GLYPH) / 2,
                y + (NODE - GLYPH) / 2, GLYPH);
        final String name = Texts.clip(font, node.name(), 60);
        Draw.text(g, font, name, x + NODE / 2 - font.width(name) / 2, y + NODE + 2, skin.text());
    }

    private static int colour(final Colours c, final NetworkViewPayload.Status status) {
        return COLOURS.get(status).applyAsInt(c);
    }

    private static String clock(final long dayTime) {
        final long day = (dayTime + 6_000L) % 24_000L;
        return String.format(Locale.ROOT, "%02d:%02d", day / 1_000L, day % 1_000L * 60L / 1_000L);
    }

    /** OverView's colours. */
    public record Colours(int ground, int backbone, int normal, int warning, int major, int critical, int inner) {
    }
}
