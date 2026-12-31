/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.TaskbarGroups;
import dev.jstech.core.client.machine.MachineArt;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;

/**
 * KDE Plasma from the Standard on: the panel along the foot, attached to the edge with the programs by their names on
 * the Standard and afloat with their icons alone after it, its launcher, its desks, its tray and its clock; and
 * Kickoff, with the groups at the left and the favourites in a grid.
 */
final class PlasmaFace extends UnixFace {

    /** The group Kickoff shows, by its place in {@link #GROUPS}. */
    private int group;

    /** Kickoff's groups; the first two are no shelf but the favourites and everything there is. */
    private static final List<Group> GROUPS = List.of(new Group(UnixTexts.FAVORITES, List.of()),
            new Group(UnixTexts.ALL_APPLICATIONS, List.of(UnixShelf.values())),
            Group.of(UnixShelf.DEVELOPMENT), Group.of(UnixShelf.GAMES), Group.of(UnixShelf.GRAPHICS),
            Group.of(UnixShelf.INTERNET), Group.of(UnixShelf.MULTIMEDIA), Group.of(UnixShelf.OFFICE),
            new Group(UnixTexts.SYSTEM, List.of(UnixShelf.SYSTEM, UnixShelf.PREFERENCES)),
            Group.of(UnixShelf.UTILITIES));

    private static final List<String> FAVORITES = List.of("fireferret", "files", "command_prompt", "editor",
            "settings", "software_manager", "network_manager", "messenger", "soundfoundry");

    private static final int PANEL_H = 26;
    private static final int AFLOAT = 8;
    private static final int TASKS = 68;
    private static final int NAMED_W = 92;
    private static final int ICON_W = 26;
    private static final int TASK_GAP = 2;
    private static final int SIGNS_W = 68;
    private static final int LEAST_CLOCK = 28;
    private static final int DESKS = 2;
    private static final int MENU_W = 270;
    private static final int MENU_H = 196;
    private static final int GROUPS_W = 82;
    private static final int COLUMNS = 3;
    private static final int GRID_ROWS = 3;
    private static final int CELL_W = 60;
    private static final int CELL_H = 45;
    private static final float GROUP_H = 14.4F;
    private static final float SMALL_ICON = 16;
    private static final float ICON = 21.33F;
    private static final float LARGE_ICON = 26.67F;
    private static final int MOST_DASHES = 3;
    /* How much of a program put away is seen through the panel's colour laid over it. */
    private static final int BEHIND = 0x70;

    /*
     * Plasma's own mark for its launcher, of sixteen texels like every icon beside it: the wheel of teeth with the K
     * over it, light at the top left, dark at the foot.
     */
    private static final String[] WHEEL = {"......LLLL......", "..LL.LBBBBL.LL..", ".LBBLBBBBBBLBBD.",
        ".LBWWWBBBWWWBBD.", "..BWWWBBWWWsBD..", ".LBWWWBWWWsBBBD.", "LBBWWWWWWsBBBBBD", "LBBWWWWWsBBBBBBD",
        "LBBWWWWWWBBBBBBD", "LBBWWWsWWWBBBBBD", ".BBWWWBsWWWBBBD.", "..BWWWBBsWWWBD..", ".BBWWWBBBsWWWBD.",
        ".BBsssBBBBsssDD.", "..DD.BBBBBB.DD..", "......DDDD......"};

    PlasmaFace(final DesktopState desktop, final UnixShell shell) {
        super(desktop, shell);
    }

    @Override
    int top() {
        return 0;
    }

    @Override
    int band() {
        return this.afloat() ? PANEL_H + AFLOAT + 2 : PANEL_H;
    }

    @Override
    void bar(final UnixPen pen, final int sw, final int sh) {
        final UnixInk.Colours c = pen.colours();
        final int x = this.panelX();
        final int y = this.panelY(sh);
        final int w = sw - 2 * x;
        if (this.afloat() && !pen.ink().glass()) {
            pen.rect(x + 2, y + 3, w, PANEL_H, this.shell.shade());
        }
        pen.plate(x, y, w, PANEL_H, c.bar());
        if (pen.ink().glass()) {
            pen.light(x, y, w, ShellPen.THIN);
        }
        if (this.afloat()) {
            pen.frame(x, y, w, PANEL_H, c.line(), ShellPen.THIN);
        } else {
            pen.rect(x, y, w, ShellPen.THIN, c.line());
        }
        this.launcher(pen, x, y);
        this.pager(pen, x + 31, y);
        this.tasks(pen, sw, y);
        this.tray(pen, x + w, y);
    }

