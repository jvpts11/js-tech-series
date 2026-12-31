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

/** The words of Knot's window. */
@TextHolder
final class KnotTexts {

    // the bar along the top
    static final TextKey REPOSITORY = TextKey.of("jsc.knot.repository", "Repository");
    static final TextKey BRANCH = TextKey.of("jsc.knot.branch", "Branch");
    static final TextKey PUSH_TO = TextKey.of("jsc.knot.push_to", "Push to %s");
    static final TextKey PULL_FROM = TextKey.of("jsc.knot.pull_from", "Pull from %s");
    static final TextKey FETCH_FROM = TextKey.of("jsc.knot.fetch_from", "Fetch from %s");
    static final TextKey NO_REMOTE = TextKey.of("jsc.knot.no_remote", "No remote yet");
    static final TextKey GIVE_ONE = TextKey.of("jsc.knot.give_one", "Give it an address");
    static final TextKey COMMITS_OF = TextKey.of("jsc.knot.commits_of", "%s, %s commits");
    static final TextKey COMMIT_OF = TextKey.of("jsc.knot.commit_of", "%s, %s commit");
    static final TextKey NOTHING_NEW = TextKey.of("jsc.knot.nothing_new", "%s, nothing new");
    static final TextKey NEVER_FETCHED = TextKey.of("jsc.knot.never_fetched", "Never fetched");
    static final TextKey FETCHED_NOW = TextKey.of("jsc.knot.fetched_now", "Fetched just now");
    static final TextKey FETCHED_MINUTES = TextKey.of("jsc.knot.fetched_minutes", "Fetched %s minutes ago");
    static final TextKey FETCHED_HOURS = TextKey.of("jsc.knot.fetched_hours", "Fetched %s hours ago");
    static final TextKey FETCHED_DAYS = TextKey.of("jsc.knot.fetched_days", "Fetched %s days ago");

    // its two lists
    static final TextKey CHANGES = TextKey.of("jsc.knot.changes", "Changes");
    static final TextKey HISTORY = TextKey.of("jsc.knot.history", "History");
    static final TextKey SUMMARY = TextKey.of("jsc.knot.summary", "Summary");
    static final TextKey DESCRIPTION = TextKey.of("jsc.knot.description", "Description");
    static final TextKey COMMIT_TO = TextKey.of("jsc.knot.commit_to", "Commit to %s");
    static final TextKey NOTHING_CHANGED = TextKey.of("jsc.knot.nothing_changed",
            "Nothing changed since the last commit.");
    static final TextKey NOTHING_COMMITTED = TextKey.of("jsc.knot.nothing_committed", "Nothing committed yet.");
    static final TextKey BY_AT = TextKey.of("jsc.knot.by_at", "%s, %s");
    static final TextKey DAY = TextKey.of("jsc.knot.day", "Day %s");
    static final TextKey FILES_LINE = TextKey.of("jsc.knot.files_line", "%s   %s   %s files, +%s -%s");
    static final TextKey FILE_LINE = TextKey.of("jsc.knot.file_line", "%s   %s   1 file, +%s -%s");
    static final TextKey PICK_A_FILE = TextKey.of("jsc.knot.pick_a_file", "Pick a file to see what changed in it.");
    static final TextKey UNSETTLED = TextKey.of("jsc.knot.unsettled", "to settle");
    static final TextKey PUT_BACK = TextKey.of("jsc.knot.put_back", "Put it back as it was");
    static final TextKey PUT_BACK_ASKS = TextKey.of("jsc.knot.put_back_asks",
            "What changed in %s is in no commit, and goes for good.");

    // its menus
    static final TextKey NEW_REPOSITORY = TextKey.of("jsc.knot.new_repository", "New repository...");
    static final TextKey OPEN_REPOSITORY = TextKey.of("jsc.knot.open_repository", "Open a folder...");
    static final TextKey CLONE = TextKey.of("jsc.knot.clone", "Clone...");
    static final TextKey REMOTE = TextKey.of("jsc.knot.remote", "Its remote...");
    static final TextKey NEW_BRANCH = TextKey.of("jsc.knot.new_branch", "New branch...");
    static final TextKey MERGE_INTO = TextKey.of("jsc.knot.merge_into", "Merge into %s");
    static final TextKey PICK_FOLDER = TextKey.of("jsc.knot.pick_folder", "Choose a folder");

    // what it asks
    static final TextKey ADDRESS = TextKey.of("jsc.knot.address", "Address");
    static final TextKey ADDRESS_HINT = TextKey.of("jsc.knot.address_hint",
            "As its page on a KnotHub gives it, http://hub.old-iron.com/dev/netdesk.");
    static final TextKey INTO = TextKey.of("jsc.knot.into", "Into");
    static final TextKey NAME = TextKey.of("jsc.knot.name", "Name");
    static final TextKey CLONE_IT = TextKey.of("jsc.knot.clone_it", "Clone");
    static final TextKey MAKE_IT = TextKey.of("jsc.knot.make_it", "Create");
    static final TextKey KEEP_IT = TextKey.of("jsc.knot.keep_it", "Keep");
    static final TextKey CANCEL = TextKey.of("jsc.knot.cancel", "Cancel");

    // with no repository
    static final TextKey NONE_YET = TextKey.of("jsc.knot.none_yet", "No repository is open");
    static final TextKey NONE_YET_LINE = TextKey.of("jsc.knot.none_yet_line",
            "Begin one in a folder of this computer, open one it has, or clone one from a KnotHub.");
    static final TextKey NOT_ONE = TextKey.of("jsc.knot.not_one", "%s is no repository");
    static final TextKey NOT_ONE_LINE = TextKey.of("jsc.knot.not_one_line",
            "Begin one there, and Knot keeps every version of its files from now on.");
    static final TextKey BEGIN_HERE = TextKey.of("jsc.knot.begin_here", "Begin one here");

    // settling
    static final TextKey SETTLE_TITLE = TextKey.of("jsc.knot.settle_title", "Settle %s - %s");
    static final TextKey BOTH_CHANGED = TextKey.of("jsc.knot.both_changed",
            "%s and %s both changed this file. Choose what stays.");
    static final TextKey PLACES = TextKey.of("jsc.knot.places", "%s of %s places settled");
    static final TextKey TAKE_THIS = TextKey.of("jsc.knot.take_this", "Take this");
    static final TextKey AS_IT_WILL_BE = TextKey.of("jsc.knot.as_it_will_be", "The file as it will be");
    static final TextKey WRITE_IN_IT = TextKey.of("jsc.knot.write_in_it", "You can write in it");
    static final TextKey WRITE_AFTER = TextKey.of("jsc.knot.write_after",
            "You can write in it once every place is settled");
    static final TextKey ON_EACH = TextKey.of("jsc.knot.on_each", "%s on %s, %s on %s");
    static final TextKey LINES_ON_EACH = TextKey.of("jsc.knot.lines_on_each", "%s lines on %s, %s on %s");
    static final TextKey LEAVE_MERGE = TextKey.of("jsc.knot.leave_merge", "Leave the merge");
    static final TextKey COMMIT_MERGE = TextKey.of("jsc.knot.commit_merge", "Commit the merge");
    static final TextKey KEEP_FILE = TextKey.of("jsc.knot.keep_file", "Settle this file");

    private KnotTexts() {
    }
}
