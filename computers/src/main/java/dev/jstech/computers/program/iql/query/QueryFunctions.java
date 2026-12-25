/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql.query;

import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import java.util.function.ToLongFunction;

/**
 * What a QUERY's expressions work out (computers/docs/design/databases.md): arithmetic, joining texts, comparisons,
 * LIKE, and the functions of a row's values: ABS, ROUND, FLOOR, CEILING, LENGTH, UPPER, LOWER, TRIM, SUBSTRING,
 * REPLACE, CONCAT, COALESCE, NULLIF and IFNULL. A value worked out of none is none, as in SQL.
 *
 * <p>Pure: no part of the game.
 */
final class QueryFunctions {

    /* The names items go by, as the game tells them. */
    private static volatile IItemNames itemNames = IItemNames.NONE;
    private static final String MINECRAFT = "minecraft:";
    /* The files a FILE literal is read from while a statement runs: its computer's, by path. */
    private static final ThreadLocal<ToLongFunction<String>> FILES = new ThreadLocal<>();
    /* The vector indexes items' vectors are read from while a statement runs: its database's. */
    private static final ThreadLocal<IVectorSearch> VECTORS = new ThreadLocal<>();
    /** The vector search's functions: how far apart, an item's vector, what made two alike. */
    static final String VECTOR_DISTANCE = "VECTOR_DISTANCE";
    static final String VECTOR_EMBEDDING = "VECTOR_EMBEDDING";
    static final String VECTOR_ALIKE = "VECTOR_ALIKE";
    /* A distance is told to two places. */
    private static final double DISTANCE_PLACES = 100.0;
    /** The most letters a text a statement works out may have. */
    static final int MOST_TEXT = 65_535;

    private QueryFunctions() {
    }

    /** {@code left op right} for arithmetic and joining texts; none when either is none. */
    static IqlValue arithmetic(final String op, final IqlValue left, final IqlValue right) {
        if (left.isNull() || right.isNull()) {
            return IqlValue.NULL;
        }
        final boolean texts = left.type() == IqlType.TEXT || right.type() == IqlType.TEXT
                || left.type() == IqlType.ITEM || right.type() == IqlType.ITEM;
        if ("||".equals(op) || "+".equals(op) && texts && !numeric(left, right)) {
            final String one = left.shown();
            final String other = right.shown();
            fits((long) one.length() + other.length());
            return IqlValue.text(one + other);
        }
        final boolean whole = left.type() == IqlType.INT && right.type() == IqlType.INT;
        final double a = left.number();
        final double b = right.number();
        switch (op) {
            case "+" -> {
                return whole ? IqlValue.of((long) a + (long) b) : IqlValue.of(a + b);
            }
            case "-" -> {
                return whole ? IqlValue.of((long) a - (long) b) : IqlValue.of(a - b);
            }
            case "*" -> {
                return whole ? IqlValue.of((long) a * (long) b) : IqlValue.of(a * b);
            }
            case "/", "%" -> {
                if (b == 0.0) {
                    throw new QueryError(QueryTexts.DIVIDE_BY_ZERO.text());
                }
                if ("%".equals(op)) {
                    return whole ? IqlValue.of((long) a % (long) b) : IqlValue.of(a % b);
                }
                // Two whole numbers divide as SQL's do, into a whole one.
                return whole ? IqlValue.of((long) a / (long) b) : IqlValue.of(a / b);
            }
            default -> {
                return IqlValue.NULL;
            }
        }
    }

    /**
     * Has an item compared with a name written as text read by the name the game shows it by too
     * ({@code item = 'Oak Planks'}), and kept in a column by its id, as {@code names} tells them. Until it is set an
     * item answers to its id and the end of it only.
     */
    static void nameItemsBy(final IItemNames names) {
        itemNames = names;
    }

    /**
     * The item {@code written} names as the network's tables write it, so a column of items and the items table tell
     * one item alike: the end of its id ({@code oak_log}), or its whole id where another item's ends the same.
     */
    static String asTablesWrite(final String written) {
        final String id = itemNames.id(written.strip());
        final String end = id.substring(id.indexOf(':') + 1);
        return itemNames.id(end).equals(id) ? end : id;
    }

