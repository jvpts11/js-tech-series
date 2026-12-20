/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.slurry;

/**
 * What a job in Slurry's queue does, named as the queue shows it. Training a model across the nodes and simulating
 * research for J's Industrial are named here already, so the queue reads them, but they are taken only once the
 * programs that send them exist.
 */
public enum JobKind {
    /** Training an artificial intelligence model across the nodes and their cards. */
    TRAIN(false),
    /** Working out the world's weather ahead. */
    WEATHER(true),
    /** Imaging a seismic survey into the ore bodies under the ground. */
    SEISMIC(true),
    /** A big IQL query split across the nodes. */
    IQL(true),
    /** LINPACK, the High-Performance Linpack benchmark, for the TOP500. */
    HPL(true),
    /** Research data simulated for a research group of J's Industrial. */
    RESEARCH(false);

    private final boolean taken;

    JobKind(final boolean taken) {
        this.taken = taken;
    }

    /** Whether the queue takes jobs of this kind yet. */
    public boolean taken() {
        return taken;
    }
}
