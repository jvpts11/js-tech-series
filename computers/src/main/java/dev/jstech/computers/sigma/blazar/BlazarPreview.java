/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.sigma.blazar;

import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A component as the page it would make, before anything of it runs (computers/docs/design/internet.md): its markup
 * with a word of its own where a value would stand, the body of a loop a few times over, and the first way of a
 * condition. It is what a studio shows beside a style sheet while it is written.
 *
 * <p>Pure: no part of the game.
 */
public final class BlazarPreview {

    private final String text;
    private int at;
    /* Which time round a loop it is, so the things of a loop are not all the same. */
    private int round;

    /** How many times the body of a loop is shown. */
    static final int ROUNDS = 3;
    /* How long the bars and how wide the things are whose measure is worked out as the site runs. */
    private static final String MEASURE = "60";
    private static final List<String> ITEMS = List.of("minecraft:iron_ingot", "minecraft:diamond", "minecraft:redstone");
    private static final List<String> BLOCKS = List.of("minecraft:iron_ore", "minecraft:bricks", "minecraft:oak_log");
    private static final Pattern DIRECTIVE = Pattern.compile("(?m)^\\s*@(page|using|inject)\\b.*$");
    private static final Pattern HANDLER = Pattern.compile("\\s@(onclick|bind)\\s*=\\s*(\"[^\"]*\"|'[^']*')");
    private static final Pattern ADDRESS = Pattern.compile("(?m)^\\s*@page\\s+\"([^\"]+)\"");
    private static final Pattern NAME = Pattern.compile("[A-Za-z_]\\w*");
    /* The names in an expression that say how a value is come by and not what it is. */
    private static final Set<String> MEANS = Set.of("Get", "At", "Count", "ToString", "Short", "Read", "Substring",
            "new", "true", "false", "null");
    private static final String ANYTHING = "text";

    private BlazarPreview(final String text) {
        this.text = text;
    }

    /** The HTML the component {@code source} stands for. */
    public static String html(final String source) {
        final String bare = HANDLER.matcher(DIRECTIVE.matcher(withoutCode(source.replace("\r", ""))).replaceAll(""))
                .replaceAll("");
        return new BlazarPreview(bare).markup(false);
    }

    /** The address the component is a page at; empty for one that is only part of a page. */
    public static String address(final String source) {
        final Matcher found = ADDRESS.matcher(source);
        return found.find() ? found.group(1) : "";
    }

    /* The markup from here on: to the brace that closes the block it is in when {@code inside} one, else to the end. */
    private String markup(final boolean inside) {
        final StringBuilder out = new StringBuilder();
        int depth = 0;
        while (at < text.length()) {
            final char c = text.charAt(at);
            if (c == '@') {
                value(out);
            } else if (inside && c == '{') {
                depth++;
                out.append(c);
                at++;
            } else if (inside && c == '}') {
                at++;
                if (depth == 0) {
                    return out.toString();
                }
                depth--;
                out.append(c);
            } else {
                out.append(c);
                at++;
            }
        }
        return out.toString();
    }

    private void value(final StringBuilder out) {
        if (text.startsWith("@@", at)) {
            out.append('@');
            at += 2;
        } else if (text.startsWith("@foreach", at)) {
            loop(out);
        } else if (text.startsWith("@if", at)) {
            condition(out);
        } else {
            final int from = at + 1;
            at = from < text.length() && text.charAt(from) == '(' ? closing(from, '(', ')') + 1 : expression(from);
            out.append(standing(out, text.substring(from, Math.min(at, text.length()))));
        }
    }

    private void loop(final StringBuilder out) {
        final int body = bodyAt();
        if (body < 0) {
            return;
        }
        final int kept = round;
        for (int i = 0; i < ROUNDS; i++) {
            at = body;
            round = i;
            out.append(markup(true));
        }
        round = kept;
    }

    private void condition(final StringBuilder out) {
        final int body = bodyAt();
        if (body < 0) {
            return;
        }
        at = body;
        out.append(markup(true));
        final int next = skipSpace(at);
        if (text.startsWith("else", next)) {
            // The other way is read over, so nothing of it is taken for the page's own words.
            final int other = text.indexOf('{', next);
            at = other < 0 ? text.length() : closing(other, '{', '}') + 1;
        }
    }

    /* Past the brackets of what stands here and the brace after them; -1, and past its name, when it has none. */
    private int bodyAt() {
        final int open = text.indexOf('(', at);
        final int brace = open < 0 ? -1 : skipSpace(closing(open, '(', ')') + 1);
        if (brace < 0 || brace >= text.length() || text.charAt(brace) != '{') {
            at++;
            return -1;
        }
        return brace + 1;
    }

    /* The word that stands for a value: a picture's name after what says it is one, a measure, or what it is of. */
    private String standing(final StringBuilder before, final String expression) {
        final String said = before.substring(Math.max(0, before.length() - 6));
        if (said.endsWith("item:")) {
            return ITEMS.get(round % ITEMS.size());
        }
        if (said.endsWith("block:")) {
            return BLOCKS.get(round % BLOCKS.size());
        }
        if (at < text.length() && (text.charAt(at) == '%' || text.startsWith("px", at))) {
            return MEASURE;
        }
        String found = ANYTHING;
        final Matcher names = NAME.matcher(expression);
        while (names.find()) {
            final boolean called = names.end() < expression.length() && expression.charAt(names.end()) == '(';
            if (!called && names.group().length() > 1 && !MEANS.contains(names.group())) {
                found = names.group();
            }
        }
        return found;
    }

    /* Where an expression that starts at {@code from} with no brackets round it ends. */
    private int expression(final int from) {
        int i = from;
        while (i < text.length()) {
            final char c = text.charAt(i);
            if (c == '(' || c == '[') {
                i = closing(i, c, c == '(' ? ')' : ']') + 1;
            } else if (Character.isLetterOrDigit(c) || c == '_' || c == '.' && i + 1 < text.length()
                    && Character.isLetter(text.charAt(i + 1))) {
                i++;
            } else {
                break;
            }
        }
        return Math.max(from, Math.min(i, text.length()));
    }

    private int closing(final int from, final char open, final char close) {
        int depth = 0;
        for (int i = from; i < text.length(); i++) {
            if (text.charAt(i) == open) {
                depth++;
            } else if (text.charAt(i) == close && --depth == 0) {
                return i;
            }
        }
        return text.length();
    }

    private int skipSpace(final int from) {
        int i = from;
        while (i < text.length() && Character.isWhitespace(text.charAt(i))) {
            i++;
        }
        return i;
    }

    /* The component without its Sigma#. */
    private static String withoutCode(final String source) {
        String left = source;
        int code = left.indexOf("@code");
        while (code >= 0) {
            final int open = left.indexOf('{', code);
            if (open < 0) {
                return left.substring(0, code);
            }
            final int end = new BlazarPreview(left).closing(open, '{', '}');
            left = left.substring(0, code) + (end < left.length() ? left.substring(end + 1) : "");
            code = left.indexOf("@code");
        }
        return left;
    }
}