    /* Whether {@code text} names the item {@code id}: by its id, by the end of it, or by the name the game shows. */
    private static boolean names(final String id, final String text) {
        final String written = text.strip();
        return sameItem(written, id) || written.equalsIgnoreCase(itemNames.shown(id));
    }

    /*
     * Whether two ids are one item's. The network's own tables write the end of an id alone, so one written with no
     * namespace is any item's whose id ends in it; two written whole are the same or they are not.
     */
    private static boolean sameItem(final String one, final String other) {
        final int first = one.indexOf(':');
        final int second = other.indexOf(':');
        return first >= 0 && second >= 0 ? one.equalsIgnoreCase(other)
                : one.substring(first + 1).equalsIgnoreCase(other.substring(second + 1));
    }

    /* An id without Minecraft's namespace, which the network's own tables leave out: {@code oak_log}. */
    private static String withoutMinecraft(final String id) {
        return id.regionMatches(true, 0, MINECRAFT, 0, MINECRAFT.length()) ? id.substring(MINECRAFT.length()) : id;
    }

    /** {@code left op right} as a comparison; none when either is none. */
    static IqlValue compare(final String op, final IqlValue left, final IqlValue right) {
        if (left.isNull() || right.isNull()) {
            return IqlValue.NULL;
        }
        // An item and a name written as text are the same when the text names it: by its id, its id's end, or its name.
        if (("=".equals(op) || "<>".equals(op)) && (left instanceof IqlValue.Item || right instanceof IqlValue.Item)
                && (left instanceof IqlValue.Text || right instanceof IqlValue.Text)) {
            final IqlValue.Item item = (IqlValue.Item) (left instanceof IqlValue.Item ? left : right);
            final String text = (left instanceof IqlValue.Text ? left : right).shown();
            return IqlValue.of(names(item.id(), text) == "=".equals(op));
        }
        // Two items are the same with or without their namespace, as the network's tables write them without.
        if (("=".equals(op) || "<>".equals(op)) && left instanceof IqlValue.Item one
                && right instanceof IqlValue.Item other) {
            return IqlValue.of(sameItem(one.id(), other.id()) == "=".equals(op));
        }
        final int c = left.compareTo(right);
        return IqlValue.of(switch (op) {
            case "=" -> c == 0;
            case "<>" -> c != 0;
            case "<" -> c < 0;
            case ">" -> c > 0;
            case "<=" -> c <= 0;
            case ">=" -> c >= 0;
            default -> false;
        });
    }

    /** Whether {@code value} matches SQL's {@code pattern}: an item by its id or by the name the game shows it by. */
    static boolean likeValue(final IqlValue value, final String pattern) {
        if (value instanceof IqlValue.Item item) {
            // Its whole id too, so 'mekanism:%' finds a mod's items in a table that writes the end of an id alone.
            return like(item.id(), pattern) || like(itemNames.id(item.id()), pattern)
                    || like(itemNames.shown(item.id()), pattern);
        }
        return like(value.shown(), pattern);
    }

    /** Whether {@code text} matches SQL's {@code pattern}: % any run, _ any one character; case does not count. */
    static boolean like(final String text, final String pattern) {
        return matches(text.toLowerCase(Locale.ROOT), pattern.toLowerCase(Locale.ROOT));
    }

    /** The function {@code name} of {@code args}; an error for a name no function has. */
    static IqlValue call(final String name, final List<IqlValue> args) {
        switch (name) {
            case "COALESCE", "IFNULL", "ISNULL", "NVL" -> {
                for (final IqlValue arg : args) {
                    if (!arg.isNull()) {
                        return arg;
                    }
                }
                return IqlValue.NULL;
            }
            case "NULLIF" -> {
                return args.size() == 2 && args.get(0).same(args.get(1)) ? IqlValue.NULL : first(args);
            }
            case "CONCAT" -> {
                final StringBuilder joined = new StringBuilder();
                for (final IqlValue arg : args) {
                    joined.append(arg.isNull() ? "" : arg.shown());
                    fits(joined.length());
                }
                return IqlValue.text(joined.toString());
            }
            case QueryParser.FILE -> {
                return file(first(args).shown());
            }
            case VECTOR_DISTANCE -> {
                return distance(args);
            }
            case VECTOR_EMBEDDING -> {
                return new IqlValue.Vector(vectorOf(first(args)));
            }
            case VECTOR_ALIKE -> {
                return args.size() < 2 ? IqlValue.NULL : IqlValue.text(search().alikeIn(itemId(args.get(0)),
                        itemId(args.get(1))));
            }
            default -> {
                return single(name, args);
            }
        }
    }

