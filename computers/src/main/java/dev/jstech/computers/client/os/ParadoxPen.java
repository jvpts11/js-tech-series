/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.diagram.Drawing.Shape;
import dev.jstech.computers.storage.StorageKey;
import java.util.List;
import java.util.Locale;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * What Visual Paradox draws with, on its canvas and beside it: the things' pictures at two thirds of their size, lines
 * that turn at right angles with a head at their end, chips, bars, sections and the marks round what is picked. What
 * a click answers to is noted on the page's pen, which knows where the canvas is and how large.
 */
final class ParadoxPen extends ShellPen {

    private final PagePen page;
    private final ParadoxPalette.Colours colours = ParadoxPalette.get();

    /** How thick a line things go along is. */
    static final float LINE = 1.4F;
    static final float PICTURE = ParadoxThings.SIDE;
    private static final float WHOLE = 16.0F;

    ParadoxPen(final PagePen page) {
        super(page.graphics(), page.font(), null, page.pointerX(), page.pointerY());
        this.page = page;
    }

    PagePen page() {
        return this.page;
    }

    ParadoxPalette.Colours colours() {
        return this.colours;
    }

    /** What a click on that box does, known to a test by {@code id}. */
    void spot(final String id, final float x, final float y, final float w, final float h, final Runnable pressed) {
        this.page.spot(id, (int) x, (int) y, (int) Math.ceil(w), (int) Math.ceil(h), pressed);
    }

    // things

    /** A thing's picture at the size drawings have it; a word of the player's is a quill's. */
    void thing(final String thing, final float x, final float y) {
        this.thing(thing, x, y, PICTURE);
    }

    void thing(final String thing, final float x, final float y, final float side) {
        final StorageKey key = ParadoxThings.key(thing);
        if (key == null) {
            this.glyph(ParadoxSigns.CODE, x + side / 2 - 3.5F, y + side / 2 - 1.5F, this.colours.dim());
            return;
        }
        this.graphics().pose().pushPose();
        this.graphics().pose().translate(x, y, 0.0F);
        this.graphics().pose().scale(side / WHOLE, side / WHOLE, 1.0F);
        DesktopItems.data(this.graphics(), this.font(), key, 0, 0, null);
        this.graphics().pose().popPose();
    }

    /** An item's picture, {@code side} across. */
    void item(final ItemStack stack, final float x, final float y, final float side) {
        if (stack.isEmpty()) {
            return;
        }
        this.graphics().pose().pushPose();
        this.graphics().pose().translate(x, y, 0.0F);
        this.graphics().pose().scale(side / WHOLE, side / WHOLE, 1.0F);
        DesktopItems.item(this.graphics(), stack, 0, 0);
        this.graphics().pose().popPose();
    }

    // lines

    /** A line through those points, its last end a head; {@code dots} of what goes along it, moving. */
    void arrow(final float[] points, final int colour, final float thick, final boolean dots) {
        this.path(points, colour, thick, 0.0F, 0.0F);
        final int last = points.length - 2;
        final float x = points[last];
        final float y = points[last + 1];
        final float fromX = points[last - 2];
        final float fromY = points[last - 1];
        if (x > fromX) {
            this.glyph(ParadoxSigns.HEAD_RIGHT, x - 1, y - 2.5F, colour);
        } else if (x < fromX) {
            this.glyph(ParadoxSigns.HEAD_LEFT, x - 3, y - 2.5F, colour);
        } else if (y > fromY) {
            this.glyph(ParadoxSigns.HEAD_DOWN, x - 2.5F, y - 1, colour);
        } else {
            this.glyph(ParadoxSigns.HEAD_UP, x - 2.5F, y - 3, colour);
        }
        if (dots) {
            this.moving(points, colour);
        }
    }

