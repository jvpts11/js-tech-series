/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.SettingsOutline;
import dev.jstech.computers.gui.SettingsSubject;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.operation.payload.SettingsSnapshotPayload;
import dev.jstech.computers.os.PanelStyle;
import dev.jstech.computers.os.autopilot.Autopilot;
import dev.jstech.computers.program.Accents;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.guide.TextTable;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * The settings with everything in a list beside the page: Frames 10's with its home of pages, Frames 11's and 12's
 * under the player's name, GNOME's, KDE's in groups with its tabs and its Apply, quinceOS's in colour, Droidix's with
 * what each holds told under it, ChromoOS's, and whatever has none of its own.
 */
final class ListSettings extends SettingsFace {

    private final Rail rail;

    private static final int HOME_COLUMNS = 4;
    private static final int HOME_CELL_H = 62;
    private static final int TAB_H = 20;
    private static final int FOOT_H = 26;
    private static final int PREVIEW_W = 138;
    private static final int PREVIEW_H = 86;
    private static final int CARD_GAP = 6;
    private static final String[] HOUSE = {"..X..", ".XXX.", "XXXXX", ".X.X.", ".X.X."};
    private static final String[] BEYOND = {"X..", ".X.", "..X", ".X.", "X.."};
    private static final String[] LINES = {"XXXXX", ".....", "XXXXX", ".....", "XXXXX"};

    ListSettings(final SettingsApp window) {
        super(window);
        this.rail = Rail.of(window.outline());
        if (this.rail == Rail.KDE) {
            window.machine().holdChanges();
        }
    }

    @Override
    int[] size() {
        return new int[] {this.rail.windowW, this.rail.windowH};
    }

    @Override
    boolean hasHome() {
        return this.rail == Rail.TEN || this.rail == Rail.TWELVE;
    }

    @Override
    int partOf(final SettingsOutline.Entry entry, final SettingsSubject subject) {
        if (this.rail == Rail.KDE) {
            return place(entry, subject);
        }
        // Personalize shows its own first page for how the desk looks, and a page apart for each of the rest.
        final boolean apart = this.rail == Rail.ELEVEN && entry.indexOf(SettingsSubject.BACKGROUND) >= 0
                && subject != SettingsSubject.BACKGROUND && subject != SettingsSubject.LOOK;
        return apart ? place(entry, subject) + 1 : 0;
    }

    @Override
    void draw(final PagePen pen, final int x, final int y, final int w, final int h) {
        final SettingsOutline.Entry open = this.window.entry();
        pen.fill(x, y, w, h, this.rail.has(Trait.WHITE) ? pen.page() : pen.skin().panelBg());
        if (open == null && this.rail == Rail.TEN) {
            this.pages(pen, x, y, w, h);
            return;
        }
        this.rail(pen, x, y, h);
        final int px = x + this.rail.wide + this.rail.gap;
        final int pw = w - this.rail.wide - this.rail.gap - 6;
        if (open == null) {
            this.cards(pen, px, y + 8, pw, h - 8);
            return;
        }
        final String title = PagePen.say(open.name());
        if (this.rail == Rail.KDE) {
            this.tabbed(pen, open, x + this.rail.wide + 1, y, w - this.rail.wide - 1, h);
        } else if (this.rail == Rail.ELEVEN && open.indexOf(SettingsSubject.BACKGROUND) >= 0) {
            this.personalize(pen, open, px, y, pw, h);
        } else {
            this.page(pen, px, y + 6, pw, h - 8, open.id(), title, parts(open), true);
        }
    }

