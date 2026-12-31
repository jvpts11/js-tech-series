/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.guide.TextTable;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import org.jetbrains.annotations.Nullable;

/**
 * A page of settings being drawn, one thing under the other, in the hand of the system it is on ({@link SettingsLook}):
 * the same facts, choices, switches and sliders stand on cards here, in one white group there and on the bare window
 * elsewhere. Whoever fills a page says what it holds and never how it looks.
 */
final class SettingsPage {

    private final PagePen pen;
    private final SettingsLook look;
    private final SettingsHands hands;
    private final int left;
    private final int wide;
    /** Where the next thing goes. */
    private int y;
    /** Whether a group of joined rows is open, whose foot is still to be drawn. */
    private boolean open;

    private static final int ROW_H = 20;
    private static final int TOLD_ROW_H = 29;
    private static final int PAD = 9;
    private static final int GAP = 3;
    private static final int BOX = 9;
    private static final int SWITCH_W = 20;
    private static final int SWITCH_H = 10;
    private static final int DROP_W = 150;
    private static final int DROP_H = 14;
    private static final int TRACK = 2;
    private static final int KNOB_W = 5;
    private static final int KNOB_H = 11;
    private static final int LEAST_TRACK = 40;
    private static final int MOST_TRACK = 200;
    private static final int SAID_W = 34;
    private static final int FACT_AT = 84;
    private static final int FACT_H = 11;
    /* How far under the last each further line of something long goes: in small letters, and in the smallest. */
    private static final int LINE = 8;
    private static final int TINY_LINE = 7;
    private static final float TINY = 0.67F;
    private static final double SHADED = 0.5;
    private static final String[] DOWN = {"X...X", ".X.X.", "..X.."};
    private static final String[] TICK = {"......X", ".....X.", "X...X..", ".X.X...", "..X...."};

    /**
     * @param pen   what it is drawn with
     * @param look  the system's hand
     * @param hands what the window keeps of it between frames
     * @param left  its left edge
     * @param top   where it begins, above the window's top once it is scrolled
     * @param wide  how wide it is
     */
    SettingsPage(final PagePen pen, final SettingsLook look, final SettingsHands hands, final int left, final int top,
                 final int wide) {
        this.pen = pen;
        this.look = look;
        this.hands = hands;
        this.left = left;
        this.y = top;
        this.wide = wide;
    }

    PagePen pen() {
        return this.pen;
    }

    SettingsLook look() {
        return this.look;
    }

    SettingsHands hands() {
        return this.hands;
    }

    int left() {
        return this.left;
    }

    int wide() {
        return this.wide;
    }

    /** Where the next thing goes. */
    int y() {
        return this.y;
    }

    /** Leaves room, closing the group that is open. */
    void space(final int room) {
        this.close();
        this.y += room;
    }

    /** Takes {@code height} of the page for something drawn by hand; gives where it begins. */
    int take(final int height) {
        this.close();
        final int at = this.y;
        this.y += height;
        return at;
    }

    /** The page's own title, on a system that writes one over it. */
    void title(final String words) {
        if (this.look.title() > 0) {
            this.close();
            Texts.scaled(this.pen.graphics(), this.pen.font(), words, this.left, this.y, this.look.title(),
                    this.pen.ink());
            this.y += Math.round(9 * this.look.title()) + 9;
        }
    }

    /** A section begins. */
    void head(final String words) {
        this.close();
        if (this.look.head() < 1) {
            this.pen.strong(this.pen.cut(words, this.wide), this.left, this.y, this.pen.ink());
        } else {
            Texts.scaled(this.pen.graphics(), this.pen.font(), words, this.left, this.y, 1.0F, this.pen.ink());
        }
        this.y += 13;
    }

