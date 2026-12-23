/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.network;

import dev.jstech.core.text.Text;
import java.util.List;
import java.util.Objects;

/**
 * What a statement in the network's query language answered.
 *
 * @param ok      whether it was run
 * @param said    what the network says of it: how many rows, what was started, or why it was refused
 * @param columns the names of the columns, for a statement that read a table; none otherwise
 * @param rows    the rows, each with a cell for every column
 */
public record QueryAnswer(boolean ok, Text said, List<String> columns, List<List<Text>> rows) {

    public QueryAnswer {
        Objects.requireNonNull(said, "said");
        columns = List.copyOf(columns);
        rows = rows.stream().map(List::copyOf).toList();
    }
}
