/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** What {@link KnotCommand} says. */
@TextHolder
final class KnotTexts {

    static final TextKey SUMMARY = TextKey.of("jsc.cli.knot.summary",
            "keep a folder's history, its branches, and send it to a KnotHub");
    static final TextKey USAGE_LINE = TextKey.of("jsc.cli.knot.usage",
            "init | clone <address> | add <file> | commit -m <message> | status | log [--graph] | diff | branch [name]"
                    + " | switch [-c] <branch> | merge <branch> | remote add <name> <address> | fetch | push | pull"
                    + " | tag <name>");
    static final TextKey EMPTY_ONE = TextKey.of("jsc.cli.knot.empty_one", "Empty repository in %s");
    static final TextKey THERE_ALREADY = TextKey.of("jsc.cli.knot.there_already",
            "There is a repository in %s already");
    static final TextKey NOT_ONE = TextKey.of("jsc.cli.knot.not_one",
            "this folder is in no repository: knot init begins one here");
    static final TextKey NO_ROOM = TextKey.of("jsc.cli.knot.no_room", "the disk has no room for it");
    static final TextKey NOT_TAKEN = TextKey.of("jsc.cli.knot.not_taken",
            "%s could not be written: the disk has no room for it, or takes no file of that name");
    static final TextKey CLONE_WHAT = TextKey.of("jsc.cli.knot.clone_what",
            "clone what? knot clone <address>, as a repository's page on its KnotHub gives it");
    static final TextKey CLONED = TextKey.of("jsc.cli.knot.cloned", "%s cloned into %s");
    static final TextKey NOT_EMPTY = TextKey.of("jsc.cli.knot.not_empty", "%s has files in it already");
    static final TextKey ADD_WHAT = TextKey.of("jsc.cli.knot.add_what", "add what? a file, a folder, or . for all");
    static final TextKey NO_SUCH_FILE = TextKey.of("jsc.cli.knot.no_such_file", "no file matches %s");
    static final TextKey STILL_MARKED = TextKey.of("jsc.cli.knot.still_marked",
            "%s still has both sides between marks: choose what stays first");
    static final TextKey NO_MESSAGE = TextKey.of("jsc.cli.knot.no_message",
            "say what it does: knot commit -m <message>");
    static final TextKey ONE_FILE = TextKey.of("jsc.cli.knot.one_file", "%s, %s file");
    static final TextKey FILES = TextKey.of("jsc.cli.knot.files", "%s, %s files");
    static final TextKey NOTHING_ADDED = TextKey.of("jsc.cli.knot.nothing_added",
            "nothing was added since the last commit: knot add says what to save");
    static final TextKey ON_NEW = TextKey.of("jsc.cli.knot.on_new", "On branch %s, nothing committed yet");
    static final TextKey ON = TextKey.of("jsc.cli.knot.on", "On branch %s");
    static final TextKey ON_SAME = TextKey.of("jsc.cli.knot.on_same", "On branch %s, the same as %s");
    static final TextKey ON_AHEAD_ONE = TextKey.of("jsc.cli.knot.on_ahead_one", "On branch %s, %s commit ahead of %s");
    static final TextKey ON_AHEAD = TextKey.of("jsc.cli.knot.on_ahead", "On branch %s, %s commits ahead of %s");
    static final TextKey ON_APART = TextKey.of("jsc.cli.knot.on_apart",
            "On branch %s, %s commits ahead and %s behind %s");
    static final TextKey CLEAN = TextKey.of("jsc.cli.knot.clean", "Nothing changed");
    static final TextKey MERGING = TextKey.of("jsc.cli.knot.merging", "Bringing in %s");
    static final TextKey UNSETTLED = TextKey.of("jsc.cli.knot.unsettled", "  to settle  %s");
    static final TextKey NEW_FILE = TextKey.of("jsc.cli.knot.new_file", "  new file   %s");
    static final TextKey UNKNOWN_FILE = TextKey.of("jsc.cli.knot.unknown_file", "  not added  %s");
    static final TextKey MODIFIED = TextKey.of("jsc.cli.knot.modified", "  modified   %s");
    static final TextKey DELETED = TextKey.of("jsc.cli.knot.deleted", "  deleted    %s");
    static final TextKey NOTHING_YET = TextKey.of("jsc.cli.knot.nothing_yet", "Nothing committed yet");
    static final TextKey BAD_NAME = TextKey.of("jsc.cli.knot.bad_name",
            "\"%s\" is no name for one: letters, figures, dots, dashes and underscores");
    static final TextKey BRANCH_THERE = TextKey.of("jsc.cli.knot.branch_there", "%s is there already, or in hand");
    static final TextKey SWITCHED = TextKey.of("jsc.cli.knot.switched", "On branch %s");
    static final TextKey SWITCHED_NEW = TextKey.of("jsc.cli.knot.switched_new", "On a new branch, %s");
    static final TextKey NO_SUCH_BRANCH = TextKey.of("jsc.cli.knot.no_such_branch",
            "no branch or commit is called \"%s\"");
    static final TextKey UP_TO_DATE = TextKey.of("jsc.cli.knot.up_to_date", "Everything of it is here already");
    static final TextKey WOULD_LOSE = TextKey.of("jsc.cli.knot.would_lose",
            "your changes to %s are in no commit and would be lost: commit them first");
    static final TextKey STILL_MERGING = TextKey.of("jsc.cli.knot.still_merging",
            "a merge is under way: settle it and commit, or knot merge --abort");
    static final TextKey NOT_MERGING = TextKey.of("jsc.cli.knot.not_merging", "no merge is under way");
    static final TextKey LEFT_MERGE = TextKey.of("jsc.cli.knot.left_merge",
            "The merge is left, the files as they were");
    static final TextKey BOTH_CHANGED = TextKey.of("jsc.cli.knot.both_changed", "both sides changed lines %s to %s");
    static final TextKey BOTH_CHANGED_ONE = TextKey.of("jsc.cli.knot.both_changed_one", "both sides changed line %s");
    static final TextKey SETTLE_IT = TextKey.of("jsc.cli.knot.settle_it",
            "Settle it, add it, and commit. Or: knot merge --abort");
    static final TextKey REMOTE_WHAT = TextKey.of("jsc.cli.knot.remote_what",
            "knot remote add <name> <address>, as origin http://hub.old-iron.com/dev/netdesk");
    static final TextKey NO_SUCH_REMOTE = TextKey.of("jsc.cli.knot.no_such_remote",
            "no remote is called %s: knot remote add gives it an address");
    static final TextKey FROM = TextKey.of("jsc.cli.knot.from", "From %s");
    static final TextKey HAS = TextKey.of("jsc.cli.knot.has", "  %s is at %s");
    static final TextKey TO = TextKey.of("jsc.cli.knot.to", "To %s");
    static final TextKey NEW_BRANCH = TextKey.of("jsc.cli.knot.new_branch", "  new branch  %s -> %s");
    static final TextKey MOVED = TextKey.of("jsc.cli.knot.moved", "  %s..%s  %s -> %s");
    static final TextKey THERE = TextKey.of("jsc.cli.knot.there", "Everything is there already");
    static final TextKey BEHIND = TextKey.of("jsc.cli.knot.behind",
            "%s has commits on %s this repository does not: knot pull brings them in first");
    static final TextKey MAY_NOT_PUSH = TextKey.of("jsc.cli.knot.may_not_push",
            "%s is not yours to push to: ask its owner, or fork it on its page");
    static final TextKey BAD_ADDRESS = TextKey.of("jsc.cli.knot.bad_address",
            "%s is no repository's address: http://<hub>/<owner>/<name>");
    static final TextKey NO_HUB_AT = TextKey.of("jsc.cli.knot.no_hub_at", "no KnotHub answers at %s");
    static final TextKey NO_REPOSITORY = TextKey.of("jsc.cli.knot.no_repository",
            "there is no repository at %s, or it is not open to you: its owner makes it on the hub's page");
    static final TextKey MAY_NOT_SEE = TextKey.of("jsc.cli.knot.may_not_see",
            "the network of the KnotHub at %s does not let this one see it");

