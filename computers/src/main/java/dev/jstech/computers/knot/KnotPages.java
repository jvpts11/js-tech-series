/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.knot;

import dev.jstech.computers.internet.web.PlainSite;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Set;

/**
 * KnotHub's pages in the HTML its server answers with, for a phone's browser and for whatever reads the site as text:
 * the repositories open to anybody, what is in one, a file of it, its commits and its releases, each a link away from
 * the other. A computer's browser draws the hub itself. Pure.
 */
@TextHolder
final class KnotPages {

    private static final String SITE = "KnotHub";
    private static final String BLUE = "#24507a";
    private static final String README = "README.md";
    private static final int MOST_COMMITS = 30;
    /* As much of a file as a page this small carries. */
    private static final int MOST_LETTERS = 32_000;
    private static final TextKey SEARCH = TextKey.of("jsc.site.knot.search", "Search");
    private static final TextKey NO_PAGE = TextKey.of("jsc.site.knot.no_page", "There is no such page here.");
    private static final TextKey NONE_OPEN =
            TextKey.of("jsc.site.knot.none_open", "No repository here is open to everybody.");
    private static final TextKey CODE = TextKey.of("jsc.site.knot.code", "Code");
    private static final TextKey COMMITS = TextKey.of("jsc.site.knot.commits", "Commits");
    private static final TextKey RELEASES = TextKey.of("jsc.site.knot.releases", "Releases");
    /* The branch it was looked for on. */
    private static final TextKey NO_FILE = TextKey.of("jsc.site.knot.no_file", "There is no such file on %s.");
    private static final TextKey NO_RELEASES = TextKey.of("jsc.site.knot.no_releases", "No releases yet.");
    private static final TextKey NOTHING_YET =
            TextKey.of("jsc.site.knot.nothing_yet", "Nothing was committed here yet.");

    private KnotPages() {
    }

    /** The page at {@code path} of {@code hub}, {@code repo} being the open repository it is of, or null for none. */
    static String html(final KnotPath path, final KnotHub hub, final KnotHub.Repo repo) {
        if (repo != null) {
            return ofRepo(path, repo);
        }
        final PlainSite page = new PlainSite(Text.EMPTY, SITE, BLUE).search(path.words(), SEARCH.text());
        if (!path.repo().isEmpty() || path.page() == KnotPath.Page.MISSING) {
            return page.quiet(NO_PAGE.text()).html();
        }
        final boolean person = path.page() == KnotPath.Page.PERSON;
        final List<KnotHub.Repo> found = person ? hub.of(path.owner(), "") : hub.found(path.words(), "");
        if (person) {
            page.heading(path.owner());
        }
        if (found.isEmpty()) {
            page.quiet(NONE_OPEN.text());
        }
        for (final KnotHub.Repo one : found) {
            page.card(PlainSite.path(one.path()), one.path(), "", one.about());
        }
        return page.html();
    }

    private static String ofRepo(final KnotPath path, final KnotHub.Repo repo) {
        final String branch = path.branch().isEmpty() ? repo.first() : path.branch();
        final KnotHistory history = new KnotHistory(repo.shelf());
        final PlainSite page = new PlainSite(Text.literal(repo.path()), SITE, BLUE).heading(repo.path())
                .links(new PlainSite.Link(PlainSite.path(repo.path()), CODE.text()),
                        new PlainSite.Link(PlainSite.path(repo.path(), "commits", branch), COMMITS.text()),
                        new PlainSite.Link(PlainSite.path(repo.path(), "releases"), RELEASES.text()));
        switch (path.page()) {
            case FILE -> {
                final String text = history.text(repo.at(branch), path.inside());
                page.words(path.inside());
                if (text == null) {
                    page.quiet(NO_FILE.with(branch));
                } else {
                    page.text(cut(text));
                }
            }
            case COMMITS -> {
                for (final KnotCommit one : history.log(repo.at(branch), MOST_COMMITS)) {
                    page.quiet(Text.literal(one.message().lines().findFirst().orElse("")), Text.literal(one.author()));
                }
            }
            case RELEASES -> {
                if (repo.releases().isEmpty()) {
                    page.quiet(NO_RELEASES.text());
                }
                for (final KnotHub.Release one : repo.releases()) {
                    page.mark(one.tag()).words(one.notes());
                }
            }
            default -> code(page, repo, history, branch);
        }
        return page.html();
    }

    /* What a repository opens on: what it is about, its files, and its README under them. */
    private static void code(final PlainSite page, final KnotHub.Repo repo, final KnotHistory history,
                             final String branch) {
        page.words(repo.about());
        final Set<String> files = history.files(repo.at(branch)).keySet();
        if (files.isEmpty()) {
            page.quiet(NOTHING_YET.text());
        }
        for (final String file : files) {
            page.links(new PlainSite.Link(PlainSite.path(repo.path(), "file", branch, file), file));
        }
        final String readme = files.contains(README) ? history.text(repo.at(branch), README) : null;
        if (readme != null && !readme.isBlank()) {
            page.mark(README).text(cut(readme));
        }
    }

    private static String cut(final String text) {
        return text.length() <= MOST_LETTERS ? text : text.substring(0, MOST_LETTERS) + "\n...";
    }
}