    @Override
    TaskStrip strip(final List<TaskbarGroups.Entry> entries, final int sw) {
        final int n = entries.size();
        final int[] x = new int[n];
        final int[] w = new int[n];
        final int left = this.panelX() + TASKS + Math.max(0, this.desks() - DESKS) * 15;
        final int right = this.shell.trayLeft() - 4;
        int open = 0;
        for (final TaskbarGroups.Entry entry : entries) {
            open += entry.open() ? 1 : 0;
        }
        final int room = right - left - (n - open) * (ICON_W + TASK_GAP);
        final int named = this.named() && open > 0 ? Math.max(ICON_W, Math.min(NAMED_W, room / open - TASK_GAP))
                : ICON_W;
        int at = left;
        for (int i = 0; i < n; i++) {
            x[i] = at;
            w[i] = entries.get(i).open() ? named : ICON_W;
            at += w[i] + TASK_GAP;
        }
        return new TaskStrip(entries, x, w, 0, 0, right);
    }

    @Override
    int[] menuAt(final int sw, final int sh) {
        final int y = this.panelY(sh) - MENU_H - (this.afloat() ? 5 : 3);
        return new int[] {this.afloat() ? AFLOAT : 4, Math.max(2, y), MENU_W, MENU_H};
    }

    @Override
    void menu(final UnixPen pen, final int sw, final int sh) {
        final UnixInk.Colours c = pen.colours();
        final int[] at = this.menuAt(sw, sh);
        final int x = at[0];
        final int y = at[1];
        pen.plate(x, y, MENU_W, MENU_H, c.win(), this.shell.shade());
        pen.frame(x, y, MENU_W, MENU_H, c.line(), ShellPen.THIN);
        if (pen.ink().glass()) {
            pen.light(x, y - ShellPen.THIN, MENU_W, ShellPen.EDGE);
        }
        pen.hit("menu.ground", x, y, MENU_W, MENU_H, () -> { });
        who(pen, x + 8, y + 7, 16);
        pen.bold(pen.cut(player(), 46, ShellPen.SMALL), x + 30, y + 11.6F, c.ink(), ShellPen.SMALL);
        this.search(pen, x + GROUPS_W, y + 8, MENU_W - 108, 14, c.view(), c.accent(), c.ink(), c.dim(),
                ShellPen.say(UnixTexts.SEARCH));
        final boolean kept = this.shell.kept();
        if (kept || pen.over(x + MENU_W - 21, y + 8, 14, 14)) {
            pen.rect(x + MENU_W - 21, y + 8, 14, 14, kept ? c.picked() : pen.hover());
        }
        pen.glyph(UnixMarks.PIN, x + MENU_W - 17, y + 12.6F, kept ? c.ink() : c.dim());
        pen.hit("menu.pin", x + MENU_W - 21, y + 8, 14, 14, this.shell::keep);
        pen.rect(x, y + 28, MENU_W, ShellPen.THIN, c.line());
        this.groups(pen, x, y);
        pen.rect(x + GROUPS_W, y + 28, ShellPen.THIN, MENU_H - 50, c.line());
        this.grid(pen, x, y);
        pen.rect(x, y + MENU_H - 22, MENU_W, ShellPen.THIN, c.line());
        this.ways(pen, x, y + MENU_H - 22);
    }

    @Override
    void opened() {
        this.group = 0;
    }

    @Override
    int[] rows() {
        return new int[] {StartMenus.tileRows(this.listed().size(), COLUMNS), GRID_ROWS};
    }

    @Override
    List<Launcher> listed() {
        final StartMenus start = this.desktop.start();
        if (!start.searchText().isBlank()) {
            return start.filtered();
        }
        final Group now = GROUPS.get(this.group);
        return this.group == 0 ? this.favorites() : UnixShelf.on(this.desktop.launcherList(), now.shelves());
    }

    /* The everyday programs, of those this machine has, in the order Kickoff comes with. */
    private List<Launcher> favorites() {
        final List<Launcher> out = new ArrayList<>();
        for (final String id : FAVORITES) {
            final Launcher app = this.desktop.catalogue().find(one -> one.programId() != null
                    && one.programId().getPath().equals(id));
            if (app != null) {
                out.add(app);
            }
        }
        return out;
    }

