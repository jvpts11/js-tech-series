/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import java.util.Arrays;

/**
 * The places of an array of numbers or letters, held in the machine's own arrays rather than as an object a place: an
 * array of a million of them weighs in the game what the program is told it weighs, and is written into a save as one
 * run of numbers.
 *
 * <p>A place holds the values its type has as a program runs them: a byte, an int and a letter as a whole number (a
 * letter may be a character too), a long, a float and a double as themselves. A place never written holds zero.
 */
public final class PackedPlaces {

    private final Kind kind;
    private final byte[] small;
    private final int[] whole;
    private final long[] wide;

    /* Only the run the places' kind takes is there; the other two are null. */

    /* Set on a letter kept as a character, which tells it from one kept as its number. */
    private static final int AS_CHARACTER = 1 << 16;
    private static final int MOST_BYTE = 0xFF;

    private PackedPlaces(final Kind kind, final byte[] small, final int[] whole,
                         final long[] wide) {
        this.kind = kind;
        this.small = small;
        this.whole = whole;
        this.wide = wide;
    }

    /** Places for {@code length} values of the type named, all zero, or null for a type that is not kept packed. */
    static PackedPlaces of(final String element, final int length) {
        final Kind kind = Kind.of(element);
        if (kind == null) {
            return null;
        }
        return switch (kind.width) {
            case Byte.BYTES -> new PackedPlaces(kind, new byte[length], null, null);
            case Integer.BYTES -> new PackedPlaces(kind, null, new int[length], null);
            default -> new PackedPlaces(kind, null, null, new long[length]);
        };
    }

    /**
     * The places a save wrote down, of the type named and in whichever of the three runs it takes; null when the type
     * is not kept packed or its run is not there.
     */
    public static PackedPlaces read(final String element, final byte[] small, final int[] whole, final long[] wide) {
        final Kind kind = Kind.of(element);
        if (kind == null) {
            return null;
        }
        return new PackedPlaces(kind, kind.width == Byte.BYTES ? small.clone() : null,
                kind.width == Integer.BYTES ? whole.clone() : null, kind.width == Long.BYTES ? wide.clone() : null);
    }

    /** The type of what the places hold. */
    public String element() {
        return this.kind.element;
    }

    /** How many there are. */
    public int length() {
        if (this.small != null) {
            return this.small.length;
        }
        return this.whole != null ? this.whole.length : this.wide.length;
    }

    /** The run of bytes the places are kept in, or null when it is another. */
    public byte[] small() {
        return this.small == null ? null : this.small.clone();
    }

    /** The run of four-byte numbers the places are kept in, or null when it is another. */
    public int[] whole() {
        return this.whole == null ? null : this.whole.clone();
    }

    /** The run of eight-byte numbers the places are kept in, or null when it is another. */
    public long[] wide() {
        return this.wide == null ? null : this.wide.clone();
    }

    /** Whether a place can hold {@code value} and give it back as it was; nothing at all counts as zero. */
    boolean holds(final Object value) {
        return switch (value) {
            case null -> true;
            case Integer number -> switch (this.kind) {
                case INT -> true;
                case BYTE -> number >= 0 && number <= MOST_BYTE;
                case CHAR -> number >= 0 && number <= Character.MAX_VALUE;
                default -> false;
            };
            case Character ignored -> this.kind == Kind.CHAR;
            case Long ignored -> this.kind == Kind.LONG;
            case Float ignored -> this.kind == Kind.FLOAT;
            case Double ignored -> this.kind == Kind.DOUBLE;
            default -> false;
        };
    }

    /** What a place holds. */
    Object get(final int index) {
        return switch (this.kind) {
            case BYTE -> this.small[index] & MOST_BYTE;
            case INT -> this.whole[index];
            case CHAR -> letter(this.whole[index]);
            case FLOAT -> Float.intBitsToFloat(this.whole[index]);
            case LONG -> this.wide[index];
            case DOUBLE -> Double.longBitsToDouble(this.wide[index]);
        };
    }

    /** Puts a value {@link #holds} said yes to in a place. */
    void set(final int index, final Object value) {
        switch (this.kind) {
            case BYTE -> this.small[index] = (byte) Numbers.toInt(value);
            case INT -> this.whole[index] = Numbers.toInt(value);
            case CHAR -> this.whole[index] = value instanceof Character letter ? letter | AS_CHARACTER
                    : Numbers.toInt(value);
            case FLOAT -> this.whole[index] = Float.floatToRawIntBits(Numbers.toFloat(value));
            case LONG -> this.wide[index] = Numbers.toLong(value);
            case DOUBLE -> this.wide[index] = Double.doubleToRawLongBits(Numbers.toDouble(value));
        }
    }

    /** The same places in a run of their own, which later writes to these do not reach. */
    PackedPlaces copy() {
        return new PackedPlaces(this.kind, this.small(), this.whole(), this.wide());
    }

    @Override
    public boolean equals(final Object other) {
        return other instanceof PackedPlaces places && this.kind == places.kind
                && Arrays.equals(this.small, places.small) && Arrays.equals(this.whole, places.whole)
                && Arrays.equals(this.wide, places.wide);
    }

    @Override
    public int hashCode() {
        return this.kind.hashCode() + 31 * (Arrays.hashCode(this.small) + Arrays.hashCode(this.whole)
                + Arrays.hashCode(this.wide));
    }

    /* A letter as it was put there: the character, or its number. */
    private static Object letter(final int kept) {
        // Each side boxed by itself: joined in one expression the character would come out as a number.
        if ((kept & AS_CHARACTER) != 0) {
            return (char) kept;
        }
        return kept;
    }

    /* The types kept packed, and how many bytes a place of each takes. */
    private enum Kind {
        BYTE("byte", Byte.BYTES),
        INT("int", Integer.BYTES),
        CHAR("char", Integer.BYTES),
        FLOAT("float", Integer.BYTES),
        LONG("long", Long.BYTES),
        DOUBLE("double", Long.BYTES);

        private final String element;
        private final int width;

        Kind(final String element, final int width) {
            this.element = element;
            this.width = width;
        }

        static Kind of(final String element) {
            return switch (element) {
                case "byte" -> BYTE;
                case "int" -> INT;
                case "char" -> CHAR;
                case "float" -> FLOAT;
                case "long" -> LONG;
                case "double" -> DOUBLE;
                default -> null;
            };
        }
    }
}
