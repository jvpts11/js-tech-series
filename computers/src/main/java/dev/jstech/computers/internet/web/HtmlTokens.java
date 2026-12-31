/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet.web;

/**
 * Goes through a page's HTML once, handing over its tags and the text between them as a browser tells one from the
 * other: a comment is passed over, a "less than" in the text is text, a quoted value may hold a "greater than", and what
 * a script or a style holds is read raw up to its closing tag, whatever is in it.
 */
final class HtmlTokens {

    private HtmlTokens() {
    }

    /** Goes through {@code html}, telling {@code to} what it meets. */
    static void walk(final String html, final ISink to) {
        int i = 0;
        while (i < html.length()) {
            if (html.charAt(i) != '<') {
                final int next = html.indexOf('<', i);
                final int end = next < 0 ? html.length() : next;
                to.text(HtmlReader.decode(html.substring(i, end)));
                i = end;
            } else if (html.startsWith("<!--", i)) {
                final int end = html.indexOf("-->", i + 4);
                i = end < 0 ? html.length() : end + 3;
            } else if (!opensTag(html, i)) {
                to.text("<");
                i++;
            } else {
                final int end = tagEnd(html, i);
                if (end < 0) {
                    to.text(HtmlReader.decode(html.substring(i)));
                    break;
                }
                final HtmlTag tag = HtmlTag.parse(html.substring(i + 1, end));
                i = end + 1;
                if (!tag.closing() && raw(tag.name())) {
                    final int closing = closingOf(tag.name(), html, i);
                    to.raw(tag, html.substring(i, closing));
                    final int close = html.indexOf('>', closing);
                    i = close < 0 ? html.length() : close + 1;
                } else {
                    to.tag(tag);
                }
            }
        }
    }

    /** What a page's tags and text are told to. */
    interface ISink {

        /** A tag, opening or closing. */
        void tag(HtmlTag tag);

        /** The text between two tags, its character references written out. */
        void text(String text);

        /** A script or a style, with what it holds. */
        void raw(HtmlTag tag, String held);
    }

    private static boolean raw(final String name) {
        return "script".equals(name) || "style".equals(name);
    }

    /* Whether the '<' at {@code at} starts a tag, as a browser tells it from a "less than" written in the text. */
    private static boolean opensTag(final String html, final int at) {
        final char next = at + 1 < html.length() ? html.charAt(at + 1) : ' ';
        return next >= 'a' && next <= 'z' || next >= 'A' && next <= 'Z' || next == '/' || next == '!' || next == '?';
    }

    /*
     * Where the tag that starts at {@code from} ends, a '>' inside a quoted value being part of the value; -1 when it
     * is never closed. A value whose quote is never closed ends the tag at its first '>', so the page after it shows.
     */
    private static int tagEnd(final String html, final int from) {
        char quote = 0;
        boolean valueNext = false;
        for (int i = from + 1; i < html.length(); i++) {
            final char c = html.charAt(i);
            if (quote != 0) {
                if (c == quote) {
                    quote = 0;
                }
            } else if (c == '>') {
                return i;
            } else if (valueNext && (c == '"' || c == '\'')) {
                quote = c;
                valueNext = false;
            } else if (!Character.isWhitespace(c)) {
                valueNext = c == '=';
            }
        }
        return quote == 0 ? -1 : html.indexOf('>', from);
    }

    /* Where the tag that closes {@code name} starts, from {@code from} on; the page's end when it is never closed. */
    private static int closingOf(final String name, final String html, final int from) {
        final String closing = "</" + name;
        for (int i = html.indexOf('<', from); i >= 0; i = html.indexOf('<', i + 1)) {
            if (html.regionMatches(true, i, closing, 0, closing.length())) {
                return i;
            }
        }
        return html.length();
    }
}