    /** Something said of the machine: its name, and what it is. */
    void fact(final String name, final String value) {
        if (this.look.strips()) {
            final String called = this.pen.cut(name, this.wide / 2 - PAD);
            final List<String> lines = this.pen.lines(value, this.wide - 2 * PAD - 8 - this.pen.smallW(called));
            final int at = this.strip(ROW_H - 4 + LINE * (Math.max(1, lines.size()) - 1));
            this.pen.small(called, this.left + PAD, at + 5, this.pen.ink());
            for (int i = 0; i < lines.size(); i++) {
                this.pen.smallTo(lines.get(i), this.left + this.wide - PAD, at + 5 + i * LINE, this.pen.dim());
            }
            return;
        }
        final int over = Math.max(FACT_AT, this.pen.smallW(name) + 6);
        this.pen.small(name, this.left + 6, this.y, this.pen.dim());
        final List<String> lines = this.pen.lines(value, this.wide - over - 6);
        for (int i = 0; i < lines.size(); i++) {
            this.pen.small(lines.get(i), this.left + 6 + over, this.y + i * LINE, this.pen.ink());
        }
        this.y += FACT_H + LINE * (Math.max(1, lines.size()) - 1);
    }

    /** Words over the whole width, in the quieter ink. */
    void note(final String words) {
        this.close();
        this.y = this.pen.wrap(words, this.left + (this.look.strips() ? 0 : 6), this.y,
                this.wide - (this.look.strips() ? 0 : 6), this.pen.dim()) + 2;
    }

    /** The same in the ink of what matters. */
    void say(final String words) {
        this.close();
        this.y = this.pen.wrap(words, this.left + (this.look.strips() ? 0 : 6), this.y,
                this.wide - (this.look.strips() ? 0 : 6), this.pen.ink()) + 2;
    }

    /** The way to somewhere else, in the colour the system marks one with and underlined under the pointer. */
    void link(final String id, final String words, final Runnable pressed) {
        this.close();
        final int wide = this.pen.smallW(words);
        this.pen.small(words, this.left + 6, this.y, this.pen.accent());
        if (this.pen.over(this.left + 6, this.y - 1, wide, 10)) {
            this.pen.fill(this.left + 6, this.y + 7, wide, 1, this.pen.accent());
        }
        this.pen.spot(id, this.left + 4, this.y - 2, wide + 4, 11, pressed);
        this.y += 12;
    }

    /** Turns something on and off. */
    void flip(final String id, final String name, @Nullable final String told, final boolean on,
              final Consumer<Boolean> turned) {
        final Runnable press = () -> turned.accept(!on);
        if (this.look.flip() == SettingsLook.Flip.RIGHT) {
            final int room = this.wide - SWITCH_W - PAD - 6;
            final int tall = this.tall(told, room);
            final int at = this.strip(tall);
            final int edge = this.left + this.wide - PAD;
            this.named(name, told, at, tall, room);
            this.pen.skin().switchControl(this.pen.graphics(), edge - SWITCH_W, at + (tall - SWITCH_H) / 2, SWITCH_W,
                    SWITCH_H, on, this.pen.over(this.left, at, this.wide, tall));
            this.pen.spot(id, this.left, at, this.wide, tall, press);
            return;
        }
        final int room;
        if (this.look.flip() == SettingsLook.Flip.LEFT) {
            this.pen.skin().switchControl(this.pen.graphics(), this.left, this.y, SWITCH_W + 2, SWITCH_H + 1, on,
                    this.pen.over(this.left, this.y, this.wide, SWITCH_H));
            this.pen.small(PagePen.say(on ? SettingsTexts.ON : SettingsTexts.OFF), this.left + 28, this.y + 2,
                    this.pen.ink());
            this.pen.small(this.pen.cut(name, this.wide - 50), this.left + 50, this.y + 2, this.pen.ink());
            room = 50;
        } else {
            this.pen.skin().checkbox(this.pen.graphics(), this.pen.font(), this.left + 6, this.y, BOX, on,
                    this.pen.over(this.left, this.y, this.wide, BOX));
            this.pen.small(this.pen.cut(name, this.wide - 21), this.left + 21, this.y + 2, this.pen.ink());
            room = 21;
        }
        this.pen.spot(id, this.left, this.y - 2, Math.min(this.wide, room + this.pen.smallW(name) + 6), BOX + 5, press);
        this.y += told == null ? 14 : 12;
        if (told != null) {
            this.y = this.pen.wrap(told, this.left + room, this.y, this.wide - room, this.pen.dim()) + 3;
        }
    }

