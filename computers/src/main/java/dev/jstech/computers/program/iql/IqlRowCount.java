/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/**
 * What a read says of itself when it has nothing more to say: how many rows it answered.
 *
 * <p>Pure: no part of the game.
 */
@TextHolder
public final class IqlRowCount {

    private static final TextKey ROWS_ONE = TextKey.of("jsc.service.iql.rows_one", "%s row");
    private static final TextKey ROWS_MANY = TextKey.of("jsc.service.iql.rows_many", "%s rows");

    private IqlRowCount() {
    }

    /** That a read answered {@code rows} rows. */
    public static Text of(final int rows) {
        return (rows == 1 ? ROWS_ONE : ROWS_MANY).with(rows);
    }

    /**
     * Whether {@code said} only counts the rows a read answered, which whoever lists the rows need not say; a plan's
     * line, or what an engine says over a list of its own, tells more than its rows do.
     */
    public static boolean is(final Text said) {
        return said instanceof Text.Translated line && (line.key().equals(ROWS_ONE) || line.key().equals(ROWS_MANY));
    }
}
