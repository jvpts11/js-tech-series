/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.diagram;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import org.jetbrains.annotations.Nullable;

/**
 * A diagram of Visual Paradox as its file keeps it (computers/docs/design/programs.md): what it is of, its name and
 * what is written under it, the shapes on it, each with a number, a place and what it says of itself, the lines drawn
 * by hand between them, and the choices the drawing as a whole keeps. What a shape says is words by name, so each kind
 * of diagram has its own and a file of a later version is still read by one that does not know all of it.
 *
 * <p>Pure: no part of the game.
 */
public final class Drawing {

    private final Kind kind;
    private String title;
    private String about = "";
    private final List<Shape> shapes = new ArrayList<>();
    private final List<Line> lines = new ArrayList<>();
    private final Map<String, String> choices = new LinkedHashMap<>();

    /** What a file of it ends with. */
    public static final String ENDING = ".vpx";
    private static final String HEAD = "visual paradox 1";
    /* What the file calls each of its lines. */
    private static final String KIND = "kind ";
    private static final String TITLE = "title ";
    private static final String ABOUT = "about ";
    private static final String CHOICE = "choice ";
    private static final String SHAPE = "shape ";
    private static final String SAYS = ". ";
    private static final String LINE = "line ";

    public Drawing(final Kind kind, final String title) {
        this.kind = kind;
        this.title = title;
    }

    /** What a drawing is of. */
    public enum Kind {

        /** What to make and how fast. */
        PLAN("plan"),
        /** Tables and their links. */
        TABLES("tables"),
        /** Computers, racks and cables. */
        NETWORK("network"),
        /** Racks seen from the front, row by row. */
        HALL("hall"),
        /** When this, do that. */
        AUTOMATION("automation"),
        /** The shape of a program. */
        CLASSES("classes");

        private final String word;

        Kind(final String word) {
            this.word = word;
        }

        /** How a file writes it. */
        public String word() {
            return this.word;
        }

        @Nullable
        static Kind of(final String word) {
            for (final Kind one : values()) {
                if (one.word.equals(word)) {
                    return one;
                }
            }
            return null;
        }
    }

    public Kind kind() {
        return this.kind;
    }

    public String title() {
        return this.title;
    }

    public void title(final String now) {
        this.title = now;
    }

    /** What is written under the title. */
    public String about() {
        return this.about;
    }

    public void about(final String now) {
        this.about = now;
    }

    /** Its shapes, in the order they were drawn. */
    public List<Shape> shapes() {
        return List.copyOf(this.shapes);
    }

    /** Its shapes of one type. */
    public List<Shape> of(final String type) {
        return this.shapes.stream().filter(shape -> shape.type().equals(type)).toList();
    }

    @Nullable
    public Shape shape(final int id) {
        return this.shapes.stream().filter(shape -> shape.id() == id).findFirst().orElse(null);
    }

    /** Draws a shape of that type there. */
    public Shape add(final String type, final int x, final int y) {
        final Shape made = new Shape(this.shapes.stream().mapToInt(Shape::id).max().orElse(0) + 1, type, x, y);
        this.shapes.add(made);
        return made;
    }

    /** Takes a shape off it, with the lines to it. */
    public void remove(final Shape shape) {
        this.shapes.remove(shape);
        this.lines.removeIf(line -> line.from() == shape.id() || line.to() == shape.id());
    }

    /** Puts a shape over the others. */
    public void raise(final Shape shape) {
        if (this.shapes.remove(shape)) {
            this.shapes.add(shape);
        }
    }

    /** The lines drawn by hand. */
    public List<Line> lines() {
        return List.copyOf(this.lines);
    }

    /** Draws a line, in the place of one of that kind between the two already. */
    public void join(final Line line) {
        this.lines.removeIf(one -> one.from() == line.from() && one.to() == line.to()
                && one.kind().equals(line.kind()));
        this.lines.add(line);
    }

    public void part(final Line line) {
        this.lines.remove(line);
    }

    /** What the drawing keeps under that name, or {@code otherwise}. */
    public String choice(final String name, final String otherwise) {
        return this.choices.getOrDefault(name, otherwise);
    }