    @Override
    boolean title(final PagePen pen, final int x, final int y, final int w, final int end) {
        if (this.rail != Rail.GNOME && this.rail != Rail.QUINCE) {
            return false;
        }
        final int tall = pen.skin().titleHeight();
        final SettingsOutline.Entry open = this.window.entry();
        if (this.rail == Rail.GNOME && pen.skin().unixInk() == null) {
            return false;
        }
        pen.fill(x, y, this.rail.wide, tall, this.ground(pen));
        if (this.rail == Rail.GNOME) {
            pen.fill(x + this.rail.wide, y, 1, tall, pen.line());
            final String name = PagePen.say(SettingsTexts.TITLE);
            pen.strong(name, x + (this.rail.wide - pen.strongW(name)) / 2, y + 8, pen.skin().titleText());
            pen.glyph(LINES, x + this.rail.wide - 14, y + 9, pen.skin().titleText());
            if (open != null) {
                final String page = PagePen.say(open.name());
                pen.strong(page, x + this.rail.wide + (w - this.rail.wide - pen.strongW(page)) / 2, y + 8,
                        pen.skin().titleText());
            }
        } else {
            pen.fill(x + this.rail.wide, y, w - this.rail.wide, tall, pen.skin().panelBg());
        }
        return true;
    }

    /** The list: who is at the screen, the search, and the entries in their groups. */
    private void rail(final PagePen pen, final int x, final int y, final int h) {
        final int wide = this.rail.wide;
        pen.fill(x, y, wide, h, this.ground(pen));
        if (this.rail.has(Trait.RULED)) {
            pen.fill(x + wide, y, 1, h, pen.line());
        }
        int at = y + 6;
        if (this.rail == Rail.TEN) {
            if (pen.over(x, at - 2, wide, 14)) {
                pen.fill(x, at - 2, wide, 14, pen.skin().listHover());
            }
            pen.glyph(HOUSE, x + 10, at + 2, pen.ink());
            pen.small(PagePen.say(SettingsTexts.HOME), x + 24, at + 2, pen.ink());
            pen.spot("home", x, at - 2, wide, 14, this.window::home);
            at += 16;
        }
        if (this.rail.has(Trait.PLAYER)) {
            final int side = this.rail == Rail.QUINCE ? 16 : 24;
            player(pen, x + 11, at + 2, side);
            pen.strong(pen.cut(SettingsContents.player(), wide - side - 24), x + side + 18, at + (side == 24 ? 5 : 3),
                    pen.ink());
            Texts.scaled(pen.graphics(), pen.font(), Texts.clip(pen.font(), PagePen.say(SettingsTexts.LOCAL_ACCOUNT),
                    Math.round((wide - side - 22) / 0.67F)), x + side + 18, at + (side == 24 ? 16 : 12), 0.67F,
                    pen.dim());
            at += side + 8;
        }
        if (this.rail.has(Trait.FINDS)) {
            this.window.search().render(pen, x + 8, at, wide - 16);
            at += PagePen.BUTTON_H + 6;
        }
        if (this.rail == Rail.TWELVE) {
            at = this.home(pen, x, at);
        }
        final String page = "rail";
        final int room = y + h - at;
        final SettingsHands hands = this.window.hands();
        final int scrolled = hands.scrolled(page);
        this.window.cut(pen, x, at, wide, room);
        int row = at - scrolled;
        for (final SettingsOutline.Group group : this.window.outline().groups()) {
            final List<SettingsOutline.Entry> shown = group.entries().stream().filter(one -> this.finds(one)
                    && !parts(one).isEmpty()).toList();
            if (shown.isEmpty()) {
                continue;
            }
            if (group.name() != null) {
                Texts.scaled(pen.graphics(), pen.font(), PagePen.say(group.name()), x + 8, row + 2, 0.67F, pen.dim());
                row += 9;
            }
            for (final SettingsOutline.Entry entry : shown) {
                this.entry(pen, entry, x, row);
                row += this.rail.rowH;
            }
            row += 4;
        }
        this.window.uncut(pen);
        this.window.scrolls(pen, page, x, at, wide, room, row + scrolled - at);
    }

