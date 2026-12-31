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
import dev.jstech.computers.operation.payload.desktop.MachineAddressPayload;
import dev.jstech.core.client.gui.component.Texts;
import java.util.List;

/**
 * The settings as icons: Frames 95's folder and Quince OS 9's list of control panels, each opening a window of its own,
 * Cinnamon's and Quince OS X's rows of them, that open in place and are come back to.
 */
final class IconSettings extends SettingsFace {

    private final SettingsOutline outline;
    /** Whether the folder has its bar at the foot. */
    private boolean telling = true;

    /** A row of a group's icons with their names, and the group's own over them. */
    private static final int LEAST_GROUP = 53;
    private static final int BAR_H = 24;
    private static final int FOOT_H = 14;
    private static final int LIST_ROW = 17;
    private static final int LIST_KIND_X = 118;
    private static final float TINY = 0.67F;
    private static final String[] BACK = {"..X", ".X.", "X..", ".X.", "..X"};
    private static final String[] FORWARD = {"X..", ".X.", "..X", ".X.", "X.."};

    IconSettings(final SettingsApp window) {
        super(window);
        this.outline = window.outline();
    }

    @Override
    int[] size() {
        return this.folder() ? new int[] {306, 190} : this.panels() ? new int[] {214, 214}
                : this.outline == SettingsOutline.CINNAMON ? new int[] {404, 290} : new int[] {380, 272};
    }

    @Override
    boolean hasHome() {
        return true;
    }

    @Override
    int partOf(final SettingsOutline.Entry entry, final SettingsSubject subject) {
        return entry.indexOf(SettingsSubject.LOOK) >= 0 ? place(entry, subject) : 0;
    }

    @Override
    boolean opensSheets() {
        return this.folder() || this.panels();
    }

    @Override
    void draw(final PagePen pen, final int x, final int y, final int w, final int h) {
        if (this.folder()) {
            this.folder(pen, x, y, w, h);
        } else if (this.panels()) {
            this.panels(pen, x, y, w, h);
        } else {
            this.rows(pen, x, y, w, h);
        }
    }

    private boolean folder() {
        return this.outline == SettingsOutline.FRAMES_95;
    }

    private boolean panels() {
        return this.outline == SettingsOutline.QUINCE_9;
    }

    /**
     * A folder of large icons under its menus, the one under the pointer lit, or else the one opened last, with how
     * many there are and what that one changes at its foot.
     */
    private void folder(final PagePen pen, final int x, final int y, final int w, final int h) {
        SettingsMenus.draw(pen, this.window.hands(), x, y, w, SettingsMenus.ninetyFive(this.window, this.telling,
                () -> this.telling = !this.telling));
        final int top = y + SettingsMenus.HEIGHT;
        final int well = h - SettingsMenus.HEIGHT - (this.telling ? FOOT_H : 0);
        pen.fill(x, top, w, well, pen.page());
        pen.skin().field(pen.graphics(), x, top, w, well, false);
        final List<SettingsOutline.Entry> entries = this.entries();
        final int cell = 60;
        final int columns = Math.max(1, (w - 6) / cell);
        final int begins = top + 6 - this.window.hands().scrolled("folder");
        SettingsOutline.Entry lit = this.window.last();
        for (int i = 0; i < entries.size(); i++) {
            if (pen.over(x + 4 + i % columns * cell, begins + i / columns * 48, cell, 46)) {
                lit = entries.get(i);
            }
        }
        final SettingsOutline.Entry shown = lit;
        this.scrolling(pen, "folder", x + 1, top + 1, w - 2, well - 2, from -> {
            for (int i = 0; i < entries.size(); i++) {
                this.icon(pen, entries.get(i), x + 4 + i % columns * cell + cell / 2, from + 7 + i / columns * 48,
                        cell, entries.get(i) == shown);
            }
            return from + 8 + (entries.size() + columns - 1) / columns * 48;
        });
        if (this.telling) {
            pen.skin().statusBar(pen.graphics(), x, y + h - FOOT_H + 1, w, FOOT_H - 1);
            pen.small(PagePen.say(SettingsTexts.OBJECTS.with(entries.size())), x + 5, y + h - 9, pen.ink());
            pen.small(lit == null ? "" : pen.cut(PagePen.say(SettingsTexts.CHANGES.with(PagePen.say(lit.name()))),
                    w - 100), x + 96, y + h - 9, pen.ink());
        }
    }

