/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mirror;

import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** The Mirror Server's words at the prompt. */
@TextHolder
public final class MirrorConsoleTexts {

    public static final TextKey SUMMARY = TextKey.of("jsc.mirror.console.summary",
            "fill and look after this computer's Mirror Server");
    public static final TextKey USAGE = TextKey.of("jsc.mirror.console.usage",
            "[status] | upload [repository [computer]] | sync [address] | restore | missing <repository> | new <name>");
    public static final TextKey DESCRIPTION = TextKey.of("jsc.mirror.console.description",
            "A Mirror Server serves its network the packages brought to it. mirror upload brings those of the disc in"
                    + " this computer's drive, or those another computer installed; mirror sync, those another mirror"
                    + " holds; mirror restore, a whole repository from its backup tape in a tape library.");
    public static final TextKey DESCRIPTION_NEW = TextKey.of("jsc.mirror.console.description_new",
            "mirror new makes a player's repository, where the network's players publish their own programs.");
    public static final TextKey EXAMPLE_OFFERS = TextKey.of("jsc.mirror.console.example.offers",
            "what the disc in the drive and the network's computers can bring");
    public static final TextKey EXAMPLE_UPLOAD = TextKey.of("jsc.mirror.console.example.upload",
            "bring what the disc in the drive carries of Arch Linux's packages");
    public static final TextKey EXAMPLE_SYNC = TextKey.of("jsc.mirror.console.example.sync",
            "copy what that mirror holds and this one lacks");
    public static final TextKey NOT_RUNNING = TextKey.of("jsc.mirror.console.not_running",
            "the Mirror Server is not serving: this computer is on no network, or the service is stopped");
    public static final TextKey CANNOT = TextKey.of("jsc.mirror.console.cannot",
            "This machine cannot run a Mirror Server.");
    public static final TextKey BANNER = TextKey.of("jsc.mirror.console.banner", "Mirror Server %s at %s (%s)");
    public static final TextKey EMPTY = TextKey.of("jsc.mirror.console.empty",
            "It holds nothing yet: mirror upload lists what can be brought to it.");
    public static final TextKey REPOSITORY = TextKey.of("jsc.mirror.console.column.repository", "REPOSITORY");
    public static final TextKey HOLDS = TextKey.of("jsc.mirror.console.column.holds", "HOLDS");
    public static final TextKey NAME = TextKey.of("jsc.mirror.console.column.name", "NAME");
    public static final TextKey NEW = TextKey.of("jsc.mirror.console.column.new", "NEW");
    public static final TextKey FROM = TextKey.of("jsc.mirror.console.column.from", "FROM");
    public static final TextKey PACKAGE = TextKey.of("jsc.mirror.console.column.package", "PACKAGE");
    public static final TextKey VERSION = TextKey.of("jsc.mirror.console.column.version", "VERSION");
    public static final TextKey WHERE = TextKey.of("jsc.mirror.console.column.where", "WHERE TO GET IT");
    public static final TextKey HELD_OF = TextKey.of("jsc.mirror.console.held_of", "%s of %s");
    public static final TextKey FILLING = TextKey.of("jsc.mirror.console.filling", "filling %s from %s: %s of %s");
    public static final TextKey STOPPED = TextKey.of("jsc.mirror.console.stopped",
            "stopped filling %s after %s of %s: this computer's disk may be full");
    public static final TextKey UPSTREAM = TextKey.of("jsc.mirror.console.upstream", "syncs from %s");
    public static final TextKey NO_REPOSITORY = TextKey.of("jsc.mirror.console.no_repository",
            "there is no repository %s: %s");
    public static final TextKey NOTHING_TO_UPLOAD = TextKey.of("jsc.mirror.console.nothing_to_upload",
            "Nothing new to upload: put the disc of a system or of a program in this computer's drive.");
    public static final TextKey NOT_CARRIED = TextKey.of("jsc.mirror.console.not_carried",
            "no disc in this computer's drives carries packages of %s");
    public static final TextKey NOT_INSTALLED = TextKey.of("jsc.mirror.console.not_installed",
            "%s has installed no package of %s, or is not on this network");
    public static final TextKey HAS_ALL = TextKey.of("jsc.mirror.console.has_all", "%s already holds all that %s has");
    public static final TextKey UPLOADING = TextKey.of("jsc.mirror.console.uploading",
            "uploading %s into %s from %s");
    public static final TextKey SYNCING = TextKey.of("jsc.mirror.console.syncing",
            "syncing from %s what this mirror lacks");
    public static final TextKey NO_ANSWER = TextKey.of("jsc.mirror.console.no_answer",
            "%s does not answer as a Mirror Server");
    public static final TextKey NO_UPSTREAM = TextKey.of("jsc.mirror.console.no_upstream",
            "say which mirror to sync from: mirror sync <address>");
    public static final TextKey NO_TAPE = TextKey.of("jsc.mirror.console.no_tape",
            "no tape library of this network holds the tape of a complete mirror");
    /** What a tape of every repository is said to hold. */
    public static final TextKey EVERYTHING = TextKey.of("jsc.mirror.everything", "every repository");
    public static final TextKey RESTORING =TextKey.of("jsc.mirror.console.restoring", "restoring %s from %s");
    public static final TextKey MADE = TextKey.of("jsc.mirror.console.made",
            "made %s: anyone on the network may publish to it");
    public static final TextKey NOT_MADE = TextKey.of("jsc.mirror.console.not_made",
            "%s was not made: the name is taken or cannot be used");
    public static final TextKey COMPLETE = TextKey.of("jsc.mirror.console.complete", "%s is complete");
    public static final TextKey ITS_DISC = TextKey.of("jsc.mirror.console.its_disc", "its installation disc");
    public static final TextKey SYSTEMS_DISC = TextKey.of("jsc.mirror.console.systems_disc",
            "the disc of a system of this repository");
    private static final TextKey ONE_PACKAGE = TextKey.of("jsc.mirror.console.one_package", "1 package");
    private static final TextKey PACKAGES = TextKey.of("jsc.mirror.console.packages", "%s packages");

    private MirrorConsoleTexts() {
    }

    /** That many packages, counted: "1 package", "97 packages". */
    public static Text packages(final int count) {
        return count == 1 ? ONE_PACKAGE.text() : PACKAGES.with(count);
    }
}