    /** One of several. */
    void pick(final String id, final String name, @Nullable final String told, final List<String> options,
              final int chosen, final IntConsumer picked) {
        final String now = chosen >= 0 && chosen < options.size() ? options.get(chosen) : "";
        if (this.look.strips()) {
            // What is told of it runs up to what is chosen now, and on to a line under it where that is not enough.
            final String shown = this.pen.cut(now, this.wide / 2 - PAD);
            final int room = this.wide - PAD - 11 - this.pen.smallW(shown) - 6;
            final int tall = this.tall(told, room);
            final int at = this.strip(tall);
            final int edge = this.left + this.wide - PAD;
            this.named(name, told, at, tall, room);
            this.pen.glyph(DOWN, edge - 5, at + tall / 2 - 1, this.pen.dim());
            this.pen.smallTo(shown, edge - 11, at + (tall - 7) / 2, this.pen.dim());
            final int[] from = this.pen.inWindow(this.left + this.wide / 2, at + tall);
            this.pen.spot(id, this.left, at, this.wide, tall, () -> this.drop(options, chosen, picked, from));
            return;
        }
        if (!name.isEmpty()) {
            this.pen.small(name, this.left + 6, this.y, this.pen.ink());
            this.y += 11;
        }
        if (this.look.pick() == SettingsLook.Pick.ROUND && options.size() <= 5) {
            for (int i = 0; i < options.size(); i++) {
                final int at = i;
                this.pen.skin().radio(this.pen.graphics(), this.left + 10, this.y, BOX, i == chosen,
                        this.pen.over(this.left + 10, this.y, this.wide - 10, BOX));
                this.pen.small(this.pen.cut(options.get(i), this.wide - 26), this.left + 24, this.y + 2,
                        this.pen.ink());
                this.pen.spot(id + "." + i, this.left + 8, this.y - 1, this.pen.smallW(options.get(i)) + 22, BOX + 3,
                        () -> picked.accept(at));
                this.y += 13;
            }
            this.y += 3;
            return;
        }
        final int fieldW = Math.min(DROP_W, this.wide - 6);
        this.dropField(id, this.left + 6, this.y, fieldW, now, options, chosen, picked);
        this.y += DROP_H + 6;
        if (told != null) {
            this.y = this.pen.wrap(told, this.left + 6, this.y - 2, this.wide - 6, this.pen.dim()) + 3;
        }
    }

    /** A field that drops a list, where the caller puts it. */
    void dropField(final String id, final int x, final int at, final int w, final String now,
                   final List<String> options, final int chosen, final IntConsumer picked) {
        this.pen.skin().field(this.pen.graphics(), x, at, w, DROP_H, false);
        this.pen.small(this.pen.cut(now, w - 20), x + 5, at + 4, this.pen.skin().fieldText());
        this.pen.glyph(DOWN, x + w - 10, at + 6, this.pen.skin().fieldText());
        final int[] from = this.pen.inWindow(x, at + DROP_H);
        this.pen.spot(id, x, at, w, DROP_H, () -> this.drop(options, chosen, picked, from));
    }

    /** An amount between two others, set by dragging; it is set when it is let go. */
    void slide(final String id, final String name, final int value, final int least, final int most, final int step,
               final IntFunction<String> said, final IntConsumer set) {
        final int trackX;
        final int trackW;
        final int middle;
        if (this.look.strips()) {
            final int at = this.strip(ROW_H);
            this.pen.small(name, this.left + PAD, at + 7, this.pen.ink());
            trackX = this.left + Math.max(60, this.pen.smallW(name) + PAD + 8);
            trackW = Math.max(LEAST_TRACK, this.left + this.wide - PAD - SAID_W - trackX);
            middle = at + ROW_H / 2;
        } else {
            this.pen.small(name, this.left + 6, this.y, this.pen.ink());
            this.y += 11;
            trackX = this.left + 6;
            trackW = Math.min(MOST_TRACK, this.wide - SAID_W - 8);
            middle = this.y + KNOB_H / 2 + 1;
            this.y += KNOB_H + 8;
        }
        final boolean holds = this.hands.holds(id);
        final int pointed = holds ? at(this.pen.pointerX(), trackX, trackW, least, most, step) : value;
        final int filled = (trackW - KNOB_W) * (Math.max(least, Math.min(most, pointed)) - least)
                / Math.max(1, most - least);
        this.pen.fill(trackX, middle - 1, trackW, TRACK, PagePen.mix(this.pen.line(), this.pen.dim(), SHADED));
        this.pen.fill(trackX, middle - 1, filled, TRACK, this.pen.accent());
        this.pen.fill(trackX + filled, middle - KNOB_H / 2 - 1, KNOB_W, KNOB_H, this.pen.accent());
        this.pen.smallTo(said.apply(pointed), trackX + trackW + SAID_W - 2, middle - 3, this.pen.ink());
        if (holds) {
            this.hands.holding(() -> {
                if (pointed != value) {
                    set.accept(pointed);
                }
            });
        }
        this.pen.spot(id, trackX - 2, middle - KNOB_H / 2 - 2, trackW + 4, KNOB_H + 4, () -> this.hands.hold(id,
                () -> set.accept(at(this.hands.pressedX(), trackX, trackW, least, most, step))));
    }