    private boolean afloat() {
        return this.desktop.prefs().unixPanel().face() != UnixInk.Face.STANDARD;
    }

    private boolean named() {
        return !this.afloat();
    }

    private int panelX() {
        return this.afloat() ? AFLOAT : 0;
    }

    private int panelY(final int sh) {
        return this.afloat() ? sh - PANEL_H - AFLOAT : sh - PANEL_H;
    }

    /* The desks the pager shows: the two there always are, and every one gone to or with a window past them. */
    private int desks() {
        return Math.max(DESKS, this.shell.desksUsed());
    }

    private void launcher(final UnixPen pen, final int x, final int y) {
        final UnixInk.Colours c = pen.colours();
        final boolean open = this.desktop.start().isOpen();
        if (open || pen.over(x + 3, y + 2, 23, 22)) {
            pen.rect(x + 3, y + 2, 23, 22, open ? c.picked() : pen.hover());
        }
        final String[] mark = UnixMarks.of(pen.ink().theme());
        if (mark == null) {
            wheel(pen, x + 4, y + 2.33F, c.accent());
        } else {
            final float side = mark[0].length() * 2;
            pen.glyph(mark, x + 14.6F - side / 2, y + 13 - mark.length, c.accent(), 2);
        }
        pen.hit("menu", x, y, 28, PANEL_H, this.desktop.start()::toggle);
    }

    /* The mark, its wheel in the theme's own colour; a plain Breeze's is a shade deeper than what it marks with. */
    static void wheel(final UnixPen pen, final float x, final float y, final int accent) {
        final int white = pen.colours().onChosen();
        pen.texels(WHEEL, x, y, ShellPen.EDGE, letter -> switch (letter) {
            case 'L' -> PagePen.mix(accent, white, 0.35);
            case 'B' -> accent;
            case 'D' -> PagePen.mix(accent, 0xFF << 24, 0.32);
            case 's' -> PagePen.mix(accent, 0xFF << 24, 0.45);
            case 'W' -> white;
            default -> 0;
        });
    }

    private void pager(final UnixPen pen, final int left, final int y) {
        final UnixInk.Colours c = pen.colours();
        final int here = this.desktop.workspace();
        for (int i = 0; i < this.desks(); i++) {
            final int desk = i;
            final int x = left + i * 15;
            pen.rect(x, y + 5, 13.33F, 16, i == here ? c.picked() : pen.ink().glass() ? c.card() : c.win2());
            pen.frame(x, y + 5, 13.33F, 16, i == here ? c.accent() : c.line(), ShellPen.THIN);
            this.shell.windowsOn(pen, desk, x + 1, y + 6, 11.33F, 14, i == here ? c.accent() : c.dim());
            pen.hit("desk." + i, x - 1, y, 15, PANEL_H, () -> this.desktop.switchWorkspace(desk));
        }
    }

    private void tasks(final UnixPen pen, final int sw, final int y) {
        final UnixInk.Colours c = pen.colours();
        final TaskStrip strip = this.desktop.taskbar().strip(sw);
        for (int i = 0; i < strip.entries().size(); i++) {
            final TaskbarGroups.Entry entry = strip.entries().get(i);
            final int x = strip.x()[i];
            final int w = strip.w()[i];
            if (x + w > strip.right()) {
                break;
            }
            final boolean front = entry.state() == TaskbarGroups.State.ACTIVE;
            final boolean away = entry.state() == TaskbarGroups.State.MINIMIZED;
            final boolean wide = w > ICON_W;
            if (front || pen.over(x, y + 1.33F, w, 23.33F) || entry.key().equals(this.desktop.openTaskPopup())) {
                pen.rect(x, y + 1.33F, w, 23.33F, front ? c.picked() : pen.hover());
            }
            if (entry.open()) {
                this.line(pen, entry, x, y, w, front);
            }
            final float side = this.named() ? SMALL_ICON : ICON;
            pen.icon(this.desktop.programIdFor(entry.key()), this.desktop.icons(),
                    x + (this.named() ? wide ? 4 : 5 : 2.33F), y + (this.named() ? 5 : 2.33F), side);
            if (away) {
                // Put away, it stands back: its icon is seen through the panel's own colour.
                pen.rect(x + 2, y + 2.67F, wide ? 20 : w - 4, 20, MachineArt.alpha(c.solid(), BEHIND));
            }
            if (wide) {
                final boolean several = entry.windows() > 1;
                pen.text(pen.cut(this.desktop.taskbar().label(entry), w - (several ? 36 : 26), ShellPen.SMALL),
                        x + 23, y + 10, away ? c.dim() : c.barInk(), ShellPen.SMALL);
                if (several) {
                    pen.textTo(String.valueOf(entry.windows()), x + w - 4, y + 10, c.accent(), ShellPen.SMALL);
                }
            }
            pen.hit("task." + entry.key(), x, y, w, PANEL_H, () -> this.press(entry, x, y));
        }
    }