    private void entry(final PagePen pen, final SettingsOutline.Entry entry, final int x, final int y) {
        final int wide = this.rail.wide;
        final int tall = this.rail.rowH - 1;
        final boolean on = entry == this.window.entry();
        final int in = this.rail.inset;
        final int ink = this.ground(pen, x + in, y, wide - 2 * in, tall, on);
        int textX = x + 10;
        if (this.rail == Rail.QUINCE) {
            pen.fill(x + 11, y + (tall - 13) / 2, 13, 13, QuinceTiles.of(entry.id()));
            final String[] mark = QuinceTiles.mark(entry.icon());
            pen.glyph(mark, x + 11 + (13 - mark[0].length()) / 2, y + (tall - mark.length) / 2,
                    0xFF << 24 | 0xFFFFFF);
            textX = x + 30;
        } else if (this.rail == Rail.DROIDIX) {
            // Droidix marks each with a line of light round a dark tile rather than with a picture.
            final int light = QuinceTiles.light(entry.id());
            final int at = y + (tall - 15) / 2;
            pen.fill(x + 8, at, 15, 15, PagePen.mix(this.ground(pen), light, 0.12));
            pen.outline(x + 8, at, 15, 15, PagePen.mix(this.ground(pen), light, 0.45));
            final String[] mark = QuinceTiles.mark(entry.icon());
            pen.glyph(mark, x + 8 + (15 - mark[0].length()) / 2, at + (15 - mark.length) / 2, light);
            textX = x + 29;
        } else if (this.rail.iconSide > 0) {
            icon(pen, entry.icon(), x + this.rail.iconX, y + (tall - this.rail.iconSide) / 2.0F, this.rail.iconSide);
            textX = x + this.rail.iconX + Math.round(this.rail.iconSide) + 6;
        }
        final String name = pen.cut(PagePen.say(entry.name()), x + wide - textX - 6);
        if (this.rail == Rail.DROIDIX) {
            pen.small(name, textX, y + 4, ink);
            Texts.scaled(pen.graphics(), pen.font(), Texts.clip(pen.font(), this.told(entry),
                    Math.round((x + wide - textX - 4) / 0.67F)), textX, y + 14, 0.67F, pen.dim());
        } else {
            pen.small(name, textX, y + (tall - 6) / 2, ink);
        }
        if (this.rail == Rail.KDE) {
            pen.glyph(BEYOND, x + wide - 11, y + (tall - 5) / 2, on ? ink : pen.dim());
        }
        pen.spot("entry." + entry.id(), x, y, wide, tall, () -> this.window.open(entry, 0));
    }

    /** The ground of a row, chosen or not; gives the ink that is read on it. */
    private int ground(final PagePen pen, final int x, final int y, final int w, final int h, final boolean on) {
        if (!on) {
            if (pen.over(x, y, w, h)) {
                pen.fill(x, y, w, h, pen.skin().listHover());
            }
            return pen.ink();
        }
        if (this.rail == Rail.QUINCE) {
            pen.fill(x, y, w, h, pen.accent());
            return UnixInk.onColour(pen.accent());
        }
        if (this.rail.has(Trait.STRIPED)) {
            pen.fill(x, y, w, h, PagePen.mix(this.ground(pen), pen.accent(), 0.10));
            pen.fill(x, y + 4, 2, h - 8, pen.accent());
            return pen.ink();
        }
        pen.fill(x, y, w, h, pen.skin().listSelect());
        return pen.skin().listRowText(true);
    }

    private int ground(final PagePen pen) {
        final UnixInk ink = pen.skin().unixInk();
        return ink == null || this.rail.has(Trait.WHITE) ? pen.skin().windowBg() : ink.colours().side();
    }

    /** Frames 12's way home, the first of its list. */
    private int home(final PagePen pen, final int x, final int y) {
        final int tall = this.rail.rowH - 1;
        final int ink = this.ground(pen, x + this.rail.inset, y, this.rail.wide - 2 * this.rail.inset, tall,
                this.window.entry() == null);
        icon(pen, "home", x + this.rail.iconX, y + (tall - this.rail.iconSide) / 2.0F, this.rail.iconSide);
        pen.small(PagePen.say(SettingsTexts.HOME), x + this.rail.iconX + Math.round(this.rail.iconSide) + 6,
                y + (tall - 6) / 2, ink);
        pen.spot("home", x, y, this.rail.wide, tall, this.window::home);
        return y + this.rail.rowH;
    }

