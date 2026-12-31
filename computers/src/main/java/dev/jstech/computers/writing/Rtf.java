/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.writing;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/**
 * Rich Text Format, as SimpleText and TextPad save a page with bold words, large ones or coloured ones: written the
 * way the real programs write it, so an editor of plain text that opens the file shows its codes, and read back with
 * what these pages have. A code of anything else is passed over and its words kept.
 */
public final class Rtf {

    private static final String BEGINS = "{\\rtf";
    /** Half a point, which the format counts sizes in. */
    private static final int HALVES = 2;
    private static final int HEX = 16;
    /** What a group may say it is about that holds no words of the page. */
    private static final Set<String> NO_WORDS = Set.of("stylesheet", "info", "pict", "header", "footer", "generator",
            "listtable", "listoverridetable", "themedata", "object", "fldinst");

    private Rtf() {
    }

    /** A page: its words, and how they are written. */
    public record Page(String text, RichText rich) {
    }

    /** Whether a file's content is one of these. */
    public static boolean is(final String content) {
        return content.startsWith(BEGINS);
    }

    public static String write(final Page page) {
        final String text = page.text();
        final RichText rich = page.rich();
        final List<Integer> colours = colours(rich);
        final StringBuilder out = new StringBuilder(text.length() + 160);
        out.append(BEGINS).append("1\\ansi\\deff0{\\fonttbl");
        for (final TextFace face : TextFace.values()) {
            out.append("{\\f").append(face == TextFace.SANS ? 0 : 1).append(' ').append(face.classicName()).append(";}");
        }
        out.append("}{\\colortbl;");
        for (final int colour : colours) {
            out.append("\\red").append(colour >> 16 & 0xFF).append("\\green").append(colour >> 8 & 0xFF)
                    .append("\\blue").append(colour & 0xFF).append(';');
        }
        out.append("}\n").append(side(rich.alignOf(0)));
        int at = 0;
        int line = 0;
        for (final RichText.Run run : rich.runs()) {
            codes(out, run.style(), colours);
            final int end = Math.min(text.length(), at + run.length());
            for (; at < end; at++) {
                final char c = text.charAt(at);
                if (c == '\n') {
                    line++;
                    out.append("\\par\n");
                    if (rich.alignOf(line) != rich.alignOf(line - 1)) {
                        out.append(side(rich.alignOf(line)));
                    }
                } else {
                    letter(out, c);
                }
            }
        }
        return out.append('}').toString();
    }

    public static Page read(final String content) {
        return new Reader(content).read();
    }

    private static List<Integer> colours(final RichText rich) {
        final List<Integer> out = new ArrayList<>();
        for (final RichText.Run run : rich.runs()) {
            final int colour = run.style().colour();
            if (colour != TextStyle.INK && !out.contains(colour)) {
                out.add(colour);
            }
        }
        return out;
    }

    private static String side(final TextAlign side) {
        return "\\pard" + switch (side) {
            case LEFT -> "\\ql ";
            case CENTER -> "\\qc ";
            case RIGHT -> "\\qr ";
        };
    }

    private static void codes(final StringBuilder out, final TextStyle style, final List<Integer> colours) {
        out.append("\\plain\\f").append(style.face() == TextFace.SANS ? 0 : 1).append("\\fs")
                .append(style.size() * HALVES);
        if (style.bold()) {
            out.append("\\b");
        }
        if (style.italic()) {
            out.append("\\i");
        }
        if (style.underline()) {
            out.append("\\ul");
        }
        if (style.outline()) {
            out.append("\\outl");
        }
        if (style.shadow()) {
            out.append("\\shad");
        }
        if (style.colour() != TextStyle.INK) {
            out.append("\\cf").append(colours.indexOf(style.colour()) + 1);
        }
        out.append(' ');
    }

    private static void letter(final StringBuilder out, final char c) {
        if (c == '\\' || c == '{' || c == '}') {
            out.append('\\').append(c);
        } else if (c == '\t') {
            out.append("\\tab ");
        } else if (c < 0x80) {
            out.append(c);
        } else {
            // The format counts a letter past the first half of the table as a negative number.
            out.append("\\u").append((int) (short) c).append('?');
        }
    }

