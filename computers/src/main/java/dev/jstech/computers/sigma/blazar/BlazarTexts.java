/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.sigma.blazar;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** What Blazar's compiler says of a component it cannot read, each with its code. */
@TextHolder
public final class BlazarTexts {

    /** The language's name, as a machine shows it. */
    public static final TextKey NAME = TextKey.of("jsc.blazar.name", "Midsoft Blazar");
    static final TextKey NOT_CLOSED = TextKey.of("jsc.blazar.not_closed", "This %s block is never closed with '}'.");
    static final TextKey CLOSES_NOTHING = TextKey.of("jsc.blazar.closes_nothing",
            "This '}' closes no @if or @foreach.");
    static final TextKey ROW_TYPE = TextKey.of("jsc.blazar.row_type",
            "A click inside a @foreach that uses var cannot keep its row: name the row's type, as in "
                    + "@foreach (StockInfo row in Network.Stock()).");
    static final TextKey BIND_FIELD = TextKey.of("jsc.blazar.bind_field",
            "@bind takes the name of a field of the page, such as @bind=\"name\".");
    static final TextKey BAD_HEADER = TextKey.of("jsc.blazar.bad_header",
            "This %s is missing its condition in brackets, or the '{' after it.");
    static final TextKey BAD_PAGE = TextKey.of("jsc.blazar.bad_page",
            "@page takes its address in quotes, starting with '/', such as @page \"/items\".");
    static final TextKey NO_PAGES = TextKey.of("jsc.blazar.no_pages",
            "The site has no page: give a component a @page.");
    /* The name two components share, and the file of the first of them. */
    static final TextKey NAME_TAKEN = TextKey.of("jsc.blazar.name_taken",
            "Another component is called %s already, %s: a component goes by its file's name, so give one another.");
    /* The name two files of the site share, and the first of them. */
    static final TextKey FILE_TAKEN = TextKey.of("jsc.blazar.file_taken",
            "Another file of the site is called %s already, %s: a file is served by its name, so give one another.");

    private BlazarTexts() {
    }
}
