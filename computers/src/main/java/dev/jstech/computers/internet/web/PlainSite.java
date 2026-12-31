/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet.web;

import dev.jstech.core.text.Text;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * A page of a site a computer's browser draws by itself, as plain HTML for whatever draws no site: a phone's browser,
 * {@code curl}, a program. It is the small page real sites have for a phone, one column with the site's bar, a box to
 * search in and a card for each thing, every one of them a link. What the site says itself is read in the player's own
 * language on a phone ({@link SiteWords}). Pure.
 */
public final class PlainSite {

    private final StringBuilder out;

    /**
     * @param title  what the page is called, before the site's name; empty for the site's first page
     * @param name   the site's name, on its bar, which goes to its first page
     * @param colour the colour of its bar and of its prices and marks, as CSS writes one
     */
    public PlainSite(final Text title, final String name, final String colour) {
        this.out = new StringBuilder("<html><head><title>");
        if (!title.isEmpty()) {
            this.out.append(SiteWords.html(title)).append(" - ");
        }
        this.out.append(SiteWords.escaped(name)).append("</title><style>")
                .append("body{background:#f7f7f5;color:#1f2328}")
                .append(".bar{background:").append(colour).append(";padding:3px 5px}")
                .append(".bar a{color:#ffffff;text-decoration:none;font-weight:bold}")
                .append(".card{background:#ffffff;border:1px solid #e2e2dd;padding:3px 5px;margin:3px 0}")
                .append(".card a{text-decoration:none;font-weight:bold}")
                .append(".mark{color:").append(colour).append(";font-weight:bold}")
                .append(".quiet{color:#6a6f76;font-size:small}")
                .append("</style></head><body><div class=\"bar\"><a href=\"/\">").append(SiteWords.escaped(name))
                .append("</a></div>");
    }

    /**
     * A link of a page.
     *
     * @param where the path it goes to
     * @param words what it says
     */
    public record Link(String where, Text words) {

        /** A link that says {@code name}, which is the same in every language. */
        public Link(final String where, final String name) {
            this(where, Text.literal(name));
        }

        private String html() {
            return "<a href=\"" + SiteWords.escaped(this.where) + "\">" + SiteWords.html(this.words) + "</a>";
        }
    }

    /** A box to search the site in, which asks {@code /?q=}. */
    public PlainSite search(final String typed, final Text press) {
        this.out.append("<form action=\"/\"><input name=\"q\" size=\"16\" value=\"")
                .append(SiteWords.escaped(typed)).append("\"> <button>").append(SiteWords.html(press))
                .append("</button></form>");
        return this;
    }

    /** Links side by side. */
    public PlainSite links(final Link... links) {
        this.out.append("<p>").append(Arrays.stream(links).map(Link::html).collect(Collectors.joining(" &middot; ")))
                .append("</p>");
        return this;
    }

    /** A name in large letters, as it is. */
    public PlainSite heading(final String name) {
        this.out.append("<h2>").append(SiteWords.escaped(name)).append("</h2>");
        return this;
    }

    /** A paragraph somebody wrote, as it is; nothing for an empty one. */
    public PlainSite words(final String written) {
        return this.words(Text.literal(written));
    }

    /** A paragraph of the site's. */
    public PlainSite words(final Text words) {
        if (!words.english().isBlank()) {
            this.out.append("<p>").append(SiteWords.html(words)).append("</p>");
        }
        return this;
    }

    /** What is said in passing, small and grey; several stand on one line with commas between. */
    public PlainSite quiet(final Text... words) {
        this.out.append("<p class=\"quiet\">").append(Arrays.stream(words).map(SiteWords::html)
                .collect(Collectors.joining(", "))).append("</p>");
        return this;
    }

    /** What stands out: a price, a file's name. */
    public PlainSite mark(final String words) {
        this.out.append("<p class=\"mark\">").append(SiteWords.escaped(words)).append("</p>");
        return this;
    }

    /** One thing of the site: its name, which goes to {@code where}, what stands out of it, and what else there is. */
    public PlainSite card(final String where, final String name, final String mark, final String quiet) {
        this.out.append("<div class=\"card\">").append(new Link(where, name).html());
        if (!mark.isBlank()) {
            this.out.append("<br><span class=\"mark\">").append(SiteWords.escaped(mark)).append("</span>");
        }
        if (!quiet.isBlank()) {
            this.out.append("<br><span class=\"quiet\">").append(SiteWords.escaped(quiet)).append("</span>");
        }
        this.out.append("</div>");
        return this;
    }

    /** Text as it is, its lines kept. */
    public PlainSite text(final String text) {
        this.out.append("<pre>").append(SiteWords.escaped(text)).append("</pre>");
        return this;
    }

    /** The page, whole. */
    public String html() {
        return this.out + "</body></html>";
    }

    /** The path of {@code parts}, each written as an address writes it. */
    public static String path(final String... parts) {
        return "/" + Arrays.stream(parts).flatMap(part -> Arrays.stream(part.split("/")))
                .filter(part -> !part.isEmpty())
                .map(part -> URLEncoder.encode(part, StandardCharsets.UTF_8).replace("+", "%20"))
                .collect(Collectors.joining("/"));
    }
}