    /** Keeps a choice of the drawing's; an empty one is let go of. */
    public void choose(final String name, final String now) {
        if (now.isEmpty()) {
            this.choices.remove(name);
        } else {
            this.choices.put(name, now);
        }
    }

    /** A place with nothing on it for a new shape {@code w} by {@code h}, looked for along rows from the top left. */
    public int[] free(final int w, final int h, final int across) {
        final int gap = 14;
        for (int y = 40; ; y += 20) {
            for (int x = 16; x + w <= Math.max(across, w + 16); x += 20) {
                final int atX = x;
                final int atY = y;
                if (this.shapes.stream().noneMatch(shape -> atX < shape.x() + Math.max(w, shape.w()) + gap
                        && shape.x() < atX + w + gap && atY < shape.y() + Math.max(h, shape.h()) + gap
                        && shape.y() < atY + h + gap)) {
                    return new int[] {x, y};
                }
            }
        }
    }

    /** As its file has it. */
    public String write() {
        final StringBuilder out = new StringBuilder(HEAD).append('\n').append(KIND).append(this.kind.word())
                .append('\n').append(TITLE).append(safe(this.title)).append('\n');
        if (!this.about.isEmpty()) {
            out.append(ABOUT).append(safe(this.about)).append('\n');
        }
        this.choices.forEach((name, value) -> out.append(CHOICE).append(name).append(' ').append(safe(value))
                .append('\n'));
        for (final Shape shape : this.shapes) {
            out.append(SHAPE).append(shape.id()).append(' ').append(shape.type()).append(' ').append(shape.x())
                    .append(' ').append(shape.y()).append(' ').append(shape.w()).append(' ').append(shape.h())
                    .append('\n');
            shape.said().forEach((name, value) -> out.append(SAYS).append(name).append(' ').append(safe(value))
                    .append('\n'));
        }
        for (final Line line : this.lines) {
            out.append(LINE).append(line.from()).append(' ').append(line.to()).append(' ').append(line.kind())
                    .append(line.says().isEmpty() ? "" : " " + safe(line.says())).append('\n');
        }
        return out.toString();
    }

    /** Reads one as its file has it, or null for what is none. */
    @Nullable
    public static Drawing read(final String text) {
        final List<String> all = text.lines().toList();
        if (all.size() < 2 || !all.getFirst().strip().equals(HEAD) || !all.get(1).startsWith(KIND)) {
            return null;
        }
        final Kind kind = Kind.of(all.get(1).substring(KIND.length()).strip().toLowerCase(Locale.ROOT));
        if (kind == null) {
            return null;
        }
        final Drawing out = new Drawing(kind, "");
        Shape last = null;
        for (final String line : all.subList(2, all.size())) {
            if (line.startsWith(TITLE)) {
                out.title = plain(line.substring(TITLE.length()));
            } else if (line.startsWith(ABOUT)) {
                out.about = plain(line.substring(ABOUT.length()));
            } else if (line.startsWith(CHOICE)) {
                final String[] parts = line.substring(CHOICE.length()).split(" ", 2);
                out.choices.put(parts[0], parts.length > 1 ? plain(parts[1]) : "");
            } else if (line.startsWith(SHAPE)) {
                last = shape(line.substring(SHAPE.length()).split(" "));
                if (last != null) {
                    out.shapes.add(last);
                }
            } else if (line.startsWith(SAYS) && last != null) {
                final String[] parts = line.substring(SAYS.length()).split(" ", 2);
                last.say(parts[0], parts.length > 1 ? plain(parts[1]) : "");
            } else if (line.startsWith(LINE)) {
                final String[] parts = line.substring(LINE.length()).split(" ", 4);
                if (parts.length >= 3 && number(parts[0]) != null && number(parts[1]) != null) {
                    out.lines.add(new Line(number(parts[0]), number(parts[1]), parts[2],
                            parts.length > 3 ? plain(parts[3]) : ""));
                }
            }
        }
        return out;
    }

