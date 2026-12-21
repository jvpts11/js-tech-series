/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

import dev.jstech.computers.program.iql.query.IqlType;
import dev.jstech.computers.program.iql.query.QueryParser;
import dev.jstech.computers.program.iql.query.RowParser;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import org.jetbrains.annotations.Nullable;

/**
 * A procedure's parameters (computers/docs/design/databases.md): declared after its name ({@code CREATE PROCEDURE
 * restock @min INT, @item TEXT = 'diamond' AS ...}), given by place or by name ({@code EXEC restock 64} or
 * {@code EXEC restock @min = 64}), and put into the body as values, never as words of the statement: a number is
 * checked to be one, and a text goes in quoted, so a value cannot change what a statement does.
 *
 * <p>Pure: no part of the game.
 */
public final class ProcedureParams {

    /* A parameter's name: an at sign, then a letter, then letters, digits and underscores. */
    private static final Pattern NAME = Pattern.compile("@[A-Za-z][A-Za-z0-9_]*");
    private static final Pattern WHOLE = Pattern.compile("-?\\d+");
    private static final Pattern REAL = Pattern.compile("-?\\d+(\\.\\d+)?");
    private static final Pattern WORD = Pattern.compile("[A-Za-z0-9_:./\\-]+");

    private ProcedureParams() {
    }

    /** The parameters {@code text} declares ({@code @min INT, @item TEXT = 'diamond'}); none for an empty text. */
    public static List<Param> declare(final String text) {
        final List<Param> params = new ArrayList<>();
        if (text.isBlank()) {
            return params;
        }
        for (final String piece : splitTop(text)) {
            final String one = piece.strip();
            final String[] words = one.split("\\s+", 3);
            if (words.length < 2 || !NAME.matcher(words[0]).matches()) {
                throw IqlError.of(IqlError.PARAM_DECLARATION, one);
            }
            final IqlType type = IqlType.named(words[1]).orElseThrow(
                    () -> IqlError.of(IqlError.PARAM_DECLARATION, one));
            String fallback = null;
            if (words.length == 3) {
                final String rest = words[2].strip();
                if (!rest.startsWith("=")) {
                    throw IqlError.of(IqlError.PARAM_DECLARATION, one);
                }
                fallback = checked(words[0], type, rest.substring(1).strip());
            }
            for (final Param earlier : params) {
                if (earlier.name().equalsIgnoreCase(words[0])) {
                    throw IqlError.of(IqlError.PARAM_TWICE, words[0]);
                }
            }
            params.add(new Param(words[0], type, fallback));
        }
        return params;
    }

    /**
     * The values {@code args} gives {@code params}, by place ({@code 64, 'diamond'}) or by name
     * ({@code @min = 64}), each checked against its type, a parameter not given taking its default.
     */
    public static Map<String, Bound> bind(final List<Param> params, final String args) {
        final Map<String, Bound> out = new LinkedHashMap<>();
        final List<String> pieces = args.isBlank() ? List.of() : splitTop(args);
        if (pieces.size() > params.size()) {
            throw IqlError.of(IqlError.PARAM_TOO_MANY, params.size());
        }
        for (int i = 0; i < pieces.size(); i++) {
            final String piece = pieces.get(i).strip();
            final int equals = piece.indexOf('=');
            final Param param;
            final String value;
            if (piece.startsWith("@") && equals > 0) {
                param = find(params, piece.substring(0, equals).strip());
                value = piece.substring(equals + 1).strip();
            } else {
                param = params.get(i);
                value = piece;
            }
            out.put(param.name().toLowerCase(Locale.ROOT),
                    new Bound(param.type(), checked(param.name(), param.type(), value)));
        }
        for (final Param param : params) {
            final String key = param.name().toLowerCase(Locale.ROOT);
            if (!out.containsKey(key)) {
                if (param.fallback() == null) {
                    throw IqlError.of(IqlError.PARAM_MISSING, param.name());
                }
                out.put(key, new Bound(param.type(), param.fallback()));
            }
        }
        return out;
    }

    /**
     * {@code statement} with each parameter it names replaced by its value, outside quotes: a text quoted as the
     * statement quotes ({@code 'text'} when {@code singleQuotes}, a full QUERY's or a row statement's, else
     * {@code "text"}), a number, a truth and an item as they are.
     */
    public static String substitute(final String statement, final Map<String, Bound> values,
                                    final boolean singleQuotes) {
        if (values.isEmpty() || statement.indexOf('@') < 0) {
            return statement;
        }
        final StringBuilder out = new StringBuilder(statement.length() + 16);
        char quote = 0;
        int i = 0;
        while (i < statement.length()) {
            final char c = statement.charAt(i);
            if (quote != 0) {
                out.append(c);
                quote = c == quote ? 0 : quote;
                i++;
                continue;
            }
            if (c == '\'' || c == '"') {
                quote = c;
                out.append(c);
                i++;
                continue;
            }
            if (c == '@') {
                int end = i + 1;
                while (end < statement.length() && (Character.isLetterOrDigit(statement.charAt(end))
                        || statement.charAt(end) == '_')) {
                    end++;
                }
                final String name = statement.substring(i, end);
                final Bound bound = values.get(name.toLowerCase(Locale.ROOT));
                if (bound != null) {
                    out.append(shown(name, bound, singleQuotes));
                    i = end;
                    continue;
                }
            }
            out.append(c);
            i++;
        }
        return out.toString();
    }