    // The files a network's hub keeps one by one.
    static final TextKey NO_HUB = TextKey.of("jsc.cli.knot.no_hub",
            "no KnotHub on this network or on one it is federated with");
    static final TextKey MAY_NOT_SEND = TextKey.of("jsc.cli.knot.may_not_send",
            "the network of the KnotHub on %s does not let this one send to it");
    static final TextKey CANNOT_READ = TextKey.of("jsc.cli.knot.cannot_read", "%s: %s");
    static final TextKey PUSHED = TextKey.of("jsc.cli.knot.pushed", "revision %s of %s, by %s");
    static final TextKey NOTHING_CHANGED = TextKey.of("jsc.cli.knot.nothing_changed",
            "%s is as its last revision: nothing pushed");
    static final TextKey NOT_KEPT = TextKey.of("jsc.cli.knot.not_kept", "%s is not in the repository");
    static final TextKey NO_SUCH_REVISION = TextKey.of("jsc.cli.knot.no_such_revision", "%s has no revision %s");
    static final TextKey PULLED = TextKey.of("jsc.cli.knot.pulled", "%s at revision %s written to %s");
    static final TextKey WOULD_OVERWRITE = TextKey.of("jsc.cli.knot.would_overwrite",
            "not pulled: your changes to %s are not pushed; push them or delete the file first");
    static final TextKey HUB_HERE = TextKey.of("jsc.cli.knot.hub_here", "KnotHub on %s (this network)");
    static final TextKey HUB_THERE = TextKey.of("jsc.cli.knot.hub_there", "KnotHub on %s (network %s)");
    static final TextKey ONE_REVISION = TextKey.of("jsc.cli.knot.one_revision", "1 revision");
    static final TextKey REVISIONS = TextKey.of("jsc.cli.knot.revisions", "%s revisions");
    static final TextKey EMPTY = TextKey.of("jsc.cli.knot.empty", "the repository holds nothing yet");

    private KnotTexts() {
    }
}