    /**
     * Runs {@code work} with items' vectors read from {@code search}, the vector indexes of the database the statement
     * runs in (computers/docs/design/ai.md).
     */
    static <T> T searchingBy(final IVectorSearch search, final Supplier<T> work) {
        final IVectorSearch before = VECTORS.get();
        VECTORS.set(search);
        try {
            return work.get();
        } finally {
            if (before == null) {
                VECTORS.remove();
            } else {
                VECTORS.set(before);
            }
        }
    }

    /** How far apart two vectors point: nought for the same way, one for unrelated, two for opposite ways. */
    static double cosineDistance(final float[] a, final float[] b) {
        double dot = 0.0;
        double aa = 0.0;
        double bb = 0.0;
        for (int i = 0; i < Math.min(a.length, b.length); i++) {
            dot += (double) a[i] * b[i];
            aa += (double) a[i] * a[i];
            bb += (double) b[i] * b[i];
        }
        if (aa == 0.0 || bb == 0.0) {
            return 1.0;
        }
        return 1.0 - dot / (Math.sqrt(aa) * Math.sqrt(bb));
    }

    /* VECTOR_DISTANCE: how far apart two items, or two vectors, are, to two places. */
    private static IqlValue distance(final List<IqlValue> args) {
        if (args.size() < 2 || args.get(0).isNull() || args.get(1).isNull()) {
            return IqlValue.NULL;
        }
        final double far = cosineDistance(vectorOf(args.get(0)), vectorOf(args.get(1)));
        return IqlValue.of(Math.round(far * DISTANCE_PLACES) / DISTANCE_PLACES);
    }

    /* A vector as given, or an item's as its vector index reads it; an error when no index with a model loaded does. */
    private static float[] vectorOf(final IqlValue value) {
        if (value instanceof IqlValue.Vector vector) {
            return vector.values();
        }
        final String item = itemId(value);
        final float[] read = search().vectorOf(item);
        if (read == null) {
            throw new QueryError(QueryTexts.NO_VECTOR.with(withoutMinecraft(item)));
        }
        return read;
    }

    /* An item by its whole id, Minecraft's when the text names no item of another: {@code diamond_pickaxe}. */
    private static String itemId(final IqlValue value) {
        final String written = itemNames.id(value.shown().strip().toLowerCase(Locale.ROOT));
        return written.indexOf(':') >= 0 ? written : MINECRAFT + written;
    }

    private static IVectorSearch search() {
        final IVectorSearch search = VECTORS.get();
        return search == null ? IVectorSearch.NONE : search;
    }

    /* The functions of one value (and a few more of its options), none of none. */
    private static IqlValue single(final String name, final List<IqlValue> args) {
        final IqlValue value = first(args);
        if (value.isNull() && !"LENGTH".equals(name) && !"LEN".equals(name)) {
            return switch (name) {
                case "ABS", "ROUND", "FLOOR", "CEILING", "CEIL", "UPPER", "LOWER", "TRIM", "SUBSTRING", "SUBSTR",
                     "REPLACE" -> IqlValue.NULL;
                default -> throw new QueryError(QueryTexts.NO_SUCH_FUNCTION.with(name));
            };
        }
        return switch (name) {
            case "ABS" -> value.type() == IqlType.INT ? IqlValue.of(Math.abs((long) value.number()))
                    : IqlValue.of(Math.abs(value.number()));
            case "ROUND" -> round(value, args.size() > 1 ? (int) args.get(1).number() : 0);
            case "FLOOR" -> IqlValue.of((long) Math.floor(value.number()));
            case "CEILING", "CEIL" -> IqlValue.of((long) Math.ceil(value.number()));
            case "LENGTH", "LEN" -> value.isNull() ? IqlValue.NULL : IqlValue.of((long) value.shown().length());
            case "UPPER" -> IqlValue.text(value.shown().toUpperCase(Locale.ROOT));
            case "LOWER" -> IqlValue.text(value.shown().toLowerCase(Locale.ROOT));
            case "TRIM" -> IqlValue.text(value.shown().trim());
            case "SUBSTRING", "SUBSTR" -> substring(value.shown(), args);
            case "REPLACE" -> args.size() < 3 ? value : IqlValue.text(replaced(value.shown(), args.get(1).shown(),
                    args.get(2).shown()));
            default -> throw new QueryError(QueryTexts.NO_SUCH_FUNCTION.with(name));
        };
    }

