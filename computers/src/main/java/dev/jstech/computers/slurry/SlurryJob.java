/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.slurry;

import dev.jstech.core.uuid.NodeUuid;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * A job in Slurry's queue: its number, its kind and what it works on, the supercomputer it runs on and how many of
 * its nodes it takes, where it stands, its work in floating-point operations and how much of it is done, the game
 * times it was submitted, started and ended at (0 for not yet), what its kind needs to finish it, and who sent it.
 *
 * @param what   what it works on, kept as its kind's own words for it (the days a forecast sees, the survey's file, the
 *               query's number), which each window and command says in its own language
 * @param cards  the nodes' graphics cards it uses, as the queue shows them, counted when it started
 * @param phis   the nodes' Phi coprocessors it uses, counted with them: a card that is no graphics card
 * @param detail what the job's kind keeps to finish it: the survey it images, the query it answers, and the like
 */
public record SlurryJob(int id, JobKind kind, String what, NodeUuid supercomputer, int nodes, int cards, int phis,
                        JobState state, double work, double done, long submitted, long started, long ended,
                        String detail, Optional<UUID> owner) {

    public SlurryJob {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(what, "what");
        Objects.requireNonNull(supercomputer, "supercomputer");
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(detail, "detail");
        Objects.requireNonNull(owner, "owner");
        nodes = Math.max(1, nodes);
        work = Math.max(0.0, work);
        done = Math.max(0.0, Math.min(work, done));
    }

    /** How much of its work is done, from 0 to 1. */
    public double progress() {
        return work <= 0.0 ? 1.0 : done / work;
    }

    /** This job in the state {@code next}. */
    public SlurryJob in(final JobState next) {
        return new SlurryJob(id, kind, what, supercomputer, nodes, cards, phis, next, work, done, submitted, started,
                ended, detail, owner);
    }

    /**
     * This job on {@code onNodes} nodes, its work and what it did of it in proportion, so it takes as long as it
     * would have: what takes a machine whole is as big as the machine it finds.
     */
    public SlurryJob sized(final int onNodes) {
        if (onNodes < 1 || onNodes == nodes) {
            return this;
        }
        final double by = (double) onNodes / nodes;
        return new SlurryJob(id, kind, what, supercomputer, onNodes, cards, phis, state, work * by, done * by,
                submitted, started, ended, detail, owner);
    }

    /** This job started on its nodes at {@code at}, with their {@code usedCards} and {@code usedPhis}. */
    public SlurryJob startedAt(final long at, final int usedCards, final int usedPhis) {
        return new SlurryJob(id, kind, what, supercomputer, nodes, usedCards, usedPhis, JobState.RUNNING, work, done,
                submitted, started == 0 ? at : started, ended, detail, owner);
    }

    /** This job with {@code more} operations of its work done. */
    public SlurryJob worked(final double more) {
        return new SlurryJob(id, kind, what, supercomputer, nodes, cards, phis, state, work, done + more, submitted,
                started, ended, detail, owner);
    }

    /** This job over at {@code at}, in the state {@code last}. */
    public SlurryJob endedAt(final long at, final JobState last) {
        return new SlurryJob(id, kind, what, supercomputer, nodes, cards, phis, last, work, done, submitted, started,
                at, detail, owner);
    }
}
