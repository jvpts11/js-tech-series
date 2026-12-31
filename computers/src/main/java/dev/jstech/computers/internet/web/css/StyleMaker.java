/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet.web.css;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.OptionalInt;

/**
 * Weighs what is said of one element of a page into its {@link Style}: it starts from how the text round it is written,
 * and takes one property after another, each over what was said before it. A property nobody here knows, or a value that
 * makes no sense, changes nothing, as in every browser.
 *
 * <p>One use an element.
 */
public final class StyleMaker {

    private int ink;
    private float size;
    private boolean bold;
    private boolean italic;
    private Style.Underline underline;
    private int shadow;
    private Style.Align align;
    private float line;
    private boolean nowrap;
    private boolean code;
    private boolean kept;
    private boolean marks;
    private int colour;
    private int foot;
    private boolean groundAcross;
    private String picture = "";
    private boolean tiled = true;
    private final int[] border = new int[SIDES];
    private final int[] edges = new int[SIDES];
    private final int[] padding = new int[SIDES];
    private final int[] margin = new int[SIDES];
    private final boolean[] autoMargin = new boolean[SIDES];
    private Length width = Length.AUTO;
    private Length most = Length.AUTO;
    private Length height = Length.AUTO;
    private Length least = Length.AUTO;
    private Style.Display display;
    private float grow;
    private int gap;
    private List<Length> columns = List.of();
    private Style.Along justify = Style.Along.START;
    private Style.Along across = Style.Along.STRETCH;
    private boolean wraps;
    /* Whether a row's things go one under the other instead. */
    private boolean down;
    private Style.Along vertical = Style.Along.END;

    /* What the rest of a style is worked out from. */
    private static final List<String> FIRST = List.of("font-size", "color");
    private static final int SIDES = 4;
    private static final int TOP = 0;
    private static final int RIGHT = 1;
    private static final int BOTTOM = 2;
    private static final int LEFT = 3;
    private static final String[] NAMES = {"top", "right", "bottom", "left"};
    private static final float SMALLEST = 0.4f;
    private static final float LARGEST = 6.0f;
    /* The sizes an old page's font tag counts from one to seven, the third being the common one. */
    private static final float[] FONT_SIZES = {0.65f, 0.8f, 1.0f, 1.15f, 1.5f, 2.0f, 3.0f};
    private static final int COMMON_FONT = 3;

    /** The look of something inside {@code round}, which it takes its words after, of that display. */
    public StyleMaker(final Style.Words round, final Style.Display display) {
        this.ink = round.ink();
        this.size = round.size();
        this.bold = round.bold();
        this.italic = round.italic();
        this.underline = round.underline();
        this.shadow = round.shadow();
        this.align = round.align();
        this.line = round.line();
        this.nowrap = round.nowrap();
        this.code = round.code();
        this.kept = round.kept();
        this.marks = round.marks();
        this.display = display;
    }

    /** Takes everything {@code said}, in its order, but the size and the colour of the text first: the rest go by them. */
    public StyleMaker take(final Map<String, String> said) {
        for (final String first : FIRST) {
            if (said.containsKey(first)) {
                take(first, said.get(first));
            }
        }
        said.forEach((property, value) -> {
            if (!FIRST.contains(property)) {
                take(property, value);
            }
        });
        return this;
    }

    /** The size an old page's font tag names: a number from one to seven, or how many steps from the common one. */
    public static float fontSize(final String said) {
        final String text = said.strip();
        try {
            final int number = Integer.parseInt(text.startsWith("+") ? text.substring(1) : text);
            final boolean steps = text.startsWith("+") || text.startsWith("-");
            return FONT_SIZES[Math.clamp((steps ? COMMON_FONT : 0) + number, 1, FONT_SIZES.length) - 1];
        } catch (final NumberFormatException notANumber) {
            return 1.0f;
        }
    }

    public Style done() {
        return new Style(new Style.Words(ink, size, bold, italic, underline, shadow, align, line, nowrap, code, kept,
                marks),
                new Style.Box(new Style.Ground(colour, foot, groundAcross, picture, tiled), sides(border), sides(edges),
                        sides(padding), sides(margin), autoMargin[LEFT], autoMargin[RIGHT], width, most, height, least),
                new Style.Flow(down && display == Style.Display.ROW ? Style.Display.BLOCK : display, grow, gap, columns,
                        justify, across, wraps, vertical));
    }