    /**
     * Runs {@code work} with a FILE literal weighed by {@code sizes}, a file's bytes from its path (-1 for none): the
     * files of the computer the statement was run on.
     */
    static <T> T readingFilesBy(final ToLongFunction<String> sizes, final Supplier<T> work) {
        final ToLongFunction<String> before = FILES.get();
        FILES.set(sizes);
        try {
            return work.get();
        } finally {
            if (before == null) {
                FILES.remove();
            } else {
                FILES.set(before);
            }
        }
    }

    /* The file at {@code path} on the computer running the statement, weighing what it weighs there. */
    private static IqlValue file(final String path) {
        final ToLongFunction<String> sizes = FILES.get();
        final long bytes = sizes == null || path.isBlank() ? -1L : sizes.applyAsLong(path);
        if (bytes < 0L) {
            throw new QueryError(QueryTexts.NO_SUCH_FILE.with(path));
        }
        return new IqlValue.File(path, bytes);
    }

    private static IqlValue first(final List<IqlValue> args) {
        return args.isEmpty() ? IqlValue.NULL : args.getFirst();
    }

    private static boolean numeric(final IqlValue left, final IqlValue right) {
        return !(IqlValue.read(left.shown()) instanceof IqlValue.Text)
                && !(IqlValue.read(right.shown()) instanceof IqlValue.Text);
    }

    private static IqlValue round(final IqlValue value, final int places) {
        if (value.type() == IqlType.INT && places >= 0) {
            return value;
        }
        final double scale = Math.pow(10, places);
        final double rounded = Math.round(value.number() * scale) / scale;
        return places <= 0 ? IqlValue.of((long) rounded) : IqlValue.of(rounded);
    }

    /* SUBSTRING as SQL counts it: from the 1st character, as many as asked or to the end. */
    private static IqlValue substring(final String text, final List<IqlValue> args) {
        final int from = Math.max(0, (args.size() > 1 ? (int) args.get(1).number() : 1) - 1);
        if (from >= text.length()) {
            return IqlValue.text("");
        }
        final int left = text.length() - from;
        final int length = args.size() > 2 ? Math.clamp((long) args.get(2).number(), 0, left) : left;
        return IqlValue.text(text.substring(from, from + length));
    }

    /*
     * REPLACE, its result's length worked out before it is made: each of a few nested ones can make a text twenty
     * times as long as the one inside it.
     */
    private static String replaced(final String text, final String found, final String with) {
        if (found.isEmpty()) {
            return text;
        }
        long count = 0L;
        for (int at = text.indexOf(found); at >= 0; at = text.indexOf(found, at + found.length())) {
            count++;
        }
        fits(text.length() + count * ((long) with.length() - found.length()));
        return text.replace(found, with);
    }

    /* A text of that many letters is one a statement may make. */
    private static void fits(final long letters) {
        if (letters > MOST_TEXT) {
            throw new QueryError(QueryTexts.TEXT_TOO_LONG.with(MOST_TEXT));
        }
    }

    /*
     * Gone over once, going back only to just after the last % when what follows it does not match: a pattern of many
     * of them costs its length times the text's, never every way of sharing the text out among them.
     */
    private static boolean matches(final String text, final String pattern) {
        int t = 0;
        int p = 0;
        int any = -1;
        int resumed = 0;
        while (t < text.length()) {
            final char c = p < pattern.length() ? pattern.charAt(p) : '\0';
            if (p < pattern.length() && c == '%') {
                any = p++;
                resumed = t;
            } else if (p < pattern.length() && (c == '_' || c == text.charAt(t))) {
                p++;
                t++;
            } else if (any >= 0) {
                p = any + 1;
                t = ++resumed;
            } else {
                return false;
            }
        }
        while (p < pattern.length() && pattern.charAt(p) == '%') {
            p++;
        }
        return p == pattern.length();
    }
}
