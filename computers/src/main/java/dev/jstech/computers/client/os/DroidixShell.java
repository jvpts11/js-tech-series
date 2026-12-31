/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.DroidixStyle;
import dev.jstech.computers.operation.payload.SettingsSnapshotPayload;
import dev.jstech.computers.power.UpsReading;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * Droidix's shell on the PC, of the Exa (computers/docs/design/operating-systems.md): the status along the top, the
 * hour and the day at the left and the machine's own at the right; the bar of tasks, a solid one at the foot with the
 * apps' button first, then the search, the pinned and the open apps, then every window at once; and what each opens
 * over the desk, one at a time.
 */
@PaletteHolder
final class DroidixShell {

    private final DesktopState desktop;
    private final DroidixDesk desk;
    private final DroidixDrawer drawer;
    private final DroidixDesks desks;
    private final DroidixNotices notices;
    private final DroidixQuick quick;
    private final DroidixWindowMenu windowMenu;
    private final List<DroidixPen.Hit> hits = new ArrayList<>();
    private Open open = Open.NOTHING;
    private double pressedX;
    private double pressedY;
    /** Whether the skin was made for the dark, to be made again as the sun goes down or comes up. */
    private boolean wasDark;

    /** How tall the status along the top is, and the band the bar of tasks stands in at the foot. */
    static final int BAR = 15;
    static final int BAND = 34;

    /** The warmth of the Night Light over the whole screen, {@code jsc:desktop/droidix_night_light}. */
    private static final Palette<Warmth> WARMTH = Palettes.declare(JsComputers.MODID, "desktop/droidix_night_light",
            new Warmth(0x26FF9A3A));
    private static final int SHELF_H = 26;
    private static final int SHELF_Y = 32;
    private static final int STEP = 24;
    private static final int MOST_ON_SHELF = 14;
    /* The bar's own parts: the apps' button, the search, the room before the apps and the windows' button. */
    private static final int APPS_W = 22;
    private static final int SEARCH_W = 74;
    private static final int GAP = 8;
    private static final int WINDOWS_W = 26;
    /* How many letters of a day's name the status has. */
    private static final int SHORT = 3;
    /* The apps pinned to the bar, in its order, when the PC has them. */
    private static final List<String> PINNED = List.of("jsc:chromo", "jsc:files", "jsc:messenger",
            "jsc:droidix_network", "jsc:droidix_store", "jsc:settings");

    DroidixShell(final DesktopState desktop) {
        this.desktop = desktop;
        this.desk = new DroidixDesk(desktop);
        this.drawer = new DroidixDrawer(desktop, this);
        this.desks = new DroidixDesks(desktop, this);
        this.notices = new DroidixNotices(desktop, this);
        this.quick = new DroidixQuick(desktop, this, this.notices);
        this.windowMenu = new DroidixWindowMenu(desktop, this);
    }

    /** The Night Light's warmth over everything, on whichever desktop has it on. */
    static void renderWarmth(final GuiGraphics g, final int sw, final int sh) {
        g.fill(0, 0, sw, sh, WARMTH.get().over());
    }

    /** Whether something of it is up over the desk, which takes the next press and the typing. */
    boolean open() {
        return this.open != Open.NOTHING;
    }

    /** Whether the drawer of apps is up. */
    boolean drawerOpen() {
        return this.open == Open.DRAWER;
    }

    /** Whether every window is spread over the desks, and none is drawn where it stands. */
    boolean spread() {
        return this.open == Open.DESKS;
    }

    /** Whatever is up put away. */
    void close() {
        this.open = Open.NOTHING;
    }

    /** Opens the drawer of apps, or closes it when it is open. */
    void toggleDrawer() {
        this.toggle(Open.DRAWER);
    }

    /** What stands on the desk under the windows. */
    DroidixDesk desk() {
        return this.desk;
    }

    /** What the Store serves this PC. */
    DroidixStore store() {
        return DroidixStore.at(this.desktop.hostPos());
    }

    double pressedX() {
        return this.pressedX;
    }

