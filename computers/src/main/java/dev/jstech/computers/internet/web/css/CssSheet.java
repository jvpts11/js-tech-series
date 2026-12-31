/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet.web.css;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * A style sheet (computers/docs/design/internet.md): rules, each for the elements its selectors name, with what it says
 * of them. As every browser does, it passes over what it does not know, a rule for a screen of another size among it,
 * and reads the rest.
 *
 * @param rules in the order they were written
 */
public record CssSheet(List<Rule> rules) {

    /** A page with no style of its own. */
    public static final CssSheet NONE = new CssSheet(List.of());
    /** The most of a sheet that is read, as a page is cut at its own. */
    public static final int MOST_CHARS = 65_536;

    public CssSheet {
        rules = List.copyOf(rules);
    }

    /** The sheet {@code text} writes. */
    public static CssSheet parse(final String text) {
        final String css = bare(text.length() > MOST_CHARS ? text.substring(0, MOST_CHARS) : text);
        final List<Rule> out = new ArrayList<>();
        int i = 0;
        while (i < css.length()) {
            final int open = css.indexOf('{', i);
            if (open < 0) {
                break;
            }
            // A line that ends without braces, such as an import, stands before the selector and is no part of it.
            final String before = css.substring(i, open);
            final String names = before.substring(before.lastIndexOf(';') + 1).strip();
            final int close = closing(css, open);
            if (!names.startsWith("@")) {
                final Map<String, String> said = declarations(css.substring(open + 1, close));
                for (final String name : names.split(",")) {
                    CssSelector.parse(name).ifPresent(selector -> out.add(new Rule(selector, said)));
                }
            }
            i = close + 1;
        }
        return new CssSheet(out);
    }

    /** The two one after the other, the second's rules counting over the first's when both weigh the same. */
    public CssSheet and(final CssSheet more) {
        final List<Rule> all = new ArrayList<>(rules);
        all.addAll(more.rules());
        return new CssSheet(all);
    }

    /** What the sheet says of {@code element}: every rule for it, the one that counts most last and so over the rest. */
    public Map<String, String> of(final CssSelector.IStyled element) {
        final List<Rule> met = new ArrayList<>();
        for (final Rule rule : rules) {
            if (rule.selector().matches(element)) {
                met.add(rule);
            }
        }
        // The sort keeps the order of rules that weigh the same, so the later of them stays the later.
        met.sort(Comparator.comparingInt(rule -> rule.selector().weight()));
        final Map<String, String> out = new LinkedHashMap<>();
        for (final Rule rule : met) {
            rule.says().forEach((property, value) -> {
                out.remove(property);
                out.put(property, value);
            });
        }
        return out;
    }

    /** What a style written on an element itself says: {@code color: red; padding: 4px}. */
    public static Map<String, String> declarations(final String text) {
        final Map<String, String> out = new LinkedHashMap<>();
        int from = 0;
        int depth = 0;
        for (int i = 0; i <= text.length(); i++) {
            final char c = i < text.length() ? text.charAt(i) : ';';
            if (c == '(') {
                depth++;
            } else if (c == ')') {
                depth = Math.max(0, depth - 1);
            } else if (c == ';' && (depth == 0 || i == text.length())) {
                final String one = text.substring(from, i);
                final int colon = one.indexOf(':');
                if (colon > 0) {
                    final String property = one.substring(0, colon).strip().toLowerCase(Locale.ROOT);
                    final String value = one.substring(colon + 1).replace("!important", "").strip();
                    if (!property.isEmpty() && !value.isEmpty()) {
                        out.remove(property);
                        out.put(property, value);
                    }
                }
                from = i + 1;
            }
        }
        return out;
    }

    /* The sheet without its comments. */
    private static String bare(final String text) {
        final StringBuilder out = new StringBuilder(text.length());
        int i = 0;
        while (i < text.length()) {
            final int open = text.indexOf("/*", i);
            if (open < 0) {
                out.append(text, i, text.length());
                break;
            }
            out.append(text, i, open);
            final int close = text.indexOf("*/", open + 2);
            i = close < 0 ? text.length() : close + 2;
        }
        return out.toString();
    }

    /* Where the brace opened at {@code open} closes, the ones inside it counted; the end when it never does. */
    private static int closing(final String css, final int open) {
        int depth = 0;
        for (int i = open; i < css.length(); i++) {
            if (css.charAt(i) == '{') {
                depth++;
            } else if (css.charAt(i) == '}' && --depth == 0) {
                return i;
            }
        }
        return css.length();
    }

    /**
     * A rule.
     *
     * @param selector what it is for
     * @param says     its properties by name, in the order written
     */
    public record Rule(CssSelector selector, Map<String, String> says) {
    }
}