    /** A field to type in, under its name or beside it; gives it back for whoever reads it before it is sent. */
    TextField field(final String id, final String name, final String value, final String hint, final int most,
                    final boolean can, @Nullable final Consumer<String> sent) {
        final int x;
        final int w;
        final int at;
        if (this.look.strips()) {
            final int row = this.strip(ROW_H);
            this.pen.small(this.pen.cut(name, this.wide / 2 - PAD), this.left + PAD, row + 7,
                    can ? this.pen.ink() : this.pen.dim());
            w = this.wide / 2 - PAD;
            x = this.left + this.wide - PAD - w;
            at = row + 3;
        } else {
            final int over = name.isEmpty() ? 0 : Math.max(60, this.pen.smallW(name) + 8);
            this.pen.small(name, this.left + 6, this.y + 4, can ? this.pen.ink() : this.pen.dim());
            x = this.left + 6 + over;
            w = Math.min(DROP_W, this.wide - over - 6);
            at = this.y;
            this.y += DROP_H + 4;
        }
        final TextField field = this.hands.field(id, most);
        final int[] stands = this.pen.inWindow(x, at);
        field.setPlaceholder(hint);
        field.setEnabled(can);
        field.setBounds(stands[0], stands[1], w, DROP_H);
        field.sync(value);
        if (sent != null) {
            field.setOnCommit(sent);
        }
        return field;
    }

    /** How full something is, under its name and what it is. */
    void bar(final String name, final String value, final int percent) {
        final int tall = 24;
        final int at = this.look.strips() ? this.strip(tall) + 5 : this.y;
        final int x = this.look.strips() ? this.left + PAD : this.left + 6;
        final int w = this.look.strips() ? this.wide - 2 * PAD : this.wide - 6;
        this.pen.small(this.pen.cut(name, w - this.pen.smallW(value) - 6), x, at, this.pen.ink());
        this.pen.smallTo(value, x + w, at, this.pen.dim());
        this.pen.load(x, at + 10, w, percent);
        if (!this.look.strips()) {
            this.y += tall - 3;
        }
    }

    /**
     * Something in a list, with what can be done to it at its right.
     *
     * @param marked whether it asks to be looked at, in the colour the system marks things with
     */
    void row(final String name, @Nullable final String told, final boolean marked, final List<Key> keys) {
        int taken = this.look.strips() ? 2 * PAD : 6;
        for (final Key key : keys) {
            taken += this.pen.smallW(key.label()) + 10 + GAP;
        }
        final List<String> lines = told == null ? List.of() : this.tinyLines(told, this.wide - taken - 4);
        final int tall = told == null ? ROW_H : TOLD_ROW_H - 3 + TINY_LINE * (Math.max(1, lines.size()) - 1);
        final int at;
        final int edge;
        if (this.look.strips()) {
            at = this.strip(tall);
            edge = this.left + this.wide - PAD;
        } else {
            at = this.y;
            edge = this.left + this.wide;
            this.y += tall - 2;
        }
        int right = edge;
        for (int i = keys.size() - 1; i >= 0; i--) {
            final Key key = keys.get(i);
            final int w = this.pen.smallW(key.label()) + 10;
            right -= w;
            if (key.can()) {
                this.pen.button(key.id(), right, at + (tall - PagePen.BUTTON_H) / 2, w, key.label(), key.lit(),
                        key.pressed());
            } else {
                this.pen.buttonOff(right, at + (tall - PagePen.BUTTON_H) / 2, w, key.label());
            }
            right -= GAP;
        }
        final int x = this.left + (this.look.strips() ? PAD : 6);
        final int room = right - x - 4;
        this.pen.small(this.pen.cut(name, room), x, at + (told == null ? (tall - 7) / 2 : 4),
                marked && told == null ? this.pen.accent() : this.pen.ink());
        for (int i = 0; i < lines.size(); i++) {
            this.tiny(lines.get(i), x, at + 14 + i * TINY_LINE, room, marked ? this.pen.accent() : this.pen.dim());
        }
    }

