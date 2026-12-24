/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses the IQL Layer-2 definitions: {@code CREATE}/{@code DROP} of saved objects (views, procedures,
 * jobs) and {@code EXEC} of a procedure. Pure logic, no Minecraft. Works on the raw string rather than the
 * token stream so a definition's body (a query, a {@code { ... }} block) is captured verbatim and re-parsed
 * when the object runs.
 *
 * <p>{@link #tryParse} returns {@code null} when the text is not a definition (it is an ordinary
 * action/query), so the main parser tries a definition first and falls back. {@code DROP} is the one
 * overlap: {@code DROP VIEW x} drops a definition, while {@code DROP 64 dirt} is the item-trashing action,
 * so a {@code DROP} not followed by VIEW/PROCEDURE/JOB returns {@code null} to fall through.
 */
public final class IqlDefinitionParser {

    private IqlDefinitionParser() {
    }

    /**
     * Splits a procedure body into its statements: {@code "{ a; b }"} becomes {@code ["a", "b"]}, and a
     * bare statement (no braces) becomes a single-element list. Empty statements are dropped.
     */
    public static List<String> splitBody(final String body) {
        final List<String> statements = new ArrayList<>();
        /* The same quote- and brace-aware split as a script, so a semicolon inside a name ends nothing. */
        for (final IqlScript.Statement statement : IqlScript.split(unbraced(body))) {
            statements.add(statement.text());
        }
        return statements;
    }

    /** What the braces round the whole of {@code body} hold, or the body as it is when none are round it. */
    public static String unbraced(final String body) {
        final String text = body.strip();
        return text.startsWith("{") && text.endsWith("}") ? text.substring(1, text.length() - 1) : text;
    }

    /** A definition, or {@code null} when {@code input} is an ordinary action/query for the main parser. */
    public static IqlDefinition tryParse(final String input) {
        final String trimmed = input.strip();
        final String[] head = trimmed.split("\\s+", 2);
        final String rest = head.length > 1 ? head[1] : "";
        return switch (head[0].toUpperCase(Locale.ROOT)) {
            case "CREATE" -> parseCreate(rest);
            case "EXEC", "CALL" -> parseExec(rest);
            case "DROP" -> parseDrop(rest);
            default -> null;
        };
    }

    private static IqlDefinition parseCreate(final String rest) {
        final String[] typeAndRest = rest.split("\\s+", 2);
        final IqlDefinition.ObjectType type = objectType(typeAndRest[0]);
        if (type == null) {
            throw IqlError.of(IqlError.CREATE_WHAT);
        }
        if (typeAndRest.length < 2) {
            throw IqlError.of(IqlError.NEEDS_NAME_AND_BODY, name(type));
        }
        final String[] nameAndRest = typeAndRest[1].strip().split("\\s+", 2);
        final String objectName = nameAndRest[0];
        if (objectName.isEmpty() || nameAndRest.length < 2) {
            throw IqlError.of(IqlError.NEEDS_NAME_AND_BODY, name(type));
        }
        if (objectName.length() > IqlDefinition.MAX_NAME) {
            throw IqlError.of(IqlError.NAME_TOO_LONG, IqlDefinition.MAX_NAME);
        }
        String afterName = nameAndRest[1].strip();
        // A procedure's parameters come between its name and AS; they are checked here, kept as written.
        String params = "";
        if (type == IqlDefinition.ObjectType.PROCEDURE && afterName.startsWith("@")) {
            final int as = firstKeywordIndex(afterName, "AS");
            if (as < 0) {
                throw IqlError.of(IqlError.EXPECTED_AS, name(type));
            }
            params = afterName.substring(0, as).strip();
            ProcedureParams.declare(params);
            afterName = afterName.substring(as);
        }
        if (!startsWithKeyword(afterName, "AS")) {
            throw IqlError.of(IqlError.EXPECTED_AS, name(type));
        }
        final String body = afterName.substring(2).strip();
        if (type == IqlDefinition.ObjectType.JOB) {
            return parseJob(objectName, body);
        }
        if (body.isEmpty()) {
            throw IqlError.of(IqlError.NEEDS_BODY, name(type));
        }
        return IqlDefinition.create(type, objectName, body, IqlDefinition.TriggerKind.NONE, params);
    }

