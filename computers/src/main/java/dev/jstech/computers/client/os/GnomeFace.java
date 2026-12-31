/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.TaskbarGroups;
import dev.jstech.computers.gui.UnixTheme;
import dev.jstech.computers.os.WorkspaceSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * GNOME from the Standard on: the bar along the top with its clock in the middle, and the Overview, which shows the
 * desk's windows apart with the programs in a dash under them, or every program there is, or what was searched for.
 * Ubuntu keeps its dock down the left side, and on the Exa the dash stays along the foot.
 */
final class GnomeFace extends UnixFace {

    /** Whether the Overview shows every program, in place of the windows. */
    private boolean everything;
    /** Where each program of a dock was drawn last, for a window on its way there. */
    private final Map<String, int[]> places = new HashMap<>();

    static final int BAR = 16;
    static final int DOCK_W = 32;
    private static final int DOCK_STEP = 28;
    private static final int DASH_H = 34;
    private static final int DASH_UP = 41;
    private static final int DASH_STEP = 30;
    private static final int LARGE_DASH_H = 40;
    private static final int LARGE_STEP = 34;
    /** What the dash keeps from the windows where it stays, the gap over it included. */
    private static final int DASH_BAND = 44;
    private static final int FIELD_W = 160;
    private static final int FIELD_Y = 22;
    private static final int FIELD_H = 18;
    private static final int DESK_W = 256;
    private static final int DESK_Y = 52;
    private static final int COLUMNS = 6;
    private static final int CELL_W = 74;
    private static final int CELL_H = 56;
    private static final int GRID_Y = 92;
    private static final int RESULT_W = 300;
    private static final int RESULT_H = 26;
    private static final int RESULT_Y = 50;
    private static final int MOST_ACROSS = 3;
    private static final float ICON = 21.33F;
    private static final float LARGE_ICON = 26.67F;
    private static final float HUGE_ICON = 32;

    GnomeFace(final DesktopState desktop, final UnixShell shell) {
        super(desktop, shell);
    }

    @Override
    int top() {
        return BAR;
    }

    @Override
    int left() {
        return this.docked() ? DOCK_W : 0;
    }

    @Override
    int band() {
        return this.dashStays() ? DASH_BAND : 0;
    }

    @Override
    void bar(final UnixPen pen, final int sw, final int sh) {
        final UnixInk.Colours c = pen.colours();
        final boolean open = this.desktop.start().isOpen();
        if (!open) {
            pen.plate(0, 0, sw, BAR, c.bar());
            if (pen.ink().glass()) {
                pen.light(0, BAR - ShellPen.THIN, sw, ShellPen.THIN);
            }
        }
        final int ink = open ? this.shell.colours().ink() : c.barInk();
        final float after = pen.ink().face() == UnixInk.Face.STANDARD ? this.activities(pen, ink, open)
                : this.desks(pen, ink);
        final String[] mark = UnixMarks.of(pen.ink().theme());
        if (mark != null && !this.docked()) {
            pen.glyph(mark, after, 4.5F, c.accent());
        }
        this.clock(pen, sw, ink);
        this.status(pen, sw, ink);
        this.places.clear();
        if (this.docked()) {
            this.dock(pen, sh);
        } else if (this.dashStays() && !open) {
            this.dash(pen, sw, sh - DASH_UP, DASH_H, DASH_STEP, ICON, "dash");
        }
    }

    @Override
    int[] menuAt(final int sw, final int sh) {
        return new int[] {this.left(), BAR, sw - this.left(), sh - BAR};
    }

    @Override
    void menu(final UnixPen pen, final int sw, final int sh) {
        final UnixShell.Colours c = this.shell.colours();
        pen.rect(this.left(), 0, sw - this.left(), sh, c.overview());
        // A press on nothing of the Overview's leaves it, as GNOME's does.
        pen.hit("menu.ground", this.left(), BAR, sw - this.left(), sh - BAR, this.desktop.start()::close);
        final int mid = this.middle(sw);
        this.search(pen, mid - FIELD_W / 2.0F, FIELD_Y, FIELD_W, FIELD_H, c.field(), 0, c.ink(), c.fieldInk(),
                ShellPen.say(UnixTexts.TYPE_TO_SEARCH));
        pen.hit("menu.field", mid - FIELD_W / 2.0F, FIELD_Y, FIELD_W, FIELD_H, () -> { });
        if (!this.desktop.start().searchText().isBlank()) {
            this.results(pen, mid);
        } else if (this.everything) {
            this.strip(pen, sw, sh);
            this.grid(pen, mid, sh);
        } else {
            this.windows(pen, sw, sh);
        }
        if (!this.docked()) {
            this.dash(pen, sw, sh - 73, LARGE_DASH_H, LARGE_STEP, LARGE_ICON, "overview");
        }
        // The bar stands over it all, with nothing behind it but the Overview.
        this.bar(pen, sw, sh);
    }