    private void take(final String property, final String value) {
        final String word = value.toLowerCase(Locale.ROOT);
        switch (property) {
            case "color" -> CssColor.parse(value).ifPresent(found -> ink = found);
            case "background", "background-color", "background-image" -> ground(property, value);
            case "background-repeat" -> tiled = !"no-repeat".equals(word);
            case "background-size" -> tiled = !"cover".equals(word) && !"100% 100%".equals(word)
                    && !"contain".equals(word);
            case "font-size" -> size = sized(word);
            case "font-weight" -> bold = "bold".equals(word) || "bolder".equals(word)
                    || Character.isDigit(word.charAt(0)) && word.compareTo("600") >= 0;
            case "font-style" -> italic = "italic".equals(word) || "oblique".equals(word);
            case "font-family" -> code = word.contains("mono") || word.contains("courier") || word.contains("consol");
            case "text-decoration", "text-decoration-line" -> underline = word.contains("underline")
                    ? Style.Underline.ALWAYS : Style.Underline.NEVER;
            case "text-shadow" -> shadow = shadowOf(word);
            case "text-align" -> align = switch (word) {
                case "center" -> Style.Align.CENTER;
                case "right", "end" -> Style.Align.RIGHT;
                default -> Style.Align.LEFT;
            };
            case "line-height" -> line = lineOf(word);
            case "white-space" -> {
                nowrap = "nowrap".equals(word);
                kept = word.startsWith("pre");
            }
            case "list-style", "list-style-type" -> marks = !word.contains("none");
            case "width", "flex-basis" -> width = length(word, width);
            case "max-width" -> most = length(word, most);
            case "height" -> height = length(word, height);
            case "min-height" -> least = length(word, least);
            case "display" -> display(word);
            case "flex", "flex-grow" -> flex(property, word);
            case "flex-wrap" -> wraps = word.startsWith("wrap");
            case "flex-direction" -> down = word.startsWith("column");
            case "gap", "column-gap", "grid-gap" -> gap = Math.max(0, points(word.split("\\s+")[0], gap));
            case "grid-template-columns" -> {
                columns = columnsOf(word);
                display = Style.Display.GRID;
            }
            case "justify-content" -> justify = along(word, justify);
            case "align-items" -> across = along(word, across);
            case "vertical-align" -> vertical = switch (word) {
                case "top" -> Style.Along.START;
                case "middle" -> Style.Along.CENTER;
                default -> Style.Along.END;
            };
            default -> {
                if (property.startsWith("border")) {
                    borders(property, word);
                } else if (property.startsWith("padding")) {
                    sidesOf(property, word, padding, false);
                } else if (property.startsWith("margin")) {
                    sidesOf(property, word, margin, true);
                }
            }
        }
    }

    // its ground

    /* A colour, a gradient, a picture's address, and how the picture is laid, in any order. */
    private void ground(final String property, final String value) {
        final String word = value.toLowerCase(Locale.ROOT);
        final int url = word.indexOf("url(");
        String rest = value;
        if (url >= 0) {
            final int close = value.indexOf(')', url);
            final int end = close < 0 ? value.length() : close;
            picture = value.substring(url + 4, end).strip().replace("\"", "").replace("'", "");
            rest = value.substring(0, url) + (end < value.length() ? value.substring(end + 1) : "");
        } else if ("background".equals(property) || word.startsWith("none")) {
            picture = "";
        }
        final int gradient = rest.toLowerCase(Locale.ROOT).indexOf("linear-gradient(");
        if (gradient >= 0) {
            gradient(rest.substring(gradient + "linear-gradient(".length()));
            return;
        }
        for (final String part : spaced(rest)) {
            final OptionalInt found = CssColor.parse(part);
            if (found.isPresent()) {
                colour = found.getAsInt();
                foot = colour;
            } else if ("no-repeat".equals(part) || "cover".equals(part)) {
                tiled = false;
            } else if ("repeat".equals(part)) {
                tiled = true;
            }
        }
    }

    /* "to right, #fff, #000)": where it runs, its first colour and its last. */
    private void gradient(final String inside) {
        final List<Integer> met = new ArrayList<>();
        groundAcross = false;
        for (final String part : commas(inside)) {
            final String word = part.strip().toLowerCase(Locale.ROOT);
            if (word.startsWith("to ") || word.endsWith("deg")) {
                groundAcross = word.contains("right") || word.contains("left") || word.startsWith("90")
                        || word.startsWith("270");
                if (word.contains("left") || word.contains("top")) {
                    // Written from the far side, it is the same gradient with its colours the other way.
                    met.add(0);
                }
                continue;
            }
            CssColor.parse(spaced(part).isEmpty() ? part : spaced(part).getFirst()).ifPresent(met::add);
        }
        final boolean back = !met.isEmpty() && met.getFirst() == 0;
        if (back) {
            met.removeFirst();
        }
        if (!met.isEmpty()) {
            colour = back ? met.getLast() : met.getFirst();
            foot = back ? met.getFirst() : met.getLast();
        }
    }

