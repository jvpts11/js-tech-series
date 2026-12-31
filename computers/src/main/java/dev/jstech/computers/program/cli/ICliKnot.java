/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.knot.IKnotFiles;
import dev.jstech.computers.knot.KnotHub;
import org.jetbrains.annotations.Nullable;

/**
 * Knot as a machine's prompt works it: the repositories in the machine's own folders, which need nothing else, and the
 * hubs its remotes' addresses reach.
 */
public interface ICliKnot {

    /** The nearest folder at or above {@code folder} with a repository in it, or null. */
    @Nullable
    String repositoryAbove(String folder);

    /** A folder of the machine, for Knot to work on. */
    IKnotFiles files(String folder);

    /** Whether the machine has a folder of that name with anything in it. */
    boolean holds(String folder);

    /** Who a commit made here is written down as: the player at the machine, or the machine when a program asks. */
    String author();

    /** The world's day time now, in ticks, which a commit is dated with. */
    long now();

    /** The repository a remote's address reaches. */
    Far far(String address);

    /** The hub nearest this machine's network, for the files kept there one by one; null when there is none. */
    @Nullable
    Near hub();

    /** Why an address reached nothing. */
    enum Lost {
        BAD_ADDRESS,
        NO_HUB,
        NO_REPOSITORY,
        MAY_NOT_SEE
    }

    /**
     * A repository on a hub, reached or not.
     *
     * @param write whether this machine may push to it
     * @param kept  writes the hub down on its server after something changed
     */
    record Far(@Nullable KnotHub hub, @Nullable KnotHub.Repo repo, boolean write, @Nullable Lost lost,
               Runnable kept) {
    }

    /**
     * The nearest hub.
     *
     * @param host    the machine running it
     * @param network its network as the federation names it; empty when it is this machine's own
     * @param see     whether this machine may look at it
     * @param send    whether it may push to it
     */
    record Near(KnotHub hub, String host, String network, boolean see, boolean send, Runnable kept) {
    }
}
