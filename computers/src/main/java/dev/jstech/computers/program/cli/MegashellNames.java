/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import java.util.Locale;
import java.util.function.UnaryOperator;
import org.jetbrains.annotations.Nullable;

/**
 * The names a line of Megashell's writes with a dollar: {@code $name} for what the player set, {@code $env:PATH} for
 * what the machine answers for, and {@code $_} for the thing at hand in a block that runs once for each. With them goes
 * {@code ~}, which begins a path at the person's own folder.
 *
 * <p>Words between single quotes are left as they are. A value with spaces in it that lands outside quotes is put
 * between them, so it stays one word, as a value of this shell's is one thing however it reads.
 */
final class MegashellNames {

    private static final String ENVIRONMENT = "env:";
    private static final String ITEM = "_";
    private static final String HERE = "pwd";
    private static final String HOME = "home";
    /* Whether the last command worked, and what it ended with. */
    private static final String WORKED = "?";
    private static final String STATUS = "lastexitcode";

    private MegashellNames() {
    }

    /** The line with every name put in but {@code $_}, which only the block it stands in can say. */
    static String expand(final String line, final ICliComputer computer) {
        return filled(homeward(line, computer), name -> {
            if (name.equals(ITEM) || name.startsWith(ITEM + ".")) {
                return null;
            }
            if (name.equals(WORKED)) {
                return computer.exitStatus() == 0 ? "True" : "False";
            }
            if (name.equalsIgnoreCase(STATUS)) {
                return String.valueOf(computer.exitStatus());
            }
            if (name.equalsIgnoreCase(HOME) && DosNames.given(name, computer) == null) {
                return DosNames.home(computer);
            }
            final boolean environment = name.toLowerCase(Locale.ROOT).startsWith(ENVIRONMENT);
            // Only what the player set goes by its bare name; the machine's own names are the environment's.
            final String value = environment ? DosNames.standsFor(name.substring(ENVIRONMENT.length()), computer)
                    : name.equalsIgnoreCase(HERE) ? computer.currentLocation().dosPath()
                    : DosNames.given(name, computer);
            // A name nothing was given to is nothing, as this shell has it.
            return value == null ? "" : value;
        });
    }

    /** The statement of a block with {@code $_} and its properties taken for {@code item}. */
    static String withItem(final String statement, final MegashellItem item) {
        return filled(statement, name -> name.equals(ITEM) ? item.text()
                : name.startsWith(ITEM + ".") ? item.get(name.substring(ITEM.length() + 1)) : null);
    }

    /*
     * A path that begins at the person's own folder, {@code ~} alone or with a stroke after it, written whole. Only at
     * the start of a word: anywhere else it is a letter of a name.
     */
    private static String homeward(final String line, final ICliComputer computer) {
        if (line.indexOf('~') < 0) {
            return line;
        }
        final StringBuilder out = new StringBuilder(line.length());
        for (int i = 0; i < line.length(); i++) {
            final char c = line.charAt(i);
            final char before = i == 0 ? ' ' : line.charAt(i - 1);
            final char after = i + 1 == line.length() ? ' ' : line.charAt(i + 1);
            final boolean starts = Character.isWhitespace(before) || before == '"' || before == '\''
                    || before == '>' || before == '(';
            final boolean ends = Character.isWhitespace(after) || "\\/\"';|)".indexOf(after) >= 0;
            out.append(c == '~' && starts && ends ? DosNames.home(computer) : String.valueOf(c));
        }
        return out.toString();
    }

    /* Each name taken for what {@code values} gives for it; one it gives nothing for stays as it was typed. */
    private static String filled(final String line, final UnaryOperator<String> values) {
        if (line.indexOf('$') < 0) {
            return line;
        }
        final StringBuilder out = new StringBuilder(line.length());
        char quote = 0;
        for (int i = 0; i < line.length(); i++) {
            final char c = line.charAt(i);
            if (quote == 0 && (c == '"' || c == '\'')) {
                quote = c;
            } else if (c == quote) {
                quote = 0;
            }
            final String name = c == '$' && quote != '\'' ? nameAt(line, i + 1) : null;
            final String value = name == null ? null : values.apply(name);
            if (value == null) {
                out.append(c);
                continue;
            }
            final boolean apart = quote == 0 && value.chars().anyMatch(Character::isWhitespace);
            out.append(apart ? "\"" + value + "\"" : value);
            i += name.length() + (line.charAt(i + 1) == '{' ? 2 : 0);
        }
        return out.toString();
    }

    /* The name written at {@code from}, braces off, or null where a dollar is only a dollar. */
    @Nullable
    private static String nameAt(final String line, final int from) {
        if (from >= line.length()) {
            return null;
        }
        if (line.charAt(from) == '{') {
            final int close = line.indexOf('}', from);
            return close <= from + 1 ? null : line.substring(from + 1, close);
        }
        if (line.charAt(from) == WORKED.charAt(0)) {
            return WORKED;
        }
        int to = from;
        if (line.regionMatches(true, from, ENVIRONMENT, 0, ENVIRONMENT.length())) {
            to += ENVIRONMENT.length();
        }
        while (to < line.length() && (Character.isLetterOrDigit(line.charAt(to)) || line.charAt(to) == '_')) {
            to++;
        }
        // A property is only asked of the thing at hand: "$name.txt" is a name with an ending after it.
        if (line.startsWith(ITEM + ".", from) && to == from + 1) {
            to++;
            while (to < line.length() && Character.isLetterOrDigit(line.charAt(to))) {
                to++;
            }
        }
        return to == from ? null : line.substring(from, to);
    }
}