    @Override
    void opened() {
        this.everything = false;
    }

    @Override
    int[] rows() {
        final int count = this.listed().size();
        if (!this.desktop.start().searchText().isBlank()) {
            return new int[] {count, Math.max(1, (this.desktop.view().height() - RESULT_Y - 84) / RESULT_H)};
        }
        return new int[] {StartMenus.tileRows(count, COLUMNS), this.gridRows(this.desktop.view().height())};
    }

    @Override
    List<Launcher> listed() {
        return this.desktop.start().searchText().isBlank() ? UnixShelf.byName(this.desktop.launcherList())
                : this.desktop.start().filtered();
    }

    @Override
    @Nullable
    int[] placeOf(final String key) {
        return this.places.get(key);
    }

    /** Ubuntu's own dock, down the left side: the one thing a distribution changes in how GNOME is laid out. */
    private boolean docked() {
        return this.desktop.prefs().unixPanel().theme() == UnixTheme.UBUNTU;
    }

    private boolean dashStays() {
        return this.desktop.prefs().unixPanel().glass() && !this.docked();
    }

    private int middle(final int sw) {
        return (sw + this.left()) / 2;
    }

    /* "Activities", then the program in hand by its name, whose menu it opens. */
    private float activities(final UnixPen pen, final int ink, final boolean open) {
        final String words = ShellPen.say(PanelTexts.ACTIVITIES);
        final float wide = pen.wide(words, ShellPen.SMALL);
        if (open || pen.over(4, 1, wide + 10, BAR - 2)) {
            pen.rect(4, 1, wide + 10, BAR - 2, this.shell.colours().over());
        }
        pen.text(words, 9, 5, ink, ShellPen.SMALL);
        pen.hit("menu", 0, 0, wide + 16, BAR, this.desktop.start()::toggle);
        float x = 9 + wide + 14;
        final DesktopWindow front = this.desktop.wm().focused();
        if (front == null || open) {
            return x;
        }
        final String name = this.desktop.nameOf(front.groupKey());
        final ResourceLocation program = this.desktop.programIdFor(front.groupKey());
        final float from = x;
        pen.icon(program, this.desktop.icons(), x, 2.67F, 10.67F);
        x += 14;
        final float end = x + pen.boldWide(name, ShellPen.SMALL);
        if (pen.over(from - 4, 1, end - from + 18, BAR - 2)) {
            pen.rect(from - 4, 1, end - from + 18, BAR - 2, this.shell.colours().over());
        }
        pen.bold(name, x, 5, ink, ShellPen.SMALL);
        pen.glyph(UnixMarks.DOWN, end + 6, 6.6F, ink);
        final int at = (int) from;
        pen.hit("app_menu", from - 4, 0, end - from + 18, BAR, () -> this.desktop.taskbar().openMenu(
                front.groupKey(), at, BAR));
        return end + 18;
    }

    /* A mark for each desk, the one that is up drawn long: what took the word's place in the Advanced. */
    private float desks(final UnixPen pen, final int ink) {
        final int dim = PagePen.mix(ink, 0xFF << 24, 0.5);
        final int here = this.desktop.workspace();
        float x = 9;
        if (pen.over(4, 1, 42, BAR - 2)) {
            pen.rect(4, 1, 42, BAR - 2, this.shell.colours().over());
        }
        for (int i = 0; i < this.deskCount(); i++) {
            final boolean up = i == here;
            pen.rect(x, up ? 5.33F : 5.67F, up ? 18 : 4.67F, up ? 5.33F : 4.67F, up ? ink : dim);
            x += up ? 21 : 7;
        }
        pen.hit("menu", 0, 0, x + 2, BAR, this.desktop.start()::toggle);
        return x + 6;
    }

    /* One desk past the last that is used, three at least: GNOME always has an empty one to go to. */
    private int deskCount() {
        return Math.min(WorkspaceSet.COUNT, Math.max(3, this.shell.desksUsed() + 1));
    }

