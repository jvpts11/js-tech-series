/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.install;

import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * A line typed at a live medium's shell, told into its commands the way a shell does: {@code &&} before one that is
 * run only if the last one worked, {@code ;} before one that is run in any case. Either written in quotes is a
 * letter of what is said.
 *
 * <p>And what a shell does to a word before a command sees it: {@code dev{/shm,/pts,}} is three places. Pure.
 */
public final class LiveLine {

    private static final String AND = "&&";
    private static final String THEN = ";";

    private LiveLine() {
    }

    /**
     * One command of a line.
     *
     * @param text      the command, as it was typed
     * @param afterGood whether it is run only if the one before it worked
     */
    record Command(String text, boolean afterGood) {
    }

    /**
     * The commands of that line, in order; the one command, whatever it says, for a line that joins none. Null when
     * an {@code &&} has nothing on one of its sides, which a shell does not take.
     */
    @Nullable
    static List<Command> of(final String line) {
        final List<Command> commands = new ArrayList<>();
        char quote = 0;
        int from = 0;
        boolean afterGood = false;
        for (int i = 0; i < line.length(); i++) {
            final char c = line.charAt(i);
            if (quote != 0) {
                quote = c == quote ? 0 : quote;
            } else if (c == '"' || c == '\'') {
                quote = c;
            } else if (c == ';' || line.startsWith(AND, i)) {
                final String command = line.substring(from, i).trim();
                if (command.isEmpty() && (afterGood || c != ';')) {
                    return null;
                }
                if (!command.isEmpty()) {
                    commands.add(new Command(command, afterGood));
                }
                afterGood = c != ';';
                i += afterGood ? 1 : 0;
                from = i + 1;
            }
        }
        final String last = line.substring(from).trim();
        if (last.isEmpty() && afterGood) {
            return null;
        }
        if (!last.isEmpty() || commands.isEmpty()) {
            commands.add(new Command(last, afterGood));
        }
        return commands;
    }

    /** Whether that line is more than one command, or would be if it were written whole. */
    public static boolean isSeveral(final String line) {
        final List<Command> commands = of(line);
        return commands == null || commands.size() > 1;
    }

    /** Whether the first command of that line is {@code verb}. */
    public static boolean beginsWith(final String line, final String verb) {
        final List<Command> commands = of(line);
        return commands != null && words(commands.getFirst().text())[0].equals(verb);
    }

    /** The line those commands make, which is read back as the same commands. */
    static String joined(final List<Command> commands) {
        final StringBuilder line = new StringBuilder();
        for (final Command command : commands) {
            if (!line.isEmpty()) {
                line.append(command.afterGood() ? " " + AND + " " : THEN + " ");
            }
            line.append(command.text());
        }
        return line.toString();
    }

    /** The words of a command, each that names several things in braces opened out into all of them. */
    static String[] words(final String command) {
        final List<String> out = new ArrayList<>();
        for (final String word : command.trim().split("\\s+")) {
            opened("", word, out);
        }
        return out.toArray(String[]::new);
    }

    /* Opens the first braces of a word that hold a comma, and then what comes after them; one in quotes is left. */
    private static void opened(final String before, final String word, final List<String> out) {
        final int open = word.indexOf('{');
        final int close = word.indexOf('}', open + 1);
        if (open < 0 || close < 0 || word.indexOf(',', open) < 0 || word.indexOf(',', open) > close
                || word.indexOf('\'') >= 0 || word.indexOf('"') >= 0) {
            out.add(before + word);
            return;
        }
        for (final String one : word.substring(open + 1, close).split(",", -1)) {
            opened(before + word.substring(0, open) + one, word.substring(close + 1), out);
        }
    }
}
