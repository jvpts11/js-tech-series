/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os.web;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.layout.BrowserLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.network.RemotePayload;
import dev.jstech.computers.remote.ServerControllers;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * A server's management controller as a browser shows it (computers/docs/design/programs.md): its own page at
 * {@code <server>-mgmt}, there even with the server off. Overview says what the server is and how it stands, with
 * Power on, Power off, Reset and Virtual Console; the Virtual Console shows the server's screen through the
 * controller, the power-on self-test after Power on.
 */
@TextHolder
@PaletteHolder
public final class ControllerPage {

    private final IHostAddress host;
    private final String name;
    @Nullable
    private RemotePayload.ControllerState state;
    private boolean console;
    private long nextAsk;
    private final List<Hit> hits = new ArrayList<>();

    static final TextKey TITLE = TextKey.of("jsc.controller.title", "Dwell Remote Access Controller");
    static final TextKey WHERE = TextKey.of("jsc.controller.where", "%s · %s");
    static final TextKey HEADING = TextKey.of("jsc.controller.heading", "%s (%s)");
    static final TextKey OVERVIEW = TextKey.of("jsc.controller.overview", "Overview");
    static final TextKey CONSOLE = TextKey.of("jsc.controller.console", "Virtual Console");
    static final TextKey POWER = TextKey.of("jsc.controller.power", "Power");
    static final TextKey SENSORS = TextKey.of("jsc.controller.sensors", "Sensors");
    static final TextKey LOGS = TextKey.of("jsc.controller.logs", "Logs");
    static final TextKey FIRMWARE = TextKey.of("jsc.controller.firmware", "Firmware");
    static final TextKey SYSTEM = TextKey.of("jsc.controller.system", "System");
    static final TextKey HARDWARE = TextKey.of("jsc.controller.hardware", "Hardware");
    static final TextKey HEALTH = TextKey.of("jsc.controller.health", "Health");
    static final TextKey ON = TextKey.of("jsc.controller.on", "On: %s is running");
    static final TextKey ON_BARE = TextKey.of("jsc.controller.on_bare", "On: no system is installed");
    static final TextKey STARTING = TextKey.of("jsc.controller.starting", "Starting: the power-on self-test");
    static final TextKey OFF = TextKey.of("jsc.controller.off", "Off: its processors are idle, its controller is not");
    static final TextKey POWER_ON_LINE = TextKey.of("jsc.controller.power_on_line", "On, from the rack's power");
    static final TextKey STANDBY = TextKey.of("jsc.controller.standby", "6 W standby, from the rack's power");
    static final TextKey PARTS = TextKey.of("jsc.controller.parts", "%s x %s MHz, %s MB, %s disks");
    static final TextKey FANS = TextKey.of("jsc.controller.fans", "fans OK");
    static final TextKey POWER_ON = TextKey.of("jsc.controller.power_on", "Power on");
    static final TextKey POWER_OFF = TextKey.of("jsc.controller.power_off", "Power off");
    static final TextKey RESET = TextKey.of("jsc.controller.reset", "Reset");
    static final TextKey NOTE = TextKey.of("jsc.controller.note",
            "The controller answers on the server's management port even with the system off: it shows the POST"
                    + " and the firmware, and turns the machine on, off and resets it.");
    static final TextKey NOT_FOUND = TextKey.of("jsc.controller.not_found",
            "No server answers to %s on this network.");
    static final TextKey CONSOLE_TITLE = TextKey.of("jsc.controller.console_title", "Virtual Console - %s");
    static final TextKey BIOS = TextKey.of("jsc.controller.bios", "Dwell Server BIOS 2.19.1");
    static final TextKey POST_CPU = TextKey.of("jsc.controller.post_cpu", "Processor: %s x %s MHz");
    static final TextKey POST_RAM = TextKey.of("jsc.controller.post_ram", "Memory: %s MB, OK");
    static final TextKey POST_DISKS = TextKey.of("jsc.controller.post_disks", "Disks: %s, OK");
    static final TextKey POST_NET = TextKey.of("jsc.controller.post_net", "Network: MGMT 1G");
    static final TextKey POST_KEYS = TextKey.of("jsc.controller.post_keys", "F2 Setup   F11 Boot Menu   F12 PXE");
    static final TextKey BOOTING = TextKey.of("jsc.controller.booting", "Booting %s ...");
    static final TextKey RUNNING = TextKey.of("jsc.controller.running", "%s is running on the server's screen.");
    static final TextKey NO_SIGNAL = TextKey.of("jsc.controller.no_signal", "No signal: the server is off.");

