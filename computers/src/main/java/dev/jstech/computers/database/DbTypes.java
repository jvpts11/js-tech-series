/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.database;

import dev.jstech.computers.program.iql.query.IqlType;
import dev.jstech.computers.program.iql.query.IqlValue;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * How a value goes into a column of a type (computers/docs/design/databases.md), as SQL converts one: a whole real
 * into a whole number, a number or a truth into text, a text that reads as one into a number or a truth, a text into
 * an item; and what values weigh in a row.
 *
 * <p>Pure: no part of the game.
 */
public final class DbTypes {

    /* What each kind of value weighs in a row, in bytes, beside a text's own. */
    private static final long NUMBER_BYTES = 8L;
    private static final long TRUTH_BYTES = 1L;
    /* The first real number past the largest whole one, two to the sixty-third. */
    private static final double WHOLE_END = 0x1p63;

    private DbTypes() {
    }

    /** {@code value} as a value of {@code type}; none as none; null when it cannot be one. */
    @Nullable
    public static IqlValue coerce(final IqlValue value, final IqlType type) {
        if (value.isNull() || value.type() == type) {
            return value;
        }
        final IqlValue read = value instanceof IqlValue.Text text ? IqlValue.read(text.value()) : value;
        return switch (type) {
            case INT -> whole(read);
            case REAL -> read.type() != null && (read.type().numeric() || read.type() == IqlType.BOOL)
                    ? IqlValue.of(read.number()) : null;
            case TEXT -> IqlValue.text(value.shown());
            case BOOL -> read instanceof IqlValue.Bool || read.type() == IqlType.INT ? IqlValue.of(read.truth()) : null;
            case TIME -> read.type() == IqlType.INT ? new IqlValue.Time((long) read.number()) : null;
            case ITEM -> value.type() == IqlType.TEXT ? new IqlValue.Item(value.shown()) : null;
            case FILEPOINTER -> value instanceof IqlValue.File ? value : null;
            case VECTOR -> value instanceof IqlValue.Vector ? value : null;
        };
    }

    /** What {@code values} weigh in a row, in bytes: a number eight, a truth one, a text its letters. */
    public static long bytesOf(final List<IqlValue> values) {
        long total = 0L;
        for (final IqlValue value : values) {
            total += switch (value) {
                case IqlValue.Null nothing -> 0L;
                case IqlValue.Bool truth -> TRUTH_BYTES;
                case IqlValue.Int whole -> NUMBER_BYTES;
                case IqlValue.Real real -> NUMBER_BYTES;
                case IqlValue.Time time -> NUMBER_BYTES;
                case IqlValue.Text text -> text.value().getBytes(StandardCharsets.UTF_8).length;
                case IqlValue.Item item -> item.id().length();
                case IqlValue.File file -> file.path().length() + NUMBER_BYTES;
                case IqlValue.Vector vector -> (long) vector.size() * Float.BYTES;
            };
        }
        return total;
    }

    /*
     * A number or a truth as a whole number, null when it is none or lies past what a whole number holds: it is
     * refused, as SQL's arithmetic overflow is, and never kept as the largest one there is.
     */
    @Nullable
    private static IqlValue whole(final IqlValue read) {
        if (read instanceof IqlValue.Int) {
            return read;
        }
        if (read.type() == null || !read.type().numeric() && read.type() != IqlType.BOOL) {
            return null;
        }
        final double number = read.number();
        return number == Math.rint(number) && number >= -WHOLE_END && number < WHOLE_END
                ? IqlValue.of((long) number) : null;
    }
}
