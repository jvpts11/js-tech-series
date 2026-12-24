/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.engine.prophet;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.jetbrains.annotations.Nullable;

/**
 * PL/IQL, the Prophet Database's procedural language (computers/docs/design/databases.md), read into the network's
 * own procedures: a procedure written as Prophet writes it, its parameters in brackets with their types, its body
 * between BEGIN and END; a block of statements run in order; a call in brackets.
 *
 * <pre>
 * CREATE OR REPLACE PROCEDURE restock (item IN ITEM, n IN NUMBER DEFAULT 64) IS
 * BEGIN
 *   CRAFT n item;
 * END restock;
 * </pre>
 *
 * <p>becomes {@code CREATE PROCEDURE restock @item ITEM, @n INT = 64 AS CRAFT @n @item}, and
 * {@code BEGIN restock('torch'); END;} becomes {@code EXEC restock 'torch'}.
 *
 * <p>Pure: no part of the game.
 */
public final class PlIql {

    private static final Pattern PROCEDURE = Pattern.compile("(?is)CREATE\\s+(OR\\s+REPLACE\\s+)?PROCEDURE\\s+"
            + "([A-Za-z_][A-Za-z0-9_$#]*)\\s*(?:\\((.*?)\\))?\\s*(?:IS|AS)\\s+BEGIN\\b(.*)\\bEND\\b\\s*"
            + "(?:[A-Za-z_][A-Za-z0-9_$#]*)?\\s*;?\\s*/?\\s*");
    private static final Pattern BLOCK = Pattern.compile("(?is)BEGIN\\b(.*)\\bEND\\s*;?\\s*/?\\s*");
    private static final Pattern CALL = Pattern.compile(
            "(?is)(?:EXEC(?:UTE)?|CALL)?\\s*([A-Za-z_][A-Za-z0-9_$#]*)\\s*\\((.*)\\)\\s*;?\\s*");
    private static final Pattern PARAMETER = Pattern.compile(
            "(?is)([A-Za-z_][A-Za-z0-9_]*)\\s+(?:IN\\s+(?:OUT\\s+)?|OUT\\s+)?([A-Za-z_][A-Za-z0-9_]*)"
                    + "(?:\\s*\\(\\s*\\d+(?:\\s*,\\s*\\d+)?\\s*\\))?\\s*(?:(?:DEFAULT|:=)\\s*(.+))?");
    private static final Map<String, String> TYPES = Map.ofEntries(
            Map.entry("number", "INT"), Map.entry("integer", "INT"), Map.entry("int", "INT"),
            Map.entry("pls_integer", "INT"), Map.entry("binary_integer", "INT"), Map.entry("float", "REAL"),
            Map.entry("binary_double", "REAL"), Map.entry("real", "REAL"), Map.entry("varchar2", "TEXT"),
            Map.entry("varchar", "TEXT"), Map.entry("nvarchar2", "TEXT"), Map.entry("char", "TEXT"),
            Map.entry("clob", "TEXT"), Map.entry("string", "TEXT"), Map.entry("text", "TEXT"),
            Map.entry("boolean", "BOOL"), Map.entry("bool", "BOOL"), Map.entry("date", "TIME"),
            Map.entry("timestamp", "TIME"), Map.entry("item", "ITEM"));

    private PlIql() {
    }

    /** {@code statement} read as PL/IQL, or null when it is not written in it. */
    @Nullable
    public static Translated translate(final String statement) {
        final String text = statement.strip();
        Matcher found = PROCEDURE.matcher(text);
        if (found.matches()) {
            return procedure(found.group(1) != null, found.group(2), found.group(3), found.group(4));
        }
        found = BLOCK.matcher(text);
        if (found.matches()) {
            final List<String> statements = new ArrayList<>();
            for (final String one : split(found.group(1))) {
                statements.add(call(one));
            }
            return new Translated(Translated.Kind.BLOCK, statements, "");
        }
        if (text.toUpperCase(Locale.ROOT).matches("(EXEC(UTE)?|CALL)\\s.*") && text.contains("(")) {
            final String called = call(text);
            // A bracket that is only in a value ('Pipe (Copper)') is no call of PL/IQL's: the statement is the core's.
            return called.equals(text) ? null : new Translated(Translated.Kind.CALL, List.of(called), "");
        }
        return null;
    }

