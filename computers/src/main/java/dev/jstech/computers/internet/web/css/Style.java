/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet.web.css;

import java.util.List;

/**
 * How one element of a page looks once every word about it has been weighed (computers/docs/design/internet.md). Colours
 * are ARGB, 0 being one nobody named; lengths are in the points the screen is drawn in.
 *
 * @param words how its text is written, which what stands inside it takes after
 * @param box   its ground, its edges and the room in and round it
 * @param flow  how what stands inside it is set out
 */
public record Style(Words words, Box box, Flow flow) {

    /** The look of a page that says nothing. */
    public static final Style PLAIN = new Style(Words.PLAIN, Box.PLAIN, Flow.PLAIN);

    /** Whether anything of its own is painted: a ground or an edge. */
    public boolean painted() {
        return box.ground().painted() || box.border().across() + box.border().down() > 0;
    }

    /** The same look standing among its neighbours another way. */
    public Style shown(final Display display) {
        return new Style(words, box, flow.shown(display));
    }

    /**
     * How text is written.
     *
     * @param size      against the common size
     * @param underline whether a line runs under it, which only a link's own does unless it says so
     * @param shadow    the colour of the shadow it throws, or 0 for none
     * @param line      how tall a line of it is against the usual, 0 for the usual
     * @param nowrap    whether it stays on one line
     * @param kept      whether its spaces and its line ends are kept as written
     * @param marks     whether a list's items have their marks
     */
    public record Words(int ink, float size, boolean bold, boolean italic, Underline underline, int shadow, Align align,
                        float line, boolean nowrap, boolean code, boolean kept, boolean marks) {

        public static final Words PLAIN = new Words(0, 1.0f, false, false, Underline.USUAL, 0, Align.LEFT, 0.0f, false,
                false, false, true);

        /** The same in another colour. */
        public Words inked(final int other) {
            return new Words(other, size, bold, italic, underline, shadow, align, line, nowrap, code, kept, marks);
        }
    }

    /**
     * The room an element takes.
     *
     * @param edges     the colours of its border's sides
     * @param autoLeft  whether what is left of the width goes to its left, half of it when both sides ask
     * @param autoRight whether it goes to its right
     * @param width     how wide it is, its border and its padding in it
     * @param most      the widest it grows
     * @param least     the shortest it is
     */
    public record Box(Ground ground, Sides border, Sides edges, Sides padding, Sides margin, boolean autoLeft,
                      boolean autoRight, Length width, Length most, Length height, Length least) {

        public static final Box PLAIN = new Box(Ground.NONE, Sides.NONE, Sides.NONE, Sides.NONE, Sides.NONE, false,
                false, Length.AUTO, Length.AUTO, Length.AUTO, Length.AUTO);

        /** What its border and its padding take of its width. */
        public int across() {
            return border.across() + padding.across();
        }

        /** What they take of its height. */
        public int down() {
            return border.down() + padding.down();
        }
    }

    /**
     * What an element is painted with.
     *
     * @param colour  its colour, or a gradient's first
     * @param foot    a gradient's last, the same as {@code colour} for one colour
     * @param across  whether the gradient runs from left to right rather than down
     * @param picture the address of the picture over it, empty for none
     * @param tiled   whether the picture is repeated rather than stretched over the whole of it
     */
    public record Ground(int colour, int foot, boolean across, String picture, boolean tiled) {

        public static final Ground NONE = new Ground(0, 0, false, "", true);

        public boolean painted() {
            return colour != 0 || foot != 0 || !picture.isEmpty();
        }
    }

    /** One number for each side of a box. */
    public record Sides(int top, int right, int bottom, int left) {

        public static final Sides NONE = new Sides(0, 0, 0, 0);

        public int across() {
            return left + right;
        }

        public int down() {
            return top + bottom;
        }
    }

    /**
     * How what stands inside an element is set out.
     *
     * @param grow     how much of the room left in a row it takes against its neighbours, 0 for none of it
     * @param gap      the room between the things of a row or a grid
     * @param columns  a grid's columns
     * @param justify  where a row's things go when they do not fill it
     * @param across   where each stands across the row
     * @param wraps    whether a row goes on under itself
     * @param vertical where a cell's or a line's own thing stands, top to bottom
     */
    public record Flow(Display display, float grow, int gap, List<Length> columns, Along justify, Along across,
                       boolean wraps, Along vertical) {

        public static final Flow PLAIN = new Flow(Display.INLINE, 0.0f, 0, List.of(), Along.START, Along.STRETCH, false,
                Along.END);

        public Flow {
            columns = List.copyOf(columns);
        }

        /** The same standing among its neighbours another way. */
        public Flow shown(final Display other) {
            return new Flow(other, grow, gap, columns, justify, across, wraps, vertical);
        }
    }

    /** What an element is among its neighbours. */
    public enum Display {
        /** Nothing of it is on the page. */
        NONE,
        /** Part of the line it is in. */
        INLINE,
        /** A box that stands in a line as a word does. */
        INLINE_BLOCK,
        /** A block of its own, under the one before it. */
        BLOCK,
        /** A block with a mark before it. */
        ITEM,
        /** A row of things side by side. */
        ROW,
        /** Things in columns. */
        GRID,
        TABLE,
        TABLE_ROW,
        CELL
    }

    /** Where text stands in its line. */
    public enum Align {
        LEFT,
        CENTER,
        RIGHT
    }

    /** Where things stand along a way they do not fill. */
    public enum Along {
        START,
        CENTER,
        END,
        /** The room left goes between them. */
        BETWEEN,
        /** They grow to fill it. */
        STRETCH
    }

    /** Whether text has a line under it. */
    public enum Underline {
        /** A link has. */
        USUAL,
        ALWAYS,
        NEVER
    }
}
