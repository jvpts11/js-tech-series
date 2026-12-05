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

/**
 * What Knot's window says in words of its own: its header, its two tabs, the commit box, the history and the window
 * that clones a repository. Paths, names, messages and numbers are data.
 */
@TextHolder
final class KnotTexts {

    static final TextKey REPOSITORY = TextKey.of("jsc.knot.repository", "Repository");
    static final TextKey BRANCH = TextKey.of("jsc.knot.branch", "Branch");
    static final TextKey MAIN = TextKey.of("jsc.knot.main", "main");
    static final TextKey REPOSITORY_AT = TextKey.of("jsc.knot.repository_at", "%s  (%s)");
    static final TextKey CHANGES = TextKey.of("jsc.knot.changes", "Changes");
    static final TextKey HISTORY = TextKey.of("jsc.knot.history", "History");
    static final TextKey CHANGED_FILES = TextKey.of("jsc.knot.changed_files", "%s changed files");
    static final TextKey SUMMARY = TextKey.of("jsc.knot.summary", "Summary");
    static final TextKey DESCRIPTION = TextKey.of("jsc.knot.description", "Description");
    static final TextKey COMMIT_FILES = TextKey.of("jsc.knot.commit_files", "Commit %s files to main");
    static final TextKey NEW_FILE = TextKey.of("jsc.knot.new_file", "new file");
    static final TextKey MODIFIED = TextKey.of("jsc.knot.modified", "modified");
    static final TextKey DELETED = TextKey.of("jsc.knot.deleted", "deleted");
    static final TextKey COMMIT_LINE = TextKey.of("jsc.knot.commit_line", "%s  %s");
    static final TextKey FILES = TextKey.of("jsc.knot.files", "%s files");
    static final TextKey COMMITTED_ON = TextKey.of("jsc.knot.committed_on", "%s committed on %s   r%s");
    static final TextKey NO_REPOSITORY = TextKey.of("jsc.knot.no_repository", "No repository on this machine yet");
    static final TextKey CLONE = TextKey.of("jsc.knot.clone", "Clone a repository");
    static final TextKey MAKE = TextKey.of("jsc.knot.make", "Make a repository of a folder");
    static final TextKey ADD = TextKey.of("jsc.knot.add", "Add a folder that is already one");
    static final TextKey HUB_ON = TextKey.of("jsc.knot.hub_on", "KnotHub on %s");
    static final TextKey FILTER = TextKey.of("jsc.knot.filter", "Filter your repositories");
    static final TextKey COMMITS_ON = TextKey.of("jsc.knot.commits_on", "%s commits, %s");
    static final TextKey LOCAL_PATH = TextKey.of("jsc.knot.local_path", "Local path");
    static final TextKey CHOOSE = TextKey.of("jsc.knot.choose", "Choose...");
    static final TextKey BRINGS = TextKey.of("jsc.knot.brings", "Brings the whole tree of %s.");
    static final TextKey CLONE_BUTTON = TextKey.of("jsc.knot.clone_button", "Clone");
    static final TextKey OFFLINE = TextKey.of("jsc.knot.offline", "No KnotHub reaches this network");
    static final TextKey PICK_FOLDER = TextKey.of("jsc.knot.pick_folder", "Choose a folder");
    static final TextKey OTHER_REPOSITORY = TextKey.of("jsc.knot.other_repository", "Another repository...");

    private KnotTexts() {
    }
}