    double pressedY() {
        return this.pressedY;
    }

    /** Where what goes by {@code id} was drawn last, its middle, or null while it is not on the glass. */
    @Nullable
    int[] point(final String id) {
        return DroidixPen.point(this.hits, id);
    }

    /** The machine said how its settings are. */
    void accept(final SettingsSnapshotPayload payload) {
        this.quick.accept(payload);
    }

    /** The desktop is about to be drawn: its light is this one's, and its skin follows the sun where it is asked to. */
    void begin() {
        final boolean dark = this.desktop.prefs().droidixDark();
        if (dark != this.wasDark) {
            this.wasDark = dark;
            this.desktop.prefs().rebuildSkin();
        }
        DroidixInk.begin(this.desktop);
    }

    /** The apps the PC has, as the drawer lists them. */
    List<Launcher> apps() {
        return this.desktop.catalogue().all().stream().filter(one -> one.programId() != null).toList();
    }

    /** Opens the window's own menu. */
    void openMenu(final DesktopWindow window) {
        this.windowMenu.open(window);
        this.open = Open.WINDOW;
    }

    /** The status along the top and the bar of tasks at the foot. */
    void render(final GuiGraphics g, final int sw, final int sh, final int mouseX, final int mouseY) {
        this.hits.clear();
        final DroidixPen pen = new DroidixPen(g, this.desktop.textFont(), this.hits, mouseX, mouseY);
        if (this.open == Open.NOTHING) {
            this.status(pen, sw);
        }
        if (this.shelfShown(sh, mouseY)) {
            this.shelf(pen, sw, sh);
        }
    }

    /** What is up over the desk and its windows, the status and the bar over it again. */
    void renderOpen(final GuiGraphics g, final int sw, final int sh, final int mouseX, final int mouseY) {
        this.hits.clear();
        final DroidixPen pen = new DroidixPen(g, this.desktop.textFont(), this.hits, mouseX, mouseY);
        // Whatever is pressed past what is up puts it away.
        pen.hit("away", 0, 0, sw, sh, this::close);
        switch (this.open) {
            case DRAWER -> this.drawer.render(pen, sw, sh);
            case DESKS -> this.desks.render(pen, sw, sh);
            case QUICK -> this.quick.render(pen, sw, sh);
            case WINDOW -> this.windowMenu.render(pen);
            case NOTHING -> { }
        }
        this.status(pen, sw);
        this.shelf(pen, sw, sh);
    }

    /** A press on the status, the bar or what is up; answers whether it was the shell's. */
    boolean click(final double mx, final double my) {
        this.pressedX = mx;
        this.pressedY = my;
        for (int i = this.hits.size() - 1; i >= 0; i--) {
            final DroidixPen.Hit hit = this.hits.get(i);
            if (hit.holds(mx, my)) {
                hit.pressed().run();
                return true;
            }
        }
        return my < BAR;
    }

    /** The pointer moved with something of the shell's in hand; answers whether it was. */
    boolean dragged(final double mx, final double my) {
        return this.quick.dragged(mx) || this.desks.dragged(mx, my) || this.desk.dragged(mx, my);
    }

    void released() {
        this.quick.released();
        this.desks.released();
        this.desk.released();
    }

    boolean scrolled(final double by) {
        if (this.open != Open.DRAWER || by == 0) {
            return false;
        }
        this.drawer.scrolled(by > 0 ? -1 : 1);
        return true;
    }

    boolean typed(final char letter) {
        if (this.open == Open.DRAWER) {
            this.drawer.typed(letter);
            return true;
        }
        return this.open == Open.QUICK && this.notices.typed(letter);
    }

    /** A key while something of it is up: Escape puts it away, and the rest goes to what is typed into. */
    boolean key(final int key, final int modifiers) {
        if (this.open == Open.NOTHING) {
            return false;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            this.close();
            return true;
        }
        if (this.open == Open.DRAWER) {
            this.drawer.key(key, modifiers);
            return true;
        }
        return this.open == Open.QUICK && this.notices.key(key, modifiers);
    }