    private static IqlDefinition parseJob(final String name, final String afterAs) {
        final int every = keywordIndex(afterAs, "EVERY");
        final int when = keywordIndex(afterAs, "WHEN");
        if (every < 0 && when < 0) {
            throw IqlError.of(IqlError.JOB_NEEDS_TRIGGER);
        }
        final boolean useEvery = every > when;
        final int at = useEvery ? every : when;
        final int keywordLength = useEvery ? "EVERY".length() : "WHEN".length();
        final String body = afterAs.substring(0, at).strip();
        final String spec = afterAs.substring(at + keywordLength).strip();
        if (body.isEmpty()) {
            throw IqlError.of(IqlError.JOB_NEEDS_BODY);
        }
        if (spec.isEmpty()) {
            throw IqlError.of(IqlError.TRIGGER_NEEDS_VALUE);
        }
        if (useEvery && IqlDuration.toTicks(spec) <= 0) {
            // One that reads as no time at all would be kept and never run.
            throw IqlError.of(IqlError.NOT_A_DURATION, spec);
        }
        return IqlDefinition.create(IqlDefinition.ObjectType.JOB, name, body,
                useEvery ? IqlDefinition.TriggerKind.EVERY : IqlDefinition.TriggerKind.WHEN, spec);
    }

    private static IqlDefinition parseDrop(final String rest) {
        final String[] parts = rest.strip().split("\\s+", 2);
        final IqlDefinition.ObjectType type = objectType(parts[0]);
        if (type == null) {
            return null; // DROP <item> is the action, not a definition drop, so fall through to the action parser
        }
        if (parts.length < 2 || parts[1].isBlank()) {
            throw IqlError.of(IqlError.DROP_NEEDS_NAME, name(type));
        }
        return IqlDefinition.drop(type, parts[1].strip());
    }

    /* {@code EXEC name}, then the values of its parameters, by place or by name, kept as written. */
    private static IqlDefinition parseExec(final String rest) {
        final String[] nameAndArgs = rest.strip().split("\\s+", 2);
        if (nameAndArgs[0].isEmpty()) {
            throw IqlError.of(IqlError.EXEC_NEEDS_NAME);
        }
        return IqlDefinition.exec(nameAndArgs[0], nameAndArgs.length > 1 ? nameAndArgs[1].strip() : "");
    }

    private static IqlDefinition.ObjectType objectType(final String word) {
        return switch (word.toUpperCase(Locale.ROOT)) {
            case "VIEW" -> IqlDefinition.ObjectType.VIEW;
            case "PROCEDURE", "PROC" -> IqlDefinition.ObjectType.PROCEDURE;
            case "JOB" -> IqlDefinition.ObjectType.JOB;
            default -> null;
        };
    }

    private static String name(final IqlDefinition.ObjectType type) {
        return type.name();
    }

    private static boolean startsWithKeyword(final String text, final String keyword) {
        return text.length() >= keyword.length()
                && text.substring(0, keyword.length()).equalsIgnoreCase(keyword)
                && (text.length() == keyword.length() || Character.isWhitespace(text.charAt(keyword.length())));
    }

    /**
     * Index of the last {@code keyword} standing alone in {@code text} (case-insensitive) outside any quoted
     * name and any braces, or -1. The last one is the job's trigger: a bus or item name that happens to be
     * the word is quoted, and a bus setting may itself say WHEN earlier in the body. Standing alone means
     * spaces round it (or a closing bracket before it): {@code mod:every} is a name with the word in it.
     */
    private static int keywordIndex(final String text, final String keyword) {
        final Matcher matcher = Pattern.compile("(?i)(?<![^\\s})])" + keyword + "(?!\\S)").matcher(text);
        int found = -1;
        while (matcher.find()) {
            if (isTopLevel(text, matcher.start())) {
                found = matcher.start();
            }
        }
        return found;
    }

    /* Index of the first {@code keyword} standing alone in {@code text} outside quotes and braces, or -1. */
    private static int firstKeywordIndex(final String text, final String keyword) {
        final Matcher matcher = Pattern.compile("(?i)(?<![^\\s,})])" + keyword + "(?!\\S)").matcher(text);
        while (matcher.find()) {
            if (isTopLevel(text, matcher.start())) {
                return matcher.start();
            }
        }
        return -1;
    }

    /** Whether the position in {@code text} is outside every quoted run and every brace block. */
    private static boolean isTopLevel(final String text, final int position) {
        int depth = 0;
        char quote = 0;
        for (int i = 0; i < position; i++) {
            final char c = text.charAt(i);
            if (quote != 0) {
                quote = c == quote ? 0 : quote;
            } else if (c == '"' || c == '\'') {
                quote = c;
            } else if (c == '{') {
                depth++;
            } else if (c == '}') {
                depth = Math.max(0, depth - 1);
            }
        }
        return quote == 0 && depth == 0;
    }
}