    // its text

    private float sized(final String word) {
        final float found = switch (word) {
            case "small" -> 0.8f;
            case "x-small", "xx-small" -> 0.65f;
            case "medium" -> 1.0f;
            case "large" -> 1.15f;
            case "x-large" -> 1.5f;
            case "xx-large" -> 2.0f;
            case "smaller" -> size * 0.85f;
            case "larger" -> size * 1.2f;
            default -> {
                final Length said = Length.parse(word, size).orElse(Length.AUTO);
                yield switch (said.unit()) {
                    case POINTS -> said.value() / Length.PIXEL / Length.TEXT;
                    case PERCENT -> size * said.value() / 100.0f;
                    case AUTO, SHARE -> size;
                };
            }
        };
        return Math.clamp(found, SMALLEST, LARGEST);
    }

    /* How tall a line is against the usual one: 1.2 of the text's own size is what a browser calls normal. */
    private float lineOf(final String word) {
        if ("normal".equals(word)) {
            return 0.0f;
        }
        final Length said = Length.parse(word, size).orElse(Length.AUTO);
        final boolean bare = !word.isEmpty() && Character.isDigit(word.charAt(word.length() - 1));
        return switch (said.unit()) {
            case POINTS -> bare ? said.value() / Length.PIXEL / 1.2f
                    : said.value() / (Length.TEXT * Length.PIXEL * size * 1.2f);
            case PERCENT -> said.value() / 120.0f;
            case AUTO, SHARE -> line;
        };
    }

    private static int shadowOf(final String word) {
        if ("none".equals(word)) {
            return 0;
        }
        for (final String part : spaced(word)) {
            final OptionalInt found = CssColor.parse(part);
            if (found.isPresent()) {
                return found.getAsInt();
            }
        }
        return CssColor.BLACK;
    }

    // how it is set out

    private void display(final String word) {
        display = switch (word) {
            case "none" -> Style.Display.NONE;
            case "inline" -> Style.Display.INLINE;
            case "inline-block", "inline-flex" -> Style.Display.INLINE_BLOCK;
            case "flex" -> Style.Display.ROW;
            case "grid" -> Style.Display.GRID;
            case "list-item" -> Style.Display.ITEM;
            case "table" -> Style.Display.TABLE;
            case "table-row" -> Style.Display.TABLE_ROW;
            case "table-cell" -> Style.Display.CELL;
            case "block" -> Style.Display.BLOCK;
            default -> display;
        };
    }

    /* "1", "2 0 auto", "0 0 120px": what it grows by, and how wide it is before it does. */
    private void flex(final String property, final String word) {
        final String[] parts = word.split("\\s+");
        try {
            grow = Math.max(0.0f, "auto".equals(parts[0]) ? 1.0f : "none".equals(parts[0]) ? 0.0f
                    : Float.parseFloat(parts[0]));
        } catch (final NumberFormatException notANumber) {
            return;
        }
        if (parts.length > 2) {
            width = length(parts[2], width);
        } else if (grow > 0.0f && "flex".equals(property) && !"auto".equals(parts[0])) {
            // Shares and nothing before them: two of the same share come out as wide as each other.
            width = Length.points(0.0f);
        }
    }

    private List<Length> columnsOf(final String word) {
        final List<Length> out = new ArrayList<>();
        String rest = word;
        final int repeat = rest.indexOf("repeat(");
        if (repeat >= 0) {
            final int close = rest.indexOf(')', repeat);
            final String[] inside = rest.substring(repeat + 7, close < 0 ? rest.length() : close).split(",", 2);
            final StringBuilder many = new StringBuilder(rest.substring(0, repeat));
            try {
                final int times = Math.clamp(Integer.parseInt(inside[0].strip()), 1, 24);
                for (int i = 0; i < times && inside.length > 1; i++) {
                    many.append(' ').append(inside[1]);
                }
            } catch (final NumberFormatException notANumber) {
                return columns;
            }
            rest = many + (close < 0 ? "" : rest.substring(close + 1));
        }
        for (final String part : rest.strip().split("\\s+")) {
            Length.parse(part, size).ifPresent(out::add);
        }
        return out;
    }