    /** Frames 10's home: every page, its picture over its name and a line on what it holds. */
    private void pages(final PagePen pen, final int x, final int y, final int w, final int h) {
        final String title = PagePen.say(SettingsTexts.FRAMES_SETTINGS);
        Texts.scaled(pen.graphics(), pen.font(), title, x + (w - Math.round(pen.font().width(title) * 1.33F)) / 2,
                y + 14, 1.33F, pen.ink());
        this.window.search().render(pen, x + w / 2 - 75, y + 34, 150);
        final List<SettingsOutline.Entry> shown = this.window.outline().entries().stream().filter(this::finds)
                .toList();
        final int cell = (w - 20) / HOME_COLUMNS;
        for (int i = 0; i < shown.size(); i++) {
            final SettingsOutline.Entry entry = shown.get(i);
            final int cx = x + 10 + i % HOME_COLUMNS * cell;
            final int cy = y + 58 + i / HOME_COLUMNS * HOME_CELL_H;
            if (cy + HOME_CELL_H > y + h + 6) {
                break;
            }
            if (pen.over(cx, cy, cell - 2, HOME_CELL_H - 4)) {
                pen.fill(cx, cy, cell - 2, HOME_CELL_H - 4, pen.skin().listHover());
            }
            icon(pen, entry.icon(), cx + cell / 2.0F - 11, cy + 4, 21.33F);
            pen.smallMid(pen.cut(PagePen.say(entry.name()), cell - 4), cx + cell / 2, cy + 30, pen.ink());
            final List<String> about = TextTable.wrap(PagePen.say(SettingsContents.about(entry.id())),
                    Math.round((cell - 6) / 0.67F), pen.font()::width);
            for (int j = 0; j < Math.min(2, about.size()); j++) {
                Texts.scaled(pen.graphics(), pen.font(), about.get(j),
                        cx + (cell - Math.round(pen.font().width(about.get(j)) * 0.67F)) / 2, cy + 41 + j * 8, 0.67F,
                        pen.dim());
            }
            pen.spot("entry." + entry.id(), cx, cy, cell - 2, HOME_CELL_H - 4, () -> this.window.open(entry, 0));
        }
    }

