/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql.query;

import java.util.Arrays;
import java.util.Locale;
import org.jetbrains.annotations.Nullable;

/**
 * One value of a row of an IQL table (computers/docs/design/databases.md), of one of its column types, or none.
 * Values compare as SQL's do: numbers by value whatever their kind, text without regard to case, and nothing (NULL)
 * before everything.
 *
 * <p>Pure: no part of the game.
 */
public sealed interface IqlValue extends Comparable<IqlValue>
        permits IqlValue.Null, IqlValue.Int, IqlValue.Real, IqlValue.Text, IqlValue.Bool, IqlValue.Time,
        IqlValue.Item, IqlValue.File, IqlValue.Vector {

    /** No value, SQL's NULL. */
    Null NULL = new Null();
    /** True. */
    Bool TRUE = new Bool(true);
    /** False. */
    Bool FALSE = new Bool(false);

    /** Its type; null for no value. */
    @Nullable
    IqlType type();

    /** How a result shows it. */
    String shown();

    /** Whether it is no value. */
    default boolean isNull() {
        return this instanceof Null;
    }

    /** It as a number, for arithmetic and sums: a number's value, a truth as one or none, anything else none. */
    default double number() {
        return 0.0;
    }

    /** Whether it reads as true where a condition asks: a true truth, a number other than nought. */
    default boolean truth() {
        return false;
    }

    /** A whole number. */
    static IqlValue of(final long value) {
        return new Int(value);
    }

    /** A real number. */
    static IqlValue of(final double value) {
        return new Real(value);
    }

    /** A truth. */
    static IqlValue of(final boolean value) {
        return value ? TRUE : FALSE;
    }

    /** Text. */
    static IqlValue text(final String value) {
        return new Text(value);
    }

    /**
     * A cell as a table's text gives it, read as what it looks like: a whole or real number, a truth, or else text; an
     * empty cell is no value. Only what a table writes for a number is one, so a text a player chose that merely reads
     * as one ({@code 007}, {@code 1e3}) stays as they wrote it.
     */
    static IqlValue cell(@Nullable final String cell) {
        return cell == null || cell.isEmpty() || !Character.isDigit(cell.charAt(cell.length() - 1))
                || IqlNumbers.WRITTEN.matcher(cell).matches() ? read(cell) : text(cell);
    }

    /**
     * A text read as what it says: a whole or real number, however it is written, a truth, or else text; an empty one
     * is no value.
     */
    static IqlValue read(@Nullable final String cell) {
        if (cell == null || cell.isEmpty()) {
            return NULL;
        }
        if ("true".equalsIgnoreCase(cell) || "false".equalsIgnoreCase(cell)) {
            return of(Boolean.parseBoolean(cell.toLowerCase(Locale.ROOT)));
        }
        if (!IqlNumbers.ANY.matcher(cell).matches()) {
            // Java would read 2F and 3D as numbers too, which are a chest's and a room's names.
            return text(cell);
        }
        final String plain = cell.replace(",", "");
        try {
            return of(Long.parseLong(plain));
        } catch (final NumberFormatException notWhole) {
            try {
                final double real = Double.parseDouble(plain);
                return Double.isFinite(real) ? of(real) : text(cell);
            } catch (final NumberFormatException notReal) {
                return text(cell);
            }
        }
    }

    @Override
    default int compareTo(final IqlValue other) {
        if (isNull() || other.isNull()) {
            return Boolean.compare(!isNull(), !other.isNull());
        }
        final IqlType mine = type();
        final IqlType theirs = other.type();
        if (mine != null && theirs != null && (mine.numeric() || mine == IqlType.BOOL || mine == IqlType.TIME)
                && (theirs.numeric() || theirs == IqlType.BOOL || theirs == IqlType.TIME)) {
            return Double.compare(number(), other.number());
        }
        return shown().compareToIgnoreCase(other.shown());
    }

    /**
     * The order values of any kinds sort in: none first, then the numbers, truths and times by what they are, then
     * everything else by its text. A comparison reads a number beside a text as text, which is right for the two of
     * them and no order for a column that holds both: 9 is before 10, 10 before 1x, and 1x before 9.
     */
    static int sorted(final IqlValue left, final IqlValue right) {
        final int kinds = Integer.compare(left.sortsAmong(), right.sortsAmong());
        return kinds != 0 ? kinds : left.compareTo(right);
    }

    private int sortsAmong() {
        final IqlType type = type();
        if (type == null) {
            return 0;
        }
        return type.numeric() || type == IqlType.BOOL || type == IqlType.TIME ? 1 : 2;
    }

    /** Whether it equals {@code other} as a comparison does: the same number, the same text whatever its case. */
    default boolean same(final IqlValue other) {
        return !isNull() && !other.isNull() && compareTo(other) == 0;
    }

    /** SQL's NULL. */
    record Null() implements IqlValue {
        @Override
        public IqlType type() {
            return null;
        }

        @Override
        public String shown() {
            return "NULL";
        }
    }

    /** A whole number. */
    record Int(long value) implements IqlValue {
        @Override
        public IqlType type() {
            return IqlType.INT;
        }

        @Override
        public String shown() {
            return Long.toString(value);
        }

        @Override
        public double number() {
            return value;
        }

        @Override
        public boolean truth() {
            return value != 0L;
        }
    }

    /** A real number. */
    record Real(double value) implements IqlValue {
        @Override
        public IqlType type() {
            return IqlType.REAL;
        }

        @Override
        public String shown() {
            return value == Math.rint(value) && Math.abs(value) < 1e15 ? Long.toString((long) value)
                    : String.format(Locale.ROOT, "%.4f", value).replaceAll("0+$", "").replaceAll("\\.$", "");
        }

        @Override
        public double number() {
            return value;
        }

        @Override
        public boolean truth() {
            return value != 0.0;
        }
    }

    /** Text. */
    record Text(String value) implements IqlValue {
        @Override
        public IqlType type() {
            return IqlType.TEXT;
        }

        @Override
        public String shown() {
            return value;
        }

        @Override
        public double number() {
            final IqlValue read = IqlValue.read(value);
            return read instanceof Text ? 0.0 : read.number();
        }
    }

    /** True or false. */
    record Bool(boolean value) implements IqlValue {
        @Override
        public IqlType type() {
            return IqlType.BOOL;
        }

        @Override
        public String shown() {
            return value ? "true" : "false";
        }

        @Override
        public double number() {
            return value ? 1.0 : 0.0;
        }

        @Override
        public boolean truth() {
            return value;
        }
    }

    /** A moment of the game's time, in ticks. */
    record Time(long ticks) implements IqlValue {
        @Override
        public IqlType type() {
            return IqlType.TIME;
        }

        @Override
        public String shown() {
            return Long.toString(ticks);
        }

        @Override
        public double number() {
            return ticks;
        }
    }

    /**
     * The item {@code written} names by its id, the end of its id or the name the game shows, told as the network's own
     * tables tell it; one nothing in the game goes by is kept as it is written.
     */
    static IqlValue item(final String written) {
        return new Item(QueryFunctions.asTablesWrite(written));
    }

    /** An item of the game, by its id. */
    record Item(String id) implements IqlValue {
        @Override
        public IqlType type() {
            return IqlType.ITEM;
        }

        @Override
        public String shown() {
            return id;
        }
    }

    /** A whole file kept in the database: where it came from, and how much it weighs. */
    record File(String path, long bytes) implements IqlValue {
        @Override
        public IqlType type() {
            return IqlType.FILEPOINTER;
        }

        @Override
        public String shown() {
            return path;
        }

        @Override
        public double number() {
            return bytes;
        }
    }

    /**
     * A vector of real numbers, an embedding of an item: shown as its first few values and its length. Two vectors are
     * the same when every value is.
     */
    record Vector(float[] values) implements IqlValue {

        /** How many of its values a result shows before its length. */
        public static final int SHOWN = 3;

        public Vector {
            values = values.clone();
        }

        @Override
        public float[] values() {
            return values.clone();
        }

        /** How many values it has. */
        public int size() {
            return values.length;
        }

        /** Its {@code index}th value. */
        public float at(final int index) {
            return values[index];
        }

        @Override
        public IqlType type() {
            return IqlType.VECTOR;
        }

        @Override
        public String shown() {
            final StringBuilder out = new StringBuilder("[");
            for (int i = 0; i < Math.min(SHOWN, values.length); i++) {
                out.append(i == 0 ? "" : ", ").append(String.format(Locale.ROOT, "%.2f", values[i]));
            }
            return out.append(values.length > SHOWN ? ", ..." : "").append("] (").append(values.length).append(')')
                    .toString();
        }

        @Override
        public boolean equals(final Object other) {
            return other instanceof Vector vector && Arrays.equals(values, vector.values);
        }

        @Override
        public int hashCode() {
            return Arrays.hashCode(values);
        }

        @Override
        public String toString() {
            return shown();
        }
    }
}
