/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.guide;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The tables a sentence names by their numbers rather than by where they stand: {@code {{table}}} is the entry's next
 * table, {@code {{table:+2}}} the one after it, {@code {{table:-1}}} the one before the sentence and {@code
 * {{table:-2}}} the one before that, each written "Table 3-7" in the reader's language. A table that does not fit the
 * room left on its page may stand at the top of the next one, with the text after it filling the room, so "the table
 * below" would not always be true; its number always is.
 */
@TextHolder
final class TableRefs {

    /** A table as a sentence names it, by its number. */
    static final TextKey TABLE = TextKey.of("jscore.guide.table_ref", "Table %s");
    /* {{table}}, or {{table:}} with how many tables on (+) or back (-) from the sentence. */
    private static final Pattern NAMED = Pattern.compile("\\{\\{table(?::([+-][1-9][0-9]*))?}}");

    private TableRefs() {
    }

    /**
     * The sentence with the tables it names written as their numbers.
     *
     * @param sentence the sentence, already in the reader's language
     * @param blocks   the blocks of the entry it belongs to
     * @param at       which of them it belongs to
     * @param chapter  the chapter's number, as the tables' numbers start with it
     * @param before   how many tables the chapter numbered before the entry
     * @param text     what writes "Table 3-7" in the reader's language
     * @return the sentence; a table the entry does not have is left as written, so the slip shows on the page
     */
    static String fill(final String sentence, final List<GuideBlock> blocks, final int at, final String chapter,
                       final int before, final IGuideText text) {
        if (!sentence.contains("{{table")) {
            return sentence;
        }
        // Each table of the entry by its place, counted from one, before the sentence and after it.
        final List<Integer> earlier = new ArrayList<>();
        final List<Integer> later = new ArrayList<>();
        int count = 0;
        for (int i = 0; i < blocks.size(); i++) {
            if (blocks.get(i) instanceof GuideBlock.Table) {
                count++;
                (i < at ? earlier : later).add(count);
            }
        }
        final Matcher named = NAMED.matcher(sentence);
        final StringBuilder filled = new StringBuilder();
        while (named.find()) {
            final int step = named.group(1) == null ? 1 : Integer.parseInt(named.group(1));
            final int index = step > 0 ? step - 1 : earlier.size() + step;
            final List<Integer> side = step > 0 ? later : earlier;
            final String written = index >= 0 && index < side.size()
                    ? text.text(TABLE.key(), chapter + "-" + (before + side.get(index))) : named.group();
            named.appendReplacement(filled, Matcher.quoteReplacement(written));
        }
        named.appendTail(filled);
        return filled.toString();
    }
}