    /* What says a program is up: a line over its name, or under its icon, as many as it has windows. */
    private void line(final UnixPen pen, final TaskbarGroups.Entry entry, final int x, final int y, final int w,
                      final boolean front) {
        final UnixInk.Colours c = pen.colours();
        if (this.named()) {
            if (front) {
                pen.light(x, y, w, ShellPen.EDGE);
            } else {
                pen.rect(x, y, w, ShellPen.EDGE, c.dim());
            }
            return;
        }
        final int dashes = Math.min(MOST_DASHES, entry.windows());
        final float span = front ? w - 10 : dashes == 1 ? w - 18 : w - 12;
        final float each = (span - (dashes - 1) * 2) / dashes;
        for (int i = 0; i < dashes; i++) {
            final float at = x + (w - span) / 2 + i * (each + 2);
            if (front) {
                pen.light(at, y + 23.33F, each, ShellPen.EDGE);
            } else {
                pen.rect(at, y + 23.33F, each, ShellPen.EDGE, c.dim());
            }
        }
    }

    private void tray(final UnixPen pen, final int end, final int y) {
        final UnixInk.Colours c = pen.colours();
        final String clock = this.desktop.prefs().clockText();
        final String day = ShellPen.say(UnixTexts.DAY.with(this.desktop.prefs().dayOfWorld()));
        final float clockW = Math.max(LEAST_CLOCK, Math.max(pen.wide(clock, ShellPen.WORDS),
                pen.wide(day, ShellPen.TINY)));
        final int signs = (int) (end - 8 - clockW - SIGNS_W);
        final int ink = c.barInk();
        final boolean fresh = this.desktop.notices().unread() > 0;
        final boolean quiet = this.desktop.notices().quiet();
        this.sign(pen, "sound", sound(this.desktop), signs, y, ink, this.shell::sound);
        this.sign(pen, "network", network(this.desktop), signs + SIGN_STEP, y, this.desktop.onNetwork() ? ink
                : c.dim(), this.shell::network);
        this.sign(pen, "notices", quiet ? DroidixMarks.MOON : DroidixMarks.BELL, signs + 2 * SIGN_STEP, y,
                fresh ? c.accent() : ink, () -> this.shell.open(UnixShell.Pane.NOTICES));
        this.sign(pen, "status", UnixMarks.UP, signs + 3 * SIGN_STEP, y, ink,
                () -> this.shell.open(UnixShell.Pane.STATUS));
        pen.textTo(clock, end - 8, y + 5, ink, ShellPen.WORDS);
        pen.textTo(day, end - 8, y + 16, c.dim(), ShellPen.TINY);
        pen.hit("clock", end - 10 - clockW, y, clockW + 10, PANEL_H, () -> this.shell.open(UnixShell.Pane.CALENDAR));
        this.shell.signsAt(signs, signs + SIGN_STEP, this.before(pen, signs - 6, y + 1, ink));
    }

    private void sign(final UnixPen pen, final String id, final String[] mark, final int x, final int y,
                      final int ink, final Runnable pressed) {
        if (pen.over(x - 3, y + 5, SIGN_STEP, 16)) {
            pen.rect(x - 3, y + 5, SIGN_STEP, 16, pen.hover());
        }
        pen.glyph(mark, x, y + 13 - mark.length / 2.0F, ink);
        pen.hit(id, x - 3, y, SIGN_STEP, PANEL_H, pressed);
    }