    private static Translated procedure(final boolean replace, final String name, @Nullable final String params,
                                        final String body) {
        final List<String> names = new ArrayList<>();
        final List<String> declared = new ArrayList<>();
        if (params != null && !params.isBlank()) {
            for (final String piece : topLevel(params, ',')) {
                final Matcher one = PARAMETER.matcher(piece.strip());
                if (!one.matches()) {
                    throw new IllegalArgumentException(piece.strip());
                }
                final String type = TYPES.get(one.group(2).toLowerCase(Locale.ROOT));
                if (type == null) {
                    throw new IllegalArgumentException(piece.strip());
                }
                names.add(one.group(1));
                declared.add("@" + one.group(1) + " " + type
                        + (one.group(3) == null ? "" : " = " + one.group(3).strip()));
            }
        }
        final List<String> statements = new ArrayList<>();
        for (final String one : split(body)) {
            statements.add(withParameters(call(one), names));
        }
        final String head = "CREATE PROCEDURE " + name + (declared.isEmpty() ? "" : " " + String.join(", ", declared));
        return new Translated(Translated.Kind.PROCEDURE, List.of(head + " AS " + String.join("; ", statements)),
                replace ? name : "");
    }

    /* A call in brackets, as PL/IQL writes it, as the network runs one; anything else as it came. */
    private static String call(final String statement) {
        final Matcher found = CALL.matcher(statement);
        if (!found.matches() || isKeyword(found.group(1))) {
            return statement;
        }
        final String args = found.group(2).strip();
        return "EXEC " + found.group(1) + (args.isEmpty() ? "" : " " + args);
    }

    /* Whether a word before brackets is a statement's own word, not a procedure called. */
    private static boolean isKeyword(final String word) {
        return switch (word.toUpperCase(Locale.ROOT)) {
            case "QUERY", "SELECT", "INSERT", "UPDATE", "DELETE", "CRAFT", "MOVE", "KEEP", "WATCH", "VALUES",
                 "WAIT", "IF" -> true;
            default -> false;
        };
    }

    /* The statements of a body, each without its semicolon, empty ones left out. */
    private static List<String> split(final String body) {
        final List<String> out = new ArrayList<>();
        for (final String piece : topLevel(body, ';')) {
            if (!piece.isBlank()) {
                out.add(piece.strip());
            }
        }
        return out;
    }

    /* Each parameter a statement names as a bare word given its at sign, outside quotes. */
    static String withParameters(final String statement, final List<String> names) {
        if (names.isEmpty()) {
            return statement;
        }
        final StringBuilder out = new StringBuilder(statement.length() + 8);
        int i = 0;
        while (i < statement.length()) {
            final char c = statement.charAt(i);
            if (c == '\'' || c == '"') {
                final int end = statement.indexOf(c, i + 1);
                final int stop = end < 0 ? statement.length() : end + 1;
                out.append(statement, i, stop);
                i = stop;
            } else if (Character.isLetter(c) || c == '_') {
                int end = i + 1;
                while (end < statement.length() && (Character.isLetterOrDigit(statement.charAt(end))
                        || statement.charAt(end) == '_')) {
                    end++;
                }
                final String word = statement.substring(i, end);
                final char before = i == 0 ? ' ' : statement.charAt(i - 1);
                final boolean bare = before != '@' && before != '.' && before != ':';
                out.append(bare && named(word, names) ? "@" + word : word);
                i = end;
            } else {
                out.append(c);
                i++;
            }
        }
        return out.toString();
    }

    private static boolean named(final String word, final List<String> names) {
        for (final String name : names) {
            if (name.equalsIgnoreCase(word)) {
                return true;
            }
        }
        return false;
    }

    /* {@code text} split at {@code separator} outside quotes and brackets. */
    private static List<String> topLevel(final String text, final char separator) {
        final List<String> out = new ArrayList<>();
        int depth = 0;
        char quote = 0;
        int start = 0;
        for (int i = 0; i < text.length(); i++) {
            final char c = text.charAt(i);
            if (quote != 0) {
                if (c == quote) {
                    quote = 0;
                }
            } else if (c == '\'' || c == '"') {
                quote = c;
            } else if (c == '(') {
                depth++;
            } else if (c == ')') {
                depth = Math.max(0, depth - 1);
            } else if (c == separator && depth == 0) {
                out.add(text.substring(start, i));
                start = i + 1;
            }
        }
        out.add(text.substring(start));
        return out;
    }

    /**
     * PL/IQL read into the network's statements.
     *
     * @param kind       what it was: a procedure made, a block, or a call
     * @param statements the network's statements, run in order
     * @param replaces   the procedure whose place the new one takes, for CREATE OR REPLACE, or empty
     */
    public record Translated(Kind kind, List<String> statements, String replaces) {

        /** What a PL/IQL statement was. */
        public enum Kind { PROCEDURE, BLOCK, CALL }
    }
}