    /** Opens the app, or brings its window forward; whatever was up goes. */
    void run(final Launcher app) {
        this.close();
        final DesktopWindow window = this.windowOf(app);
        if (window != null) {
            this.desktop.wm().focus(window);
        } else {
            this.desktop.opener().run(app);
        }
    }

    /** The window the app has up, or null. */
    @Nullable
    DesktopWindow windowOf(final Launcher app) {
        for (final DesktopWindow window : this.desktop.wm().all()) {
            if (!window.dialog() && window.appKey().equals(app.key())) {
                return window;
            }
        }
        return null;
    }

    private void toggle(final Open which) {
        this.open = this.open == which ? Open.NOTHING : which;
        switch (this.open) {
            case DRAWER -> this.drawer.reset();
            case QUICK -> {
                this.quick.opened();
                this.notices.opened();
            }
            case DESKS, WINDOW, NOTHING -> { }
        }
    }

    /* The hour and the day at the left; the network, the sound and the notices at the right. */
    private void status(final DroidixPen pen, final int sw) {
        final DroidixInk.Colours c = pen.colours();
        final int ink = c.bar();
        final Minecraft game = Minecraft.getInstance();
        final String day = DroidixPen.say(DroidixDesk.weekday(game.level == null ? 0L : game.level.getDayTime()));
        final float clock = pen.text(this.desktop.prefs().clockText(), 8, 4, ink, DroidixPen.WORDS);
        final float said = pen.text(DroidixPen.say(DroidixTexts.WEEKDAY.with(day.substring(0, Math.min(SHORT,
                day.length())), this.desktop.prefs().dayOfWorld())), 11 + clock, 5, ink, DroidixPen.SMALL);
        pen.hit("status.notices", 0, 0, 19 + clock + said, BAR, () -> this.toggle(Open.QUICK));
        final boolean quiet = this.desktop.notices().quiet();
        pen.glyph(this.desktop.wifiSignal() >= 0 ? DroidixMarks.WIFI : DroidixMarks.NET, sw - 46, 5,
                this.desktop.onNetwork() ? ink : PagePen.mix(ink, c.line(), 0.5));
        pen.glyph(this.desktop.volume().muted() ? DroidixMarks.MUTED : DroidixMarks.SOUND, sw - 32, 4, ink);
        pen.glyph(quiet ? DroidixMarks.MOON : DroidixMarks.RING, sw - (quiet ? 17 : 16), 4, ink);
        if (this.desktop.notices().unread() > 0) {
            // Something has come that nobody has looked at yet.
            pen.rect(sw - 11, 3, 3, 3, c.bad());
        }
        int left = sw - 54;
        final UpsReading battery = this.desktop.ups();
        if (battery.present()) {
            // Only a machine with a battery has one on its bar.
            final String charge = battery.percent() + "%";
            final float wide = pen.wide(charge, DroidixPen.SMALL);
            pen.text(charge, left - wide, 5, battery.nearEnd() ? c.bad() : ink, DroidixPen.SMALL);
            left -= (int) wide + 6;
        }
        pen.hit("status.quick", left, 0, sw - left, BAR, () -> this.toggle(Open.QUICK));
    }