    /**
     * {@code statement} with its parameters given as values, quoted as its shape quotes texts: single quotes for a
     * QUERY in full and a statement on databases and rows, double for the item verbs.
     */
    public static String substitute(final String statement, final Map<String, Bound> values) {
        return substitute(statement, values, QueryParser.isFull(statement) || RowParser.isRow(statement));
    }

    /**
     * The value a program gives a parameter ({@code @min}, or {@code min}), its type read from what it is: a whole
     * number, a real one, a truth, else a text.
     */
    public static Bound boundOf(final Object value) {
        return switch (value) {
            case Long whole -> new Bound(IqlType.INT, Long.toString(whole));
            case Integer whole -> new Bound(IqlType.INT, Integer.toString(whole));
            case Double real -> new Bound(IqlType.REAL, Double.toString(real));
            case Boolean truth -> new Bound(IqlType.BOOL, truth.toString());
            case null -> new Bound(IqlType.TEXT, "");
            default -> new Bound(IqlType.TEXT, String.valueOf(value));
        };
    }

    /** A parameter's name as the values are kept by: lower case, with its at sign. */
    public static String keyOf(final String name) {
        final String lower = name.strip().toLowerCase(Locale.ROOT);
        return lower.startsWith("@") ? lower : "@" + lower;
    }

    private static String shown(final String name, final Bound bound, final boolean singleQuotes) {
        // An item is a bare word to the item verbs but a quoted name to a QUERY in full, where a bare word is a column.
        final boolean quoted = bound.type() == IqlType.TEXT || bound.type() == IqlType.FILEPOINTER
                || bound.type() == IqlType.ITEM && singleQuotes;
        if (!quoted) {
            return bound.value();
        }
        if (singleQuotes) {
            return "'" + bound.value().replace("'", "''") + "'";
        }
        if (bound.value().indexOf('"') >= 0) {
            throw IqlError.of(IqlError.PARAM_QUOTE, name);
        }
        return "\"" + bound.value() + "\"";
    }

    /* {@code value}, unquoted, checked to be of {@code type}: what {@code name} is given. */
    private static String checked(final String name, final IqlType type, final String value) {
        final String bare = unquoted(value);
        final boolean ok = switch (type) {
            case INT, TIME -> WHOLE.matcher(bare).matches();
            case REAL -> REAL.matcher(bare).matches();
            case BOOL -> bare.equalsIgnoreCase("true") || bare.equalsIgnoreCase("false");
            case ITEM -> WORD.matcher(bare).matches();
            case TEXT, FILEPOINTER -> true;
            // A vector is what an embedding model makes, never a value written out for a procedure.
            case VECTOR -> false;
        };
        if (!ok || bare.isEmpty() && type != IqlType.TEXT) {
            throw IqlError.of(IqlError.PARAM_TYPE, value, type.serializedName().toUpperCase(Locale.ROOT), name);
        }
        return type == IqlType.BOOL ? bare.toLowerCase(Locale.ROOT) : bare;
    }

    private static String unquoted(final String value) {
        if (value.length() >= 2 && (value.startsWith("'") && value.endsWith("'")
                || value.startsWith("\"") && value.endsWith("\""))) {
            return value.substring(1, value.length() - 1).replace("''", "'");
        }
        return value;
    }

    private static Param find(final List<Param> params, final String name) {
        for (final Param param : params) {
            if (param.name().equalsIgnoreCase(name)) {
                return param;
            }
        }
        throw IqlError.of(IqlError.PARAM_UNKNOWN, name);
    }

    /* {@code text} split at its commas outside quotes. */
    private static List<String> splitTop(final String text) {
        final List<String> out = new ArrayList<>();
        final StringBuilder piece = new StringBuilder();
        char quote = 0;
        for (int i = 0; i < text.length(); i++) {
            final char c = text.charAt(i);
            if (quote != 0) {
                quote = c == quote ? 0 : quote;
                piece.append(c);
            } else if (c == '\'' || c == '"') {
                quote = c;
                piece.append(c);
            } else if (c == ',') {
                out.add(piece.toString());
                piece.setLength(0);
            } else {
                piece.append(c);
            }
        }
        out.add(piece.toString());
        return out;
    }

    /**
     * A parameter a procedure declares.
     *
     * @param name     its name, with its at sign
     * @param type     its type
     * @param fallback the value it takes when none is given, or null when one must be
     */
    public record Param(String name, IqlType type, @Nullable String fallback) {
    }

    /**
     * A value given to a parameter.
     *
     * @param type  the parameter's type
     * @param value the value, unquoted
     */
    public record Bound(IqlType type, String value) {
    }
}
