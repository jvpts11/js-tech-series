/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.ChromoMark;
import dev.jstech.computers.client.ClientHosts;
import dev.jstech.computers.client.MonitorScreenTexts;
import dev.jstech.computers.client.TextWall;
import dev.jstech.computers.gui.ChromoAge;
import dev.jstech.computers.gui.layout.ChromoShellLayout;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.WindowKeys;
import dev.jstech.computers.power.UpsReading;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.TypedText;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * ChromoOS's desktop (computers/docs/design/operating-systems.md): a shelf along the foot with the launcher at its
 * left, the pinned and the open apps on it and the status at its right; the launcher, a search over the grid of apps,
 * a page of them at a time; and the quick settings that rise from the status.
 *
 * <p>It wears the face of the machine's age ({@link ChromoAge}), as the real one changed over the years: a dark, clear
 * shelf with its apps beside the launcher on the Standard, a pale one with them in its middle on the Advanced, and a
 * dark one on the Exa, with the hour large over the wallpaper. Everything it shows is the machine's own: the quick
 * settings hold what the computer really has, and the battery only stands there on one with a battery.
 */
@PaletteHolder
@TextHolder
final class ChromoShell {

    private final DesktopState desktop;
    /* Where each clickable thing was drawn last, with what clicking it does; the last drawn is on top. */
    private final List<Hit> hits = new ArrayList<>();
    private boolean launcherOpen;
    private boolean settingsOpen;
    private final TypedText search = new TypedText(MOST_SEARCH);
    /* The page of apps the launcher shows, counted from nought. */
    private int page;
    /* The slider held down, or null; where the two start across, and where the press that took it landed. */
    private @Nullable Slider sliding;
    private int sliderX;
    private double pressedX;

    /**
     * The shell's faces, {@code jsc:desktop/chromo_standard} and the two after it; the Exa's is also what the dark
     * theme wears on the others.
     */
    private static final Palette<Face> STANDARD = Palettes.declare(JsComputers.MODID, "desktop/chromo_standard",
            new Face(0xA0000000, 0xFFFFFFFF, 0x30FFFFFF, 0x50FFFFFF, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFF1F3F4, 0xFF5F6368,
                    0xFF3C4043, 0xFFD2E3FC, 0xFF174EA6, 0xFF1A73E8, 0xFFFFFFFF, 0xFFDADCE0, 0xFFEA4335));
    private static final Palette<Face> ADVANCED = Palettes.declare(JsComputers.MODID, "desktop/chromo_advanced",
            new Face(0xF0FFFFFF, 0xFF3C4043, 0xFFE8F0FE, 0xFFD2E3FC, 0xFF1A73E8, 0xFFFFFFFF, 0xFFF1F3F4, 0xFF5F6368,
                    0xFF3C4043, 0xFFD2E3FC, 0xFF174EA6, 0xFF1A73E8, 0xFFFFFFFF, 0xFFDADCE0, 0xFFEA4335));
    private static final Palette<Face> EXA = Palettes.declare(JsComputers.MODID, "desktop/chromo_exa",
            new Face(0xD80D1626, 0xFFFFFFFF, 0x24FFFFFF, 0x40FFFFFF, 0xFFFFFFFF, 0xF0111C30, 0xFF1C2A44, 0xFF9AA7B8,
                    0xFFDFE6F2, 0xFF1F3A5F, 0xFF8AB4F8, 0xFF8AB4F8, 0xFF0D1626, 0xFF2B3B58, 0xFFF28B82));

