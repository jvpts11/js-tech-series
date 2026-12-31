/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import dev.jstech.computers.internet.web.SiteWords;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * The pages of Doodle, the search engine every network finds under {@link #HOST} (computers/docs/design/internet.md):
 * its front page with the box, and a search's results, the network's sites that hold every word asked for, the ones
 * whose name or title does before the ones that only say it. Plain HTML, so the oldest browser reads it as the newest.
 */
@TextHolder
public final class SearchPages {

    /** The name it answers to on every network, unless a machine there took the name for itself. */
    public static final String HOST = "doodle";
    /** The most results on a page. */
    static final int MOST = 20;
    private static final int IN_NAME = 8;
    private static final int IN_TITLE = 5;
    private static final int MOST_SAID = 3;
    /* How much of a site's words is shown round the first one found, and how far before it that begins. */
    private static final int SNIPPET = 160;
    private static final int BEFORE = 40;
    private static final TextKey NAME = TextKey.of("jsc.search.name", "Doodle");
    private static final TextKey TITLE = TextKey.of("jsc.search.title", "%s - Doodle Search");
    private static final TextKey BUTTON = TextKey.of("jsc.search.button", "Doodle Search");
    private static final TextKey NONE = TextKey.of("jsc.search.none",
            "Your search did not match any site of this network: %s");
    private static final TextKey SITES = TextKey.of("jsc.search.sites", "Sites of this network");
    private static final TextKey FOUND = TextKey.of("jsc.search.found", "Sites found: %s");

    private SearchPages() {
    }

    /**
     * A site of the network as the engine knows it.
     *
     * @param host  the name it answers to
     * @param title its front page's title, empty for none
     * @param words what its front page says, in one line
     */
    public record Site(String host, String title, String words) {

        private String shown() {
            return this.title.isBlank() ? this.host : this.title;
        }
    }

    /** The page for a search of {@code asked} over {@code sites}; the front page for no words. */
    public static String page(final String asked, final List<Site> sites) {
        final String plain = asked.strip();
        if (plain.isEmpty()) {
            final String name = SiteWords.html(NAME.text());
            return "<html><head><title>" + name + "</title></head><body><center><h1>" + name + "</h1>" + form("")
                    + "</center></body></html>";
        }
        final List<Site> found = found(plain, sites);
        final StringBuilder out = new StringBuilder("<html><head><title>").append(SiteWords.html(TITLE.with(plain)))
                .append("</title></head><body>").append(form(plain)).append("<hr>");
        if (found.isEmpty()) {
            out.append("<p>").append(SiteWords.html(NONE.with(plain))).append("</p>");
            if (!sites.isEmpty()) {
                out.append("<h3>").append(SiteWords.html(SITES.text())).append("</h3>");
                sites.stream().sorted(Comparator.comparing(Site::host)).limit(MOST)
                        .forEach(site -> result(out, site, ""));
            }
        } else {
            out.append("<p>").append(SiteWords.html(FOUND.with(found.size()))).append("</p>");
            found.forEach(site -> result(out, site, snippet(site, plain)));
        }
        return out.append("</body></html>").toString();
    }

    /** The sites that hold every word of {@code asked}, the best first, no more than a page takes. */
    static List<Site> found(final String asked, final List<Site> sites) {
        final List<String> words = List.of(asked.toLowerCase(Locale.ROOT).split("\\s+"));
        final List<Hit> hits = new ArrayList<>();
        for (final Site site : sites) {
            final int worth = worth(site, words);
            if (worth > 0) {
                hits.add(new Hit(site, worth));
            }
        }
        hits.sort(Comparator.comparingInt(Hit::worth).reversed().thenComparing(hit -> hit.site().host()));
        return hits.stream().limit(MOST).map(Hit::site).toList();
    }

    /* What a site is worth to a search: nothing when it misses one of the words. */
    private static int worth(final Site site, final List<String> words) {
        final String host = site.host().toLowerCase(Locale.ROOT);
        final String title = site.title().toLowerCase(Locale.ROOT);
        final String said = site.words().toLowerCase(Locale.ROOT);
        int whole = 0;
        for (final String word : words) {
            final int one = (host.contains(word) ? IN_NAME : 0) + (title.contains(word) ? IN_TITLE : 0)
                    + times(said, word);
            if (one == 0) {
                return 0;
            }
            whole += one;
        }
        return whole;
    }

    private static int times(final String said, final String word) {
        int count = 0;
        int at = said.indexOf(word);
        while (at >= 0 && count < MOST_SAID) {
            count++;
            at = said.indexOf(word, at + word.length());
        }
        return count;
    }

    /* The words round the first one found, cut at the letters shown. */
    private static String snippet(final Site site, final String asked) {
        final String said = site.words();
        final String low = said.toLowerCase(Locale.ROOT);
        int first = -1;
        for (final String word : asked.toLowerCase(Locale.ROOT).split("\\s+")) {
            final int at = low.indexOf(word);
            first = at >= 0 && (first < 0 || at < first) ? at : first;
        }
        // Lowered, a letter of some alphabets takes more than one, so a place found there is held inside the words.
        final int from = Math.min(said.length(), Math.max(0, first - BEFORE));
        final int to = Math.min(said.length(), from + SNIPPET);
        return (from > 0 ? "..." : "") + said.substring(from, to).strip() + (to < said.length() ? "..." : "");
    }

    private static void result(final StringBuilder out, final Site site, final String said) {
        final String url = "http://" + site.host() + "/";
        out.append("<p><a href=\"").append(SiteWords.escaped(url)).append("\">").append(SiteWords.escaped(site.shown()))
                .append("</a><br>").append(SiteWords.escaped(url));
        if (!said.isBlank()) {
            out.append("<br>").append(SiteWords.escaped(said));
        }
        out.append("</p>");
    }

    private static String form(final String asked) {
        return "<form action=\"/search\"><input type=\"text\" name=\"q\" size=\"30\" value=\"" + SiteWords.escaped(asked)
                + "\"> <button>" + SiteWords.html(BUTTON.text()) + "</button></form>";
    }

    private record Hit(Site site, int worth) {
    }
}
