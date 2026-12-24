/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql.query;

import java.util.regex.Pattern;

/** What a number looks like written in a table's cell or in a text (computers/docs/design/databases.md). */
final class IqlNumbers {

    /** A number written any way a player writes one: 007, 1,000, 2.5, .5, 1e3. */
    static final Pattern ANY = Pattern.compile("[+-]?(?:[0-9][0-9,]*(?:\\.[0-9]*)?|\\.[0-9]+)(?:[eE][+-]?[0-9]+)?");
    /** A number as the network's tables write one: no zeros before it, commas only between thousands, no exponent. */
    static final Pattern WRITTEN = Pattern.compile("-?(?:0|[1-9][0-9]*|[1-9][0-9]{0,2}(?:,[0-9]{3})+)(?:\\.[0-9]+)?");

    private IqlNumbers() {
    }
}