    /** Frames 12's home: the machine, the Autopilot, the network, the disks and the look, a card each. */
    private void cards(final PagePen pen, final int x, final int y, final int w, final int h) {
        final SettingsSnapshotPayload data = this.window.machine().data();
        Texts.scaled(pen.graphics(), pen.font(), PagePen.say(SettingsTexts.HOME), x, y, 1.67F, pen.ink());
        if (data == null) {
            return;
        }
        int at = y + 22;
        pen.card(x, at, w, 50);
        icon(pen, "system", x + 12, at + 9, 32);
        final String name = data.computerName().isEmpty() ? PagePen.say(SettingsTexts.UNNAMED) : data.computerName();
        Texts.scaled(pen.graphics(), pen.font(), Texts.clip(pen.font(), name, Math.round((w - 140) / 1.33F)), x + 56,
                at + 13, 1.33F, pen.ink());
        pen.small(pen.cut(data.osLabel(), w - 130), x + 56, at + 29, pen.dim());
        final String rename = PagePen.say(SettingsTexts.RENAME);
        pen.button("rename", x + w - pen.smallW(rename) - 24, at + 18, pen.smallW(rename) + 14, rename, false,
                this.window.contents()::rename);
        at += 50 + CARD_GAP;
        final int half = (w - CARD_GAP) / 2;
        final DesktopState desktop = DesktopScreen.current();
        final int tops = desktop == null ? 0 : FramesAutopilot.tops(desktop);
        this.card(pen, "autopilot", x, at, half, 52);
        final boolean enough = tops >= Autopilot.LEAST_TOPS;
        pen.small(pen.cut(PagePen.say(enough ? SettingsTexts.FULL_LOOK.with(tops)
                : SettingsTexts.NEEDS_TOPS.with(Autopilot.LEAST_TOPS)), half - 20), x + 10, at + 23,
                enough ? NetManagerPalette.get().good() : pen.dim());
        final boolean flies = desktop != null && FramesAutopilot.on(desktop);
        pen.small(PagePen.say(flies ? SettingsTexts.ON : SettingsTexts.OFF), x + 10, at + 37, pen.ink());
        if (enough) {
            final int sx = x + 28;
            pen.skin().switchControl(pen.graphics(), sx, at + 35, 20, 10, flies, pen.over(x + 8, at + 33, 44, 14));
            pen.spot("home.autopilot", x + 8, at + 33, 44, 14, () -> FramesAutopilot.turn(desktop, !flies));
        }
        this.card(pen, "network", x + half + CARD_GAP, at, half, 52);
        pen.small(pen.cut(this.window.contents().told(SettingsSubject.NETWORK), half - 20), x + half + CARD_GAP + 10,
                at + 24, pen.ink());
        this.window.machine().askAddress();
        if (this.window.machine().address() != null) {
            pen.small(pen.cut(this.window.machine().address().ipv4(), half - 20), x + half + CARD_GAP + 10, at + 37,
                    pen.dim());
        }
        at += 52 + CARD_GAP;
        this.card(pen, "storage", x, at, half, 60);
        long used = 0;
        long whole = 0;
        for (final SettingsSnapshotPayload.DiskUse disk : data.disks()) {
            used += disk.usedMb();
            whole += disk.capMb();
        }
        pen.bar(x + 10, at + 27, half - 20, 5, whole > 0 ? (int) (100 * used / whole) : 0, pen.accent());
        pen.small(pen.cut(PagePen.say(SettingsTexts.USED_OF.with(DiskSpec.sizeLabel(used), DiskSpec.sizeLabel(whole))),
                half - 20), x + 10, at + 40, pen.dim());
        final int right = x + half + CARD_GAP;
        this.card(pen, "personalize", right, at, half, 60);
        for (int i = 0; i < 2; i++) {
            final boolean dark = i == 1;
            final int bx = right + 10 + i * 56;
            pen.fill(bx, at + 22, 50, 22, dark ? 0xFF << 24 | 0x1D2230 : 0xFF << 24 | 0xE8EEFA);
            pen.outline(bx, at + 22, 50, 22, this.window.machine().dark() == dark ? pen.accent() : pen.line());
            pen.small(PagePen.say(dark ? SettingsTexts.DARK : SettingsTexts.LIGHT), bx, at + 49, pen.ink());
            pen.spot(dark ? "home.dark" : "home.light", bx, at + 22, 50, 34, () -> this.window.machine().set(
                    MachineSettings.DARK, dark ? MachineSettings.ON : MachineSettings.OFF));
        }
        at += 60 + CARD_GAP;
        if (at + 34 <= y + h) {
            this.card(pen, "updates", x, at, w, 34);
            final int newer = this.window.machine().updates().size();
            pen.small(newer == 0 ? PagePen.say(SettingsTexts.UP_TO_DATE) : PagePen.say((newer == 1
                    ? SettingsTexts.UPDATES_ONE : SettingsTexts.UPDATES_MANY).with(newer)), x + 10, at + 21,
                    newer == 0 ? pen.dim() : pen.accent());
        }
    }

    /** A card of the home, which opens what it is about. */
    private void card(final PagePen pen, final String id, final int x, final int y, final int w, final int h) {
        for (final SettingsOutline.Entry entry : this.window.outline().entries()) {
            final boolean storage = id.equals("storage") && entry.indexOf(SettingsSubject.STORAGE) >= 0;
            if (entry.id().equals(id) || storage) {
                pen.card(x, y, w, h);
                icon(pen, storage ? "disks" : entry.icon(), x + 9, y + 5, 10.67F);
                pen.small(PagePen.say(storage ? SettingsSubject.STORAGE.title() : entry.name()), x + 23, y + 8,
                        pen.ink());
                pen.spot("card." + id, x, y, w, 20, () -> this.window.open(entry, 0));
                return;
            }
        }
    }

