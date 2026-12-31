/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet.web;

import dev.jstech.core.text.ITextLanguage;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The words a site of the game's own says on its pages, inside their HTML (computers/docs/design/internet.md). A server
 * does not know who reads the page, so it writes each sentence in English with its name round it, in a tag of the
 * site's own: a browser shows its player the sentence in their language, and {@code curl}, a program or anything else
 * that reads HTML passes over a tag it does not know and has the English. Pure.
 */
public final class SiteWords {

    private static final String OPEN = "<x-say key=\"";
    private static final String CLOSE = "</x-say>";
    private static final Pattern SAID =
            Pattern.compile("<x-say key=\"([^\"]+)\"((?: with=\"[^\"]*\")*)>(.*?)</x-say>", Pattern.DOTALL);
    private static final Pattern WITH = Pattern.compile(" with=\"([^\"]*)\"");

    private SiteWords() {
    }

    /** {@code text} as a page's HTML has it: a sentence of the site's with its name round it, and data as it is. */
    public static String html(final Text text) {
        if (!(text instanceof Text.Translated said)) {
            return escaped(text.english());
        }
        final StringBuilder out = new StringBuilder(OPEN).append(escaped(said.key().key())).append('"');
        for (final Text arg : said.args()) {
            out.append(" with=\"").append(escaped(arg.english())).append('"');
        }
        return out.append('>').append(escaped(text.english())).append(CLOSE).toString();
    }

    /** The page {@code html} with the sentences of its site in {@code language}; one it has none for stays English. */
    public static String read(final String html, final ITextLanguage language) {
        if (!html.contains(OPEN)) {
            return html;
        }
        return SAID.matcher(html).replaceAll(said -> {
            final String pattern = language.pattern(said.group(1));
            if (pattern == null || pattern.isBlank()) {
                return Matcher.quoteReplacement(said.group(3));
            }
            final List<Object> args = new ArrayList<>();
            WITH.matcher(said.group(2)).results().forEach(arg -> args.add(HtmlReader.decode(arg.group(1))));
            return Matcher.quoteReplacement(escaped(TextKey.of(said.group(1), pattern).with(args.toArray()).english()));
        });
    }

    /** {@code text} with what a page would read as its own marks written out. */
    public static String escaped(final String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