    private void groups(final UnixPen pen, final int x, final int y) {
        final UnixInk.Colours c = pen.colours();
        final boolean searching = !this.desktop.start().searchText().isBlank();
        for (int i = 0; i < GROUPS.size(); i++) {
            final int which = i;
            final float at = y + 33 + i * GROUP_H;
            final boolean up = i == this.group && !searching;
            if (up || pen.over(x + 4, at - 1, 74, 13.33F)) {
                pen.rect(x + 4, at - 1, 74, 13.33F, up ? c.chosen() : pen.hover());
            }
            pen.text(pen.cut(ShellPen.say(GROUPS.get(i).name()), 68, ShellPen.SMALL), x + 9, at + 2.6F,
                    up ? c.onChosen() : c.ink(), ShellPen.SMALL);
            pen.hit("group." + i, x + 4, at - 1, 74, GROUP_H, () -> {
                this.group = which;
                this.desktop.start().searchAgain();
            });
        }
    }

    private void grid(final UnixPen pen, final int x, final int y) {
        final UnixInk.Colours c = pen.colours();
        final List<Launcher> all = this.listed();
        if (all.isEmpty()) {
            pen.textMid(ShellPen.say(this.desktop.start().searchText().isBlank() ? UnixTexts.NOTHING_HERE
                    : UnixTexts.NOTHING_FOUND), x + 174, y + 90, c.dim(), ShellPen.SMALL);
            return;
        }
        final int[] rows = this.rows();
        final int first = this.desktop.start().firstRow(rows[0], rows[1]) * COLUMNS;
        for (int i = first; i < Math.min(all.size(), first + COLUMNS * GRID_ROWS); i++) {
            final Launcher app = all.get(i);
            final float cx = x + 114 + (i - first) % COLUMNS * CELL_W;
            final float at = y + 35 + (i - first) / COLUMNS * CELL_H;
            // While something is typed, the first of what is found is the one Enter starts.
            final boolean next = i == 0 && !this.desktop.start().searchText().isBlank();
            if (next || pen.over(cx - 28, at - 3, 56, 42)) {
                pen.rect(cx - 28, at - 3, 56, 42, c.picked());
            }
            pen.named(app.programId(), this.desktop.icons(), app.label(), cx, at, LARGE_ICON, CELL_W - 4, c.ink());
            pen.hit("app." + app.programId(), cx - 28, at - 3, 56, 44, () -> this.shell.start(app));
        }
        this.thumb(pen, x + MENU_W - 5, y + 33, GRID_ROWS * CELL_H);
    }

    private void ways(final UnixPen pen, final int x, final int y) {
        final UnixInk.Colours c = pen.colours();
        final List<UnixShell.Way> all = List.of(
                new UnixShell.Way("lock", UnixMarks.LOCK, UnixTexts.LOCK, this.shell::lock),
                new UnixShell.Way("log_out", UnixMarks.LEAVE, UnixTexts.LOG_OUT, this.shell::logOut),
                new UnixShell.Way("restart", UnixMarks.TURN, UnixTexts.RESTART, this.shell::restart),
                new UnixShell.Way("shut_down", DroidixMarks.POWER, UnixTexts.SHUT_DOWN, this.shell::shutDown));
        final List<String> words = new ArrayList<>();
        float wide = 0;
        for (final UnixShell.Way way : all) {
            words.add(ShellPen.say(way.words()));
            wide += 11 + pen.wide(words.getLast(), ShellPen.SMALL);
        }
        // The four along the whole foot, as far apart as their words leave them.
        final float gap = Math.max(4, Math.min(24, (MENU_W - 28 - wide) / (all.size() - 1)));
        float at = x + 14;
        for (int i = 0; i < all.size(); i++) {
            final float each = 11 + pen.wide(words.get(i), ShellPen.SMALL);
            if (pen.over(at - 4, y + 4, each + 8, 15)) {
                pen.rect(at - 4, y + 4, each + 8, 15, pen.hover());
            }
            pen.glyph(all.get(i).mark(), at, y + 8, c.ink());
            pen.text(words.get(i), at + 11, y + 8, c.ink(), ShellPen.SMALL);
            pen.hit("way." + all.get(i).id(), at - 4, y + 2, each + 8, 18, all.get(i).pressed());
            at += each + gap;
        }
    }

    /** A group of Kickoff's: what it is called and the shelves it holds. */
    private record Group(TextKey name, List<UnixShelf> shelves) {

        private Group {
            shelves = List.copyOf(shelves);
        }

        private static Group of(final UnixShelf shelf) {
            return new Group(shelf.onPlasma(), List.of(shelf));
        }
    }
}