    private void clock(final UnixPen pen, final int sw, final int ink) {
        final String words = ShellPen.say(UnixTexts.DAY_CLOCK.with(this.desktop.prefs().dayOfWorld(),
                this.desktop.prefs().clockText()));
        final float wide = pen.boldWide(words, ShellPen.SMALL);
        final float x = (sw - wide) / 2;
        final boolean open = this.shell.pane() == UnixShell.Pane.CALENDAR;
        if (open || pen.over(x - 8, 2, wide + 20, BAR - 4)) {
            pen.rect(x - 8, 2, wide + 20, BAR - 4, this.shell.colours().over());
        }
        pen.bold(words, x, 5, ink, ShellPen.SMALL);
        if (this.desktop.notices().quiet()) {
            pen.glyph(DroidixMarks.MOON, x + wide + 4, 4.5F, ink);
        } else if (this.desktop.notices().unread() > 0) {
            pen.rect(x + wide + 4, 6.67F, 3.33F, 3.33F, ink);
        }
        pen.hit("clock", x - 8, 0, wide + 20, BAR, () -> this.shell.open(UnixShell.Pane.CALENDAR));
    }

    private void status(final UnixPen pen, final int sw, final int ink) {
        final boolean old = pen.ink().face() == UnixInk.Face.STANDARD;
        final int signs = sw - 52;
        final int before = this.before(pen, signs - 6, -4, ink);
        if (this.shell.pane() == UnixShell.Pane.QUICK || pen.over(signs - 4, 1, 54, BAR - 2)) {
            pen.rect(signs - 4, 1, 54, BAR - 2, this.shell.colours().over());
        }
        pen.glyph(network(this.desktop), signs, 5, this.desktop.onNetwork() ? ink
                : PagePen.mix(ink, 0xFF << 24, 0.5));
        pen.glyph(sound(this.desktop), sw - 38, 5, ink);
        pen.glyph(DroidixMarks.POWER, sw - 23, 4.6F, ink);
        if (old) {
            pen.glyph(UnixMarks.DOWN, sw - 12, 6.6F, ink);
        }
        pen.hit("quick", signs - 4, 0, 56, BAR, () -> this.shell.open(UnixShell.Pane.QUICK));
        this.shell.signsAt(sw - 38, signs, before);
    }

    /* The programs of the dash: the pinned ones, then every other that is up. */
    private List<TaskbarGroups.Entry> entries() {
        return this.desktop.taskbar().entries();
    }

    private void dock(final UnixPen pen, final int sh) {
        final UnixShell.Colours c = this.shell.colours();
        pen.plate(0, BAR, DOCK_W, sh - BAR, c.dock());
        pen.hit("dock", 0, BAR, DOCK_W, sh - BAR, () -> { });
        final int foot = sh - 89;
        final List<TaskbarGroups.Entry> all = this.entries();
        final int room = Math.max(1, (foot - BAR - 5) / DOCK_STEP);
        for (int i = 0; i < Math.min(room, all.size()); i++) {
            final TaskbarGroups.Entry entry = all.get(i);
            final int y = BAR + 5 + i * DOCK_STEP;
            final boolean front = entry.state() == TaskbarGroups.State.ACTIVE;
            if (front || pen.over(2, y - 2.67F, 28, 26.67F)) {
                pen.rect(2, y - 2.67F, 28, 26.67F, front ? c.over() : c.card());
            }
            pen.icon(this.desktop.programIdFor(entry.key()), this.desktop.icons(), 5.33F, y, ICON);
            final int dots = Math.min(MOST_ACROSS, entry.windows());
            for (int q = 0; q < dots; q++) {
                pen.rect(1.33F, y + 9.33F - (dots - 1) * 2 + q * 4, 2, 3, pen.colours().accent());
            }
            this.places.put(entry.key(), new int[] {2, y - 3, 28, 27});
            pen.hit("task." + entry.key(), 0, y - 3, DOCK_W, DOCK_STEP, () -> this.pressed(entry, y));
        }
        pen.rect(6, foot, 20, ShellPen.THIN, c.rule());
        final int trash = foot + 6;
        if (pen.over(2, trash - 2.67F, 28, 26.67F)) {
            pen.rect(2, trash - 2.67F, 28, 26.67F, c.card());
        }
        pen.icon(UnixShell.TRASH, this.desktop.icons(), 5.33F, trash, ICON);
        pen.hit("trash", 0, trash - 3, DOCK_W, DOCK_STEP, this.desktop::openTrash);
        final boolean open = this.desktop.start().isOpen() && this.everything;
        if (open || pen.over(2, sh - 32, 28, 26.67F)) {
            pen.rect(2, sh - 32, 28, 26.67F, open ? c.over() : c.card());
        }
        pen.glyph(UnixMarks.GRID, 10.67F, sh - 24, c.ink(), ShellPen.EDGE);
        pen.hit("apps", 0, sh - 32, DOCK_W, 32, this::showEverything);
    }