    /** Frames 11's Personalize: the desk as it is, the wallpapers in little, and a row for each part under them. */
    private void personalize(final PagePen pen, final SettingsOutline.Entry entry, final int x, final int y,
                             final int w, final int h) {
        final List<SettingsOutline.Part> parts = parts(entry);
        if (this.window.part() > 0) {
            // A row was opened: its part alone, under the way back to the rest.
            final SettingsOutline.Part part = parts.get(Math.min(this.window.part() - 1, parts.size() - 1));
            final String back = PagePen.say(entry.name());
            final int wide = pen.headlineW(back);
            pen.headline(back, x, y + 8, pen.over(x, y + 6, wide, 14) ? pen.ink() : pen.dim());
            pen.spot("back", x, y + 4, wide + 4, 18, () -> this.window.open(entry, 0));
            pen.glyph(BEYOND, x + wide + 7, y + 11, pen.dim());
            pen.headline(PagePen.say(part.name()), x + wide + 17, y + 8, pen.ink());
            this.page(pen, x, y + 28, w, h - 30, entry.id() + "." + this.window.part(), "", List.of(part), false);
            return;
        }
        final MachineSettings machine = this.window.machine();
        final DesktopState desktop = DesktopScreen.current();
        Texts.scaled(pen.graphics(), pen.font(), PagePen.say(entry.name()), x, y + 8, 1.67F, pen.ink());
        final IWallpaper now = desktop == null ? null : WallpaperPainter.of(desktop, machine.wallpaper());
        final int top = y + 28;
        if (now != null) {
            now.swatch(pen.graphics(), x, top, PREVIEW_W, PREVIEW_H);
        }
        pen.fill(x + 34, top + 14, 72, 46, pen.page());
        pen.fill(x + 34, top + 14, 72, 8, pen.skin().windowBg());
        pen.fill(x + 40, top + 28, 40, 4, pen.accent());
        pen.fill(x + 40, top + 36, 58, 3, pen.line());
        pen.fill(x + 40, top + 43, 50, 3, pen.line());
        pen.fill(x, top + PREVIEW_H - 8, PREVIEW_W, 8, desktop == null ? pen.dim() : desktop.themeColours().taskbar());
        final int tx = x + PREVIEW_W + 12;
        final int step = Math.max(30, (w - PREVIEW_W - 16) / 3);
        pen.small(PagePen.say(SettingsTexts.PICK_THEME), tx, top, pen.ink());
        final List<String> ids = new ArrayList<>();
        ids.add("");
        WallpaperShelf.offered(desktop == null ? PanelStyle.FRAMES_11 : desktop.panelStyle(), "").stream().limit(5)
                .forEach(one -> ids.add(one.id()));
        for (int i = 0; i < ids.size(); i++) {
            final String id = ids.get(i);
            final int bx = tx + i % 3 * step;
            final int by = top + 11 + i / 3 * 38;
            final int bw = step - 5;
            if (id.equals(machine.wallpaper())) {
                pen.fill(bx - 2, by - 2, bw + 4, 38, pen.accent());
            }
            final IWallpaper own = id.isEmpty() && desktop != null ? WallpaperPainter.of(desktop, "")
                    : WallpaperShelf.byId(id);
            if (own != null) {
                own.swatch(pen.graphics(), bx, by, bw, 34);
            }
            pen.spot("wallpaper." + i, bx, by, bw, 34, () -> machine.set(MachineSettings.WALLPAPER, id));
        }
        int at = top + PREVIEW_H + 10;
        final int room = y + h - at;
        final int tall = Math.min(32, room / Math.max(1, parts.size()));
        for (int i = 0; i < parts.size(); i++) {
            final int nth = i + 1;
            final SettingsSubject subject = parts.get(i).subject();
            pen.card(x, at, w - 4, tall - 3);
            icon(pen, subject.icon(), x + 8, at + (tall - 3 - 12) / 2.0F, 12);
            final String name = PagePen.say(parts.get(i).name());
            final boolean two = tall >= 26;
            pen.small(name, x + 28, two ? at + 6 : at + (tall - 9) / 2, pen.ink());
            if (two) {
                Texts.scaled(pen.graphics(), pen.font(), PagePen.say(told(subject)), x + 28, at + 17, 0.67F,
                        pen.dim());
            }
            if (subject == SettingsSubject.LOOK) {
                final List<Integer> accents = Accents.PALETTE.get().all();
                for (int j = 0; j < Math.min(5, accents.size()); j++) {
                    pen.fill(x + w / 2 + j * 11, at + (tall - 12) / 2, 9, 9, 0xFF << 24 | accents.get(j));
                }
            }
            pen.smallTo(pen.cut(this.now(subject), w / 2 - 20), x + w - 22, at + (tall - 9) / 2, pen.dim());
            pen.glyph(BEYOND, x + w - 15, at + (tall - 8) / 2, pen.dim());
            pen.spot("part." + subject.serializedName(), x, at, w - 4, tall - 3, () -> this.window.open(entry, nth));
            at += tall;
        }
    }