    /** One icon of the folder, its name under it in one line or two. */
    private void icon(final PagePen pen, final SettingsOutline.Entry entry, final int cx, final int cy, final int cell,
                      final boolean lit) {
        icon(pen, entry.icon(), cx - 10.67F, cy, 21.33F);
        final String name = PagePen.say(entry.name());
        final int cut = pen.smallW(name) > cell - 4 ? name.lastIndexOf(' ') : -1;
        final List<String> lines = cut > 0 ? List.of(name.substring(0, cut), name.substring(cut + 1)) : List.of(name);
        for (int i = 0; i < lines.size(); i++) {
            final int wide = pen.smallW(lines.get(i));
            if (lit) {
                pen.fill(cx - wide / 2 - 2, cy + 23 + i * 9, wide + 4, 9, pen.skin().listSelect());
            }
            pen.smallMid(lines.get(i), cx, cy + 24 + i * 9, lit ? pen.skin().listRowText(true) : pen.ink());
        }
        pen.spot("entry." + entry.id(), cx - cell / 2, cy - 2, cell, 46, () -> this.window.open(entry, 0));
    }

    /** A list of small icons with their kind, as the system listed its control panels. */
    private void panels(final PagePen pen, final int x, final int y, final int w, final int h) {
        pen.fill(x, y, w, h, pen.page());
        pen.fill(x, y, w, 12, pen.soft());
        pen.small(PagePen.say(SettingsTexts.COLUMN_NAME), x + 24, y + 3, pen.ink());
        pen.small(PagePen.say(SettingsTexts.COLUMN_KIND), x + LIST_KIND_X, y + 3, pen.ink());
        pen.fill(x, y + 12, w, 1, pen.line());
        final boolean pointed = pen.over(x, y + 13, w, h - 13);
        this.scrolling(pen, "panels", x, y + 13, w, h - 13, from -> {
            int at = from + 1;
            for (final SettingsOutline.Entry entry : this.entries()) {
                final boolean lit = pointed ? pen.over(x, at, w, LIST_ROW - 1) : entry == this.window.last();
                final String name = PagePen.say(entry.name());
                icon(pen, entry.icon(), x + 4, at, ICON);
                if (lit) {
                    pen.fill(x + 22, at + 2, pen.smallW(name) + 5, 11, pen.skin().listSelect());
                }
                pen.small(name, x + 24, at + 5, lit ? pen.skin().listRowText(true) : pen.ink());
                pen.small(PagePen.say(SettingsTexts.CONTROL_PANEL), x + LIST_KIND_X, at + 5, pen.ink());
                pen.spot("entry." + entry.id(), x, at, w, LIST_ROW - 1, () -> this.window.open(entry, 0));
                at += LIST_ROW;
            }
            return at;
        });
    }

    /** Rows of icons under their groups, with a bar over them; what is opened takes their place. */
    private void rows(final PagePen pen, final int x, final int y, final int w, final int h) {
        final boolean quince = this.outline == SettingsOutline.QUINCE_X;
        final SettingsOutline.Entry open = this.window.entry();
        pen.fill(x, y, w, h, quince ? pen.page() : pen.skin().panelBg());
        this.bar(pen, x, y, w, quince, open);
        final int top = y + BAR_H + (quince ? 4 : 1);
        if (open != null) {
            final List<SettingsOutline.Part> parts = parts(open);
            if (!quince && parts.size() > 1 && open.indexOf(SettingsSubject.LOOK) >= 0) {
                final int chosen = Math.min(this.window.part(), parts.size() - 1);
                this.segments(pen, open, parts, chosen, x + w / 2, top + 5);
                this.page(pen, x + 14, top + 24, w - 22, y + h - top - 26, open.id() + "." + chosen, "",
                        List.of(parts.get(chosen)), false);
                return;
            }
            final boolean tabs = parts.size() > 1 && !quince;
            this.page(pen, x + 14, top + 8, w - 22, y + h - top - 10, open.id(), "", parts(open), tabs || quince);
            return;
        }
        final int room = y + h - top - (quince ? 12 : 0);
        this.scrolling(pen, "groups", x, top, w, room, from -> this.groups(pen, x, from, w, room, quince));
        if (quince) {
            if (this.window.machine().data() != null) {
                pen.smallMid(this.foot(this.window.machine().data().osLabel()), x + w / 2, y + h - 9, pen.dim());
            }
        }
    }

    /* The computer and its system: by the name people gave it, or the network's for one nobody named. */
    private String foot(final String system) {
        final DesktopState desktop = DesktopScreen.current();
        final MachineAddressPayload address = this.window.machine().address();
        String name = desktop == null ? "" : desktop.computerName();
        if (name.isBlank()) {
            name = address == null ? "" : address.hostname();
        }
        return name.isBlank() ? system : PagePen.say(SettingsTexts.NAME_AND_SYSTEM.with(name, system));
    }

    /** The parts of what is open as one row of buttons joined together, the one shown filled, as Cinnamon has them. */
    private void segments(final PagePen pen, final SettingsOutline.Entry open, final List<SettingsOutline.Part> parts,
                          final int chosen, final int middle, final int y) {
        final int wide = 68;
        int x = middle - wide * parts.size() / 2;
        for (int i = 0; i < parts.size(); i++) {
            final int nth = i;
            final boolean on = i == chosen;
            pen.fill(x, y, wide, 14, on ? pen.accent() : pen.over(x, y, wide, 14) ? pen.skin().listHover() : pen.page());
            pen.outline(x, y, wide, 14, on ? pen.accent() : pen.line());
            pen.smallMid(pen.cut(PagePen.say(parts.get(i).name()), wide - 6), x + wide / 2, y + 4,
                    on ? UnixInk.onColour(pen.accent()) : pen.ink());
            pen.spot("tab." + parts.get(i).subject().serializedName(), x, y, wide, 14,
                    () -> this.window.open(open, nth));
            x += wide;
        }
    }