    /* The dash, {@code step} from one icon to the next, with the button of every program past a line at its end. */
    private void dash(final UnixPen pen, final int sw, final int y, final int h, final int step, final float side,
                      final String id) {
        final UnixShell.Colours c = this.shell.colours();
        final int room = (sw - 60) / step;
        final List<TaskbarGroups.Entry> all = this.entries();
        final int n = Math.min(room, all.size());
        final int w = n * step + step + 10;
        final int x = (sw - w) / 2;
        if (pen.ink().glass()) {
            pen.plate(x, y, w, h, pen.colours().win(), this.shell.shade());
            pen.light(x, y, w, ShellPen.THIN);
        } else {
            pen.rect(x, y, w, h, c.dash());
        }
        pen.hit(id, x, y, w, h, () -> { });
        for (int i = 0; i < n; i++) {
            final TaskbarGroups.Entry entry = all.get(i);
            final float at = x + 5 + i * step;
            final boolean front = entry.state() == TaskbarGroups.State.ACTIVE;
            if (front || pen.over(at, y + 3, step - 2, h - 6)) {
                pen.rect(at, y + 3, step - 2, h - 6, front ? c.over() : c.card());
            }
            pen.icon(this.desktop.programIdFor(entry.key()), this.desktop.icons(), at + (step - 2 - side) / 2,
                    y + (h - side) / 2 - 1.33F, side);
            if (entry.open()) {
                final int dots = Math.min(MOST_ACROSS, entry.windows());
                for (int q = 0; q < dots; q++) {
                    pen.rect(at + step / 2.0F - 2.33F - (dots - 1) * 2 + q * 4, y + h - 4.67F, 2.67F, 2.67F,
                            c.ink());
                }
            }
            this.places.put(entry.key(), new int[] {(int) at, y, step, h});
            pen.hit("task." + entry.key(), at, y, step, h, () -> this.pressed(entry, y));
        }
        final float end = x + n * step + 8;
        pen.rect(end, y + 7, ShellPen.THIN, h - 14, c.rule());
        final boolean open = this.desktop.start().isOpen() && this.everything;
        if (open || pen.over(end + 3, y + 3, step - 2, h - 6)) {
            pen.rect(end + 3, y + 3, step - 2, h - 6, open ? c.over() : c.card());
        }
        pen.glyph(UnixMarks.GRID, end + 3 + (step - 2) / 2.0F - 5.33F, y + h / 2.0F - 5.33F, c.ink(),
                ShellPen.EDGE);
        pen.hit("apps", end + 1, y, step, h, this::showEverything);
    }

    /*
     * A program of a dock pressed: the right button asks what to do with it; the left one opens it, brings its next
     * window forward, or puts its only one away when it is in hand already.
     */
    private void pressed(final TaskbarGroups.Entry entry, final int y) {
        final boolean over = this.desktop.start().isOpen();
        if (this.shell.right()) {
            this.desktop.start().close();
            this.desktop.taskbar().openMenu(entry.key(), this.docked() ? DOCK_W + 2 : (int) this.shell.pressedX(),
                    y);
            return;
        }
        this.desktop.start().close();
        if (entry.windows() > 1) {
            // The one at the back comes forward, so pressing again and again goes through them all.
            this.desktop.wm().focus(this.desktop.wm().tasks(entry.key()).getFirst());
        } else if (over && entry.open()) {
            this.desktop.wm().restoreGroup(entry.key());
        } else {
            this.press(entry, (int) this.shell.pressedX(), y);
        }
    }

    /** Every program in the Overview, or away again when they are what is shown. */
    void showEverything() {
        final StartMenus start = this.desktop.start();
        final boolean was = start.isOpen() && this.everything;
        if (was) {
            start.close();
            return;
        }
        if (!start.isOpen()) {
            start.toggle();
        }
        start.searchAgain();
        this.everything = true;
    }