    private void shelf(final DroidixPen pen, final int sw, final int sh) {
        final DroidixInk.Colours c = pen.colours();
        final List<Launcher> apps = this.onShelf();
        final int bare = APPS_W + GAP + apps.size() * STEP + WINDOWS_W;
        // With more apps up than there is room for, the search goes first: the drawer has one of its own.
        final int search = bare + SEARCH_W > sw - GAP ? 0 : SEARCH_W;
        final int w = bare + search;
        final int x = (sw - w) / 2;
        final int y = sh - SHELF_Y;
        pen.rect(x + 1, y + 2, w, SHELF_H, c.shadow());
        pen.rect(x, y, w, SHELF_H, c.shelf());
        pen.hit("shelf", x, y, w, SHELF_H, () -> { });
        final boolean all = this.open == Open.DRAWER;
        ground(pen, x + 3, y + 4, all);
        pen.glyph(DroidixMarks.DRAWER, x + 8, y + 9, all ? c.onChosen() : c.ink());
        pen.hit("shelf.apps", x, y, APPS_W, SHELF_H, () -> this.toggle(Open.DRAWER));
        if (search > 0) {
            pen.rect(x + 25, y + 5, 68, 16, c.high());
            pen.hover(x + 25, y + 5, 68, 16);
            pen.glyph(DroidixMarks.FIND, x + 30, y + 10, c.dim());
            pen.text(pen.cut(DroidixPen.say(DroidixTexts.SEARCH_SHORT), 48, DroidixPen.SMALL), x + 41, y + 10, c.dim(),
                    DroidixPen.SMALL);
            pen.hit("shelf.search", x + 25, y, 68, SHELF_H, () -> this.toggle(Open.DRAWER));
        }
        final DesktopWindow front = this.desktop.wm().focused();
        int ax = x + APPS_W + search + GAP - 3;
        for (final Launcher app : apps) {
            final DesktopWindow window = this.windowOf(app);
            final boolean inHand = window != null && window == front;
            if (inHand) {
                pen.rect(ax, y + 2, 22, 22, c.chosen());
            } else {
                pen.hover(ax, y + 2, 22, 22);
            }
            pen.icon(app.programId(), ax + 2, y + 3, DroidixPen.SHELF_ICON);
            if (window != null) {
                pen.rect(ax + (inHand ? 6 : 9), y + 23, inHand ? 10 : 4, 2, c.accent());
            }
            pen.hit("shelf." + app.programId(), ax - 1, y, STEP, SHELF_H, () -> this.press(app));
            ax += STEP;
        }
        final boolean spread = this.open == Open.DESKS;
        ground(pen, ax + 3, y + 4, spread);
        pen.glyph(DroidixMarks.WINDOWS, ax + 8, y + 9, spread ? c.onChosen() : c.ink());
        pen.hit("shelf.desks", ax, y, WINDOWS_W, SHELF_H, () -> this.toggle(Open.DESKS));
    }

    /* The ground of one of the bar's two buttons: the tone of what is chosen while what it opens is up. */
    private static void ground(final DroidixPen pen, final int x, final int y, final boolean on) {
        if (on) {
            pen.rect(x, y, 18, 18, pen.colours().chosen());
        } else {
            pen.hover(x, y, 18, 18);
        }
    }

    /* An app of the bar pressed: opened, brought forward, or put away when it is in hand already. */
    private void press(final Launcher app) {
        final DesktopWindow window = this.windowOf(app);
        if (!this.open() && window != null && window == this.desktop.wm().focused()) {
            window.setMinimized(true);
            return;
        }
        this.run(app);
    }

    /* The pinned apps the PC has, then any other with a window up. */
    private List<Launcher> onShelf() {
        final List<Launcher> out = new ArrayList<>();
        final List<Launcher> all = this.apps();
        for (final String pinned : PINNED) {
            all.stream().filter(one -> pinned.equals(String.valueOf(one.programId()))).findFirst().ifPresent(out::add);
        }
        for (final Launcher app : all) {
            if (!out.contains(app) && this.windowOf(app) != null && out.size() < MOST_ON_SHELF) {
                out.add(app);
            }
        }
        return out;
    }

    /* Whether the bar is on the glass: always, unless it is asked to go while a window stands over its place. */
    private boolean shelfShown(final int sh, final int mouseY) {
        final DroidixStyle style = this.desktop.prefs().droidixStyle();
        if (!style.barHides() || mouseY >= sh - 4) {
            return true;
        }
        for (final DesktopWindow window : this.desktop.wm().all()) {
            if (!this.desktop.wm().away(window) && window.y() + window.height() > sh - BAND) {
                return false;
            }
        }
        return true;
    }

    /** What of it is up over the desk. */
    private enum Open {
        NOTHING, DRAWER, DESKS, QUICK, WINDOW
    }

    /** The colour the Night Light lays over the screen. */
    private record Warmth(int over) {
    }
}