    private static final TextKey SEARCH = TextKey.of("jsc.desktop.chromo.search", "Search your apps");
    private static final TextKey NOTHING = TextKey.of("jsc.desktop.chromo.nothing", "No app of that name");
    private static final TextKey SHUT_DOWN = TextKey.of("jsc.desktop.chromo.shut_down", "Shut down");
    private static final TextKey SETTINGS = TextKey.of("jsc.desktop.chromo.settings", "Settings");
    private static final TextKey NETWORK = TextKey.of("jsc.desktop.chromo.network", "Network");
    private static final TextKey WIFI = TextKey.of("jsc.desktop.chromo.wifi", "Wi-Fi");
    private static final TextKey CONNECTED = TextKey.of("jsc.desktop.chromo.connected", "Connected");
    private static final TextKey NOT_CONNECTED = TextKey.of("jsc.desktop.chromo.not_connected", "Not connected");
    private static final TextKey QUIET = TextKey.of("jsc.desktop.chromo.quiet", "Do not disturb");
    private static final TextKey ON = TextKey.of("jsc.desktop.chromo.on", "On");
    private static final TextKey OFF = TextKey.of("jsc.desktop.chromo.off", "Off");
    private static final TextKey VOLUME = TextKey.of("jsc.desktop.chromo.volume", "Volume");
    private static final TextKey MUTED = TextKey.of("jsc.desktop.chromo.muted", "Muted");
    private static final TextKey BRIGHTNESS = TextKey.of("jsc.desktop.chromo.brightness", "Brightness");
    private static final TextKey MEMORY = TextKey.of("jsc.desktop.chromo.memory", "Memory: %s of %s MB");
    private static final TextKey BATTERY = TextKey.of("jsc.desktop.chromo.battery", "Battery: %s%%");
    private static final TextKey BATTERY_LASTS = TextKey.of("jsc.desktop.chromo.battery_lasts",
            "Battery: %s%%, %s min left");

