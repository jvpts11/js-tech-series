/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import dev.jstech.core.text.TextPatch;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * A change to one of the things a window shows ({@link KeptFields}): the text somebody typed in, a tab they picked, a
 * box they ticked. What two players do in one window at once is told as these, each made on what its player saw, and
 * carried over what the other did meanwhile ({@link #carriedOver}).
 *
 * @param field the thing's name in its window
 * @param patch the change to its text
 * @param gone  whether the window has it no longer
 */
public record WindowChange(String field, TextPatch patch, boolean gone) {

    /* A value that is numbers and nothing else is one thing: its letters are never mended one by one. */
    private static final Pattern NUMBERS = Pattern.compile("[-0-9 .,;:|x]*");

    /** What makes {@code after} of {@code before}, one change for each thing that is another. */
    public static List<WindowChange> between(final Map<String, String> before, final Map<String, String> after) {
        final List<WindowChange> out = new ArrayList<>();
        after.forEach((field, now) -> {
            final String had = before.get(field);
            if (!now.equals(had)) {
                out.add(new WindowChange(field, patch(had == null ? "" : had, now), false));
            }
        });
        before.forEach((field, had) -> {
            if (!after.containsKey(field)) {
                out.add(new WindowChange(field, TextPatch.whole(had, ""), true));
            }
        });
        return out;
    }

    /** {@code fields} with {@code changes} made, the order of those that stay as it was. */
    public static Map<String, String> applied(final Map<String, String> fields, final List<WindowChange> changes) {
        final Map<String, String> out = new LinkedHashMap<>(fields);
        for (final WindowChange change : changes) {
            if (change.gone()) {
                out.remove(change.field());
            } else {
                out.put(change.field(), change.patch().applyTo(out.getOrDefault(change.field(), "")));
            }
        }
        return out;
    }

    /** {@code mine}, made on what was there before {@code first}, as they are to be made now that {@code first} is. */
    public static List<WindowChange> carriedOver(final List<WindowChange> mine, final List<WindowChange> first) {
        final List<WindowChange> out = new ArrayList<>(mine.size());
        for (final WindowChange change : mine) {
            WindowChange carried = change;
            for (final WindowChange before : first) {
                if (before.field().equals(change.field()) && !before.gone()) {
                    carried = new WindowChange(change.field(), carried.patch().after(before.patch()), change.gone());
                }
            }
            out.add(carried);
        }
        return out;
    }

    private static TextPatch patch(final String had, final String now) {
        return NUMBERS.matcher(had).matches() && NUMBERS.matcher(now).matches() ? TextPatch.whole(had, now)
                : TextPatch.between(had, now);
    }
}