    /** A row whose one key does what the row says. */
    void act(final String id, final String name, @Nullable final String told, final String label, final boolean can,
             final Runnable pressed) {
        this.row(name, told, false, List.of(new Key(id, label, false, can, pressed)));
    }

    /** Buttons side by side, on the window itself. */
    void buttons(final List<Key> keys) {
        this.close();
        this.y += 2;
        int x = this.left + (this.look.strips() ? 0 : 6);
        for (final Key key : keys) {
            final int w = this.pen.smallW(key.label()) + 16;
            if (x > this.left + 6 && x + w > this.left + this.wide) {
                x = this.left + (this.look.strips() ? 0 : 6);
                this.y += PagePen.BUTTON_H + GAP;
            }
            if (key.can()) {
                this.pen.button(key.id(), x, this.y, w, key.label(), key.lit(), key.pressed());
            } else {
                this.pen.buttonOff(x, this.y, w, key.label());
            }
            x += w + 5;
        }
        this.y += PagePen.BUTTON_H + 6;
    }

    /** The colours to pick from, side by side, the chosen one framed. */
    void colours(final String id, final String name, final List<Integer> colours, final int chosen,
                 final IntConsumer picked) {
        final int side = 11;
        final int x;
        final int at;
        final int step;
        if (this.look.strips()) {
            at = this.strip(ROW_H + 2) + 5;
            this.pen.small(name, this.left + PAD, at + 2, this.pen.ink());
            x = this.left + Math.max(58, this.pen.smallW(name) + PAD + 10);
            step = Math.min(28, (this.left + this.wide - PAD - side - x) / Math.max(1, colours.size() - 1));
        } else {
            this.pen.small(name, this.left + 6, this.y, this.pen.ink());
            this.y += 12;
            at = this.y;
            x = this.left + 6;
            step = Math.min(18, (this.wide - 6 - side) / Math.max(1, colours.size() - 1));
            this.y += side + 7;
        }
        for (int i = 0; i < colours.size(); i++) {
            final int nth = i;
            final int colour = 0xFF << 24 | colours.get(i);
            this.pen.fill(x + i * step, at, side, side, colour);
            if (i == chosen) {
                this.pen.outline(x + i * step - 2, at - 2, side + 4, side + 4, this.pen.ink());
            }
            this.pen.spot(id + "." + i, x + i * step - 1, at - 1, side + 2, side + 2, () -> picked.accept(nth));
        }
    }

    /**
     * Pictures in a grid, the chosen one framed; each is drawn by {@code painter} at the size it is given.
     *
     * @param names what is written under each, or empty for none
     */
    void pictures(final String id, final int count, final int cellW, final int cellH, final List<String> names,
                  final int chosen, final IPicture painter, final IntConsumer picked) {
        this.close();
        final int gap = names.isEmpty() ? 5 : 8;
        final int down = cellH + (names.isEmpty() ? gap : gap + 10);
        final int columns = Math.max(1, (this.wide + gap) / (cellW + gap));
        for (int i = 0; i < count; i++) {
            final int nth = i;
            final int x = this.left + 2 + i % columns * (cellW + gap);
            final int at = this.y + 2 + i / columns * down;
            painter.draw(i, x, at, cellW, cellH);
            this.pen.outline(x, at, cellW, cellH, this.pen.line());
            if (i == chosen) {
                this.pen.outline(x - 2, at - 2, cellW + 4, cellH + 4, this.pen.accent());
                this.pen.outline(x - 1, at - 1, cellW + 2, cellH + 2, this.pen.accent());
            }
            if (!names.isEmpty()) {
                final String name = this.pen.cut(names.get(i), cellW);
                this.pen.smallMid(name, x + cellW / 2, at + cellH + 4, this.pen.ink());
            }
            this.pen.spot(id + "." + i, x, at, cellW, down - gap, () -> picked.accept(nth));
        }
        this.y += (count + columns - 1) / columns * down + 5;
    }