    /** What a part of Personalize sets. */
    private static TextKey told(final SettingsSubject subject) {
        return switch (subject) {
            case LOOK -> SettingsTexts.COLOURS_TOLD;
            case TASKBAR -> SettingsTexts.TASKBAR_TOLD;
            case CLOCK -> SettingsTexts.CLOCK_TOLD;
            case EFFECTS -> SettingsTexts.EFFECTS_TOLD;
            default -> SettingsTexts.BACKGROUND_TOLD;
        };
    }

    /** What a part of Personalize is set to, in a word. */
    private String now(final SettingsSubject subject) {
        final MachineSettings machine = this.window.machine();
        return PagePen.say(switch (subject) {
            case LOOK -> machine.dark() ? SettingsTexts.DARK : SettingsTexts.LIGHT;
            case TASKBAR -> machine.centred() ? SettingsTexts.CENTER : SettingsTexts.LEFT;
            case CLOCK -> machine.halfDay() ? SettingsTexts.HOUR_12 : SettingsTexts.HOUR_24;
            case EFFECTS -> machine.effects().off().isEmpty() ? SettingsTexts.ON : SettingsTexts.SOME;
            default -> machine.wallpaper().isEmpty() ? SettingsTexts.AS_IT_CAME : SettingsTexts.PICTURE;
        });
    }

    /** KDE's page: its parts in tabs along the top, and at the foot what to do with what was changed. */
    private void tabbed(final PagePen pen, final SettingsOutline.Entry entry, final int x, final int y, final int w,
                        final int h) {
        final List<SettingsOutline.Part> parts = parts(entry);
        final int chosen = Math.min(this.window.part(), parts.size() - 1);
        int top = y + 8;
        if (parts.size() > 1) {
            int tx = x + 8;
            for (int i = 0; i < parts.size(); i++) {
                final int nth = i;
                final String name = PagePen.say(parts.get(i).name());
                final int wide = pen.smallW(name) + 12;
                pen.small(name, tx + 6, y + 8, i == chosen || pen.over(tx, y, wide, TAB_H) ? pen.ink() : pen.dim());
                if (i == chosen) {
                    pen.fill(tx, y + TAB_H - 2, wide, 2, pen.accent());
                }
                pen.spot("tab." + parts.get(i).subject().serializedName(), tx, y, wide, TAB_H,
                        () -> this.window.open(entry, nth));
                tx += wide + 4;
            }
            pen.fill(x, y + TAB_H, w, 1, pen.line());
            top = y + TAB_H + 8;
        }
        this.page(pen, x + 10, top, w - 14, y + h - FOOT_H - top - 2, entry.id() + "." + chosen, "",
                List.of(parts.get(chosen)), false);
        final int foot = y + h - FOOT_H;
        final MachineSettings machine = this.window.machine();
        pen.fill(x, foot, w, 1, pen.line());
        this.foot(pen, "reset", x + 10, foot + 7, SettingsTexts.RESET, machine.pending(), machine::letGo);
        final int applyW = pen.smallW(PagePen.say(SettingsTexts.APPLY)) + 22;
        this.foot(pen, "apply", x + w - applyW - 8, foot + 7, SettingsTexts.APPLY, machine.pending(), machine::apply);
    }

