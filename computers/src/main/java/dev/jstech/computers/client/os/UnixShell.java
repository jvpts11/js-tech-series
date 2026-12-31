/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.TaskbarGroups;
import dev.jstech.computers.operation.payload.MachinePowerPayload;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.WorkspaceSet;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * The shell of GNOME, KDE Plasma and Cinnamon from the Standard on (computers/docs/design/operating-systems.md): the
 * panel each keeps on the glass, the menu it opens, and the panes that come out of the panel's end. What each draws is
 * its {@link UnixFace}; this holds what they share, which is what is open, what can be pressed, and what pressing the
 * ways out of the session does.
 */
@PaletteHolder
final class UnixShell {

    private final DesktopState desktop;
    private final GnomeFace gnome;
    private final PlasmaFace plasma;
    private final CinnamonFace cinnamon;
    private final UnixPanes panes;
    private final List<ShellPen.Hit> barHits = new ArrayList<>();
    private final List<ShellPen.Hit> menuHits = new ArrayList<>();
    private final List<ShellPen.Hit> paneHits = new ArrayList<>();
    private Pane pane = Pane.NOTHING;
    /** Whether Plasma's launcher was asked to stay, whatever is pressed past it. */
    private boolean kept;
    private int button;
    private double pressedX;
    private double pressedY;
    /* Where the speaker, the network and the first of the panel's signs were drawn last. */
    private int soundX;
    private int networkX;
    private int trayX;

