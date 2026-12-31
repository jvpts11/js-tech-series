/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.knot.IKnotFiles;
import dev.jstech.computers.knot.IKnotStore;
import dev.jstech.computers.knot.KnotFolder;
import dev.jstech.computers.knot.KnotWire;
import dev.jstech.core.text.Text;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/** What a repository does with its remotes, for the prompt and for Knot's window alike. */
public final class KnotTrips {

    /** The remote a repository sends to when no other is named. */
    public static final String ORIGIN = "origin";

    private KnotTrips() {
    }

    /**
     * How a trip went.
     *
     * @param why    what stopped it, or null
     * @param sent   how sending a branch went, or null for one that only brought
     * @param before the commit the remote's branch was at
     * @param after  the one it is at now
     */
    public record Trip(@Nullable Text why, @Nullable KnotWire.Sent sent, @Nullable String before,
                       @Nullable String after) {

        private static Trip not(final Text why) {
            return new Trip(why, null, null, null);
        }
    }

    /** Asks a remote what it has of every branch. */
    public static Trip fetch(final ICliKnot knot, final KnotFolder folder, final String remote) {
        final Object reached = reach(knot, folder, remote);
        if (reached instanceof Text why) {
            return Trip.not(why);
        }
        if (!KnotWire.fetch(((ICliKnot.Far) reached).repo().shelf(), folder, remote)) {
            return Trip.not(KnotTexts.NO_ROOM.text());
        }
        folder.fetched(knot.now());
        return new Trip(null, null, null, null);
    }

    /** Sends a branch to a remote. */
    public static Trip push(final ICliKnot knot, final KnotFolder folder, final String remote, final String branch) {
        final String at = folder.branches().get(branch);
        if (at == null) {
            return Trip.not(KnotTexts.NO_SUCH_BRANCH.with(branch));
        }
        final Object reached = reach(knot, folder, remote);
        if (reached instanceof Text why) {
            return Trip.not(why);
        }
        final ICliKnot.Far far = (ICliKnot.Far) reached;
        if (!far.write()) {
            return Trip.not(KnotTexts.MAY_NOT_PUSH.with(far.repo().path()));
        }
        final String before = far.repo().at(branch);
        final KnotWire.Sent sent = KnotWire.push(folder, far.repo().shelf(), branch, at);
        if (sent == KnotWire.Sent.BEHIND) {
            return Trip.not(KnotTexts.BEHIND.with(branch, remote));
        }
        if (sent == KnotWire.Sent.NO_ROOM) {
            return Trip.not(KnotTexts.NO_ROOM.text());
        }
        if (sent != KnotWire.Sent.UP_TO_DATE) {
            far.hub().meet(knot.author(), knot.now());
            far.hub().touched();
            far.kept().run();
        }
        folder.point(IKnotStore.REMOTES + remote + "/" + branch, at);
        folder.fetched(knot.now());
        return new Trip(null, sent, before, at);
    }

    /** Copies the repository at {@code address} into a folder with nothing in it. */
    public static Trip clone(final ICliKnot knot, final String address, final String into) {
        final ICliKnot.Far far = knot.far(address);
        if (far.repo() == null) {
            return Trip.not(lost(far.lost(), address));
        }
        if (knot.holds(into)) {
            return Trip.not(KnotTexts.NOT_EMPTY.with(into));
        }
        final IKnotFiles files = knot.files(into);
        final KnotFolder made = KnotFolder.make(files);
        final String first = far.repo().first();
        // Half a copy is no copy: nothing of it is left where it was going.
        if (made == null || !made.remote(ORIGIN, address) || !KnotWire.fetch(far.repo().shelf(), made, ORIGIN)) {
            files.clear();
            return Trip.not(KnotTexts.NO_ROOM.text());
        }
        final KnotFolder.Done out = first.isEmpty() ? null : made.switchTo(first, false);
        if (out != null && !out.ok()) {
            files.clear();
            return Trip.not(refusal(out, first));
        }
        made.fetched(knot.now());
        return new Trip(null, null, null, made.head());
    }

    /** The repository a remote reaches, as an {@link ICliKnot.Far}, or the {@link Text} that says why it does not. */
    private static Object reach(final ICliKnot knot, final KnotFolder folder, final String remote) {
        final Map<String, String> remotes = folder.remotes();
        final String address = remotes.get(remote);
        if (address == null) {
            return KnotTexts.NO_SUCH_REMOTE.with(remote);
        }
        final ICliKnot.Far far = knot.far(address);
        return far.repo() == null ? lost(far.lost(), address) : far;
    }

    static Text lost(final ICliKnot.Lost why, final String address) {
        return switch (why) {
            case BAD_ADDRESS -> KnotTexts.BAD_ADDRESS.with(address);
            case NO_HUB -> KnotTexts.NO_HUB_AT.with(address);
            case NO_REPOSITORY -> KnotTexts.NO_REPOSITORY.with(address);
            case MAY_NOT_SEE -> KnotTexts.MAY_NOT_SEE.with(address);
        };
    }

    /** That a name is none a branch may have. */
    public static Text badName(final String name) {
        return KnotTexts.BAD_NAME.with(name);
    }

    /** That nothing is called so. */
    public static Text noSuch(final String name) {
        return KnotTexts.NO_SUCH_BRANCH.with(name);
    }

    /** Why something asked of a repository was refused, in one sentence. */
    public static Text refusal(final KnotFolder.Done done, final String name) {
        return switch (done.refusal()) {
            case NOTHING -> KnotTexts.NOTHING_ADDED.text();
            case NO_ROOM -> done.paths().isEmpty() ? KnotTexts.NO_ROOM.text()
                    : KnotTexts.NOT_TAKEN.with(done.paths().getFirst());
            case NO_SUCH -> KnotTexts.NO_SUCH_BRANCH.with(name);
            case SAME -> KnotTexts.UP_TO_DATE.text();
            case MERGING -> KnotTexts.STILL_MERGING.text();
            case WOULD_LOSE -> KnotTexts.WOULD_LOSE.with(done.paths().getFirst());
            case UNSETTLED -> KnotTexts.SETTLE_IT.text();
        };
    }
}