    /** One reading of a file, letter by letter. */
    private static final class Reader {

        private final String content;
        private final StringBuilder text = new StringBuilder();
        private final List<RichText.Run> runs = new ArrayList<>();
        private final List<TextAlign> sides = new ArrayList<>();
        private final List<Integer> colours = new ArrayList<>();
        private final List<TextFace> faces = new ArrayList<>();
        private final Deque<State> outer = new ArrayDeque<>();
        private State now = new State(TextStyle.PLAIN, TextAlign.LEFT, Holds.WORDS, 1);
        /** The side the last paragraph kept to as the file's own group ended, or null for a file cut short. */
        @Nullable
        private TextAlign lastSide;
        /** Whether the table of colours is past its first entry, the page's own ink. */
        private boolean inkPassed;
        private int red;
        private int green;
        private int blue;
        /** How many letters stand in for one written by its number, and are to be passed over. */
        private int skip;
        private final StringBuilder face = new StringBuilder();
        private int at;

        Reader(final String content) {
            this.content = content;
        }

        Page read() {
            while (this.at < this.content.length()) {
                final char c = this.content.charAt(this.at++);
                switch (c) {
                    case '{' -> this.outer.push(this.now);
                    case '}' -> {
                        this.skip = 0;
                        if (this.outer.size() == 1) {
                            this.lastSide = this.now.side();
                        }
                        if (!this.outer.isEmpty()) {
                            this.now = this.outer.pop();
                        }
                    }
                    case '\\' -> this.code();
                    case '\n', '\r' -> {
                        // A break in the file itself is none of the page's.
                    }
                    default -> this.put(c);
                }
            }
            // The last paragraph ends with the file, not with another line, and keeps to the side it was on in it.
            this.sides.add(this.lastSide != null ? this.lastSide : this.now.side());
            return new Page(this.text.toString(), new RichText(this.runs, this.sides));
        }

        private void code() {
            if (this.at >= this.content.length()) {
                return;
            }
            final char c = this.content.charAt(this.at);
            if (!isLetter(c)) {
                this.at++;
                this.sign(c);
                return;
            }
            final int from = this.at;
            while (this.at < this.content.length() && isLetter(this.content.charAt(this.at))) {
                this.at++;
            }
            final String word = this.content.substring(from, this.at).toLowerCase(Locale.ROOT);
            final int digits = this.at;
            if (this.at < this.content.length() && this.content.charAt(this.at) == '-') {
                this.at++;
            }
            while (this.at < this.content.length() && Character.isDigit(this.content.charAt(this.at))) {
                this.at++;
            }
            final Integer value = number(this.content.substring(digits, this.at));
            if (this.at < this.content.length() && this.content.charAt(this.at) == ' ') {
                this.at++;
            }
            this.word(word, value);
        }

        /** A code of one sign: a letter that would be a code by itself, or one by its number in the old tables. */
        private void sign(final char c) {
            switch (c) {
                case '\\', '{', '}' -> this.put(c);
                case '~' -> this.put(' ');
                case '*' -> this.now = this.now.holding(Holds.NOTHING);
                case '\'' -> {
                    final int end = Math.min(this.content.length(), this.at + 2);
                    try {
                        this.put((char) Integer.parseInt(this.content.substring(this.at, end), HEX));
                    } catch (final NumberFormatException notHex) {
                        // Not a number after all: what follows is read as it stands.
                        return;
                    }
                    this.at = end;
                }
                case '\n', '\r' -> this.put('\n');
                default -> {
                    // A code of a sign these pages have nothing of.
                }
            }
        }