    /* The apps pinned to the shelf, in its order, when the machine has them. */
    private static final List<String> PINNED = List.of("jsc:chromo", "jsc:files", "jsc:messenger", "jsc:settings",
            "jsc:command_prompt");
    private static final ResourceLocation SETTINGS_APP = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "settings");
    /* The icons this shell draws its apps with, whatever look the windows are in. */
    private static final String ICONS = "chromo_os";
    /* The house's name over the Standard's search, which no language translates. */
    private static final String HOUSE = "Doodle";
    private static final float HOUSE_SCALE = 1.33F;
    private static final String[] GRID = {"##.##.##", "##.##.##", "........", "##.##.##", "##.##.##", "........",
        "##.##.##", "##.##.##"};
    private static final String[] RING = {"...#####...", "..#.....#..", ".#.......#.", "#.........#", "#...###...#",
        "#...###...#", "#...###...#", "#.........#", ".#.......#.", "..#.....#..", "...#####..."};
    private static final String[] WAVES = {".#####.", "#.....#", "..###..", ".#...#.", "...#..."};
    private static final String[] WIRE = {".#####.", ".#...#.", ".#####.", "...#...", "#######"};
    private static final int MOST_SEARCH = 40;
    /* A slider moves by this many hundredths, so dragging one tells the machine a few values and not every pixel. */
    private static final int SLIDER_STEP = 5;
    private static final int FULL = 100;
    /* The least the screen is dimmed to from here, which the panel can still be read at. */
    private static final int LEAST_BRIGHTNESS = 10;

    ChromoShell(final DesktopState desktop) {
        this.desktop = desktop;
    }

    /** Whether the launcher or the quick settings are up, which take the next click and, the launcher, the typing. */
    boolean open() {
        return this.launcherOpen || this.settingsOpen;
    }

    boolean launcherOpen() {
        return this.launcherOpen;
    }

    /** The launcher and the quick settings put away. */
    void close() {
        this.launcherOpen = false;
        this.settingsOpen = false;
        this.search.clear();
        this.page = 0;
        this.sliding = null;
    }

    /** What stands on the wallpaper under every window: on the Exa, the hour large and the day of the world. */
    void renderDesk(final GuiGraphics g, final int sw) {
        if (this.age() != ChromoAge.EXA) {
            return;
        }
        final Font font = this.desktop.textFont();
        final Face c = EXA.get();
        final String clock = this.desktop.prefs().clockText();
        final int wide = Math.round(font.width(clock) * ChromoShellLayout.HOUR_SCALE);
        Draw.textScaled(g, font, clock, (sw - wide) / 2, ChromoShellLayout.HOUR_Y, c.ink(),
                ChromoShellLayout.HOUR_SCALE);
        Draw.textCentered(g, font, GameText.resolve(MonitorScreenTexts.DAY_OF_WORLD.with(
                this.desktop.prefs().dayOfWorld())), sw / 2, ChromoShellLayout.DAY_Y, c.text());
    }

    /** The shelf along the foot of the screen. */
    void render(final GuiGraphics g, final int sw, final int sh, final int lmx, final int lmy) {
        this.hits.clear();
        final Face c = this.face();
        final boolean standard = this.age() == ChromoAge.STANDARD;
        final int top = sh - DesktopScreen.TASKBAR_H;
        g.fill(0, top, sw, sh, c.shelf());
        final int first = ChromoShellLayout.SHELF_FIRST;
        final boolean lit = this.launcherOpen || lmy >= top && lmx < first;
        if (standard || lit) {
            final int box = ChromoShellLayout.APP;
            g.fill(4, top + 4, 4 + box, top + 4 + box, lit ? c.litOver() : c.lit());
        }
        final String[] mark = standard ? GRID : RING;
        pattern(g, mark, 4 + (ChromoShellLayout.APP - mark[0].length()) / 2,
                top + 4 + (ChromoShellLayout.APP - mark.length + 1) / 2, c.ink());
        this.hits.add(new Hit(0, top, first, DesktopScreen.TASKBAR_H, this::toggleLauncher));
        final int until = this.status(g, c, sw, top, lmx, lmy);
        // With more apps open than the shelf has room for, the last ones are still in the launcher.
        final int step = ChromoShellLayout.SHELF_STEP;
        final List<Launcher> all = this.shelf();
        final List<Launcher> shelf = all.subList(0, Math.min(all.size(), Math.max(0, (until - first - 4) / step)));
        final int middle = (sw - shelf.size() * step) / 2;
        int x = standard ? first : Math.max(first, Math.min(middle, until - 4 - shelf.size() * step));
        final DesktopWindow front = this.desktop.wm().focused();
        for (final Launcher launcher : shelf) {
            this.icon(g, launcher, x, top + 4);
            final DesktopWindow window = this.windowOf(launcher);
            if (window != null) {
                // The Standard underlines the whole of what is in front; the later two mark it with a dash.
                final int wide = standard ? window == front ? ChromoShellLayout.APP : 6 : window == front ? 8 : 3;
                final int at = x + (ChromoShellLayout.APP - wide) / 2;
                g.fill(at, sh - (standard ? 2 : 1), at + wide, sh, c.mark());
            }
            this.hits.add(new Hit(x - 3, top, step, DesktopScreen.TASKBAR_H, () -> this.press(launcher)));
            x += step;
        }
    }

    /** The launcher and the quick settings over the desk, when they are up. */
    void renderOpen(final GuiGraphics g, final int sw, final int sh, final int lmx, final int lmy) {
        if (this.launcherOpen) {
            this.launcher(g, sh, lmx, lmy);
        }
        if (this.settingsOpen) {
            this.settings(g, sw, sh, lmx, lmy);
        }
    }

    /** The wheel turned while the launcher is up: another page of its apps. */
    boolean scrolled(final double dy) {
        if (!this.launcherOpen || dy == 0) {
            return false;
        }
        this.turn(dy > 0 ? -1 : 1);
        return true;
    }

    /** The pointer moved with a slider held; answers whether one was. */
    boolean dragged(final double mx) {
        if (this.sliding == null) {
            return false;
        }
        this.slideTo(mx);
        return true;
    }

    /** The button let go, and the slider with it. */
    void released() {
        this.sliding = null;
    }

    /** A click on the shelf, the launcher or the quick settings; anywhere else while one is up puts it away. */
    boolean click(final double mx, final double my, final int sh) {
        this.pressedX = mx;
        for (int i = this.hits.size() - 1; i >= 0; i--) {
            final Hit hit = this.hits.get(i);
            if (hit.holds(mx, my)) {
                hit.action().run();
                return true;
            }
        }
        if (this.open()) {
            this.close();
            return true;
        }
        return my >= sh - DesktopScreen.TASKBAR_H;
    }

    /** A letter typed into the launcher's search, while it is up. */
    boolean typed(final char letter) {
        if (!this.launcherOpen) {
            return false;
        }
        if (this.search.type(letter)) {
            this.page = 0;
        }
        return true;
    }

    /**
     * A key while something of it is up: Enter opens the first app found, Escape closes, the arrows turn the pages
     * while nothing is typed, and the rest are the search's own.
     */
    boolean key(final int key, final int modifiers) {
        if (!this.open()) {
            return false;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            this.close();
            return true;
        }
        if (!this.launcherOpen) {
            return false;
        }
        final String was = this.search.text();
        final boolean turns = was.isEmpty() && (key == GLFW.GLFW_KEY_LEFT || key == GLFW.GLFW_KEY_RIGHT);
        if (!turns && this.search.press(key, modifiers)) {
            if (!was.equals(this.search.text())) {
                this.page = 0;
            }
            return true;
        }
        switch (key) {
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> {
                final List<Launcher> found = this.matching();
                if (!found.isEmpty()) {
                    this.run(found.getFirst());
                }
            }
            case GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_PAGE_UP -> this.turn(-1);
            case GLFW.GLFW_KEY_RIGHT, GLFW.GLFW_KEY_PAGE_DOWN -> this.turn(1);
            default -> { }
        }
        return true;
    }

    /** Opens the launcher, or closes it when it is open. */
    void toggleLauncher() {
        final boolean was = this.launcherOpen;
        this.close();
        this.launcherOpen = !was;
    }

    private void toggleSettings() {
        final boolean was = this.settingsOpen;
        this.close();
        this.settingsOpen = !was;
        if (this.settingsOpen) {
            // The volume may have been set from the terminal since it was last asked for.
            this.desktop.volume().requestState();
        }
    }

    /* Another page of the launcher's apps, as far as they go. */
    private void turn(final int by) {
        final int last = ChromoShellLayout.grid(this.age()).pages(this.matching().size()) - 1;
        this.page = Math.max(0, Math.min(last, this.page + by));
    }

    /*
     * The day, the network, the battery and the clock at the shelf's right, on a pill that opens the quick settings;
     * answers where the pill begins. The Standard's shows no day, as that one did not.
     */
    private int status(final GuiGraphics g, final Face c, final int sw, final int top, final int lmx, final int lmy) {
        final Font font = this.desktop.textFont();
        final String clock = this.desktop.prefs().clockText();
        final String day = this.age() == ChromoAge.STANDARD ? "" : String.valueOf(this.desktop.prefs().dayOfWorld());
        final UpsReading battery = this.desktop.ups();
        final int right = sw - 4;
        final int clockX = right - 6 - font.width(clock);
        final int batteryX = clockX - (battery.present() ? ChromoShellLayout.BATTERY_W + 5 : 0);
        final int netX = batteryX - WAVES[0].length() - 5;
        final int dayX = netX - (day.isEmpty() ? 0 : font.width(day) + 6);
        final int left = dayX - 6;
        final boolean over = lmx >= left && lmy >= top;
        g.fill(left, top + 4, right, top + 4 + ChromoShellLayout.APP, over || this.settingsOpen ? c.litOver()
                : c.lit());
        Draw.text(g, font, day, dayX, top + 8, c.ink());
        pattern(g, this.desktop.hasWifiCard() ? WAVES : WIRE, netX, top + 10, this.desktop.onNetwork() ? c.ink()
                : c.quiet());
        if (battery.present()) {
            BatteryGlyph.draw(g, batteryX, top + 9, ChromoShellLayout.BATTERY_W, 6, battery.percent(), c.ink(),
                    battery.nearEnd() ? c.low() : c.ink());
        }
        Draw.text(g, font, clock, clockX, top + 8, c.ink());
        this.hits.add(new Hit(left, top, sw - left, DesktopScreen.TASKBAR_H, this::toggleSettings));
        return left;
    }

    /*
     * The launcher: the house's mark over its search on the Standard and beside it on the others, the page of apps
     * the search has left, and a dash for each page there is.
     */
    private void launcher(final GuiGraphics g, final int sh, final int lmx, final int lmy) {
        final Face c = this.face();
        final Font font = this.desktop.textFont();
        final ChromoShellLayout.Grid grid = ChromoShellLayout.grid(this.age());
        final int x0 = grid.x();
        final int y0 = ChromoShellLayout.launcherY(grid, sh - DesktopScreen.TASKBAR_H);
        final int w = grid.w();
        g.fill(x0, y0, x0 + w, y0 + grid.h(), c.panel());
        Draw.outline(g, x0, y0, w, grid.h(), c.line());
        this.hits.add(new Hit(x0, y0, w, grid.h(), () -> { }));
        final int fieldY = y0 + grid.fieldY();
        g.fill(x0 + 8, fieldY, x0 + w - 8, fieldY + ChromoShellLayout.FIELD_H, c.field());
        int wordsX = x0 + 14;
        if (grid.house()) {
            Draw.outline(g, x0 + 8, fieldY, w - 16, ChromoShellLayout.FIELD_H, c.line());
            final int nameW = Math.round(font.width(HOUSE) * HOUSE_SCALE);
            final int at = x0 + (w - ChromoMark.CELLS - 4 - nameW) / 2;
            ChromoMark.draw(g, at, y0 + ChromoShellLayout.HOUSE_Y, ChromoMark.CELLS);
            Draw.textScaled(g, font, HOUSE, at + ChromoMark.CELLS + 4, y0 + ChromoShellLayout.HOUSE_Y + 2, c.quiet(),
                    HOUSE_SCALE);
        } else {
            ChromoMark.draw(g, x0 + 12, fieldY + 2, ChromoMark.CELLS);
            wordsX = x0 + 31;
        }
        final int room = x0 + w - 12 - wordsX;
        if (this.search.isEmpty()) {
            TextWall.draw(g, font, TextWall.clip(font, GameText.resolve(SEARCH), room), wordsX, fieldY + 6, c.quiet());
        } else {
            this.search.draw(g, font, wordsX, fieldY + 6, room, c.text(), TypedText.blinks());
        }
        final List<Launcher> apps = this.matching();
        if (apps.isEmpty()) {
            TextWall.centered(g, font, GameText.resolve(NOTHING), x0 + w / 2, y0 + grid.top() + 12, c.quiet());
            return;
        }
        final int pages = grid.pages(apps.size());
        this.page = Math.min(this.page, pages - 1);
        final int from = this.page * grid.perPage();
        for (int i = from; i < Math.min(apps.size(), from + grid.perPage()); i++) {
            final Launcher launcher = apps.get(i);
            final int cx = x0 + grid.left() + (i - from) % grid.columns() * grid.cellW();
            final int cy = y0 + grid.top() + (i - from) / grid.columns() * grid.cellH();
            final Hit cell = new Hit(cx, cy, grid.cellW(), grid.cellH() - 2, () -> this.run(launcher));
            if (cell.holds(lmx, lmy)) {
                g.fill(cx, cy, cx + cell.w(), cy + cell.h(), c.field());
            }
            this.icon(g, launcher, cx + (grid.cellW() - ChromoShellLayout.APP) / 2, cy + 4);
            TextWall.centered(g, font, TextWall.clip(font, launcher.label(), grid.cellW() - 2),
                    cx + grid.cellW() / 2, cy + ChromoShellLayout.APP + 9, c.text());
            this.hits.add(cell);
        }
        final int step = ChromoShellLayout.DOT_STEP;
        final int dots = x0 + (w - pages * step) / 2;
        for (int i = 0; pages > 1 && i < pages; i++) {
            final int turnTo = i;
            final int dy = y0 + grid.h() - 9;
            g.fill(dots + i * step + 2, dy, dots + i * step + 8, dy + 3, i == this.page ? c.accent() : c.line());
            this.hits.add(new Hit(dots + i * step, dy - 4, step, 11, () -> this.page = turnTo));
        }
    }

    /*
     * The quick settings: the network, which opens its own control; Do not disturb, which keeps notices from popping
     * up; the sound's and the screen's sliders; the memory, and the battery of a machine with one; Settings and the
     * way to shut down.
     */
    private void settings(final GuiGraphics g, final int sw, final int sh, final int lmx, final int lmy) {
        final Face c = this.face();
        final Font font = this.desktop.textFont();
        final UpsReading battery = this.desktop.ups();
        final int w = ChromoShellLayout.PANEL_W;
        final int h = ChromoShellLayout.panelH(battery.present());
        final int x = sw - w - 4;
        final int y = sh - DesktopScreen.TASKBAR_H - 4 - h;
        g.fill(x, y, x + w, y + h, c.panel());
        Draw.outline(g, x, y, w, h, c.line());
        this.hits.add(new Hit(x, y, w, h, () -> { }));
        final boolean on = this.desktop.onNetwork();
        final int second = x + ChromoShellLayout.QUICK_X + ChromoShellLayout.QUICK_W + 4;
        this.quick(g, c, x + ChromoShellLayout.QUICK_X, y + ChromoShellLayout.QUICK_Y, on,
                this.desktop.hasWifiCard() ? WIFI : NETWORK, on ? CONNECTED : NOT_CONNECTED, () -> {
                    this.close();
                    if (this.desktop.wifi().offered()) {
                        this.desktop.wifi().toggle(sw - w / 2);
                    } else {
                        this.desktop.opener().openSettingsPage(SettingsApp.PAGE_NETWORK);
                    }
                });
        final boolean quiet = this.desktop.notices().quiet();
        this.quick(g, c, second, y + ChromoShellLayout.QUICK_Y, quiet, QUIET, quiet ? ON : OFF,
                () -> this.desktop.notices().toggleQuiet());
        final VolumePopup sound = this.desktop.volume();
        this.sliderX = x + ChromoShellLayout.SLIDER_X;
        this.slider(g, c, y + ChromoShellLayout.VOLUME_Y, sound.muted() ? MUTED : VOLUME,
                sound.muted() ? 0 : sound.volume(), Slider.VOLUME);
        this.slider(g, c, y + ChromoShellLayout.BRIGHTNESS_Y, BRIGHTNESS, this.desktop.prefs().brightness(),
                Slider.BRIGHTNESS);
        final DesktopMemory memory = this.desktop.memory();
        final int room = w - 2 * ChromoShellLayout.SLIDER_X;
        // The memory the machine has, without the swap behind it that the desktop may promise its windows too.
        final int installed = ClientHosts.at(this.desktop.host()) instanceof IOsHost machine && machine.ramTotalMb() > 0
                ? Math.min(memory.totalMb(), machine.ramTotalMb()) : memory.totalMb();
        TextWall.draw(g, font, TextWall.clip(font, GameText.resolve(MEMORY.with(Math.min(memory.usedMb(), installed),
                installed)), room), this.sliderX, y + ChromoShellLayout.MEMORY_Y, c.text());
        if (battery.present()) {
            final String left = GameText.resolve(battery.onBattery() && battery.minutesLeft() > 0
                    ? BATTERY_LASTS.with(battery.percent(), battery.minutesLeft()) : BATTERY.with(battery.percent()));
            TextWall.draw(g, font, TextWall.clip(font, left, room), this.sliderX,
                    y + ChromoShellLayout.MEMORY_Y + TextWall.ROW + 2, battery.nearEnd() ? c.low() : c.text());
        }
        final int by = y + h - ChromoShellLayout.BUTTON_H - 6;
        final String open = GameText.resolve(SETTINGS);
        final int openW = Math.min(room / 2, Math.max(ChromoShellLayout.BUTTON_W, TextWall.width(font, open) + 12));
        g.fill(this.sliderX, by, this.sliderX + openW, by + ChromoShellLayout.BUTTON_H, c.accent());
        TextWall.centered(g, font, TextWall.clip(font, open, openW - 4), this.sliderX + openW / 2, by + 4,
                c.onAccent());
        this.hits.add(new Hit(this.sliderX, by, openW, ChromoShellLayout.BUTTON_H, () -> {
            this.close();
            this.desktop.opener().openOrFocus(WindowKeys.of(SETTINGS_APP));
        }));
        final String off = TextWall.clip(font, GameText.resolve(SHUT_DOWN), room - openW - 8);
        final int offW = TextWall.width(font, off) + 6;
        final Hit out = new Hit(x + w - ChromoShellLayout.SLIDER_X - offW, by, offW, ChromoShellLayout.BUTTON_H, () -> {
            this.close();
            this.desktop.power().open();
        });
        TextWall.draw(g, font, off, out.x() + 3, by + 4, out.holds(lmx, lmy) ? c.accentInk() : c.quiet());
        this.hits.add(out);
    }

    /* One of the quick settings: what it is over how it stands, lit while it is on. */
    private void quick(final GuiGraphics g, final Face c, final int x, final int y, final boolean on,
                       final TextKey name, final TextKey says, final Runnable action) {
        final Font font = this.desktop.textFont();
        final int w = ChromoShellLayout.QUICK_W;
        final int h = ChromoShellLayout.QUICK_H;
        g.fill(x, y, x + w, y + h, on ? c.chosen() : c.field());
        TextWall.draw(g, font, TextWall.clip(font, GameText.resolve(name), w - 7), x + 4, y + 5,
                on ? c.accentInk() : c.text());
        TextWall.draw(g, font, TextWall.clip(font, GameText.resolve(says), w - 7), x + 4, y + 15, c.quiet());
        this.hits.add(new Hit(x, y, w, h, action));
    }

    /* One slider, as full as its value, its name written on it in whichever ink the fill under it takes. */
    private void slider(final GuiGraphics g, final Face c, final int y, final TextKey name, final int value,
                        final Slider which) {
        final Font font = this.desktop.textFont();
        final int w = ChromoShellLayout.PANEL_W - 2 * ChromoShellLayout.SLIDER_X;
        final int h = ChromoShellLayout.SLIDER_H;
        final int filled = w * Math.max(0, Math.min(FULL, value)) / FULL;
        g.fill(this.sliderX, y, this.sliderX + w, y + h, c.field());
        g.fill(this.sliderX, y, this.sliderX + filled, y + h, c.accent());
        final String words = GameText.resolve(name);
        TextWall.draw(g, font, words, this.sliderX + 3, y + 2, filled >= TextWall.width(font, words) + 4
                ? c.onAccent() : c.text());
        this.hits.add(new Hit(this.sliderX - 2, y - 2, w + 4, h + 4, () -> {
            this.sliding = which;
            this.slideTo(this.pressedX);
        }));
    }

    /* The slider held taken to where the pointer is across it, a step at a time. */
    private void slideTo(final double mx) {
        final int w = ChromoShellLayout.PANEL_W - 2 * ChromoShellLayout.SLIDER_X;
        final int at = (int) Math.round((mx - this.sliderX) * FULL / w / SLIDER_STEP) * SLIDER_STEP;
        final int value = Math.max(0, Math.min(FULL, at));
        if (this.sliding == Slider.VOLUME) {
            final VolumePopup sound = this.desktop.volume();
            if (value != sound.volume() || sound.muted()) {
                sound.apply(value, false, sound.output());
            }
        } else if (this.sliding == Slider.BRIGHTNESS) {
            final int lit = Math.max(LEAST_BRIGHTNESS, value);
            if (lit != this.desktop.prefs().brightness()) {
                this.desktop.prefs().keepBrightness(lit);
            }
        }
    }

    /* An app of the shelf pressed: opened, brought to the front, or put away when it is in front already. */
    private void press(final Launcher launcher) {
        final DesktopWindow window = this.windowOf(launcher);
        if (!this.open() && window != null && window == this.desktop.wm().focused()) {
            window.setMinimized(true);
            return;
        }
        this.run(launcher);
    }

    /* An app opened, or its window brought to the front when it is open already; whatever was up goes. */
    private void run(final Launcher launcher) {
        this.close();
        final DesktopWindow window = this.windowOf(launcher);
        if (window != null) {
            this.desktop.wm().focus(window);
            return;
        }
        this.desktop.opener().run(launcher);
    }

    /* The window that app has up, or null when it has none. */
    private @Nullable DesktopWindow windowOf(final Launcher launcher) {
        for (final DesktopWindow window : this.desktop.wm().all()) {
            if (!window.dialog() && window.appKey().equals(launcher.key())) {
                return window;
            }
        }
        return null;
    }

    /* The apps on the shelf: the pinned ones the machine has, then any other with a window up. */
    private List<Launcher> shelf() {
        final List<Launcher> out = new ArrayList<>();
        for (final String pinned : PINNED) {
            final Launcher launcher = this.desktop.catalogue().find(l -> l.programId() != null
                    && l.programId().toString().equals(pinned));
            if (launcher != null) {
                out.add(launcher);
            }
        }
        for (final Launcher launcher : this.desktop.catalogue().all()) {
            if (!out.contains(launcher) && this.windowOf(launcher) != null) {
                out.add(launcher);
            }
        }
        return out;
    }

    /* The apps the launcher lists: every one the machine has, or those whose name holds what is typed. */
    private List<Launcher> matching() {
        final String wanted = this.search.text();
        final List<Launcher> out = new ArrayList<>();
        for (final Launcher launcher : this.desktop.catalogue().all()) {
            if (launcher.programId() != null && ProgramNames.holds(launcher, wanted)) {
                out.add(launcher);
            }
        }
        return out;
    }

    /* The age of the machine, which decides where everything of the shell stands. */
    private ChromoAge age() {
        return ChromoAge.of(this.desktop.prefs().era());
    }

    /* The colours it is all drawn in: the age's own, or the Exa's where the owner chose the dark theme. */
    private Face face() {
        return switch (this.age()) {
            case STANDARD -> this.desktop.prefs().darkMode() ? EXA.get() : STANDARD.get();
            case ADVANCED -> this.desktop.prefs().darkMode() ? EXA.get() : ADVANCED.get();
            case EXA -> EXA.get();
        };
    }

    /* An app's own picture, at the size it is drawn at. */
    private void icon(final GuiGraphics g, final Launcher launcher, final int x, final int y) {
        ProgramIcons.draw(g, x, y, ChromoShellLayout.APP, ChromoShellLayout.APP, launcher.programId(), ICONS);
    }

    private static void pattern(final GuiGraphics g, final String[] rows, final int x, final int y, final int ink) {
        for (int row = 0; row < rows.length; row++) {
            for (int col = 0; col < rows[row].length(); col++) {
                if (rows[row].charAt(col) == '#') {
                    g.fill(x + col, y + row, x + col + 1, y + row + 1, ink);
                }
            }
        }
    }

    /** What a slider of the quick settings sets. */
    private enum Slider {
        VOLUME, BRIGHTNESS
    }

    /** Something drawn that a click lands on, and what it does. */
    private record Hit(int x, int y, int w, int h, Runnable action) {

        private boolean holds(final double mx, final double my) {
            return mx >= this.x && mx < this.x + this.w && my >= this.y && my < this.y + this.h;
        }
    }

    /**
     * One age's face: the shelf, what is written on it, what is lit on it and lit under the pointer, and the line under
     * an open app; a panel over the desk, a field in it, the quiet text and the text, what is chosen and what is
     * written on it, the accent and what is written on that, a panel's edge, and what a battery near its end is shown
     * in.
     */
    private record Face(int shelf, int ink, int lit, int litOver, int mark, int panel, int field, int quiet, int text,
                        int chosen, int accentInk, int accent, int onAccent, int line, int low) {
    }
}
