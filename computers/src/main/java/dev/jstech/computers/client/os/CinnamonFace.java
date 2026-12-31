/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.ClientHosts;
import dev.jstech.computers.gui.TaskbarGroups;
import dev.jstech.computers.gui.UnixTheme;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.UnixTree;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * Cinnamon from the Standard on: the panel whole along the foot, with the menu's button, the programs kept on it, the
 * open windows by their names, the tray and the clock; the menu of three columns under a search; and the clock on the
 * desktop. The Exa makes all of it of glass and leaves the clock to the panel.
 */
@PaletteHolder
final class CinnamonFace extends UnixFace {

    /** The group the menu shows, by its place in {@link #groups}. */
    private int group;
    /** The program the pointer rests on or rested on last, which the foot of the menu tells about. */
    @Nullable
    private Entry told;

    private static final int PANEL_H = 24;
    private static final int GLASS_H = 25;
    private static final int LAUNCHERS = 34;
    private static final int LAUNCHER_W = 24;
    private static final int TASK_W = 104;
    private static final int LEAST_TASK = 26;
    private static final int TASK_GAP = 2;
    private static final int SIGNS_W = 66;
    private static final int SIGNS_STEP = 14;
    private static final int LEAST_CLOCK = 28;
    private static final int MENU_W = 300;
    private static final int MENU_H = 232;
    private static final int RAIL_W = 30;
    private static final int RAIL_STEP = 27;
    private static final float GROUP_H = 15.6F;
    private static final int LIST_X = 134;
    private static final int ROW_H = 22;
    private static final int LIST_ROWS = 7;
    private static final float SMALL_ICON = 16;
    private static final float ICON = 21.33F;
    private static final int CLOCK_W = 114;
    private static final int CLOCK_H = 58;
    private static final float CLOCK_SIZE = 2.67F;
    private static final ResourceLocation FILES =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "files");
    /** The programs down the menu's rail, of those there are. */
    private static final List<String> RAIL = List.of("fireferret", "software_manager", "settings", "command_prompt",
            "files");
    private static final List<UnixShelf> SHELVES = List.of(UnixShelf.UTILITIES, UnixShelf.GRAPHICS,
            UnixShelf.INTERNET, UnixShelf.OFFICE, UnixShelf.DEVELOPMENT, UnixShelf.MULTIMEDIA, UnixShelf.GAMES,
            UnixShelf.SYSTEM, UnixShelf.PREFERENCES);

    /** What is no theme's, {@code jsc:desktop/cinnamon_menu}: the groups' little squares, and the clock's plate. */
    private static final Palette<Signs> SIGNS = Palettes.declare(JsComputers.MODID, "desktop/cinnamon_menu",
            new Signs(0xFF6AA84A, 0xFFC88A2A, 0xFFA84A8A, 0xFF3A7AC0, 0xFFC0A02A, 0xFF5A5AC0, 0xFFC04A3A, 0xFFB05A9A,
                    0xFF7A7A7A, 0xFF4A9A9A, 0xFF8AB44A, 0xFF9A7A5A, 0xFFC03A2A, 0x70000000, 0xFFFFFFFF, 0xFFD8E8D0));
    private static final Palette<Signs> SIGNS_EXA = Palettes.declare(JsComputers.MODID, "desktop/cinnamon_menu_exa",
            new Signs(0xFF8AD45A, 0xFFE0A84A, 0xFFD06AB0, 0xFF5AA0E8, 0xFFE0C44A, 0xFF8A8AF0, 0xFFE86A5A, 0xFFC87AE0,
                    0xFFA0A8A4, 0xFF5AC8C0, 0xFFA8E06A, 0xFFC0A080, 0xFFFF9A80, 0x70000000, 0xFFFFFFFF, 0xFFD8E8D0));

    CinnamonFace(final DesktopState desktop, final UnixShell shell) {
        super(desktop, shell);
    }

    @Override
    int top() {
        return 0;
    }

    @Override
    int band() {
        return this.desktop.prefs().unixPanel().glass() ? GLASS_H : PANEL_H;
    }

    /** The desklet with the hour, in the corner of the wallpaper. */
    @Override
    void desk(final UnixPen pen, final int sw, final int sh) {
        if (pen.ink().glass()) {
            return;
        }
        final Signs s = SIGNS.get();
        final int x = sw - CLOCK_W - 12;
        pen.rect(x, 14, CLOCK_W, CLOCK_H, s.plate());
        final String clock = this.desktop.prefs().clockText();
        final float size = Math.min(CLOCK_SIZE, (CLOCK_W - 10) / Math.max(1.0F, pen.wide(clock, 1)));
        pen.textMid(clock, x + CLOCK_W / 2.0F, 14 + 8 + (CLOCK_SIZE - size) * 4, s.hour(), size);
        final Minecraft game = Minecraft.getInstance();
        final String day = ShellPen.say(UnixTexts.WEEKDAY_DAY.with(DroidixDesk.weekday(game.level == null ? 0
                : game.level.getDayTime()), this.desktop.prefs().dayOfWorld()));
        pen.textMid(pen.cut(day, CLOCK_W - 8, ShellPen.SMALL), x + CLOCK_W / 2.0F, 55, s.day(), ShellPen.SMALL);
    }

    @Override
    void bar(final UnixPen pen, final int sw, final int sh) {
        final UnixInk.Colours c = pen.colours();
        final int h = this.band();
        final int y = sh - h;
        pen.plate(0, y, sw, h, c.bar());
        if (pen.ink().glass()) {
            pen.light(0, y, sw, ShellPen.THIN);
        } else {
            pen.rect(0, y, sw, ShellPen.THIN, PagePen.mix(c.bar(), c.barInk(), 0.14));
        }
        this.button(pen, y, h);
        this.launchers(pen, y, h);
        this.tasks(pen, sw, y, h);
        this.tray(pen, sw, y, h);
    }

    @Override
    TaskStrip strip(final List<TaskbarGroups.Entry> entries, final int sw) {
        final int n = entries.size();
        final int[] x = new int[n];
        final int[] w = new int[n];
        int kept = 0;
        int open = 0;
        for (final TaskbarGroups.Entry entry : entries) {
            kept += entry.pinned() ? 1 : 0;
            open += entry.open() ? 1 : 0;
        }
        final int left = LAUNCHERS + kept * LAUNCHER_W + 4;
        final int right = this.shell.trayLeft() - 4;
        final int each = open == 0 ? 0 : Math.max(LEAST_TASK, Math.min(TASK_W, (right - left) / open - TASK_GAP));
        int pin = 0;
        int at = left;
        for (int i = 0; i < n; i++) {
            final TaskbarGroups.Entry entry = entries.get(i);
            if (entry.open()) {
                x[i] = at;
                w[i] = each;
                at += each + TASK_GAP;
            } else {
                x[i] = LAUNCHERS - 2 + pin * LAUNCHER_W;
                w[i] = LAUNCHER_W;
            }
            pin += entry.pinned() ? 1 : 0;
        }
        return new TaskStrip(entries, x, w, 0, 0, right);
    }

    @Override
    int[] menuAt(final int sw, final int sh) {
        return new int[] {2, Math.max(2, sh - this.band() - MENU_H - 2), MENU_W, MENU_H};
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
        this.rail(pen, x, y);
        this.search(pen, x + 38, y + 8, MENU_W - 46, 16, c.view(), c.accent(), c.ink(), c.dim(),
                ShellPen.say(UnixTexts.TYPE_TO_SEARCH_MORE));
        this.columns(pen, x, y);
        final List<Entry> all = this.entries();
        this.list(pen, x, y, all);
        pen.rect(x + LIST_X, y + MENU_H - 29, MENU_W - 142, ShellPen.THIN, c.line());
        final Entry shown = this.told != null ? this.told : all.isEmpty() ? null : all.getFirst();
        if (shown != null) {
            final String name = pen.cut(shown.name(), 140, ShellPen.SMALL);
            pen.bold(name, x + MENU_W - 9 - pen.boldWide(name, ShellPen.SMALL), y + MENU_H - 23, c.ink(),
                    ShellPen.SMALL);
            pen.textTo(pen.cut(shown.about(), MENU_W - 146, ShellPen.SMALL), x + MENU_W - 9, y + MENU_H - 12,
                    c.dim(), ShellPen.SMALL);
        }
    }

    @Override
    void opened() {
        this.group = 0;
        this.told = null;
    }

    @Override
    int[] rows() {
        return new int[] {this.entries().size(), LIST_ROWS};
    }

    @Override
    List<Launcher> listed() {
        final List<Launcher> out = new ArrayList<>();
        for (final Entry entry : this.entries()) {
            if (entry.app() != null) {
                out.add(entry.app());
            }
        }
        return out;
    }

    /* The menu's button: the distribution's mark, Mint's on its green square and Cinnamon's own on none's. */
    private void button(final UnixPen pen, final int y, final int h) {
        final UnixInk.Colours c = pen.colours();
        final boolean open = this.desktop.start().isOpen();
        if (open || pen.over(2, y + 2, 22, h - 4)) {
            pen.rect(2, y + 2, 22, h - 4, open ? c.picked() : pen.hover());
        }
        final UnixTheme theme = pen.ink().theme();
        final String[] own = theme == UnixTheme.MINT ? null : UnixMarks.of(theme);
        if (own != null) {
            pen.glyph(own, 6, y + h / 2.0F - own.length, c.accent(), 2);
        } else {
            pen.rect(5, y + h / 2.0F - 8, 16, 16, c.accent());
            pen.glyphMid(theme == UnixTheme.MINT ? UnixMarks.MINT : UnixMarks.CINNAMON, 13, y + h / 2.0F,
                    pen.ink().onAccent());
        }
        pen.hit("menu", 0, y, 26, h, this.desktop.start()::toggle);
    }

    /* The programs kept on the panel, which each open another window of theirs. */
    private void launchers(final UnixPen pen, final int y, final int h) {
        int at = LAUNCHERS;
        for (final TaskbarGroups.Entry entry : this.desktop.taskbar().entries()) {
            if (!entry.pinned()) {
                continue;
            }
            if (pen.over(at - 2, y + 2, LAUNCHER_W - 2, h - 4)) {
                pen.rect(at - 2, y + 2, LAUNCHER_W - 2, h - 4, pen.hover());
            }
            pen.icon(this.desktop.programIdFor(entry.key()), this.desktop.icons(), at, y + (h - SMALL_ICON) / 2,
                    SMALL_ICON);
            final int x = at;
            pen.hit("launch." + entry.key(), at - 2, y, LAUNCHER_W, h, () -> {
                if (this.shell.right()) {
                    this.press(entry, x, y);
                } else {
                    this.desktop.opener().runKeyed(entry.key());
                }
            });
            at += LAUNCHER_W;
        }
        if (at > LAUNCHERS) {
            pen.rect(at - 2, y + 4, ShellPen.THIN, h - 8, PagePen.mix(pen.colours().solid(), pen.colours().barInk(),
                    0.3));
        }
    }

    private void tasks(final UnixPen pen, final int sw, final int y, final int h) {
        final UnixInk.Colours c = pen.colours();
        final TaskStrip strip = this.desktop.taskbar().strip(sw);
        for (int i = 0; i < strip.entries().size(); i++) {
            final TaskbarGroups.Entry entry = strip.entries().get(i);
            final int x = strip.x()[i];
            final int w = strip.w()[i];
            if (!entry.open()) {
                continue;
            }
            if (x + w > strip.right()) {
                break;
            }
            final boolean front = entry.state() == TaskbarGroups.State.ACTIVE;
            final boolean away = entry.state() == TaskbarGroups.State.MINIMIZED;
            if (front || pen.over(x, y + 2, w, h - 4) || entry.key().equals(this.desktop.openTaskPopup())) {
                pen.rect(x, y + 2, w, h - 4, pen.hover());
            }
            if (front) {
                pen.light(x, y + h - 3.33F, w, ShellPen.EDGE);
            }
            pen.icon(this.desktop.programIdFor(entry.key()), this.desktop.icons(), x + 4, y + (h - SMALL_ICON) / 2,
                    SMALL_ICON);
            if (w > LEAST_TASK) {
                final boolean several = entry.windows() > 1;
                pen.text(pen.cut(this.desktop.taskbar().label(entry), w - (several ? 40 : 30), ShellPen.SMALL),
                        x + 25, y + h / 2.0F - 3, away ? c.dim() : c.barInk(), ShellPen.SMALL);
                if (several) {
                    pen.textTo(String.valueOf(entry.windows()), x + w - 4, y + h / 2.0F - 3, c.accent(),
                            ShellPen.SMALL);
                }
            }
            pen.hit("task." + entry.key(), x, y, w, h, () -> this.press(entry, x, y));
        }
    }

    private void tray(final UnixPen pen, final int sw, final int y, final int h) {
        final UnixInk.Colours c = pen.colours();
        final String clock = this.desktop.prefs().clockText();
        final float clockW = Math.max(LEAST_CLOCK, pen.wide(clock, ShellPen.WORDS));
        final int signs = (int) (sw - 10 - clockW - SIGNS_W);
        final int ink = c.barInk();
        final boolean fresh = this.desktop.notices().unread() > 0;
        this.sign(pen, "status", UnixMarks.STATUS, signs, y, h, ink, () -> this.shell.open(UnixShell.Pane.STATUS));
        this.sign(pen, "network", network(this.desktop), signs + SIGNS_STEP, y, h, this.desktop.onNetwork() ? ink
                : c.dim(), this.shell::network);
        this.sign(pen, "sound", sound(this.desktop), signs + 2 * SIGNS_STEP, y, h, ink, this.shell::sound);
        this.sign(pen, "notices", this.desktop.notices().quiet() ? DroidixMarks.MOON : DroidixMarks.BELL,
                signs + 3 * SIGNS_STEP, y, h, fresh ? c.accent() : ink,
                () -> this.shell.open(UnixShell.Pane.NOTICES));
        pen.textTo(clock, sw - 10, y + h / 2.0F - 4, ink, ShellPen.WORDS);
        pen.hit("clock", sw - 14 - clockW, y, clockW + 14, h, () -> this.shell.open(UnixShell.Pane.CALENDAR));
        this.shell.signsAt(signs + 2 * SIGNS_STEP, signs + SIGNS_STEP, this.before(pen, signs - 6, y, ink));
    }

    private void sign(final UnixPen pen, final String id, final String[] mark, final int x, final int y, final int h,
                      final int ink, final Runnable pressed) {
        if (pen.over(x - 3, y + 3, SIGNS_STEP, h - 6)) {
            pen.rect(x - 3, y + 3, SIGNS_STEP, h - 6, pen.hover());
        }
        pen.glyph(mark, x, y + h / 2.0F - mark.length / 2.0F, ink);
        pen.hit(id, x - 3, y, SIGNS_STEP, h, pressed);
    }

    private void rail(final UnixPen pen, final int x, final int y) {
        final UnixInk.Colours c = pen.colours();
        pen.rect(x, y, RAIL_W, MENU_H, pen.ink().glass() ? c.side() : PagePen.mix(c.side(), 0xFF << 24, 0.04));
        int at = y + 8;
        for (final String id : RAIL) {
            final Launcher app = this.desktop.catalogue().find(one -> one.programId() != null
                    && one.programId().getPath().equals(id));
            if (app == null) {
                continue;
            }
            if (pen.over(x + 2, at - 3, RAIL_W - 4, RAIL_STEP)) {
                pen.rect(x + 2, at - 3, RAIL_W - 4, RAIL_STEP, pen.hover());
                this.told = new Entry(app.label(), this.shell.about(app), app.programId(), app, () -> { });
            }
            pen.icon(app.programId(), this.desktop.icons(), x + 4.33F, at, ICON);
            pen.hit("rail." + id, x, at - 3, RAIL_W, RAIL_STEP, () -> this.shell.start(app));
            at += RAIL_STEP;
        }
        pen.rect(x + 6, y + MENU_H - 84, 18, ShellPen.THIN, c.line());
        final List<UnixShell.Way> ways = List.of(
                new UnixShell.Way("lock", UnixMarks.LOCK, UnixTexts.LOCK, this.shell::lock),
                new UnixShell.Way("log_out", UnixMarks.LEAVE, UnixTexts.LOG_OUT, this.shell::logOut),
                new UnixShell.Way("shut_down", DroidixMarks.POWER, UnixTexts.SHUT_DOWN, this.shell::shutDown));
        for (int i = 0; i < ways.size(); i++) {
            final UnixShell.Way way = ways.get(i);
            final float top = y + MENU_H - 78 + i * 25;
            pen.rect(x + 6, top, 18, 18, pen.ink().glass() || pen.ink().dark() ? c.card() : c.solid());
            if (pen.over(x + 6, top, 18, 18)) {
                pen.rect(x + 6, top, 18, 18, pen.hover());
                this.told = new Entry(ShellPen.say(way.words()), "", null, null, () -> { });
            }
            final String[] mark = way.mark();
            pen.glyph(mark, x + 15 - mark[0].length() / 2.0F * ShellPen.EDGE, top + 9 - mark.length / 2.0F
                    * ShellPen.EDGE, i == ways.size() - 1 ? this.signs().leave() : c.ink(), ShellPen.EDGE);
            pen.hit("way." + way.id(), x + 6, top, 18, 18, way.pressed());
        }
    }

    private void columns(final UnixPen pen, final int x, final int y) {
        final UnixInk.Colours c = pen.colours();
        final boolean searching = !this.desktop.start().searchText().isBlank();
        final List<Group> all = this.groups();
        for (int i = 0; i < all.size(); i++) {
            final int which = i;
            final float at = y + 30 + i * GROUP_H;
            final boolean up = i == this.group && !searching;
            if (up || pen.over(x + 36, at, 92, 14.6F)) {
                pen.rect(x + 36, at, 92, 14.6F, up ? c.picked() : pen.hover());
            }
            if (up) {
                if (pen.ink().glass()) {
                    pen.rect(x + 36, at, ShellPen.EDGE, 14.6F, c.accent());
                } else {
                    pen.frame(x + 36, at, 92, 14.6F, c.accent(), ShellPen.THIN);
                }
            }
            pen.rect(x + 41, at + 3.6F, 7.33F, 7.33F, all.get(i).sign());
            pen.text(pen.cut(ShellPen.say(all.get(i).name()), 74, ShellPen.SMALL), x + 53, at + 4, c.ink(),
                    ShellPen.SMALL);
            pen.hit("group." + i, x + 36, at, 92, GROUP_H, () -> {
                this.group = which;
                this.told = null;
                this.desktop.start().searchAgain();
            });
        }
    }

    private void list(final UnixPen pen, final int x, final int y, final List<Entry> all) {
        final UnixInk.Colours c = pen.colours();
        if (all.isEmpty()) {
            pen.textMid(ShellPen.say(this.desktop.start().searchText().isBlank() ? UnixTexts.NOTHING_HERE
                    : UnixTexts.NOTHING_FOUND), x + 213, y + 90, c.dim(), ShellPen.SMALL);
            return;
        }
        final int first = this.desktop.start().firstRow(all.size(), LIST_ROWS);
        final boolean searching = !this.desktop.start().searchText().isBlank();
        for (int i = first; i < Math.min(all.size(), first + LIST_ROWS); i++) {
            final Entry entry = all.get(i);
            final float at = y + 30 + (i - first) * ROW_H;
            final boolean over = pen.over(x + LIST_X, at, MENU_W - 142, 20);
            if (over) {
                this.told = entry;
            }
            final boolean lit = over || searching && i == 0;
            if (lit) {
                pen.rect(x + LIST_X, at, MENU_W - 142, 20, pen.ink().glass() ? c.picked() : c.accent());
                if (pen.ink().glass()) {
                    pen.light(x + LIST_X, at + 19.33F, MENU_W - 142, ShellPen.THIN);
                }
            }
            pen.icon(entry.icon(), this.desktop.icons(), x + 138, at + 2, SMALL_ICON);
            pen.text(pen.cut(entry.name(), MENU_W - 172, ShellPen.SMALL), x + 160, at + 6.6F, lit
                    && !pen.ink().glass() ? pen.ink().onAccent() : c.ink(), ShellPen.SMALL);
            pen.hit("app." + (entry.app() == null ? entry.name() : entry.app().programId()), x + LIST_X, at,
                    MENU_W - 142, ROW_H, entry.pressed());
        }
        this.thumb(pen, x + MENU_W - 6, y + 30, LIST_ROWS * ROW_H - 2);
    }

    /* The groups there is something in, all of them first and the places and the files opened lately last. */
    private List<Group> groups() {
        final Signs s = this.signs();
        final List<Group> out = new ArrayList<>();
        out.add(new Group(UnixTexts.ALL_APPLICATIONS, s.all(), null));
        final int[] colours = {s.accessories(), s.graphics(), s.internet(), s.office(), s.programming(), s.sound(),
            s.games(), s.administration(), s.preferences()};
        for (int i = 0; i < SHELVES.size(); i++) {
            if (!UnixShelf.on(this.desktop.launcherList(), List.of(SHELVES.get(i))).isEmpty()) {
                out.add(new Group(SHELVES.get(i).onCinnamon(), colours[i], SHELVES.get(i)));
            }
        }
        out.add(new Group(UnixTexts.PLACES, s.places(), null));
        out.add(new Group(UnixTexts.RECENT_FILES, s.recent(), null));
        return out;
    }

    /* What the list shows: what was typed, or the group chosen, by name. */
    private List<Entry> entries() {
        if (!this.desktop.start().searchText().isBlank()) {
            return this.programs(this.desktop.start().filtered());
        }
        final List<Group> all = this.groups();
        final Group now = all.get(Math.min(this.group, all.size() - 1));
        if (now.name() == UnixTexts.PLACES) {
            return this.places();
        }
        if (now.name() == UnixTexts.RECENT_FILES) {
            return this.recent();
        }
        return this.programs(now.shelf() == null ? UnixShelf.byName(this.desktop.launcherList())
                : UnixShelf.on(this.desktop.launcherList(), List.of(now.shelf())));
    }

    private List<Entry> programs(final List<Launcher> some) {
        final List<Entry> out = new ArrayList<>();
        for (final Launcher app : some) {
            out.add(new Entry(app.label(), this.shell.about(app), app.programId(), app, () -> this.shell.start(app)));
        }
        return out;
    }

    private List<Entry> places() {
        final List<Entry> out = new ArrayList<>();
        final UnixTree tree = ClientHosts.at(this.desktop.hostPos()) instanceof IOsHost machine
                && machine.installedOs() != null
                ? UnixTree.of(machine.installedOs().platform(), machine.installedOs().familyRank())
                : UnixTree.HOME_AND_MEDIA;
        out.add(this.place(UnixTexts.HOME, tree.homePath()));
        out.add(this.place(FilesTexts.FOLDER_DESKTOP, tree.desktopPath()));
        out.add(this.place(FilesTexts.FOLDER_DOCUMENTS, tree.documentsPath()));
        out.add(this.place(FilesTexts.FOLDER_DOWNLOADS, tree.homePath() + "/Downloads"));
        out.add(this.place(FilesTexts.FOLDER_MUSIC, tree.musicPath()));
        out.add(this.place(FilesTexts.FOLDER_PICTURES, tree.picturesPath()));
        out.add(this.place(FilesTexts.FOLDER_VIDEOS, tree.videosPath()));
        out.add(new Entry(ShellPen.say(UnixTexts.TRASH), "", UnixShell.TRASH, null, () -> {
            this.desktop.start().close();
            this.desktop.openTrash();
        }));
        return out;
    }

    private Entry place(final TextKey name, final String folder) {
        return new Entry(ShellPen.say(name), folder, FILES, null, () -> {
            this.desktop.start().close();
            this.desktop.opener().openFolder(folder);
        });
    }

    private List<Entry> recent() {
        final List<Entry> out = new ArrayList<>();
        for (final String path : ExplorerHome.recentFiles(this.desktop.hostPos())) {
            final String program = this.desktop.opener().openerOf(path);
            out.add(new Entry(path.substring(path.lastIndexOf('/') + 1), path, program.isEmpty() ? null
                    : ResourceLocation.tryParse(program), null, () -> {
                        this.desktop.start().close();
                        this.desktop.opener().openFile(path);
                    }));
        }
        return out;
    }

    private Signs signs() {
        return (this.desktop.prefs().unixPanel().glass() ? SIGNS_EXA : SIGNS).get();
    }

    /** One group of the menu: what it is called, its square's colour and its shelf, or null for one of its own. */
    private record Group(TextKey name, int sign, @Nullable UnixShelf shelf) {
    }

    /** One row of the menu: its name, the line about it, its icon, the program it is, or null, and what it does. */
    private record Entry(String name, String about, @Nullable ResourceLocation icon, @Nullable Launcher app,
                         Runnable pressed) {
    }

    /**
     * The menu's groups by their squares, in the menu's order; the sign that turns the machine off; and the clock on
     * the desktop, its plate, the hour and the day.
     */
    private record Signs(int all, int accessories, int graphics, int internet, int office, int programming, int sound,
                         int games, int administration, int preferences, int places, int recent, int leave, int plate,
                         int hour, int day) {
    }
}