    /** A line through those points, in pieces {@code on} long and {@code off} apart, or whole where both are 0. */
    void path(final float[] points, final int colour, final float thick, final float on, final float off) {
        for (int i = 2; i < points.length; i += 2) {
            final float fromX = Math.min(points[i - 2], points[i]);
            final float fromY = Math.min(points[i - 1], points[i + 1]);
            final float w = Math.abs(points[i] - points[i - 2]);
            final float h = Math.abs(points[i + 1] - points[i - 1]);
            final float half = thick / 2;
            if (on <= 0.0F) {
                this.rect(fromX - half, fromY - half, w + thick, h + thick, colour);
                continue;
            }
            for (float at = 0; at < Math.max(w, h); at += on + off) {
                final float piece = Math.min(on, Math.max(w, h) - at);
                if (w > h) {
                    this.rect(fromX + at, fromY - half, piece, thick, colour);
                } else {
                    this.rect(fromX - half, fromY + at, thick, piece, colour);
                }
            }
        }
    }

    /** A line that goes askew, in steps as pixels have it. */
    void slant(final float fromX, final float fromY, final float toX, final float toY, final int colour,
               final float thick) {
        final int steps = Math.max(1, Math.round(Math.max(Math.abs(toX - fromX), Math.abs(toY - fromY)) / thick));
        for (int i = 0; i <= steps; i++) {
            this.rect(fromX + (toX - fromX) * i / steps - thick / 2, fromY + (toY - fromY) * i / steps - thick / 2,
                    thick, thick, colour);
        }
    }

    /* What goes along a line while the plan runs: a dot every so far, on its way to the line's end. */
    private void moving(final float[] points, final int colour) {
        final float apart = 11.0F;
        final float step = System.currentTimeMillis() % 1_100L / 1_100.0F * apart;
        for (int i = 2; i < points.length; i += 2) {
            final float w = points[i] - points[i - 2];
            final float h = points[i + 1] - points[i - 1];
            final float whole = Math.abs(w) + Math.abs(h);
            for (float at = step; at < whole - 3; at += apart) {
                final float x = points[i - 2] + w * at / whole;
                final float y = points[i - 1] + h * at / whole;
                this.rect(x - 1.5F, y - 1.5F, 3, 3, this.colours.paper());
                this.rect(x - 0.83F, y - 0.83F, 1.67F, 1.67F, colour);
            }
        }
    }

    /** Words on a line, in a box of the line's colour, their middle there; gives half of how wide it is. */
    float label(final String words, final float x, final float y, final int colour) {
        final float w = this.wide(words, TINY) + 6;
        this.rect(x - w / 2, y - 4, w, 8.6F, this.colours.paper());
        this.frame(x - w / 2, y - 4, w, 8.6F, colour, THIN);
        this.textMid(words, x, y - 2, colour, TINY);
        return w / 2;
    }

    // shapes

    /** A box on the canvas, with what it throws under it. */
    void box(final float x, final float y, final float w, final float h, final int ground) {
        this.rect(x + EDGE, y + EDGE, w, h, this.colours.shade());
        this.rect(x, y, w, h, ground);
    }

    /** A store, a goal and the like: a thing, what it is called and a line under that. */
    void chip(final Shape shape, final int colour, final String thing, final String name, final String under,
              final boolean lit) {
        final float x = shape.x();
        final float y = shape.y();
        this.box(x, y, shape.w(), 24, this.colours.paper());
        this.frame(x, y, shape.w(), 24, colour, THIN);
        this.rect(x, y, 2.67F, 24, colour);
        this.thing(thing, x + 5, y + 6.67F);
        this.text(this.cut(name, shape.w() - 20, SMALL), x + 18, y + 4.4F, this.colours.ink(), SMALL);
        this.text(this.cut(under, shape.w() - 20, SMALL), x + 18, y + 14, lit ? colour : this.colours.dim(), SMALL);
    }

