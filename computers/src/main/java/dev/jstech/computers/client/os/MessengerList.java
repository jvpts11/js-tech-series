/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.messenger.MessengerRoom;
import dev.jstech.computers.messenger.Mood;
import dev.jstech.computers.messenger.Tie;
import dev.jstech.computers.operation.payload.MessengerStatePayload;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * The people and the rooms of a Messenger, listed the way the messengers of that system's day listed them: friends
 * under shaded headings, a tree of names, a slim list with the faces at its side, or today's list of conversations
 * with the last thing said in each.
 */
@PaletteHolder
final class MessengerList {

    private final MessengerLink link;
    private final IPicked picked;
    private final Set<String> folded = new HashSet<>();
    private String selected = "";
    private int scroll;
    private int whole;
    private int room;

    private static final int BUDDY_ROW = 13;
    private static final int TREE_ROW = 11;
    private static final int GLASS_ROW = 17;
    private static final int TALK_ROW = 25;

    private static final Palette<Buddy> BUDDY = Palettes.declare(JsComputers.MODID, "app/messenger_buddy",
            new Buddy(0xFFDBE8FB, 0xFFB4CDF4, 0xFF8AA8DC, 0xFF1A3A7A, 0xFF4A6AA8, 0xFFDCE8FC, 0xFFE4EEFC, 0xFF1A4AC0,
                    0xFFC6D9F8, 0xFFDBE7FA, 0xFF7A8290, 0xFFC4D4EE, 0xFF7F9DB9));
    /* The same on Frames 7, whose messenger had lost the blue shading for glass. */
    private static final Palette<Buddy> AERO = Palettes.declare(JsComputers.MODID, "app/messenger_buddy_aero",
            new Buddy(0xFFF6FAFD, 0xFFDCEAF4, 0xFFB4CBDD, 0xFF1E3A55, 0xFF5A7A94, 0xFFDDF0FA, 0xFFF1F6FA, 0xFF0A66B4,
                    0xFFE4EFF7, 0xFFF1F6FA, 0xFF78848E, 0xFFD5E1EA, 0xFFABBECD));
    private static final Palette<Glass> GLASS = Palettes.declare(JsComputers.MODID, "app/messenger_glass",
            new Glass(0xFFF0F4F8, 0xFFD8E0EA, 0xFF4A5A6E, 0xFFEEF3FA, 0xFF3A76D8, 0xFFFFFFFF, 0xFFD4E4FC, 0xFF8AA4C4));

    /** What the list tells of what was picked in it. */
    interface IPicked {

        /** A conversation, or a room not entered yet, is to be opened. */
        void open(MessengerGroup.Row row);

        /** The right button was pressed on somebody or a room. */
        void menu(MessengerGroup.Row row, int x, int y);
    }

    MessengerList(final MessengerLink link, final IPicked picked) {
        this.link = link;
        this.picked = picked;
    }

    /** The shades of a list of friends on that desktop: Frames 7's of its own, Frames XP's everywhere else. */
    static Buddy buddy(final OsSkin skin) {
        return skin.form() == OsSkin.Form.AERO ? AERO.get() : BUDDY.get();
    }

    static Glass glass() {
        return GLASS.get();
    }

    /** The row picked last, by its id; empty for none. */
    String selected() {
        return this.selected;
    }

    void select(final String id) {
        this.selected = id;
    }

    /** The wheel turned over it. */
    void scrolled(final int notches) {
        this.scroll = Math.max(0, Math.min(Math.max(0, this.whole - this.room), this.scroll - notches * BUDDY_ROW));
    }

    /** Draws {@code groups} into that room; {@code open} is the conversation the window shows, empty for none. */
    void render(final PagePen pen, final MessengerLook.Style style, final int x, final int y, final int w, final int h,
                final List<MessengerGroup> groups, final String open) {
        this.room = h;
        this.scroll = Math.max(0, Math.min(this.scroll, Math.max(0, this.whole - h)));
        Draw.pushScissor(pen.graphics(), x, y, x + w, y + h);
        int at = y - this.scroll;
        for (final MessengerGroup group : groups) {
            at = this.head(pen, style, group, x, at, w);
            if (this.folded.contains(group.key())) {
                continue;
            }
            int index = 0;
            for (final MessengerGroup.Row row : group.rows()) {
                final int tall = tall(style);
                if (at + tall > y && at < y + h) {
                    final boolean on = !open.isEmpty() ? row.talk(this.link).equals(open)
                            : row.id().equals(this.selected);
                    this.row(pen, style, row, x, at, w, on, index);
                    this.answer(pen, row, x, Math.max(y, at), w, Math.min(tall, y + h - at));
                }
                at += tall;
                index++;
            }
            at += style == MessengerLook.Style.GLASS ? 0 : 3;
        }
        at = this.lonely(pen, x, at, w);
        this.whole = at + this.scroll - y;
        Draw.popScissor(pen.graphics());
        pen.scrolled(x + w - 3, y, h, this.scroll, this.whole, h, to -> this.scroll = to);
    }

