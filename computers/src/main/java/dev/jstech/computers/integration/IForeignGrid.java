/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration;

import dev.jstech.computers.storage.StorageKey;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * Another mod's storage network as a program of ours reaches it through a Network Bridge (computers/docs/SIGMA.md,
 * "Other mods' storage"): Applied Energistics 2's ME system or Refined Storage's network. What it holds, items moved
 * between it and our network, a craft asked of it with what is made coming to our network, its crafting processors
 * and its stored energy. The bridge's adapter answers, so nothing here names the other mod's classes.
 */
public interface IForeignGrid {

    /** Applied Energistics 2's id. */
    String AE2 = "ae2";
    /** Refined Storage's id. */
    String REFINED = "refined";

    /** Which mod's network it is: {@value #AE2} or {@value #REFINED}. */
    String mod();

    /** What it holds, by item, as it was last read. */
    Map<StorageKey, Long> held();

    /** Moves up to {@code amount} of {@code key} from our network into it; how many went. */
    long give(StorageKey key, long amount);

    /** Moves up to {@code amount} of {@code key} from it into our network; how many came. */
    long take(StorageKey key, long amount);

    /** Asks it to craft {@code amount} of {@code key}, what is made coming to our network; null when it cannot. */
    @Nullable
    Job craft(StorageKey key, long amount);

    /** Its crafting processors, each with whether it is busy; none for a network that keeps none apart. */
    List<Cpu> cpus();

    /** The energy it has stored, in its own unit. */
    double energy();

    /** One crafting processor of the other network. */
    record Cpu(String name, boolean busy, long bytes) {
    }

    /** A craft asked of the other network: how far it got, and why it stopped when it did. */
    interface Job {

        /** Whether it is over: everything made, refused, or cancelled. */
        boolean done();

        /** How much of what was asked has come to our network. */
        long brought();

        /** Why it stopped short, as the server words it, or empty while it goes on or after it finished. */
        String failure();
    }
}