    private void foot(final PagePen pen, final String id, final int x, final int y,
                      final TextKey label, final boolean can, final Runnable pressed) {
        final String words = PagePen.say(label);
        final int wide = pen.smallW(words) + 22;
        if (can) {
            pen.button(id, x, y, wide, words, id.equals("apply"), pressed);
        } else {
            pen.buttonOff(x, y, wide, words);
        }
    }

    /** What some lists have and others do not. */
    private enum Trait {
        /** The page is the white of a field, and the list the grey of a window. */
        WHITE,
        /** The player at the screen heads the list. */
        PLAYER,
        /** A search stands over it. */
        FINDS,
        /** A hairline parts it from the page. */
        RULED,
        /** The chosen entry is told by a stripe at its left on a ground hardly tinted. */
        STRIPED
    }

    /** How the list of each system is drawn. */
    private enum Rail {
        TEN(128, 24, 16, 10, 0, 18, 460, 280, Trait.WHITE, Trait.FINDS, Trait.STRIPED),
        ELEVEN(128, 24, 16, 14, 5, 10, 460, 290, Trait.PLAYER, Trait.FINDS, Trait.STRIPED),
        TWELVE(122, 22, 10.67F, 11, 3, 12, 460, 290, Trait.PLAYER, Trait.FINDS, Trait.STRIPED, Trait.RULED),
        GNOME(110, 19, 10.67F, 9, 4, 22, 460, 284, Trait.RULED),
        KDE(140, 18, 16, 8, 3, 1, 468, 284, Trait.FINDS, Trait.RULED),
        QUINCE(128, 19, 13, 11, 6, 12, 356, 270, Trait.PLAYER, Trait.FINDS, Trait.RULED),
        DROIDIX(124, 26, 16, 7, 3, 12, 420, 260, Trait.FINDS),
        CHROMO(104, 16, 0, 0, 2, 12, 356, 224),
        PLAIN(92, 16, 10.67F, 5, 0, 10, 320, 230, Trait.WHITE, Trait.RULED);

        private final int wide;
        private final int rowH;
        private final float iconSide;
        private final int iconX;
        private final int inset;
        private final int gap;
        private final int windowW;
        private final int windowH;
        private final Set<Trait> traits;

        /**
         * @param wide     how wide the list is
         * @param rowH     from one entry to the next
         * @param iconSide how large an entry's picture is, or 0 for none
         * @param iconX    how far from the list's edge the picture stands
         * @param inset    how far from it the ground of the chosen entry does
         * @param gap      the room between the list and the page
         * @param windowW  how wide the window comes
         * @param windowH  how tall
         */
        Rail(final int wide, final int rowH, final float iconSide, final int iconX, final int inset, final int gap,
             final int windowW, final int windowH, final Trait... traits) {
            this.wide = wide;
            this.rowH = rowH;
            this.iconSide = iconSide;
            this.iconX = iconX;
            this.inset = inset;
            this.gap = gap;
            this.windowW = windowW;
            this.windowH = windowH;
            this.traits = Set.of(traits);
        }

        private boolean has(final Trait trait) {
            return this.traits.contains(trait);
        }

        private static Rail of(final SettingsOutline outline) {
            return outline == SettingsOutline.FRAMES_10 ? TEN : outline == SettingsOutline.FRAMES_11 ? ELEVEN
                    : outline == SettingsOutline.FRAMES_12 ? TWELVE : outline == SettingsOutline.GNOME ? GNOME
                    : outline == SettingsOutline.KDE ? KDE : outline == SettingsOutline.QUINCE_OS ? QUINCE
                    : outline == SettingsOutline.DROIDIX ? DROIDIX : outline == SettingsOutline.CHROMO ? CHROMO : PLAIN;
        }
    }
}