    /** Today's list: every conversation by its last line, the newest first, then the friends with none yet. */
    void talks(final PagePen pen, final int x, final int y, final int w, final int h, final String open) {
        final MessengerStatePayload state = this.link.state();
        final List<MessengerGroup.Row> quiet = MessengerGroup.quiet(state);
        this.room = h;
        this.whole = (state.talks().size() + quiet.size()) * TALK_ROW;
        this.scroll = Math.max(0, Math.min(this.scroll, Math.max(0, this.whole - h)));
        Draw.pushScissor(pen.graphics(), x, y, x + w, y + h);
        int at = y - this.scroll;
        for (final MessengerStatePayload.Talk talk : state.talks()) {
            if (at + TALK_ROW > y && at < y + h) {
                final MessengerStatePayload.Room kept = state.room(talk.room());
                final MessengerStatePayload.Person other = MessengerWords.otherOf(state, talk.room());
                if (kept != null || other != null) {
                    final MessengerGroup.Row row = new MessengerGroup.Row(kept == null ? other : null, kept);
                    this.card(pen, row, x, at, w, talk.room().equals(open), talk.last().map(line ->
                            MessengerWords.when(line.at(), state.service().clock())).orElse(""),
                            MessengerWords.last(state, talk), talk.unread());
                    this.answer(pen, row, x, Math.max(y, at), w, Math.min(TALK_ROW, y + h - at));
                }
            }
            at += TALK_ROW;
        }
        for (final MessengerGroup.Row row : quiet) {
            if (at + TALK_ROW > y && at < y + h) {
                this.card(pen, row, x, at, w, row.talk(this.link).equals(open), "",
                        row.beside(state.service().clock()), 0);
                this.answer(pen, row, x, Math.max(y, at), w, Math.min(TALK_ROW, y + h - at));
            }
            at += TALK_ROW;
        }
        this.lonely(pen, x, at, w);
        Draw.popScissor(pen.graphics());
        pen.scrolled(x + w - 3, y, h, this.scroll, this.whole, h, to -> this.scroll = to);
    }

    /** The same rows for what was looked for: who and what goes by it. */
    void found(final PagePen pen, final int x, final int y, final int w, final int h, final MessengerGroup group,
               final String open) {
        this.room = h;
        this.whole = group.rows().size() * TALK_ROW;
        this.scroll = Math.max(0, Math.min(this.scroll, Math.max(0, this.whole - h)));
        Draw.pushScissor(pen.graphics(), x, y, x + w, y + h);
        int at = y - this.scroll;
        for (final MessengerGroup.Row row : group.rows()) {
            if (at + TALK_ROW > y && at < y + h) {
                this.card(pen, row, x, at, w, row.talk(this.link).equals(open), "", row.person() != null
                        ? row.person().shown() : row.room().network().isEmpty() ? row.room().about()
                        : row.room().network(), 0);
                this.answer(pen, row, x, Math.max(y, at), w, Math.min(TALK_ROW, y + h - at));
            }
            at += TALK_ROW;
        }
        Draw.popScissor(pen.graphics());
    }

    private void answer(final PagePen pen, final MessengerGroup.Row row, final int x, final int y, final int w,
                        final int h) {
        pen.spot("row." + row.id(), x, y, w, h, () -> {
            this.selected = row.id();
            this.picked.open(row);
        }, () -> {
            this.selected = row.id();
            this.picked.menu(row, x + 24, y + h);
        });
    }

    private void fold(final String key) {
        if (!this.folded.remove(key)) {
            this.folded.add(key);
        }
    }

    private static int tall(final MessengerLook.Style style) {
        return switch (style) {
            case TREE -> TREE_ROW;
            case GLASS -> GLASS_ROW;
            case PANES -> TALK_ROW;
            default -> BUDDY_ROW;
        };
    }