    /* The pages of the browsers open now, each told how its server stands. */
    private static final Set<ControllerPage> OPEN = Collections.newSetFromMap(new WeakHashMap<>());
    private static final TextKey[] NAV = {OVERVIEW, CONSOLE, POWER, SENSORS, LOGS, FIRMWARE};
    private static final long ASK_MS = 2000L;
    private static final int HEADER_H = 27;
    private static final int NAV_W = 100;
    private static final int NAV_ROW = 15;
    private static final int ROW = 12;
    private static final int KEY_W = 60;
    private static final int BUTTON_H = 15;
    private static final float BIG = 4f / 3f;
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "web/controller",
            new Colours(0xFFF3F4F6, 0xFF1D2733, 0xFFFFFFFF, 0xFF9FB0C4, 0xFFE4E7EB, 0xFFCFD6DE, 0xFF1C1C1C,
                    0xFF6E6E6E, 0xFFC42B1C, 0xFFC27C0E, 0xFF0B6BCB, 0xFF000000, 0xFFC0C0C0, 0xFF3A6AE0));

    ControllerPage(final IHostAddress host, final String name) {
        this.host = host;
        this.name = name;
        OPEN.add(this);
    }

    /** Whether a browser shows the page at {@code urlHost} as a controller's: a name ending in -mgmt. */
    static boolean handles(final String urlHost) {
        final String lower = urlHost.toLowerCase(Locale.ROOT);
        final int dot = lower.indexOf('.');
        return (dot < 0 ? lower : lower.substring(0, dot)).endsWith(ServerControllers.SUFFIX);
    }

    /** How a controller's server stands, for the pages showing it. */
    public static void accept(final RemotePayload.ControllerState payload) {
        for (final ControllerPage page : List.copyOf(OPEN)) {
            if (page.host.equals(payload.host()) && page.name.equalsIgnoreCase(payload.name())) {
                page.state = payload;
            }
        }
    }

    /** The name this page is for. */
    String name() {
        return name;
    }

    /** The page goes, as its browser leaves it. */
    void close() {
        OPEN.remove(this);
    }

    /** Draws the page into {@code page}, asking its server again every few seconds. */
    void draw(final GuiGraphics g, final Font font, final BrowserLayout.Box page) {
        if (System.currentTimeMillis() >= nextAsk) {
            nextAsk = System.currentTimeMillis() + ASK_MS;
            PacketDistributor.sendToServer(new RemotePayload.ControllerAsk(host, name));
        }
        hits.clear();
        final Colours c = PALETTE.get();
        final int x = page.x();
        final int y = page.y();
        g.fill(x, y, x + page.width(), y + page.height(), c.ground());
        final RemotePayload.ControllerState now = state;
        g.fill(x, y, x + page.width(), y + HEADER_H, c.header());
        Draw.text(g, font, GameText.resolve(TITLE), x + 11, y + 5, c.headerInk());
        if (now != null && now.found()) {
            Draw.textScaled(g, font, GameText.resolve(WHERE.with(now.mgmt(), now.address())), x + 11, y + 16,
                    c.headerDim(), 0.85f);
        }
        g.fill(x, y + HEADER_H, x + NAV_W, y + page.height(), c.nav());
        for (int n = 0; n < NAV.length; n++) {
            final int ny = y + HEADER_H + 6 + n * NAV_ROW;
            final boolean open = n == 0 && !console || n == 1 && console;
            if (open) {
                g.fill(x, ny - 3, x + NAV_W, ny + NAV_ROW - 4, c.navOpen());
            }
            // Overview and the Virtual Console are this controller's; its other pages are kept by the real one.
            Draw.text(g, font, GameText.resolve(NAV[n]), x + 9, ny, n < 2 ? c.ink() : c.dim());
            if (n < 2) {
                hits.add(new Hit(x, ny - 3, NAV_W, NAV_ROW, n == 1 ? Hit.Kind.CONSOLE : Hit.Kind.OVERVIEW));
            }
        }
        final int tx = x + NAV_W + 12;
        final int room = x + page.width() - tx - 12;
        if (now == null) {
            return;
        }
        if (!now.found()) {
            Draw.text(g, font, Texts.clip(font, GameText.resolve(NOT_FOUND.with(name)), room), tx, y + HEADER_H + 12,
                    c.ink());
            return;
        }
        if (console) {
            drawConsole(g, font, c, now, tx, y + HEADER_H + 10, room, page.height() - HEADER_H - 20);
            return;
        }
        Draw.textScaled(g, font, GameText.resolve(HEADING.with(now.server(), now.hostname())), tx, y + HEADER_H + 9,
                c.ink(), BIG);
        final String system = now.running() ? (now.os().isEmpty() ? GameText.resolve(ON_BARE)
                : GameText.resolve(ON.with(now.os()))) : GameText.resolve(now.powered() ? STARTING : OFF);
        final String[][] facts = {
            {GameText.resolve(SYSTEM), system},
            {GameText.resolve(POWER), GameText.resolve(now.powered() ? POWER_ON_LINE : STANDBY)},
            {GameText.resolve(HARDWARE), GameText.resolve(PARTS.with(now.cpus(), now.cpuMhz(), now.ramMb(),
                    now.disks()))},
            {GameText.resolve(HEALTH), GameText.resolve(FANS)}};
        int fy = y + HEADER_H + 29;
        for (int n = 0; n < facts.length; n++) {
            Draw.text(g, font, facts[n][0], tx, fy, c.dim());
            final int ink = n != 0 ? c.ink() : now.running() ? c.ink() : now.powered() ? c.amber() : c.red();
            Draw.text(g, font, Texts.clip(font, facts[n][1], room - KEY_W), tx + KEY_W, fy, ink);
            fy += ROW;
        }
        final int by = fy + 8;
        int bx = tx;
        final TextKey[] labels = {POWER_ON, POWER_OFF, RESET, CONSOLE};
        final Hit.Kind[] kinds = {Hit.Kind.POWER_ON, Hit.Kind.POWER_OFF, Hit.Kind.RESET, Hit.Kind.CONSOLE};
        for (int n = 0; n < labels.length; n++) {
            final String label = GameText.resolve(labels[n]);
            final int bw = font.width(label) + 16;
            final boolean primary = n == 0;
            g.fill(bx, by, bx + bw, by + BUTTON_H, primary ? c.blue() : c.headerInk());
            Draw.outline(g, bx, by, bw, BUTTON_H, c.blue());
            Draw.text(g, font, label, bx + 8, by + 4, primary ? c.headerInk() : c.blue());
            hits.add(new Hit(bx, by, bw, BUTTON_H, kinds[n]));
            bx += bw + 6;
        }
        final List<FormattedCharSequence> note = font.split(GameText.component(NOTE), room);
        for (int line = 0; line < note.size() && line < 3; line++) {
            Draw.text(g, font, note.get(line), tx, by + BUTTON_H + 10 + line * 9, c.dim());
        }
    }

    /** A click on the page at a point of the screen: its button or its menu; whether the page took it. */
    boolean click(final double mouseX, final double mouseY) {
        for (final Hit hit : hits) {
            if (mouseX >= hit.x() && mouseX < hit.x() + hit.w() && mouseY >= hit.y() && mouseY < hit.y() + hit.h()) {
                switch (hit.kind()) {
                    case OVERVIEW -> console = false;
                    case CONSOLE -> console = true;
                    case POWER_ON -> act(ServerControllers.Action.POWER_ON);
                    case POWER_OFF -> act(ServerControllers.Action.POWER_OFF);
                    case RESET -> act(ServerControllers.Action.RESET);
                }
                return true;
            }
        }
        return false;
    }

    /** Whether the Virtual Console is shown, for the client tests. */
    public boolean consoleShown() {
        return console;
    }

    private void act(final ServerControllers.Action action) {
        PacketDistributor.sendToServer(new RemotePayload.ControllerAct(host, name, action.id()));
        nextAsk = System.currentTimeMillis() + ASK_MS;
        if (action != ServerControllers.Action.POWER_OFF) {
            console = true;
        }
    }

    /* The server's screen through the controller: its self-test, then its system booting or running. */
    private void drawConsole(final GuiGraphics g, final Font font, final Colours c,
                             final RemotePayload.ControllerState now, final int x, final int y, final int w,
                             final int h) {
        Draw.text(g, font, GameText.resolve(CONSOLE_TITLE.with(now.hostname())), x, y, c.ink());
        final int sy = y + 13;
        g.fill(x, sy, x + w, sy + h - 13, c.screen());
        Draw.outline(g, x - 1, sy - 1, w + 2, h - 11, c.consoleEdge());
        final List<String> lines = new ArrayList<>();
        if (!now.powered()) {
            lines.add(GameText.resolve(NO_SIGNAL));
        } else {
            lines.add(GameText.resolve(BIOS));
            lines.add("");
            lines.add(GameText.resolve(POST_CPU.with(now.cpus(), now.cpuMhz())));
            lines.add(GameText.resolve(POST_RAM.with(now.ramMb())));
            lines.add(GameText.resolve(POST_DISKS.with(now.disks())));
            lines.add(GameText.resolve(POST_NET));
            lines.add("");
            lines.add(GameText.resolve(POST_KEYS));
            lines.add("");
            if (!now.os().isEmpty()) {
                lines.add(GameText.resolve(now.running() ? RUNNING.with(now.os()) : BOOTING.with(now.os())));
            }
        }
        for (int n = 0; n < lines.size(); n++) {
            Draw.text(g, font, Texts.clip(font, lines.get(n), w - 12), x + 6, sy + 6 + n * 10,
                    n == 0 ? c.headerInk() : c.consoleInk());
        }
    }

    /** A place on the page that answers a click, and what it does. */
    private record Hit(int x, int y, int w, int h, Kind kind) {

        enum Kind {
            OVERVIEW,
            CONSOLE,
            POWER_ON,
            POWER_OFF,
            RESET
        }
    }

    /**
     * The controller's colours: the page's ground, the header and its two inks, the menu and its open row, the ink
     * and the dim ink, the red of a server off and the amber of one starting, the buttons' blue, and the console's
     * black, its words and its edge.
     */
    private record Colours(int ground, int header, int headerInk, int headerDim, int nav, int navOpen, int ink,
                           int dim, int red, int amber, int blue, int screen, int consoleInk, int consoleEdge) {
    }
}