    /** Words of the player's, on yellow. */
    void note(final Shape shape) {
        final float x = shape.x();
        final float y = shape.y();
        this.box(x, y, shape.w(), shape.h(), this.colours.note());
        this.frame(x, y, shape.w(), shape.h(), this.colours.noteLine(), THIN);
        float at = y + 5;
        for (final String line : this.lines(shape.says("words"), shape.w() - 9)) {
            if (at + 8 > y + shape.h()) {
                break;
            }
            this.text(line, x + 5, at, this.colours.noteInk(), SMALL);
            at += 10;
        }
    }

    /** What is round a shape that is picked: a line and its handles. */
    void picked(final float x, final float y, final float w, final float h) {
        this.frame(x - 2, y - 2, w + 4, h + 4, this.colours.picked(), THIN);
        for (final float at : new float[] {x - 3, x + w / 2 - 1.5F, x + w}) {
            for (final float down : new float[] {y - 3, y + h}) {
                this.rect(at, down, 3.33F, 3.33F, this.colours.paper());
                this.frame(at, down, 3.33F, 3.33F, this.colours.picked(), THIN);
            }
        }
    }

    /** The lines words break into at {@code room}, those of the player's own kept. */
    List<String> lines(final String words, final float room) {
        return words.lines().flatMap(line -> line.isBlank() ? List.of("").stream()
                : this.page.lines(line, (int) room).stream()).toList();
    }

    // beside the canvas

    /** A section's name over a line, with a word at its right end when there is one. */
    void section(final float x, final float y, final float w, final String name, @Nullable final String right) {
        final String shown = name.toUpperCase(Locale.ROOT);
        final float from = this.wide(shown, TINY) + 4;
        final float to = right == null ? 0 : this.wide(right, TINY) + 4;
        this.text(shown, x, y, this.page.dim(), TINY);
        this.rect(x + from, y + 2.4F, w - from - to, THIN, this.page.line());
        if (right != null) {
            this.textTo(right, x + w, y, this.page.dim(), TINY);
        }
    }

    /** A line of a list: a thing, what it is called and a number at the right. */
    void line(final float x, final float y, final float w, @Nullable final String thing, final String name,
              final String value, final int colour) {
        if (thing != null) {
            this.thing(thing, x, y);
        }
        final float from = thing == null ? 0 : 14;
        this.text(this.cut(name, w - from - this.wide(value, SMALL) - 2, SMALL), x + from, y + 2.4F, this.page.ink(),
                SMALL);
        this.textTo(value, x + w, y + 2.4F, colour, SMALL);
    }

    /** What is said of something, on a ground of its own with a line of its colour down its left; gives its foot. */
    float said(final float x, final float y, final float w, final int ground, final int colour,
               final List<String> words, final int first) {
        final float h = 7 + words.size() * 10;
        this.rect(x, y, w, h, ground);
        this.rect(x, y, EDGE, h, colour);
        for (int i = 0; i < words.size(); i++) {
            this.text(words.get(i), x + 5, y + 4 + i * 10, i == 0 ? first : this.colours.ink(), SMALL);
        }
        return y + h;
    }

    /** A box to tick; gives where what stands beside it begins. */
    float tick(final String id, final float x, final float y, final String words, final boolean on, final float room,
               final Runnable pressed) {
        this.rect(x, y, 7, 7, this.page.page());
        this.frame(x, y, 7, 7, on ? this.page.accent() : this.page.dim(), THIN);
        if (on) {
            this.glyph(ParadoxSigns.TICK, x + 1, y + 1, this.page.accent());
        }
        final String shown = this.cut(words, room - 11, SMALL);
        this.text(shown, x + 11, y + 0.6F, this.page.ink(), SMALL);
        this.spot(id, x - 1, y - 2, 13 + this.wide(shown, SMALL), 11, pressed);
        return x + 11;
    }

    /** One of several: a ring, with a spot in it for the one chosen. */
    void choice(final float x, final float y, final boolean on) {
        this.glyph(ParadoxSigns.RING, x, y, on ? this.page.accent() : this.page.dim());
        if (on) {
            this.rect(x + 2, y + 2, 1, 1, this.page.accent());
        }
    }
}