        private void word(final String word, final Integer value) {
            if (this.now.holds() == Holds.COLOURS || this.now.holds() == Holds.FACES) {
                this.table(word, value == null ? 0 : value);
                return;
            }
            final boolean on = value == null || value != 0;
            final TextStyle style = this.now.style();
            switch (word) {
                case "colortbl" -> this.now = this.now.holding(Holds.COLOURS);
                case "fonttbl" -> this.now = this.now.holding(Holds.FACES);
                case "par", "line" -> this.put('\n');
                case "tab" -> this.put(' ');
                case "uc" -> this.now = this.now.standingIn(value == null ? 1 : value);
                case "u" -> {
                    this.put((char) (value == null ? '?' : value));
                    this.skip = this.now.standIns();
                }
                case "pard" -> this.now = this.now.to(TextAlign.LEFT);
                case "ql", "qj" -> this.now = this.now.to(TextAlign.LEFT);
                case "qc" -> this.now = this.now.to(TextAlign.CENTER);
                case "qr" -> this.now = this.now.to(TextAlign.RIGHT);
                case "plain" -> this.now = this.now.in(TextStyle.PLAIN);
                case "b" -> this.now = this.now.in(style.withBold(on));
                case "i" -> this.now = this.now.in(style.withItalic(on));
                case "ul" -> this.now = this.now.in(style.withUnderline(on));
                case "ulnone" -> this.now = this.now.in(style.withUnderline(false));
                case "outl" -> this.now = this.now.in(style.withOutline(on));
                case "shad" -> this.now = this.now.in(style.withShadow(on));
                case "fs" -> this.now = this.now.in(style.withSize(value == null ? TextStyle.USUAL : value / HALVES));
                case "f" -> this.now = this.now.in(style.withFace(value != null && value >= 0
                        && value < this.faces.size() ? this.faces.get(value) : TextFace.SANS));
                case "cf" -> this.now = this.now.in(style.withColour(value != null && value > 0
                        && value <= this.colours.size() ? this.colours.get(value - 1) : TextStyle.INK));
                default -> {
                    if (NO_WORDS.contains(word)) {
                        this.now = this.now.holding(Holds.NOTHING);
                    }
                }
            }
        }

        private void table(final String word, final int value) {
            switch (word) {
                case "red" -> this.red = value & 0xFF;
                case "green" -> this.green = value & 0xFF;
                case "blue" -> this.blue = value & 0xFF;
                default -> {
                    // A font's family and its like, which these pages draw no difference by.
                }
            }
        }

        private void put(final char c) {
            if (this.skip > 0) {
                this.skip--;
                return;
            }
            switch (this.now.holds()) {
                case WORDS -> {
                    this.text.append(c);
                    this.runs.add(new RichText.Run(1, this.now.style()));
                    if (c == '\n') {
                        this.sides.add(this.now.side());
                    }
                }
                case COLOURS -> {
                    if (c == ';') {
                        this.colour();
                    }
                }
                case FACES -> {
                    if (c == ';') {
                        this.faces.add(faceOf(this.face.toString().strip()));
                        this.face.setLength(0);
                    } else {
                        this.face.append(c);
                    }
                }
                case NOTHING -> {
                    // Words about the file, not of the page.
                }
            }
        }

        /** The first entry of the table is the page's own ink, which has no number of its own. */
        private void colour() {
            if (this.inkPassed) {
                this.colours.add(this.red << 16 | this.green << 8 | this.blue);
            }
            this.inkPassed = true;
            this.red = 0;
            this.green = 0;
            this.blue = 0;
        }

        private static TextFace faceOf(final String name) {
            final String asked = name.toLowerCase(Locale.ROOT);
            for (final String mono : List.of("mono", "courier", "monaco", "menlo", "consol", "typewriter")) {
                if (asked.contains(mono)) {
                    return TextFace.MONO;
                }
            }
            return TextFace.SANS;
        }

        private static Integer number(final String digits) {
            try {
                return digits.isEmpty() ? null : Integer.valueOf(digits);
            } catch (final NumberFormatException tooLong) {
                return null;
            }
        }

        private static boolean isLetter(final char c) {
            return c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z';
        }
    }

    /** What the letters of a group are. */
    private enum Holds {
        WORDS,
        COLOURS,
        FACES,
        NOTHING
    }

    /** How the reader stands in a group, which ends with it. */
    private record State(TextStyle style, TextAlign side, Holds holds, int standIns) {

        State in(final TextStyle value) {
            return new State(value, this.side, this.holds, this.standIns);
        }

        State to(final TextAlign value) {
            return new State(this.style, value, this.holds, this.standIns);
        }

        State holding(final Holds value) {
            return new State(this.style, this.side, value, this.standIns);
        }

        State standingIn(final int value) {
            return new State(this.style, this.side, this.holds, Math.max(0, value));
        }
    }
}
