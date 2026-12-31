/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os.web;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.os.OffscreenDesktop;
import dev.jstech.computers.gui.layout.BrowserLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.network.RemotePayload;
import dev.jstech.computers.remote.ControllerReadings;
import dev.jstech.computers.remote.ServerControllers;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.CountText;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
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
    private Page shown = Page.OVERVIEW;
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
    static final TextKey ON_SETUP = TextKey.of("jsc.controller.on_setup", "On: a setup is open on its screen");
    static final TextKey STARTING = TextKey.of("jsc.controller.starting", "Starting: the power-on self-test");
    static final TextKey STARTING_SYSTEM = TextKey.of("jsc.controller.starting_system", "Starting: %s");
    static final TextKey AT_MENU = TextKey.of("jsc.controller.at_menu",
            "Starting: its boot manager waits for a choice");
    static final TextKey CLOSING = TextKey.of("jsc.controller.closing", "Closing down: %s");
    static final TextKey OFF = TextKey.of("jsc.controller.off", "Off: its processors are idle, its controller is not");
    static final TextKey POWER_ON_LINE = TextKey.of("jsc.controller.power_on_line", "On, from the rack's power");
    static final TextKey STANDBY = TextKey.of("jsc.controller.standby", "6 W standby, from the rack's power");
    static final TextKey PARTS = TextKey.of("jsc.controller.hardware_line", "%s, %s MB, %s");
    static final TextKey NO_PROCESSOR = TextKey.of("jsc.controller.no_processor", "no processor");
    private static final CountText DISKS = new CountText(TextKey.of("jsc.controller.one_disk", "%s disk"),
            TextKey.of("jsc.controller.some_disks", "%s disks"));
    static final TextKey HEALTH_GOOD = TextKey.of("jsc.controller.health_good", "good, %s °C in its cabinet");
    static final TextKey HEALTH_HOT = TextKey.of("jsc.controller.health_hot",
            "too hot: its clock is cut to %s%% at %s °C");
    /* The Power page's facts. */
    static final TextKey SWITCH = TextKey.of("jsc.controller.switch", "Switch");
    static final TextKey SWITCH_ON = TextKey.of("jsc.controller.switch_on", "on");
    static final TextKey SWITCH_OFF = TextKey.of("jsc.controller.switch_off", "off");
    static final TextKey DRAWS = TextKey.of("jsc.controller.draws", "Draws now");
    static final TextKey WATTS = TextKey.of("jsc.controller.watts", "%s W");
    static final TextKey IN_AN_HOUR = TextKey.of("jsc.controller.in_an_hour", "In an hour");
    static final TextKey WATT_HOURS = TextKey.of("jsc.controller.watt_hours", "%s kWh at this rate");
    /* The Sensors page's. */
    static final TextKey TEMPERATURE = TextKey.of("jsc.controller.temperature", "Cabinet");
    static final TextKey DEGREES = TextKey.of("jsc.controller.degrees", "%s °C");
    static final TextKey ROOM = TextKey.of("jsc.controller.room", "Room");
    static final TextKey HEAT = TextKey.of("jsc.controller.heat", "Heat");
    static final TextKey HEAT_OF = TextKey.of("jsc.controller.heat_of", "%s W made, %s W taken away");
    static final TextKey CLOCK = TextKey.of("jsc.controller.clock", "Clock");
    static final TextKey CLOCK_SHARE = TextKey.of("jsc.controller.clock_share", "%s%% of %s MHz");
    /* The Logs page's and the Firmware page's. */
    static final TextKey NO_LOGS = TextKey.of("jsc.controller.no_logs",
            "Nothing of this server is in the network's event log.");
    static final TextKey VERSION = TextKey.of("jsc.controller.version", "Version");
    static final TextKey STARTS_FROM = TextKey.of("jsc.controller.starts_from", "Starts from");
    static final TextKey NOTHING_TO_START = TextKey.of("jsc.controller.nothing_to_start", "no disk with a system");
    static final TextKey INTERFACE = TextKey.of("jsc.controller.interface", "Controller");
    static final TextKey SETUP_NOTE = TextKey.of("jsc.controller.setup_note",
            "Its setup opens with F2 at its own screen, in the seconds after Power on.");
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
    static final TextKey POST_CPU = TextKey.of("jsc.controller.post_processor", "Processor: %s, %s MHz");
    static final TextKey POST_RAM = TextKey.of("jsc.controller.post_ram", "Memory: %s MB, OK");
    static final TextKey POST_DISKS = TextKey.of("jsc.controller.post_disks", "Disks: %s, OK");
    static final TextKey POST_NET = TextKey.of("jsc.controller.post_net", "Network: MGMT 1G");
    static final TextKey POST_KEYS = TextKey.of("jsc.controller.post_keys", "F2 Setup   F11 Boot Menu   F12 PXE");
    static final TextKey BOOTING = TextKey.of("jsc.controller.booting", "Booting %s ...");
    static final TextKey RUNNING = TextKey.of("jsc.controller.running", "%s is running on the server's screen.");
    static final TextKey SHUTTING_DOWN = TextKey.of("jsc.controller.shutting_down", "%s is closing down.");
    static final TextKey MENU_WAITS = TextKey.of("jsc.controller.menu_waits",
            "The boot manager waits for a choice on the server's screen.");
    static final TextKey IN_SETUP = TextKey.of("jsc.controller.in_setup", "A setup is open on the server's screen.");
    static final TextKey NO_BOOT_DEVICE = TextKey.of("jsc.controller.no_boot_device", "No boot device found.");
    static final TextKey NO_SIGNAL = TextKey.of("jsc.controller.no_signal", "No signal: the server is off.");

    /* The pages of the browsers open now, each told how its server stands. */
    private static final Set<ControllerPage> OPEN = Collections.newSetFromMap(new WeakHashMap<>());
    private static final long ASK_MS = 2000L;
    /* The console of a server starting or closing down is asked for sooner, or it would skip most of its steps. */
    private static final long WATCH_MS = 500L;
    private static final int CONSOLE_LINE = 10;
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
        // On a monitor's face in the world it asks nothing: a controller answers only the player at the browser.
        if (System.currentTimeMillis() >= nextAsk && !OffscreenDesktop.drawingFace()) {
            nextAsk = System.currentTimeMillis() + (consoleShown() && changing(state) ? WATCH_MS : ASK_MS);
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
        int ny = y + HEADER_H + 6;
        for (final Page one : Page.values()) {
            if (one == shown) {
                g.fill(x, ny - 3, x + NAV_W, ny + NAV_ROW - 4, c.navOpen());
            }
            Draw.text(g, font, GameText.resolve(one.title), x + 9, ny, c.ink());
            hits.add(new Hit(x, ny - 3, NAV_W, NAV_ROW, () -> shown = one));
            ny += NAV_ROW;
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
        if (consoleShown()) {
            drawConsole(g, font, c, now, tx, y + HEADER_H + 10, room, page.height() - HEADER_H - 20);
            return;
        }
        Draw.textScaled(g, font, Texts.clip(font, shown == Page.OVERVIEW
                ? GameText.resolve(HEADING.with(now.server(), now.hostname())) : GameText.resolve(shown.title),
                (int) (room / BIG)), tx, y + HEADER_H + 9, c.ink(), BIG);
        final int top = y + HEADER_H + 29;
        final int bottom = y + page.height() - 6;
        switch (shown) {
            case LOGS -> logs(g, font, c, now.readings(), tx, top, room, bottom);
            case FIRMWARE -> note(g, font, c, SETUP_NOTE, tx, facts(g, font, c, firmware(now), tx, top, room) + 8,
                    room);
            case SENSORS -> facts(g, font, c, sensors(now), tx, top, room);
            case POWER -> buttons(g, font, c, tx, facts(g, font, c, power(now), tx, top, room) + 8);
            default -> note(g, font, c, NOTE, tx,
                    buttons(g, font, c, tx, facts(g, font, c, overview(now, c), tx, top, room) + 8) + 10, room);
        }
    }

    /** A click on the page at a point of the screen: its button or its menu; whether the page took it. */
    boolean click(final double mouseX, final double mouseY) {
        for (final Hit hit : hits) {
            if (mouseX >= hit.x() && mouseX < hit.x() + hit.w() && mouseY >= hit.y() && mouseY < hit.y() + hit.h()) {
                hit.does().run();
                return true;
            }
        }
        return false;
    }

    /** Whether the Virtual Console is shown, for the client tests. */
    public boolean consoleShown() {
        return shown == Page.CONSOLE;
    }

    private void act(final ServerControllers.Action action) {
        PacketDistributor.sendToServer(new RemotePayload.ControllerAct(host, name, action.id()));
        nextAsk = System.currentTimeMillis() + WATCH_MS;
        if (action != ServerControllers.Action.POWER_OFF) {
            shown = Page.CONSOLE;
        }
    }

    private static List<Fact> overview(final RemotePayload.ControllerState now, final Colours c) {
        final boolean dark = now.screen() == ServerControllers.Screen.DARK;
        final ControllerReadings read = now.readings();
        return List.of(new Fact(SYSTEM, systemLine(now), dark ? c.red() : changing(now) ? c.amber() : 0),
                new Fact(POWER, dark ? STANDBY.text() : POWER_ON_LINE.text(), 0),
                new Fact(HARDWARE, PARTS.with(read.processor().isEmpty() ? NO_PROCESSOR : read.processor(),
                        now.ramMb(), DISKS.of(now.disks())), 0),
                new Fact(HEALTH, read.clock() < 100 ? HEALTH_HOT.with(read.clock(), read.celsius())
                        : HEALTH_GOOD.with(read.celsius()), read.clock() < 100 ? c.red() : 0));
    }

    private static List<Fact> power(final RemotePayload.ControllerState now) {
        final int watts = now.readings().watts();
        return List.of(new Fact(SWITCH, (now.powered() ? SWITCH_ON : SWITCH_OFF).text(), 0),
                new Fact(DRAWS, WATTS.with(watts), 0),
                new Fact(IN_AN_HOUR, WATT_HOURS.with(String.format(Locale.ROOT, "%.2f", watts / 1000.0)), 0));
    }

    private static List<Fact> sensors(final RemotePayload.ControllerState now) {
        final ControllerReadings read = now.readings();
        return List.of(new Fact(TEMPERATURE, DEGREES.with(read.celsius()), 0),
                new Fact(ROOM, DEGREES.with(read.ambient()), 0),
                new Fact(HEAT, HEAT_OF.with(read.heat(), read.budget()), 0),
                new Fact(CLOCK, CLOCK_SHARE.with(read.clock(), now.cpuMhz()), 0));
    }

    private static List<Fact> firmware(final RemotePayload.ControllerState now) {
        final Text boots = now.readings().bootDisk();
        return List.of(new Fact(VERSION, BIOS.text(), 0),
                new Fact(STARTS_FROM, boots.isEmpty() ? NOTHING_TO_START.text() : boots, 0),
                new Fact(INTERFACE, TITLE.text(), 0));
    }

    /* The facts of a page, one under the other; where the next thing starts. */
    private static int facts(final GuiGraphics g, final Font font, final Colours c, final List<Fact> facts,
                             final int x, final int y, final int room) {
        int fy = y;
        for (final Fact fact : facts) {
            Draw.text(g, font, GameText.resolve(fact.name()), x, fy, c.dim());
            Draw.text(g, font, Texts.clip(font, GameText.resolve(fact.value()), room - KEY_W), x + KEY_W, fy,
                    fact.ink() == 0 ? c.ink() : fact.ink());
            fy += ROW;
        }
        return fy;
    }

    /* The buttons that act on the server; where the next thing starts. */
    private int buttons(final GuiGraphics g, final Font font, final Colours c, final int x, final int y) {
        final Map<TextKey, Runnable> does = new LinkedHashMap<>();
        does.put(POWER_ON, () -> act(ServerControllers.Action.POWER_ON));
        does.put(POWER_OFF, () -> act(ServerControllers.Action.POWER_OFF));
        does.put(RESET, () -> act(ServerControllers.Action.RESET));
        does.put(CONSOLE, () -> shown = Page.CONSOLE);
        int bx = x;
        for (final Map.Entry<TextKey, Runnable> button : does.entrySet()) {
            final String label = GameText.resolve(button.getKey());
            final int bw = font.width(label) + 16;
            final boolean primary = bx == x;
            g.fill(bx, y, bx + bw, y + BUTTON_H, primary ? c.blue() : c.headerInk());
            Draw.outline(g, bx, y, bw, BUTTON_H, c.blue());
            Draw.text(g, font, label, bx + 8, y + 4, primary ? c.headerInk() : c.blue());
            hits.add(new Hit(bx, y, bw, BUTTON_H, button.getValue()));
            bx += bw + 6;
        }
        return y + BUTTON_H;
    }

    private static void note(final GuiGraphics g, final Font font, final Colours c, final TextKey words, final int x,
                             final int y, final int room) {
        final List<FormattedCharSequence> note = font.split(GameText.component(words), room);
        for (int line = 0; line < note.size() && line < 3; line++) {
            Draw.text(g, font, note.get(line), x, y + line * 9, c.dim());
        }
    }

    /* What the network logged of the server, the newest first, each line broken where it is longer than the page. */
    private static void logs(final GuiGraphics g, final Font font, final Colours c, final ControllerReadings read,
                             final int x, final int y, final int room, final int bottom) {
        if (read.log().isEmpty()) {
            note(g, font, c, NO_LOGS, x, y, room);
            return;
        }
        int ly = y;
        for (final Text line : read.log()) {
            for (final FormattedCharSequence part : font.split(GameText.component(line), room)) {
                if (ly + 9 > bottom) {
                    return;
                }
                Draw.text(g, font, part, x, ly, c.ink());
                ly += 9;
            }
            ly += 3;
        }
    }

    /* Whether the server is on its way from one state to the next, so its console has something new to show soon. */
    private static boolean changing(@Nullable final RemotePayload.ControllerState now) {
        return now != null && switch (now.screen()) {
            case CLOSING, SELF_TEST, STARTING, BOOT_MENU -> true;
            case DARK, NO_SYSTEM, UP, SETUP -> false;
        };
    }

    /* How the server's system stands, for the overview. */
    private static Text systemLine(final RemotePayload.ControllerState now) {
        return switch (now.screen()) {
            case DARK -> OFF.text();
            case CLOSING -> CLOSING.with(now.os());
            case SELF_TEST -> STARTING.text();
            case NO_SYSTEM -> ON_BARE.text();
            case BOOT_MENU -> AT_MENU.text();
            case STARTING -> STARTING_SYSTEM.with(now.os());
            case UP -> ON.with(now.os());
            case SETUP -> ON_SETUP.text();
        };
    }

    /* The server's screen through the controller: its self-test, then its system booting or running. */
    private void drawConsole(final GuiGraphics g, final Font font, final Colours c,
                             final RemotePayload.ControllerState now, final int x, final int y, final int w,
                             final int h) {
        Draw.text(g, font, GameText.resolve(CONSOLE_TITLE.with(now.hostname())), x, y, c.ink());
        final int sy = y + 13;
        g.fill(x, sy, x + w, sy + h - 13, c.screen());
        Draw.outline(g, x - 1, sy - 1, w + 2, h - 11, c.consoleEdge());
        final List<String> lines = consoleLines(now);
        // What does not fit goes off the top, as on a console, so the newest step is always the one read.
        final int first = Math.max(0, lines.size() - Math.max(1, (h - 23) / CONSOLE_LINE));
        for (int n = first; n < lines.size(); n++) {
            Draw.text(g, font, Texts.clip(font, lines.get(n), w - 12), x + 6, sy + 6 + (n - first) * CONSOLE_LINE,
                    n == 0 ? c.headerInk() : c.consoleInk());
        }
    }

    /* What the server's own screen says now: only what the phase it is in shows, never what is still to come. */
    private static List<String> consoleLines(final RemotePayload.ControllerState now) {
        final List<String> lines = new ArrayList<>();
        switch (now.screen()) {
            case DARK -> lines.add(GameText.resolve(NO_SIGNAL));
            case CLOSING -> lines.add(GameText.resolve(SHUTTING_DOWN.with(now.os())));
            case SELF_TEST -> selfTest(lines, now);
            case NO_SYSTEM -> {
                selfTest(lines, now);
                lines.add("");
                lines.add(GameText.resolve(NO_BOOT_DEVICE));
            }
            case BOOT_MENU -> lines.add(GameText.resolve(MENU_WAITS));
            case STARTING -> {
                lines.add(GameText.resolve(BOOTING.with(now.os())));
                lines.add("");
                for (final Text step : now.started()) {
                    lines.add(GameText.resolve(step));
                }
            }
            case UP -> lines.add(GameText.resolve(RUNNING.with(now.os())));
            case SETUP -> lines.add(GameText.resolve(IN_SETUP));
        }
        return lines;
    }

    /* The firmware's self-test, as it lists the server's parts. */
    private static void selfTest(final List<String> lines, final RemotePayload.ControllerState now) {
        lines.add(GameText.resolve(BIOS));
        lines.add("");
        lines.add(GameText.resolve(POST_CPU.with(now.readings().processor(), now.cpuMhz())));
        lines.add(GameText.resolve(POST_RAM.with(now.ramMb())));
        lines.add(GameText.resolve(POST_DISKS.with(now.disks())));
        lines.add(GameText.resolve(POST_NET));
        lines.add("");
        lines.add(GameText.resolve(POST_KEYS));
    }

    /** A place on the page that answers a click, and what it does. */
    private record Hit(int x, int y, int w, int h, Runnable does) {
    }

    /** A line of a page: what it is of, what it says, and its colour, 0 for the page's ink. */
    private record Fact(TextKey name, Text value, int ink) {
    }

    /** The pages of the controller, in the order its menu lists them. */
    private enum Page {
        OVERVIEW(ControllerPage.OVERVIEW),
        CONSOLE(ControllerPage.CONSOLE),
        POWER(ControllerPage.POWER),
        SENSORS(ControllerPage.SENSORS),
        LOGS(ControllerPage.LOGS),
        FIRMWARE(ControllerPage.FIRMWARE);

        private final TextKey title;

        Page(final TextKey title) {
            this.title = title;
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