    /** The groups one under the other, as tall as shares the room, or their least where it takes scrolling. */
    private int groups(final PagePen pen, final int x, final int y, final int w, final int room,
                       final boolean quince) {
        final List<SettingsOutline.Group> groups = this.outline.groups();
        final int tall = Math.max(LEAST_GROUP, room / groups.size());
        int at = y;
        for (int i = 0; i < groups.size(); i++) {
            final SettingsOutline.Group group = groups.get(i);
            final String head = PagePen.say(group.name());
            if (quince) {
                pen.fill(x, at, w, tall, i % 2 == 0 ? PagePen.mix(pen.page(), pen.accent(), 0.06) : pen.page());
                pen.fill(x, at + tall - 1, w, 1, pen.line());
                pen.strong(head, x + 9, at + 4, pen.ink());
            } else {
                final int wide = pen.strong(head, x + 12, at + 5, pen.ink());
                pen.fill(x + 18 + wide, at + 9, w - 32 - wide, 1, pen.line());
            }
            final int cell = quince ? 70 : 77;
            int cx = x + (quince ? 5 : 8);
            for (final SettingsOutline.Entry entry : group.entries()) {
                if (!parts(entry).isEmpty()) {
                    this.cell(pen, entry, cx, at + 14, cell, Math.min(50, tall - 15));
                    cx += cell;
                }
            }
            at += tall;
        }
        return at;
    }

    private void cell(final PagePen pen, final SettingsOutline.Entry entry, final int x, final int y, final int w,
                      final int h) {
        final boolean found = this.finds(entry);
        final boolean over = pen.over(x, y, w - 2, h);
        final float side = Math.min(26.67F, h - 11);
        if (over || !this.window.search().empty() && found) {
            pen.fill(x + 2, y - 1, w - 6, h + 1, pen.skin().listHover());
            pen.outline(x + 2, y - 1, w - 6, h + 1, pen.accent());
        }
        icon(pen, entry.icon(), x + (w - 2 - side) / 2.0F, y + 1, side);
        final String name = PagePen.say(entry.name());
        final int ink = found ? pen.ink() : pen.dim();
        if (pen.smallW(name) <= w - 6) {
            pen.smallMid(name, x + w / 2 - 1, y + h - 8, ink);
        } else {
            final String cut = Texts.clip(pen.font(), name, Math.round((w - 6) / TINY));
            Texts.scaled(pen.graphics(), pen.font(), cut, x + (w - 2 - Math.round(pen.font().width(cut) * TINY)) / 2,
                    y + h - 7, TINY, ink);
        }
        pen.spot("entry." + entry.id(), x, y - 1, w - 2, h + 1, () -> this.window.open(entry, 0));
    }

    /** The way back, and the search. */
    private void bar(final PagePen pen, final int x, final int y, final int w, final boolean quince,
                     final SettingsOutline.Entry open) {
        final int tall = BAR_H + (quince ? 3 : 0);
        pen.fill(x, y, w, tall, pen.soft());
        pen.fill(x, y + tall, w, 1, pen.line());
        if (quince) {
            pen.skin().button(pen.graphics(), pen.font(), x + 8, y + 6, 15, 15, "", false, false, false);
            pen.glyph(BACK, x + 14, y + 11, open == null ? pen.dim() : pen.ink());
            pen.skin().button(pen.graphics(), pen.font(), x + 23, y + 6, 15, 15, "", false, false, false);
            pen.glyph(FORWARD, x + 29, y + 11, this.window.last() == null || open != null ? pen.dim() : pen.ink());
            pen.spot("back", x + 8, y + 6, 15, 15, this.window::home);
            pen.spot("forward", x + 23, y + 6, 15, 15, () -> {
                if (open == null && this.window.last() != null) {
                    this.window.open(this.window.last(), 0);
                }
            });
            final String all = PagePen.say(SettingsTexts.SHOW_ALL);
            pen.button("home", x + 43, y + 7, pen.smallW(all) + 14, all, false, this.window::home);
            this.window.search().render(pen, x + w - 98, y + 7, 90);
            return;
        }
        pen.glyph(BACK, x + 12, y + 10, open == null ? pen.dim() : pen.ink());
        pen.spot("home", x + 4, y + 3, 20, 18, this.window::home);
        if (open == null) {
            this.window.search().render(pen, x + w / 2 - 70, y + 6, 140);
        } else {
            pen.smallMid(PagePen.say(open.name()), x + w / 2, y + 9, pen.ink());
        }
    }
}