    /* The desk that is up as it is, its windows apart so each is seen, with the desks beside it at the edges. */
    private void windows(final UnixPen pen, final int sw, final int sh) {
        final UnixShell.Colours c = this.shell.colours();
        final int mid = this.middle(sw);
        final int w = Math.min(DESK_W, (sw - this.left()) / 2);
        final int h = Math.min(sh - DESK_Y - 118, w * sh / sw);
        final int x = mid - w / 2;
        final int here = this.desktop.workspace();
        final int count = this.deskCount();
        if (here > 0) {
            this.beside(pen, here - 1, x - 16 - w, w, h, sw, sh);
        }
        if (here < count - 1) {
            this.beside(pen, here + 1, x + w + 16, w, h, sw, sh);
        }
        this.shell.wall(pen, x, DESK_Y, w, h);
        final List<DesktopWindow> shown = new ArrayList<>();
        for (final DesktopWindow window : this.desktop.wm().all()) {
            if (!window.dialog() && window.on(here)) {
                shown.addFirst(window);
            }
        }
        if (shown.isEmpty()) {
            pen.textMid(ShellPen.say(UnixTexts.NO_WINDOWS), mid, DESK_Y + h / 2.0F - 3, c.ink(), ShellPen.SMALL);
        }
        final int rows = (shown.size() + MOST_ACROSS - 1) / MOST_ACROSS;
        final float tall = rows == 0 ? 0 : (h - 24 - (rows - 1) * 14) / (float) rows;
        for (int row = 0; row < rows; row++) {
            final List<DesktopWindow> across = shown.subList(row * MOST_ACROSS,
                    Math.min(shown.size(), (row + 1) * MOST_ACROSS));
            float wide = (across.size() - 1) * 10.0F;
            for (final DesktopWindow window : across) {
                wide += window.width() * tall / Math.max(1, window.height());
            }
            final float fit = Math.min(1.0F, (w - 20) / wide);
            float at = mid - wide * fit / 2;
            for (final DesktopWindow window : across) {
                final float ww = window.width() * tall / Math.max(1, window.height()) * fit;
                final float wh = tall * fit;
                this.window(pen, window, at, DESK_Y + 10 + row * (tall + 14) + (tall - wh) / 2, ww, wh);
                at += ww + 10 * fit;
            }
        }
        float dot = mid - (count * 10 - 2) / 2.0F;
        for (int i = 0; i < count; i++) {
            final int desk = i;
            final boolean up = i == here;
            final int wide = up ? 8 : 4;
            pen.rect(dot, DESK_Y + h + 12, wide, 4, up ? c.ink() : c.rule());
            pen.hit("dot." + i, dot - 3, DESK_Y + h + 8, wide + 6, 12, () -> this.goTo(desk));
            dot += wide + 6;
        }
    }

    private void window(final UnixPen pen, final DesktopWindow window, final float x, final float y, final float w,
                        final float h) {
        final UnixShell.Colours c = this.shell.colours();
        this.shell.miniature(pen, window, x, y, w, h);
        final String key = window.groupKey();
        pen.icon(this.desktop.programIdFor(key), this.desktop.icons(), x + w / 2 - ICON / 2, y + h - 12, ICON);
        pen.hit("window." + window.appKey(), x, y, w, h, () -> {
            this.desktop.start().close();
            this.desktop.wm().focus(window);
        });
        if (!pen.over(x, y, w, h)) {
            return;
        }
        pen.frame(x - 1.33F, y - 1.33F, w + 2.67F, h + 2.67F, pen.colours().accent(), ShellPen.EDGE);
        final String name = pen.cut(this.desktop.titleOf(window), 110, ShellPen.SMALL);
        final float wide = pen.wide(name, ShellPen.SMALL) + 12;
        pen.rect(x + w / 2 - wide / 2, y + h + 10, wide, 13, this.shell.colours().plate());
        pen.textMid(name, x + w / 2, y + h + 13.6F, c.ink(), ShellPen.SMALL);
        pen.rect(x + w - 6, y - 5, 11, 11, c.knob());
        pen.glyphMid(DroidixMarks.CROSS, x + w - 0.5F, y + 0.5F, c.plate());
        pen.hit("close." + window.appKey(), x + w - 6, y - 5, 11, 11, () -> this.desktop.wm().askClose(window));
    }

