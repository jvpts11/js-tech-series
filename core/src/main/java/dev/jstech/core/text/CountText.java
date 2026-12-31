/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.text;

import org.jetbrains.annotations.ApiStatus;

/**
 * A count with its noun, in both its numbers: one server, two servers.
 *
 * <p>The two are sentences of their own rather than a word with an ending put on, because how a noun is made plural,
 * and which other words change with it, is each language's to say. Declare the two keys as any others, beside each
 * other, and keep them together in one of these, so nothing that counts has to remember to ask whether it is one.
 *
 * <p>Pure: no game types.
 *
 * @param one  what is said of exactly one
 * @param many what is said of any other number, none among them
 */
@ApiStatus.Experimental
public record CountText(TextKey one, TextKey many) {

    /** The sentence for that count, with the count put into it. */
    public Text of(final long count) {
        return key(count).with(count);
    }

    /** The sentence for that count, with {@code args} put into it: for one whose count is written its own way. */
    public Text of(final long count, final Object... args) {
        return key(count).with(args);
    }

    /** Which of the two is said of that count. */
    public TextKey key(final long count) {
        return count == 1L ? this.one : this.many;
    }
}
