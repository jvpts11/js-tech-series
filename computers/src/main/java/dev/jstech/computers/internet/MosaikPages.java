/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import dev.jstech.computers.internet.web.SiteWords;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.Comparator;
import java.util.List;

/**
 * The pages of Mosaik's makers, which its start page leads to and every network finds under {@link #HOST}
 * (computers/docs/design/internet.md): what is new, which is the sites the network has, the places to start from, and
 * the manual. Written with the few tags the first browser knows.
 */
@TextHolder
public final class MosaikPages {

    /** The name they are found under, unless a machine of the network took it for itself. */
    public static final String HOST = "home.mosaik.edu";
    private static final TextKey WHATS_NEW = TextKey.of("jsc.mosaik.page.whats_new",
            "What's New on the World Wide Web");
    private static final TextKey WHATS_NEW_ABOUT = TextKey.of("jsc.mosaik.page.whats_new_about",
            "The servers of this network that answer today, by their names.");
    private static final TextKey NOTHING_NEW = TextKey.of("jsc.mosaik.page.nothing_new",
            "No server of this network has a page yet. Put one up and it will be listed here.");
    private static final TextKey STARTING = TextKey.of("jsc.mosaik.page.starting", "Starting Points");
    private static final TextKey SEARCH = TextKey.of("jsc.mosaik.page.search", "Doodle, which finds a site by its words");
    private static final TextKey MANUAL = TextKey.of("jsc.mosaik.page.manual", "The Mosaik Manual");
    private static final TextKey HOME = TextKey.of("jsc.mosaik.page.home", "The home of Mosaik");
    private static final TextKey MANUAL_URL = TextKey.of("jsc.mosaik.page.manual.url",
            "To open a page, type its address in the URL field and press Enter. An address is http:// and the name of"
                    + " the server, as http://mirror/.");
    private static final TextKey MANUAL_LINKS = TextKey.of("jsc.mosaik.page.manual.links",
            "Underlined words are links. Click one to go where it leads.");
    private static final TextKey MANUAL_BACK = TextKey.of("jsc.mosaik.page.manual.back",
            "Back returns to the page before, Forward to the one you came back from, Home to the first page, and"
                    + " Reload asks the server for the page again.");
    private static final TextKey MANUAL_SAVE = TextKey.of("jsc.mosaik.page.manual.save",
            "Save As keeps the page in a file of this computer. Clone opens a second window on the same page, and"
                    + " Close closes this one.");
    private static final TextKey MANUAL_HTTPS = TextKey.of("jsc.mosaik.page.manual.https",
            "Mosaik came before encrypted pages: an address that begins with https:// needs a newer browser.");
    private static final List<TextKey> MANUAL_LINES = List.of(MANUAL_URL, MANUAL_LINKS, MANUAL_BACK, MANUAL_SAVE,
            MANUAL_HTTPS);

    private MosaikPages() {
    }

    /** The page at {@code path}, over the network's {@code sites}. */
    public static String page(final String path, final List<SearchPages.Site> sites) {
        return switch (path) {
            case "/whats-new.html" -> whole(WHATS_NEW, whatsNew(sites));
            case "/starting-points.html" -> whole(STARTING, "<ul>" + item("http://" + SearchPages.HOST + "/",
                    SEARCH.text()) + item("whats-new.html", WHATS_NEW.text()) + item("manual/", MANUAL.text())
                    + "</ul>");
            case "/manual/", "/manual" -> whole(MANUAL, manual());
            default -> whole(HOME, "<ul>" + item("whats-new.html", WHATS_NEW.text())
                    + item("starting-points.html", STARTING.text()) + item("manual/", MANUAL.text()) + "</ul>");
        };
    }

    /** Whether the page at {@code path} says which sites there are, for which they have to be asked first. */
    public static boolean listsSites(final String path) {
        return "/whats-new.html".equals(path);
    }

    private static String whatsNew(final List<SearchPages.Site> sites) {
        if (sites.isEmpty()) {
            return paragraph(NOTHING_NEW);
        }
        final StringBuilder out = new StringBuilder(paragraph(WHATS_NEW_ABOUT)).append("<ul>");
        sites.stream().sorted(Comparator.comparing(SearchPages.Site::host)).forEach(site ->
                out.append(item("http://" + site.host() + "/",
                        Text.literal(site.title().isBlank() ? site.host() : site.title()))));
        return out.append("</ul>").toString();
    }

    private static String manual() {
        final StringBuilder out = new StringBuilder();
        MANUAL_LINES.forEach(line -> out.append(paragraph(line)));
        return out.toString();
    }

    private static String whole(final TextKey title, final String body) {
        final String name = SiteWords.html(title.text());
        return "<html><head><title>" + name + "</title></head><body><h1>" + name + "</h1>" + body + "</body></html>";
    }

    private static String paragraph(final TextKey words) {
        return "<p>" + SiteWords.html(words.text()) + "</p>";
    }

    private static String item(final String url, final Text words) {
        return "<li><a href=\"" + SiteWords.escaped(url) + "\">" + SiteWords.html(words) + "</a></li>";
    }
}
