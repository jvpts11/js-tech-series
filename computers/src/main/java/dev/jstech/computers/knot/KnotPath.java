/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.knot;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

/**
 * A page of a KnotHub, by its address.
 *
 * @param page   which
 * @param owner  whose, for the pages of somebody and of a repository
 * @param repo   the repository, or empty
 * @param branch the branch or the commit a file, a folder or a list of commits is of, or empty for the first
 * @param inside the folder or the file inside it, or empty
 * @param number an issue's or a merge's
 * @param words  what was searched for
 */
public record KnotPath(Page page, String owner, String repo, String branch, String inside, int number, String words) {

    /** The pages there are. */
    public enum Page {
        HOME,
        WAITING,
        PERSON,
        CODE,
        FILE,
        COMMITS,
        COMMIT,
        ISSUES,
        ISSUE,
        MERGES,
        MERGE,
        RELEASES,
        SETTINGS,
        MISSING
    }

    /** The page of what waits for whoever reads; nobody can be called what it begins with. */
    public static final String WAITING = "/-/waiting";
    private static final String SEARCH = "q=";

    /** The page at {@code target}, a path with whatever follows its question mark. */
    public static KnotPath of(final String target) {
        final int mark = target.indexOf('?');
        final String path = mark < 0 ? target : target.substring(0, mark);
        final String asked = mark < 0 ? "" : target.substring(mark + 1);
        final String words = Arrays.stream(asked.split("&")).filter(one -> one.startsWith(SEARCH))
                .map(one -> URLDecoder.decode(one.substring(SEARCH.length()), StandardCharsets.UTF_8)).findFirst()
                .orElse("");
        final List<String> parts = Arrays.stream(path.split("/")).filter(part -> !part.isEmpty())
                .map(part -> URLDecoder.decode(part, StandardCharsets.UTF_8)).toList();
        if (parts.isEmpty()) {
            return new KnotPath(Page.HOME, "", "", "", "", 0, words);
        }
        if (path.equals(WAITING)) {
            return new KnotPath(Page.WAITING, "", "", "", "", 0, words);
        }
        final String owner = parts.getFirst();
        if (parts.size() == 1) {
            return new KnotPath(Page.PERSON, owner, "", "", "", 0, words);
        }
        final String repo = parts.get(1);
        if (parts.size() == 2) {
            return new KnotPath(Page.CODE, owner, repo, "", "", 0, words);
        }
        final String third = parts.size() > 3 ? parts.get(3) : "";
        final String rest = parts.size() > 4 ? String.join("/", parts.subList(4, parts.size())) : "";
        final int number = number(third);
        final Page page = switch (parts.get(2)) {
            case "tree" -> Page.CODE;
            case "file" -> Page.FILE;
            case "commits" -> Page.COMMITS;
            case "commit" -> Page.COMMIT;
            case "issues" -> number > 0 ? Page.ISSUE : Page.ISSUES;
            case "merges" -> number > 0 ? Page.MERGE : Page.MERGES;
            case "releases" -> Page.RELEASES;
            case "settings" -> Page.SETTINGS;
            default -> Page.MISSING;
        };
        return new KnotPath(page, owner, repo, third, rest, number, words);
    }

    /** The repository's own address, after the hub's name. */
    public String home() {
        return "/" + this.owner + "/" + this.repo;
    }

    private static int number(final String typed) {
        try {
            return Math.max(0, Integer.parseInt(typed));
        } catch (final NumberFormatException none) {
            return 0;
        }
    }
}