    private void beside(final UnixPen pen, final int desk, final int x, final int w, final int h, final int sw,
                        final int sh) {
        final int y = DESK_Y + 12;
        final int from = Math.max(this.left(), x);
        final int to = Math.min(sw, x + w);
        this.shell.wall(pen, from, y, to - from, h - 24);
        for (final DesktopWindow window : this.desktop.wm().all()) {
            if (window.minimized() || window.dialog() || !window.on(desk)) {
                continue;
            }
            final float wx = Math.max(from, x + window.x() * (float) w / sw);
            final float wr = Math.min(to, x + (window.x() + window.width()) * (float) w / sw);
            final float wy = y + window.y() * (h - 24.0F) / sh;
            pen.rect(wx, wy, wr - wx, window.height() * (h - 24.0F) / sh, pen.colours().solid());
            pen.rect(wx, wy, wr - wx, 5, pen.colours().head());
        }
        pen.hit("desk." + desk, from, y, to - from, h - 24, () -> this.goTo(desk));
    }

    /* The desks small along the top, while every program is shown. */
    private void strip(final UnixPen pen, final int sw, final int sh) {
        final int count = this.deskCount();
        final int w = 54;
        final int h = w * sh / sw;
        int x = this.middle(sw) - (count * (w + 8) - 8) / 2;
        for (int i = 0; i < count; i++) {
            final int desk = i;
            if (i == this.desktop.workspace()) {
                pen.frame(x - 1.33F, 45 - 1.33F, w + 2.67F, h + 2.67F, this.shell.colours().ink(), ShellPen.EDGE);
            }
            this.shell.wall(pen, x, 45, w, h);
            this.shell.windowsOn(pen, i, x, 45, w, h, pen.colours().solid());
            pen.hit("desk." + i, x, 45, w, h, () -> this.goTo(desk));
            x += w + 8;
        }
    }

    private void goTo(final int desk) {
        this.desktop.wm().setWorkspace(WorkspaceSet.clampIndex(desk));
    }

    private int gridRows(final int sh) {
        return Math.max(1, (sh - GRID_Y - 78) / CELL_H);
    }

    private void grid(final UnixPen pen, final int mid, final int sh) {
        final UnixShell.Colours c = this.shell.colours();
        final List<Launcher> all = this.listed();
        final int[] rows = this.rows();
        final int first = this.desktop.start().firstRow(rows[0], rows[1]) * COLUMNS;
        final int left = mid - COLUMNS * CELL_W / 2;
        for (int i = first; i < Math.min(all.size(), first + rows[1] * COLUMNS); i++) {
            final Launcher app = all.get(i);
            final float cx = left + (i - first) % COLUMNS * CELL_W + CELL_W / 2.0F;
            final float y = GRID_Y + (i - first) / COLUMNS * (float) CELL_H;
            if (pen.over(cx - 34, y - 3, 68, CELL_H - 4)) {
                pen.rect(cx - 34, y - 3, 68, CELL_H - 4, c.card());
            }
            pen.named(app.programId(), this.desktop.icons(), app.label(), cx, y, HUGE_ICON, CELL_W - 8, c.ink());
            pen.hit("app." + app.programId(), cx - 34, y - 3, 68, CELL_H - 4, () -> this.shell.start(app));
        }
        this.thumb(pen, left + COLUMNS * CELL_W + 6, GRID_Y, rows[1] * CELL_H);
    }

    private void results(final UnixPen pen, final int mid) {
        final UnixShell.Colours c = this.shell.colours();
        final List<Launcher> all = this.listed();
        if (all.isEmpty()) {
            pen.textMid(ShellPen.say(UnixTexts.NOTHING_FOUND), mid, RESULT_Y + 40, c.dim(), ShellPen.SMALL);
            return;
        }
        final int[] rows = this.rows();
        final int first = this.desktop.start().firstRow(rows[0], rows[1]);
        final float x = mid - RESULT_W / 2.0F;
        for (int i = first; i < Math.min(all.size(), first + rows[1]); i++) {
            final Launcher app = all.get(i);
            final float y = RESULT_Y + (i - first) * RESULT_H;
            pen.rect(x, y, RESULT_W, RESULT_H - 2, i == 0 || pen.over(x, y, RESULT_W, RESULT_H - 2) ? c.over()
                    : c.card());
            pen.icon(app.programId(), this.desktop.icons(), x + 6, y + 1.33F, ICON);
            pen.bold(pen.cut(app.label(), 200, ShellPen.SMALL), x + 34, y + 4, c.ink(), ShellPen.SMALL);
            pen.text(pen.cut(this.shell.about(app), RESULT_W - 44, ShellPen.TINY), x + 34, y + 14, c.dim(),
                    ShellPen.TINY);
            pen.hit("app." + app.programId(), x, y, RESULT_W, RESULT_H - 2, () -> this.shell.start(app));
        }
        this.thumb(pen, x + RESULT_W + 4, RESULT_Y, rows[1] * RESULT_H);
    }
}