    /** The same drawing, of its own: what is done to one leaves the other as it is. */
    public Drawing copy() {
        return Objects.requireNonNull(read(this.write()), "a drawing reads what it wrote");
    }

    @Nullable
    private static Shape shape(final String[] parts) {
        final Integer[] of = new Integer[parts.length];
        for (int i = 0; i < parts.length; i++) {
            of[i] = i == 1 ? Integer.valueOf(0) : number(parts[i]);
            if (of[i] == null) {
                return null;
            }
        }
        if (parts.length < 4) {
            return null;
        }
        final Shape out = new Shape(of[0], parts[1], of[2], of[3]);
        if (parts.length >= 6) {
            out.size(of[4], of[5]);
        }
        return out;
    }

    @Nullable
    private static Integer number(final String word) {
        try {
            return Integer.valueOf(word);
        } catch (final NumberFormatException none) {
            return null;
        }
    }

    /* A value takes one line of the file whatever it holds. */
    private static String safe(final String value) {
        return value.replace("\\", "\\\\").replace("\r", "").replace("\n", "\\n");
    }

    private static String plain(final String value) {
        final StringBuilder out = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            final char at = value.charAt(i);
            if (at == '\\' && i + 1 < value.length()) {
                i++;
                out.append(value.charAt(i) == 'n' ? '\n' : value.charAt(i));
            } else {
                out.append(at);
            }
        }
        return out.toString();
    }

    /** A shape of a drawing. */
    public static final class Shape {

        private final int id;
        private final String type;
        private int x;
        private int y;
        private int w;
        private int h;
        private final Map<String, String> said = new LinkedHashMap<>();

        Shape(final int id, final String type, final int x, final int y) {
            this.id = id;
            this.type = type;
            this.x = x;
            this.y = y;
        }

        public int id() {
            return this.id;
        }

        /** What it is, in its kind of diagram's own words. */
        public String type() {
            return this.type;
        }

        public int x() {
            return this.x;
        }

        public int y() {
            return this.y;
        }

        /** How large it was drawn last, or as the player made it. */
        public int w() {
            return this.w;
        }

        public int h() {
            return this.h;
        }

        /** Moves it, never off the drawing's top or left. */
        public void move(final int toX, final int toY) {
            this.x = Math.max(0, toX);
            this.y = Math.max(0, toY);
        }

        public void size(final int wide, final int tall) {
            this.w = wide;
            this.h = tall;
        }

        /** What it says under that name, or nothing. */
        public String says(final String name) {
            return this.said.getOrDefault(name, "");
        }

        /** The number it says under that name, or {@code otherwise}. */
        public double number(final String name, final double otherwise) {
            try {
                return Double.parseDouble(this.says(name));
            } catch (final NumberFormatException none) {
                return otherwise;
            }
        }

        /** Has it say {@code value} under that name; an empty value says nothing. */
        public Shape say(final String name, final String value) {
            if (value.isEmpty()) {
                this.said.remove(name);
            } else {
                this.said.put(name, value);
            }
            return this;
        }

        /** All it says, in the order it was said. */
        public Map<String, String> said() {
            return Collections.unmodifiableMap(new LinkedHashMap<>(this.said));
        }

        /** What it says under {@code name.0}, {@code name.1} and on, in order. */
        public List<String> list(final String name) {
            final List<String> out = new ArrayList<>();
            for (int i = 0; this.said.containsKey(name + "." + i); i++) {
                out.add(this.said.get(name + "." + i));
            }
            return out;
        }

        /** Has it say those under {@code name.0}, {@code name.1} and on, and no others. */
        public Shape list(final String name, final List<String> values) {
            this.said.keySet().removeIf(one -> one.startsWith(name + "."));
            for (int i = 0; i < values.size(); i++) {
                this.said.put(name + "." + i, values.get(i));
            }
            return this;
        }
    }

    /**
     * A line drawn by hand from one shape to another.
     *
     * @param kind what it means, in its kind of diagram's own words
     * @param says what is written on it, or nothing
     */
    public record Line(int from, int to, String kind, String says) {
    }
}