    private static Style.Along along(final String word, final Style.Along was) {
        return switch (word) {
            case "start", "flex-start", "left", "top" -> Style.Along.START;
            case "center" -> Style.Along.CENTER;
            case "end", "flex-end", "right", "baseline", "bottom" -> Style.Along.END;
            case "space-between", "space-around", "space-evenly" -> Style.Along.BETWEEN;
            case "stretch" -> Style.Along.STRETCH;
            default -> was;
        };
    }

    // its sides

    /* border: 1px solid red; border-top: ...; border-width, border-color and border-style, one to four of each. */
    private void borders(final String property, final String word) {
        if (property.contains("radius") || property.contains("collapse") || property.contains("spacing")) {
            return;
        }
        if (property.endsWith("-width") || property.endsWith("-color") || property.endsWith("-style")) {
            final List<String> parts = spaced(word);
            for (int side = 0; side < SIDES; side++) {
                if (!one(property, side)) {
                    continue;
                }
                final String part = parts.get(which(side, parts.size()));
                if (property.endsWith("-width")) {
                    border[side] = thick(part);
                } else if (property.endsWith("-color")) {
                    final int at = side;
                    CssColor.parse(part).ifPresent(found -> edges[at] = found);
                } else if ("none".equals(part)) {
                    border[side] = 0;
                }
            }
            return;
        }
        int wide = 1;
        int found = ink == 0 ? CssColor.BLACK : ink;
        for (final String part : spaced(word)) {
            final OptionalInt named = CssColor.parse(part);
            if (named.isPresent()) {
                found = named.getAsInt();
            } else if ("none".equals(part) || "0".equals(part)) {
                wide = 0;
            } else if (Length.parse(part, size).isPresent()) {
                wide = thick(part);
            }
        }
        for (int side = 0; side < SIDES; side++) {
            if (one(property, side)) {
                border[side] = wide;
                edges[side] = found;
            }
        }
    }

    /* A border there is is a point thick at the least, or a line of one of the web's pixels would never show. */
    private int thick(final String part) {
        final int found = points(part, 1);
        return found > 0 ? found : "0".equals(part) || "0px".equals(part) ? 0 : 1;
    }

    private void sidesOf(final String property, final String word, final int[] of, final boolean margins) {
        final List<String> parts = spaced(word);
        for (int side = 0; side < SIDES; side++) {
            if (!one(property, side) || parts.isEmpty()) {
                continue;
            }
            final String part = parts.get(which(side, parts.size()));
            if (margins) {
                autoMargin[side] = "auto".equals(part);
            }
            final int found = points(part, of[side]);
            of[side] = margins ? found : Math.max(0, found);
        }
    }

    /* Whether a property is about that side: about all of them when it names none. */
    private static boolean one(final String property, final int side) {
        for (int other = 0; other < SIDES; other++) {
            if (property.contains("-" + NAMES[other])) {
                return other == side;
            }
        }
        return true;
    }

    /* Which of one to four values is a side's: top, right, bottom and left, the missing ones as the side across. */
    private static int which(final int side, final int count) {
        return switch (count) {
            case 1 -> 0;
            case 2 -> side == TOP || side == BOTTOM ? 0 : 1;
            case 3 -> side == LEFT ? 1 : side;
            default -> Math.min(side, count - 1);
        };
    }

    private static Style.Sides sides(final int[] of) {
        return new Style.Sides(of[TOP], of[RIGHT], of[BOTTOM], of[LEFT]);
    }

    private Length length(final String word, final Length was) {
        return "none".equals(word) ? Length.AUTO : Length.parse(word, size).orElse(was);
    }

    private int points(final String word, final int was) {
        final Length said = Length.parse(word, size).orElse(null);
        return said == null ? was : said.unit() == Length.Unit.POINTS ? Math.round(said.value()) : 0;
    }

    /* The words of a value, one that has brackets kept whole. */
    private static List<String> spaced(final String value) {
        return split(value, ' ');
    }

    private static List<String> commas(final String value) {
        return split(value, ',');
    }

    private static List<String> split(final String value, final char at) {
        final List<String> out = new ArrayList<>();
        int depth = 0;
        final StringBuilder one = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            final char c = value.charAt(i);
            if (c == '(') {
                depth++;
            } else if (c == ')') {
                if (depth == 0) {
                    break;
                }
                depth--;
            }
            if (depth == 0 && (c == at || at == ' ' && Character.isWhitespace(c))) {
                if (!one.toString().isBlank()) {
                    out.add(one.toString().strip());
                }
                one.setLength(0);
            } else {
                one.append(c);
            }
        }
        if (!one.toString().isBlank()) {
            out.add(one.toString().strip());
        }
        return out;
    }
}
