/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.grid;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.jetbrains.annotations.Nullable;

/**
 * The grids of one dimension, one of each kind but data, whose grid is the data network's own and carries the
 * identity of each network; the work that shares what each carries; and the numbers every grid of the dimension knows
 * its places by. Nothing here is saved: the cables put themselves back as they load.
 */
public final class LevelGrids {

    private final Map<GridKind, Grid> grids = new HashMap<>();
    private final Map<GridKind, Optional<IGridMover>> movers = new HashMap<>();
    private final GridPlaces places = new GridPlaces();
    /* How many times the faces the wires of each kind cross or plug into have changed. */
    private final Map<GridKind, Long> taps = new HashMap<>();
    /* The places leaving each grid together and the number of each, while many leave at once; null otherwise. */
    private @Nullable Map<GridKind, Map<GridPlace, Long>> leaving;

    /** The grid of {@code kind}, which is never data. */
    public Grid of(final GridKind kind) {
        if (kind.carriesNetwork()) {
            throw new IllegalArgumentException("the data grid is the network's own, kept with the network");
        }
        return this.grids.computeIfAbsent(kind, key -> new Grid());
    }

    /** The work that shares what the grid of {@code kind} carries, made by its policy the first time it is asked. */
    public Optional<IGridMover> mover(final GridKind kind) {
        return this.movers.computeIfAbsent(kind, key -> key.policy().mover(key));
    }

    /** The numbers the dimension's grids know their places by, the data grid's included. */
    public GridPlaces places() {
        return this.places;
    }

    /** How many times the faces the wires of {@code kind} cross or plug into have changed. */
    long taps(final GridKind kind) {
        return this.taps.getOrDefault(kind, 0L);
    }

    /** The faces a wire of {@code kind} crosses or plugs into changed. */
    void tapsChanged(final GridKind kind) {
        this.taps.merge(kind, 1L, Long::sum);
    }

    /** From now on the places that leave are gathered, to go together; false when they are already. */
    boolean gather() {
        if (this.leaving != null) {
            return false;
        }
        this.leaving = new LinkedHashMap<>();
        return true;
    }

    /** Gathers {@code place}, known by {@code number}, to leave the grid of {@code kind}; false when none are. */
    boolean gathered(final GridKind kind, final GridPlace place, final long number) {
        if (this.leaving == null) {
            return false;
        }
        this.leaving.computeIfAbsent(kind, key -> new LinkedHashMap<>()).put(place, number);
        return true;
    }

    /** Whether {@code place} is gathered to leave the grid of {@code kind} and is in it still. */
    boolean isLeaving(final GridKind kind, final GridPlace place) {
        return this.leaving != null && this.leaving.getOrDefault(kind, Map.of()).containsKey(place);
    }

    /** The places gathered so far, which leave now; whatever leaves next is gathered again. */
    Map<GridKind, Map<GridPlace, Long>> takeGathered() {
        final Map<GridKind, Map<GridPlace, Long>> gone = this.leaving == null ? Map.of() : this.leaving;
        this.leaving = new LinkedHashMap<>();
        return gone;
    }

    /** No more places are gathered: each leaves on its own again. */
    void stopGathering() {
        this.leaving = null;
    }
}