    /* A group's heading, which folds it away; gives where its first row goes. */
    private int head(final PagePen pen, final MessengerLook.Style style, final MessengerGroup group, final int x,
                     final int y, final int w) {
        final boolean shut = this.folded.contains(group.key());
        final String[] mark = shut ? MessengerLook.ACROSS : MessengerLook.DOWN;
        final int tall;
        switch (style) {
            case TREE -> {
                pen.fill(x + 7, y, 7, 7, pen.page());
                pen.outline(x + 7, y, 7, 7, pen.dim());
                pen.fill(x + 9, y + 3, 3, 1, pen.ink());
                if (shut) {
                    pen.fill(x + 10, y + 2, 1, 3, pen.ink());
                }
                pen.strong(group.title(), x + 18, y, pen.skin().listRowText(false));
                tall = TREE_ROW;
            }
            case GLASS -> {
                final Glass c = GLASS.get();
                pen.graphics().fillGradient(x, y, x + w, y + TREE_ROW, pen.skin().isDark() ? pen.soft() : c.headTop(),
                        pen.skin().isDark() ? pen.line() : c.headFoot());
                final int ink = pen.skin().isDark() ? pen.dim() : c.headInk();
                pen.small(group.title(), x + 14, y + 2, ink);
                pen.glyph(mark, x + 5, y + 4, ink);
                tall = TREE_ROW;
            }
            case BUDDY -> {
                final Buddy c = buddy(pen.skin());
                pen.glyph(mark, x + 7, y + 3, c.dim());
                pen.strong(group.title(), x + 16, y + 1, c.ink());
                tall = TREE_ROW;
            }
            default -> {
                pen.glyph(mark, x + 6, y + 3, pen.dim());
                pen.small(group.title(), x + 15, y + 1, pen.dim());
                tall = TREE_ROW;
            }
        }
        pen.spot("group." + group.key(), x, y, w, tall, () -> this.fold(group.key()));
        return y + tall;
    }

    private void row(final PagePen pen, final MessengerLook.Style style, final MessengerGroup.Row row, final int x,
                     final int y, final int w, final boolean on, final int index) {
        final long now = this.link.state().service().clock();
        final boolean off = row.person() != null && row.person().mood() == Mood.OFF
                && row.person().tie() != Tie.ASKS;
        final String words = row.beside(now);
        switch (style) {
            case BUDDY -> {
                final Buddy c = buddy(pen.skin());
                final int ground = on || pen.over(x, y, w, BUDDY_ROW) ? c.mark() : pen.page();
                pen.fill(x + 3, y - 1, w - 6, BUDDY_ROW, ground);
                if (row.person() == null) {
                    pen.fill(x + 15, y, 11, 11, c.foot());
                    pen.outline(x + 15, y, 11, 11, c.line());
                    pen.smallMid(MessengerRoom.MARK, x + 21, y + 2, c.link());
                } else {
                    MessengerPaint.face(pen, this.link, row.person(), x + 16, y + 1, 9, ground);
                }
                final int name = off ? c.dimWords() : pen.skin().listRowText(false);
                final int from = this.name(pen, row, x + 32, y + 2, w - 40, name, asks(row));
                if (!words.isEmpty()) {
                    pen.small(pen.cut("- " + words, x + w - 6 - from - 4), from + 4, y + 2, c.dimWords());
                }
            }
            case TREE -> {
                for (int dot = y - 5; dot < y + 4; dot += 2) {
                    pen.fill(x + 10, dot, 1, 1, pen.dim());
                }
                for (int dot = x + 10; dot < x + 17; dot += 2) {
                    pen.fill(dot, y + 4, 1, 1, pen.dim());
                }
                if (row.person() == null) {
                    pen.small(MessengerRoom.MARK, x + 19, y, pen.accent());
                } else {
                    pen.fill(x + 18, y + 1, 6, 6, MessengerLook.mood(row.person().mood()));
                }
                final String name = pen.cut(row.name(), w - 40);
                if (on) {
                    pen.fill(x + 28, y - 1, pen.smallW(name) + 4, 10, pen.skin().listSelect());
                }
                pen.small(name, x + 30, y, on ? pen.skin().listRowText(true) : off ? pen.dim()
                        : asks(row) ? MessengerLook.colours().asks() : pen.skin().listRowText(false));
            }
            case GLASS -> {
                final Glass c = GLASS.get();
                final boolean dark = pen.skin().isDark();
                final int ground = on ? c.mark() : index % 2 == 0 ? pen.page() : dark ? pen.soft() : c.stripe();
                pen.fill(x, y, w, GLASS_ROW, ground);
                if (row.person() == null) {
                    pen.fill(x + 6, y + 2, 12, 12, c.tile());
                    pen.smallMid(MessengerRoom.MARK, x + 13, y + 5, c.markInk());
                } else {
                    MessengerPaint.mood(pen, x + 6, y + 5, row.person().mood(), ground);
                    MessengerPaint.face(pen, this.link, row.person().picture(), x + w - 17, y + 2, 12);
                }
                final int ink = on ? c.markInk() : off ? pen.dim() : asks(row) ? MessengerLook.colours().asks()
                        : pen.ink();
                pen.small(pen.cut(row.name(), w - 44), x + 22, y + (words.isEmpty() ? 5 : 1), ink);
                pen.small(pen.cut(words, w - 44), x + 22, y + 9, on ? c.markWords() : pen.dim());
            }
            default -> {
                if (on) {
                    pen.fill(x + 2, y - 1, w - 5, BUDDY_ROW, pen.skin().listSelect());
                    pen.outline(x + 2, y - 1, w - 5, BUDDY_ROW, pen.accent());
                } else if (pen.over(x, y, w, BUDDY_ROW)) {
                    pen.fill(x + 2, y - 1, w - 5, BUDDY_ROW, pen.skin().listHover());
                }
                if (row.person() == null) {
                    pen.small(MessengerRoom.MARK, x + 19, y + 2, pen.accent());
                } else {
                    MessengerPaint.mood(pen, x + 16, y + 3, row.person().mood(),
                            on ? pen.skin().listSelect() : pen.page());
                    MessengerPaint.face(pen, this.link, row.person().picture(), x + w - 17, y + 1, 9);
                }
                this.name(pen, row, x + 28, y + 2, w - 50, on ? pen.skin().listRowText(true) : off ? pen.dim()
                        : pen.ink(), asks(row));
            }
        }
    }

