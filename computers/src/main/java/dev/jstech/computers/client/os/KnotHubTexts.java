/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** The words of a KnotHub's pages, as a browser shows them. */
@TextHolder
final class KnotHubTexts {

    static final TextKey SITE = TextKey.of("jsc.knothub.site", "KnotHub");
    static final TextKey SEARCH = TextKey.of("jsc.knothub.search", "Search repositories and people");
    static final TextKey GONE = TextKey.of("jsc.knothub.gone", "There is nothing at this address");
    static final TextKey GONE_LINE = TextKey.of("jsc.knothub.gone_line",
            "It may have been taken away, or it is private and you are not among those who see it.");
    static final TextKey WAITING = TextKey.of("jsc.knothub.waiting", "Waiting for you");
    static final TextKey NOTHING_WAITS = TextKey.of("jsc.knothub.nothing_waits",
            "No issue and no merge waits in a repository of yours.");

    // home and people
    static final TextKey REPOSITORIES = TextKey.of("jsc.knothub.repositories", "Repositories");
    static final TextKey FOUND = TextKey.of("jsc.knothub.found", "With \"%s\" in them");
    static final TextKey NONE_FOUND = TextKey.of("jsc.knothub.none_found", "No repository here says that.");
    static final TextKey NONE_YET = TextKey.of("jsc.knothub.none_yet",
            "No repository here yet. Make the first with the + above, or push one from a computer.");
    static final TextKey COUNT_ONE = TextKey.of("jsc.knothub.count_one", "1 repository");
    static final TextKey COUNT = TextKey.of("jsc.knothub.count", "%s repositories");
    static final TextKey SINCE = TextKey.of("jsc.knothub.since", "Since %s");
    static final TextKey COMMITS_OVER = TextKey.of("jsc.knothub.commits_over", "Commits, %s to %s");
    static final TextKey FORKED_FROM = TextKey.of("jsc.knothub.forked_from", "forked from %s");
    static final TextKey EDIT = TextKey.of("jsc.knothub.edit", "Say something about yourself");
    static final TextKey SAVE = TextKey.of("jsc.knothub.save", "Save");
    static final TextKey CANCEL = TextKey.of("jsc.knothub.cancel", "Cancel");
    static final TextKey PUBLIC = TextKey.of("jsc.knothub.public", "Public");
    static final TextKey PRIVATE = TextKey.of("jsc.knothub.private", "Private");

    // a new one
    static final TextKey NEW_REPOSITORY = TextKey.of("jsc.knothub.new_repository", "New repository");
    static final TextKey OWNER = TextKey.of("jsc.knothub.owner", "Owner");
    static final TextKey NAME = TextKey.of("jsc.knothub.name", "Name");
    static final TextKey WHAT_FOR = TextKey.of("jsc.knothub.what_for", "What it is for");
    static final TextKey PUBLIC_LINE = TextKey.of("jsc.knothub.public_line", "Anyone who reaches this hub sees it");
    static final TextKey PRIVATE_LINE = TextKey.of("jsc.knothub.private_line", "You, and who you add");
    static final TextKey WITH_README = TextKey.of("jsc.knothub.with_readme", "Start it with a README");
    static final TextKey WITH_ISSUES = TextKey.of("jsc.knothub.with_issues", "Keep an issue list");
    static final TextKey WITH_FORKS = TextKey.of("jsc.knothub.with_forks", "Others may fork it");
    static final TextKey CREATE = TextKey.of("jsc.knothub.create", "Create repository");

    // a repository
    static final TextKey STAR = TextKey.of("jsc.knothub.star", "Star");
    static final TextKey STARRED = TextKey.of("jsc.knothub.starred", "Starred");
    static final TextKey FORK = TextKey.of("jsc.knothub.fork", "Fork");
    static final TextKey CODE = TextKey.of("jsc.knothub.code", "Code");
    static final TextKey ISSUES = TextKey.of("jsc.knothub.issues", "Issues");
    static final TextKey MERGES = TextKey.of("jsc.knothub.merges", "Merges");
    static final TextKey RELEASES = TextKey.of("jsc.knothub.releases", "Releases");
    static final TextKey SETTINGS = TextKey.of("jsc.knothub.settings", "Settings");
    static final TextKey BRANCHES_ONE = TextKey.of("jsc.knothub.branches_one", "1 branch");
    static final TextKey BRANCHES = TextKey.of("jsc.knothub.branches", "%s branches");
    static final TextKey RELEASES_ONE = TextKey.of("jsc.knothub.releases_one", "1 release");
    static final TextKey RELEASES_MANY = TextKey.of("jsc.knothub.releases_many", "%s releases");
    static final TextKey COMMITS_ONE = TextKey.of("jsc.knothub.commits_one", "1 commit");
    static final TextKey COMMITS = TextKey.of("jsc.knothub.commits", "%s commits");
    static final TextKey ABOUT = TextKey.of("jsc.knothub.about", "About");
    static final TextKey NO_ABOUT = TextKey.of("jsc.knothub.no_about", "Nobody said what it is for.");
    static final TextKey LATEST = TextKey.of("jsc.knothub.latest", "Latest release");
    static final TextKey ON_THE_MIRROR = TextKey.of("jsc.knothub.on_the_mirror", "%s, on the Mirror");
    static final TextKey PEOPLE = TextKey.of("jsc.knothub.people", "People");
    static final TextKey OWNS = TextKey.of("jsc.knothub.owns", "owner");
    static final TextKey WRITES = TextKey.of("jsc.knothub.writes", "can write");
    static final TextKey EVERYBODY = TextKey.of("jsc.knothub.everybody", "Everybody on the network can write.");
    static final TextKey WRITTEN_IN = TextKey.of("jsc.knothub.written_in", "Written in");
    static final TextKey SHARE = TextKey.of("jsc.knothub.share", "%s %s%%");
    static final TextKey CLONE = TextKey.of("jsc.knothub.clone", "Clone");
    static final TextKey COPIED = TextKey.of("jsc.knothub.copied", "Copied");
    static final TextKey OPEN_WITH_KNOT = TextKey.of("jsc.knothub.open_with_knot", "Open with Knot");
    static final TextKey DOWNLOAD = TextKey.of("jsc.knothub.download", "Download as .ark");
    static final TextKey EMPTY = TextKey.of("jsc.knothub.empty", "Nothing was pushed here yet");
    static final TextKey EMPTY_LINE = TextKey.of("jsc.knothub.empty_line",
            "In the folder of your repository, at a prompt:");
    static final TextKey UP = TextKey.of("jsc.knothub.up", "up one folder");
    static final TextKey LINES = TextKey.of("jsc.knothub.lines", "%s lines, last changed by %s");