    /** The page ends: the group that is open gets its foot. Gives where it ended. */
    int end() {
        this.close();
        return this.y;
    }

    /** Small letters smaller still, for what stands under a name. */
    void tiny(final String words, final int x, final int at, final int room, final int ink) {
        Texts.scaled(this.pen.graphics(), this.pen.font(),
                Texts.clip(this.pen.font(), words, Math.round(room / TINY)), x, at, TINY, ink);
    }

    /** The tick of what is chosen, for a picture that marks it itself. */
    static String[] tick() {
        return TICK;
    }

    /** Drops a list at a point of the window. */
    void drop(final List<String> options, final int chosen, final IntConsumer picked, final int[] from) {
        final DesktopState desktop = DesktopScreen.current();
        if (desktop != null) {
            this.hands.drop(options, chosen, picked, from[0], from[1], desktop.view().width(),
                    desktop.view().height());
        }
    }

    /** Where along a track the pointer is, as an amount. */
    private static int at(final double pointer, final int trackX, final int trackW, final int least, final int most,
                          final int step) {
        final double share = Math.max(0, Math.min(1, (pointer - trackX - KNOB_W / 2.0)
                / Math.max(1, trackW - KNOB_W)));
        return least + (int) Math.round(share * (most - least) / step) * step;
    }

    /** The name of a strip and what is told under it. */
    private void named(final String name, @Nullable final String told, final int at, final int tall, final int room) {
        this.pen.small(this.pen.cut(name, room - PAD), this.left + PAD, told == null ? at + (tall - 7) / 2 : at + 6,
                this.pen.ink());
        if (told != null) {
            int line = at + 17;
            for (final String part : this.tinyLines(told, room - PAD)) {
                this.tiny(part, this.left + PAD, line, room, this.pen.dim());
                line += TINY_LINE;
            }
        }
    }

    /* How tall a strip is with what is told under its name in as many lines as {@code room} pixels break it into. */
    private int tall(@Nullable final String told, final int room) {
        return told == null ? ROW_H
                : TOLD_ROW_H + TINY_LINE * (Math.max(1, this.tinyLines(told, room - PAD).size()) - 1);
    }

    private List<String> tinyLines(final String told, final int room) {
        return TextTable.wrap(told, Math.round(room / TINY), this.pen.font()::width);
    }

    /** The ground of a row {@code tall} pixels tall, as its look has it; gives where the row begins. */
    private int strip(final int tall) {
        final int at = this.y;
        if (this.look.rows() == SettingsLook.Rows.APART) {
            this.pen.card(this.left, at, this.wide, tall);
            this.y += tall + GAP;
            return at;
        }
        this.pen.fill(this.left, at, this.wide, tall, this.pen.page());
        this.pen.fill(this.left, at, 1, tall, this.pen.line());
        this.pen.fill(this.left + this.wide - 1, at, 1, tall, this.pen.line());
        this.pen.fill(this.left + (this.open ? PAD : 0), at, this.wide - (this.open ? 2 * PAD : 0), 1,
                this.pen.line());
        this.open = true;
        this.y += tall;
        return at;
    }

    private void close() {
        if (this.open) {
            this.pen.fill(this.left, this.y, this.wide, 1, this.pen.line());
            this.open = false;
            this.y += 9;
        }
    }

    /** What draws one of a grid of pictures. */
    @FunctionalInterface
    interface IPicture {

        void draw(int index, int x, int y, int w, int h);
    }

    /**
     * Something a row lets be done.
     *
     * @param lit whether it is the one that stands out
     * @param can whether it answers now
     */
    record Key(String id, String label, boolean lit, boolean can, Runnable pressed) {

        Key(final String id, final String label, final Runnable pressed) {
            this(id, label, false, true, pressed);
        }
    }
}