    /* Today's row: a picture or a room's tile, the name with the hour, and the last thing said with what is new. */
    private void card(final PagePen pen, final MessengerGroup.Row row, final int x, final int y, final int w,
                      final boolean on, final String when, final String said, final int unread) {
        if (on || pen.over(x, y, w, TALK_ROW)) {
            pen.fill(x + 3, y - 1, w - 6, TALK_ROW - 1, on ? pen.skin().listSelect() : pen.skin().listHover());
        }
        if (on) {
            pen.fill(x + 3, y + 5, 2, 12, pen.accent());
        }
        final int ink = on ? pen.skin().listRowText(true) : pen.ink();
        final int dim = on ? PagePen.mix(ink, pen.skin().listSelect(), 0.35) : pen.dim();
        if (row.person() == null) {
            MessengerPaint.tile(pen, row.id(), x + 9, y + 3, 16);
        } else {
            MessengerPaint.face(pen, this.link, row.person(), x + 9, y + 3, 16,
                    on ? pen.skin().listSelect() : pen.soft());
        }
        final int room = w - 42 - pen.smallW(when);
        final String name = pen.cut(row.name(), room);
        if (unread > 0) {
            pen.strong(name, x + 31, y + 2, ink);
        } else {
            pen.small(name, x + 31, y + 2, ink);
        }
        pen.smallTo(when, x + w - 7, y + 2, dim);
        pen.small(pen.cut(said, w - (unread > 0 ? 54 : 40)), x + 31, y + 12, dim);
        if (unread > 0) {
            final String count = unread > 99 ? "99" : String.valueOf(unread);
            final int wide = Math.max(10, pen.smallW(count) + 5);
            pen.fill(x + w - 7 - wide, y + 11, wide, 10, pen.accent());
            pen.smallMid(count, x + w - 7 - wide / 2, y + 12, pen.skin().buttonText(true));
        }
    }

    /* How to find the first friend, while there is nobody at all; gives where it ends. */
    private int lonely(final PagePen pen, final int x, final int y, final int w) {
        if (!this.link.state().people().isEmpty()) {
            return y;
        }
        final int lines = pen.wrap(PagePen.say(MessengerTexts.NOBODY_YET), x + 8, y + 8, w - 16, pen.dim());
        return y + 12 + lines * PagePen.LINE_H;
    }

    /* The name, bold and in the colour of an ask when they want to be friends; gives where it ends. */
    private int name(final PagePen pen, final MessengerGroup.Row row, final int x, final int y, final int room,
                     final int colour, final boolean asks) {
        final String name = pen.cut(row.name(), room);
        if (asks || this.unread(row) > 0) {
            return x + pen.strong(name, x, y, asks ? MessengerLook.colours().asks() : colour);
        }
        pen.small(name, x, y, colour);
        return x + pen.smallW(name);
    }

    private int unread(final MessengerGroup.Row row) {
        final String talk = row.talk(this.link);
        for (final MessengerStatePayload.Talk one : this.link.state().talks()) {
            if (one.room().equals(talk)) {
                return one.unread();
            }
        }
        return 0;
    }

    private static boolean asks(final MessengerGroup.Row row) {
        return row.person() != null && row.person().tie() == Tie.ASKS;
    }

    /**
     * A list of friends in blue: the head from its top to its foot, its line, its words and the dimmer ones, the mark
     * of a row, the foot, a link, the foot of the door, the ground of a conversation, the words beside a name, the
     * hairline in a conversation and the edge of a field.
     */
    record Buddy(int headTop, int headFoot, int line, int ink, int dim, int mark, int foot, int link, int doorFoot,
                 int ground, int dimWords, int hair, int edge) {
    }

    /** Quince's list: a heading from its top to its foot and its words, every other row, the mark and its words. */
    record Glass(int headTop, int headFoot, int headInk, int stripe, int mark, int markInk, int markWords, int tile) {
    }
}