    static final ResourceLocation TRASH = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "trash");
    static final ResourceLocation SETTINGS = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "settings");

    /** What GNOME's own shell is drawn in over a light theme and a dark one alike, {@code jsc:desktop/unix_shell}. */
    private static final Palette<Colours> SHELL = Palettes.declare(JsComputers.MODID, "desktop/unix_shell",
            new Colours(0xFF303036, 0xFF404048, 0xFFF2F2F5, 0xFFA8A8B2, 0xFF6A6A74, 0xFFF2F2F5, 0x2AFFFFFF, 0x50FFFFFF,
                    0xFF1B1F2A, 0xFF3A4152, 0xFFB8C0D0, 0xFF2C3242, 0xC81A0716, 0x58000000));
    private static final Palette<Colours> SHELL_EXA = Palettes.declare(JsComputers.MODID, "desktop/unix_shell_exa",
            new Colours(0xDC1A1A26, 0x18FFFFFF, 0xFFF4F4FB, 0xFFA0A0B8, 0xFF3C3C58, 0xFFF4F4FB, 0x24FFFFFF,
                    0x40FFFFFF, 0xFF0A0A14, 0xFF1C1C2C, 0xFFA0A0B8, 0xDC1A1A26, 0xDC12121E, 0x58000000));

    UnixShell(final DesktopState desktop) {
        this.desktop = desktop;
        this.gnome = new GnomeFace(desktop, this);
        this.plasma = new PlasmaFace(desktop, this);
        this.cinnamon = new CinnamonFace(desktop, this);
        this.panes = new UnixPanes(desktop, this);
    }

    /** Whether the desktop is one of the three, on hardware they look like this on. */
    boolean active() {
        return this.desktop.prefs().skin().unixInk() != null;
    }

    /** The desktop is about to be drawn: its glass shows its own wallpaper, and its tone follows the sun. */
    void begin() {
        this.desktop.prefs().followTheSun();
        UnixPen.begin(this.desktop, this.desktop.prefs().unixPanel());
    }

    /** What the panel keeps from the windows along the top, down the left side and along the foot. */
    int top() {
        return this.face().top();
    }

    int left() {
        return this.face().left();
    }

    int band() {
        return this.face().band();
    }

    /** What stands on the wallpaper, under the windows. */
    void renderDesk(final GuiGraphics g, final int sw, final int sh, final int mouseX, final int mouseY) {
        this.face().desk(this.pen(g, null, mouseX, mouseY), sw, sh);
    }

    void renderBar(final GuiGraphics g, final int sw, final int sh, final int mouseX, final int mouseY) {
        this.barHits.clear();
        this.face().bar(this.pen(g, this.barHits, mouseX, mouseY), sw, sh);
    }

    void renderMenu(final GuiGraphics g) {
        final DesktopViewport view = this.desktop.view();
        this.menuHits.clear();
        this.face().menu(this.pen(g, this.menuHits, this.desktop.hoverX(), this.desktop.hoverY()), view.width(),
                view.height());
    }

    void renderPane(final GuiGraphics g, final int sw, final int sh, final int mouseX, final int mouseY) {
        this.paneHits.clear();
        if (this.pane != Pane.NOTHING) {
            this.panes.render(this.pen(g, this.paneHits, mouseX, mouseY), this.pane, sw, sh);
        }
    }

    /** Where the menu stands: its left, its top, its width and its height. */
    int[] menuAt() {
        return this.face().menuAt(this.desktop.view().width(), this.desktop.view().height());
    }

    /** The menu was opened. */
    void menuOpened() {
        this.pane = Pane.NOTHING;
        this.kept = false;
        this.face().opened();
    }

    /** How many rows the menu's list has, and how many of them it shows. */
    int[] menuRows() {
        return this.face().rows();
    }

    /** What the menu lists now. */
    List<Launcher> menuListed() {
        return this.face().listed();
    }

    /** A press on the open menu; answers whether it was the menu's. */
    boolean pressMenu(final double mx, final double my, final boolean rightButton) {
        this.pressed(mx, my, rightButton ? 1 : 0);
        return ShellPen.press(this.menuHits, mx, my) || this.kept;
    }

    /** A press past the menu's own hits: the panel, or a pane out of it; answers whether it was the shell's. */
    boolean click(final double mx, final double my, final int which) {
        this.pressed(mx, my, which);
        final Pane was = this.pane;
        if (was != Pane.NOTHING) {
            if (ShellPen.press(this.paneHits, mx, my)) {
                return true;
            }
            this.pane = Pane.NOTHING;
        }
        final ShellPen.Hit hit = this.hitAt(mx, my);
        if (hit == null) {
            // Past everything of the shell's a press goes on to the menu, or to the windows, but for one that only
            // put a pane away.
            return was != Pane.NOTHING || this.desktop.start().click(mx, my, which, this.panelY());
        }
        if (this.desktop.start().isOpen() && !this.keepsMenu(hit)) {
            this.desktop.start().close();
        }
        this.reopen(was, hit, which);
        return true;
    }

    /** The pointer moved with a slider of a pane in hand; answers whether one was. */
    boolean dragged(final double mx) {
        return this.panes.dragged(mx);
    }

    void released() {
        this.panes.released();
    }

    /** Escape puts away the pane that is out; answers whether one was. */
    boolean key(final int key) {
        if (key != 256 || this.pane == Pane.NOTHING) {
            return false;
        }
        this.pane = Pane.NOTHING;
        return true;
    }

    Pane pane() {
        return this.pane;
    }

    /** Brings a pane out of the panel, or puts it away when it is out. */
    void open(final Pane which) {
        this.pane = this.pane == which ? Pane.NOTHING : which;
        this.desktop.start().close();
        if (this.pane != Pane.NOTHING) {
            this.panes.opened(this.pane);
        }
    }

    void closePane() {
        this.pane = Pane.NOTHING;
    }

    /** Brings the part of that name out, for a picture; answers whether it is one of the shell's and not the menu. */
    boolean show(final String part) {
        if (!this.active() || part.equals("menu")) {
            return false;
        }
        if (part.equals("everything")) {
            this.gnome.showEverything();
            return true;
        }
        for (final Pane one : Pane.values()) {
            if (one.name().toLowerCase(Locale.ROOT).equals(part)) {
                this.open(one);
                return true;
            }
        }
        return false;
    }

    /** Whether Plasma's launcher stays when something past it is pressed, and turning that on or off. */
    boolean kept() {
        return this.kept;
    }

    void keep() {
        this.kept = !this.kept;
    }

    /** Which button of the mouse the press now being answered was of, and where it was. */
    int button() {
        return this.button;
    }

    boolean right() {
        return this.button == 1;
    }

    double pressedX() {
        return this.pressedX;
    }

    /** Starts a program from the menu; the right button brings up its icon's own menu instead. */
    void start(final Launcher app) {
        this.desktop.start().choose(app);
        if (!this.kept) {
            this.desktop.start().close();
        }
    }

    /* The ways out of the session, from Plasma's launcher, Cinnamon's rail and GNOME's quick settings. */
    void lock() {
        this.leave(MachinePowerPayload.ACTION_SWITCH_USER);
    }

    void logOut() {
        this.leave(MachinePowerPayload.ACTION_LOG_OFF);
    }

    void restart() {
        this.leave(MachinePowerPayload.ACTION_RESTART);
    }

    /** Asks before the machine goes down. */
    void shutDown() {
        this.closePane();
        this.desktop.start().close();
        this.desktop.power().open();
    }

    /** The speaker pressed: its control, or its menu under the right button. */
    void sound() {
        this.closePane();
        this.desktop.wifi().close();
        if (this.right()) {
            this.desktop.volume().openMenu((int) this.pressedX, this.panelY(), this.desktop.view().panelOnTop());
        } else {
            this.desktop.volume().toggle();
        }
    }

    /** The network pressed: the networks in reach, on a machine with a card; elsewhere the page of the settings. */
    void network() {
        this.closePane();
        if (this.desktop.wifi().offered()) {
            this.desktop.wifi().toggle(this.networkX);
        } else {
            this.desktop.opener().openSettingsPage(SettingsApp.PAGE_NETWORK);
        }
    }

    /** Where the panel's signs were drawn: the speaker, the network and whatever stands first. */
    void signsAt(final int sound, final int network, final int first) {
        this.soundX = sound;
        this.networkX = network;
        this.trayX = first;
    }

    int soundX() {
        return this.soundX;
    }

    int networkX() {
        return this.networkX;
    }

    int trayLeft() {
        // Before the panel was ever drawn there is no telling, and the strip runs up to where the signs would be.
        return this.trayX > 0 ? this.trayX : this.desktop.view().width() - 112;
    }

    TaskStrip strip(final List<TaskbarGroups.Entry> entries, final int sw) {
        return this.face().strip(entries, sw);
    }

    @Nullable
    int[] placeOf(final String key) {
        return this.face().placeOf(key);
    }

    /** What GNOME's own shell is drawn in here. */
    Colours colours() {
        return (this.desktop.prefs().unixPanel().glass() ? SHELL_EXA : SHELL).get();
    }

    int shade() {
        return this.colours().shadow();
    }

    /** What a pane or a notice is drawn in here. */
    UnixPanes.Tone tone(final UnixPen pen) {
        return this.panes.tone(pen);
    }

    /** What a program is for, in one line, as its maker says it. */
    String about(final Launcher app) {
        final ProgramSpec spec = app.programId() == null ? null : OsRegistry.getProgram(app.programId());
        return spec == null ? "" : GameText.resolve(TextKey.of(spec.descriptionKey(), spec.description()));
    }

    /** How many desks there are to go to: the one that is up, and every one up to the last with a window on it. */
    int desksUsed() {
        int used = this.desktop.workspace() + 1;
        for (final DesktopWindow window : this.desktop.wm().all()) {
            if (window.workspaces() != WorkspaceSet.EVERY) {
                used = Math.max(used, WorkspaceSet.first(window.workspaces()) + 1);
            }
        }
        return Math.min(WorkspaceSet.COUNT, used);
    }

    /** The places of the windows of {@code desk}, small, as a pager shows them. */
    void windowsOn(final UnixPen pen, final int desk, final float x, final float y, final float w, final float h,
                   final int colour) {
        final int sw = Math.max(1, this.desktop.view().width());
        final int sh = Math.max(1, this.desktop.view().height());
        for (final DesktopWindow window : this.desktop.wm().all()) {
            if (window.minimized() || window.dialog() || !window.on(desk)) {
                continue;
            }
            final float left = Math.max(x, x + window.x() * w / sw);
            final float top = Math.max(y, y + window.y() * h / sh);
            final float right = Math.min(x + w, x + (window.x() + window.width()) * w / sw);
            final float foot = Math.min(y + h, y + (window.y() + window.height()) * h / sh);
            pen.rect(left, top, right - left, foot - top, colour);
            pen.frame(left, top, right - left, foot - top, pen.colours().line(), ShellPen.THIN);
        }
    }

    /** The wallpaper cut to a place, as large as the whole picture takes to cover it. */
    void wall(final UnixPen pen, final int x, final int y, final int w, final int h) {
        final IWallpaper hung = WallpaperPainter.of(this.desktop, this.desktop.prefs().wallpaper());
        final ResourceLocation picture = hung.picture(WallpaperPainter.hangsDark(this.desktop));
        final float share = Math.min(IWallpaper.PICTURE_W / (float) w, IWallpaper.PICTURE_H / (float) h);
        final int fromW = Math.max(1, Math.round(w * share));
        final int fromH = Math.max(1, Math.round(h * share));
        pen.graphics().blit(picture, x, y, w, h, (IWallpaper.PICTURE_W - fromW) / 2.0F,
                (IWallpaper.PICTURE_H - fromH) / 2.0F, fromW, fromH, IWallpaper.PICTURE_W, IWallpaper.PICTURE_H);
    }

    /** A window as it is, small. */
    void miniature(final UnixPen pen, final DesktopWindow window, final float x, final float y, final float w,
                   final float h) {
        final DesktopViewport view = this.desktop.view();
        pen.rect(x + 2, y + 3, w, h, this.shade());
        window.renderThumbnail(pen.graphics(), this.desktop.textFont(), this.desktop.prefs().skin(), Math.round(x),
                Math.round(y), Math.round(w), Math.round(h), view.width(), view.height(), view.panelReserve(),
                view.workAreaTop());
    }

    /** The middle of what goes by {@code id}, wherever of the shell it was drawn last; null while it is not. */
    @Nullable
    int[] point(final String id) {
        for (final List<ShellPen.Hit> drawn : List.of(this.paneHits, this.menuHits, this.barHits)) {
            final boolean up = drawn == this.paneHits ? this.pane != Pane.NOTHING
                    : drawn != this.menuHits || this.desktop.start().isOpen();
            final int[] at = up ? ShellPen.point(drawn, id) : null;
            if (at != null) {
                return at;
            }
        }
        return null;
    }

    private UnixFace face() {
        final UnixInk ink = this.desktop.prefs().skin().unixInk();
        if (ink == null) {
            return this.plasma;
        }
        return switch (ink.desk()) {
            case GNOME -> this.gnome;
            case PLASMA -> this.plasma;
            case CINNAMON -> this.cinnamon;
        };
    }

    private UnixPen pen(final GuiGraphics g, @Nullable final List<ShellPen.Hit> hits, final int mouseX,
                        final int mouseY) {
        return new UnixPen(g, this.desktop.textFont(), this.desktop.prefs().unixPanel(), hits, mouseX, mouseY);
    }

    private void pressed(final double mx, final double my, final int which) {
        this.pressedX = mx;
        this.pressedY = my;
        this.button = which;
    }

    @Nullable
    private ShellPen.Hit hitAt(final double mx, final double my) {
        for (int i = this.barHits.size() - 1; i >= 0; i--) {
            if (this.barHits.get(i).holds(mx, my)) {
                return this.barHits.get(i);
            }
        }
        // The rest of the bar is the bar: what is pressed there never reaches a window under it.
        final DesktopViewport view = this.desktop.view();
        final boolean onBar = view.panelOnTop() ? my < this.top() : my >= view.height() - this.band();
        return onBar ? new ShellPen.Hit("", 0, 0, 0, 0, () -> this.desktop.tray().clickedGuest(mx)) : null;
    }

    /* The button that opens the menu closes it as well, and a dock's own buttons see to the Overview themselves. */
    private boolean keepsMenu(final ShellPen.Hit hit) {
        return this.kept || hit.id().equals("menu") || hit.id().equals("apps") || hit.id().startsWith("task.");
    }

    /*
     * Runs what was pressed on the bar. The right button is only a program's and the speaker's; anywhere else on the
     * bar it asks what to do with the panel. A pane that was out and is asked for again is not opened again.
     */
    private void reopen(final Pane was, final ShellPen.Hit hit, final int which) {
        if (which == 1 && !hit.id().startsWith("task.") && !hit.id().equals("sound")) {
            this.desktop.panelMenu().open((int) this.pressedX, this.panelY());
            return;
        }
        hit.pressed().run();
        if (was != Pane.NOTHING && was == this.pane) {
            this.pane = Pane.NOTHING;
        }
    }

    private int panelY() {
        final DesktopViewport view = this.desktop.view();
        return view.panelOnTop() ? 0 : view.height() - this.band();
    }

    private void leave(final int action) {
        this.closePane();
        this.desktop.start().close();
        this.desktop.cyclePower(action);
    }

    /** What may be out of the panel, one at a time. */
    enum Pane {
        NOTHING, CALENDAR, QUICK, NOTICES, STATUS
    }

    /** A way out of the session, as a menu offers it. */
    record Way(String id, String[] mark, TextKey words, Runnable pressed) {
    }

    /**
     * GNOME's own colours, which its bar, its Overview and its panes wear under any theme.
     *
     * @param plate    a pane's ground
     * @param card     what stands on it, and what is under the pointer
     * @param ink      what is written
     * @param dim      the quieter words
     * @param track    a slider's track
     * @param knob     its knob
     * @param over     what is on, or in hand
     * @param rule     the line that parts two sets of icons
     * @param overview the Overview's ground
     * @param field    its search field
     * @param fieldInk what the empty field says
     * @param dash     the dash of the Overview
     * @param dock     Ubuntu's dock
     * @param shadow   under whatever stands over the desktop
     */
    record Colours(int plate, int card, int ink, int dim, int track, int knob, int over, int rule, int overview,
                   int field, int fieldInk, int dash, int dock, int shadow) {
    }
}