    // its matters
    static final TextKey NEW_ISSUE = TextKey.of("jsc.knothub.new_issue", "New issue");
    static final TextKey NO_ISSUES = TextKey.of("jsc.knothub.no_issues",
            "No issues. Everything works, or nobody said.");
    static final TextKey NEW_MERGE = TextKey.of("jsc.knothub.new_merge", "Ask for a merge");
    static final TextKey NO_MERGES = TextKey.of("jsc.knothub.no_merges", "No branch waits to come in.");
    static final TextKey OPENED = TextKey.of("jsc.knothub.opened", "#%s opened by %s, %s");
    static final TextKey INTO = TextKey.of("jsc.knothub.into", "%s of %s into %s");
    static final TextKey OPEN = TextKey.of("jsc.knothub.open", "Open");
    static final TextKey CLOSED = TextKey.of("jsc.knothub.closed", "Closed");
    static final TextKey MERGED = TextKey.of("jsc.knothub.merged", "Merged");
    static final TextKey TITLE = TextKey.of("jsc.knothub.title", "Title");
    static final TextKey WORDS = TextKey.of("jsc.knothub.words", "Say what happens, and what should");
    static final TextKey ANSWER = TextKey.of("jsc.knothub.answer", "Write something");
    static final TextKey SAY = TextKey.of("jsc.knothub.say", "Send");
    static final TextKey CLOSE = TextKey.of("jsc.knothub.close", "Close it");
    static final TextKey REOPEN = TextKey.of("jsc.knothub.reopen", "Open it again");
    static final TextKey BRING = TextKey.of("jsc.knothub.bring", "Merge it");
    static final TextKey BRINGS = TextKey.of("jsc.knothub.brings",
            "It comes in as it is: no line was changed on both sides.");
    static final TextKey BRINGS_NOT = TextKey.of("jsc.knothub.brings_not",
            "Both sides changed the same lines. Merge it on a computer, settle them there and push.");
    static final TextKey ASK_IT = TextKey.of("jsc.knothub.ask_it", "Ask");
    static final TextKey WHICH = TextKey.of("jsc.knothub.which", "The branch that comes in");
    static final TextKey OF = TextKey.of("jsc.knothub.of", "%s, %s");

    // releases and settings
    static final TextKey NEW_RELEASE = TextKey.of("jsc.knothub.new_release", "New release");
    static final TextKey NO_RELEASES = TextKey.of("jsc.knothub.no_releases", "No release yet.");
    static final TextKey VERSION = TextKey.of("jsc.knothub.version", "Version");
    static final TextKey NOTES = TextKey.of("jsc.knothub.notes", "What is new in it");
    static final TextKey TO_THE_MIRROR = TextKey.of("jsc.knothub.to_the_mirror",
            "Put its package on the Mirror, for every package manager");
    /** While the hub has not answered yet. */
    static final TextKey FETCHING = TextKey.of("jsc.knothub.fetching", "Fetching the page...");
    static final TextKey TO_THE_MIRROR_LINE = TextKey.of("jsc.knothub.to_the_mirror_line",
            "The package is what package.cpk says, made of the files of this commit.");
    static final TextKey RELEASE_IT = TextKey.of("jsc.knothub.release_it", "Release");
    static final TextKey GIVEN = TextKey.of("jsc.knothub.given", "%s, %s");
    static final TextKey MIRRORED = TextKey.of("jsc.knothub.mirrored", "on the Mirror");
    static final TextKey TOPICS = TextKey.of("jsc.knothub.topics", "Topics, with spaces between them");
    static final TextKey WHO_WRITES = TextKey.of("jsc.knothub.who_writes", "Who can write");
    static final TextKey LET = TextKey.of("jsc.knothub.let", "Let them");
    static final TextKey LET_NOT = TextKey.of("jsc.knothub.let_not", "Take it back");
    static final TextKey PLAYER = TextKey.of("jsc.knothub.player", "A player's name");
    static final TextKey DROP = TextKey.of("jsc.knothub.drop", "Delete this repository");
    static final TextKey DROP_ASKS = TextKey.of("jsc.knothub.drop_asks",
            "It goes with its commits, issues, merges and releases. Computers that cloned it keep theirs.");
    static final TextKey DROP_IT = TextKey.of("jsc.knothub.drop_it", "Yes, delete it");

    private KnotHubTexts() {
    }
}
