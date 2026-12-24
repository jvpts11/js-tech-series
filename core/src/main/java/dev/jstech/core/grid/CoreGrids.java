/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.grid;

import dev.jstech.core.registry.CoreAttachments;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalLong;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/**
 * Where a dimension's grids are found: one of each kind, those that carry networks kept by the networks' own keeper
 * ({@link INetworkGrids}), and the numbers they know their places by. A cable or a device puts itself in and takes
 * itself out through here, so a wire of a network takes the identity of the network it joins as any other cable of it
 * does.
 */
public final class CoreGrids {

    /* What keeps the grids that carry networks, handed in once as the game loads. */
    private static volatile @Nullable INetworkGrids networks;

    private CoreGrids() {
    }

    /** Hands in what keeps the grids that carry networks, once, from the constructor of the mod whose they are. */
    public static void keepNetworksIn(final INetworkGrids keeper) {
        if (networks != null) {
            throw new IllegalStateException("the grids that carry networks are kept already");
        }
        networks = Objects.requireNonNull(keeper, "keeper");
    }

    /** The grid of {@code kind} in {@code level}. */
    public static Grid of(final ServerLevel level, final GridKind kind) {
        if (kind.carriesNetwork()) {
            return networks().grid(level);
        }
        return level.getData(CoreAttachments.GRIDS).of(kind);
    }

    /** The network the place {@code number} of a grid that carries networks reaches, within its runs' reach. */
    public static Optional<NetworkUuid> networkOf(final ServerLevel level, final long number) {
        return networks().reached(level, number);
    }

    /** The network the place {@code number} of a grid that carries networks is joined into, reached or not. */
    public static Optional<NetworkUuid> joinedNetwork(final ServerLevel level, final long number) {
        return networks().joined(level, number);
    }

    /**
     * Joins the place {@code number} of a grid that carries networks into {@code network} again, unless it is in one.
     */
    public static void assignNetwork(final ServerLevel level, final long number, final NetworkUuid network) {
        networks().assign(level, number, network);
    }

    /** The numbers every grid of {@code level} knows its places by. */
    public static GridPlaces places(final ServerLevel level) {
        return level.getData(CoreAttachments.GRIDS).places();
    }

    /**
     * Puts {@code member} in the grid of {@code kind} at {@code place}, joined to those of {@code neighbours} already
     * in that it joins; nothing changes when the place is in already.
     */
    public static void place(final ServerLevel level, final GridKind kind, final GridPlace place,
                             final GridMember member, final Collection<GridPlace> neighbours) {
        final LevelGrids grids = level.getData(CoreAttachments.GRIDS);
        if (grids.isLeaving(kind, place)) {
            // What stood there is gone but for the grid's word: it leaves first, so this is put in on its own.
            grids.takeGathered().forEach((each, gone) -> takeOut(level, each, gone));
        }
        final GridPlaces places = grids.places();
        final long number = places.number(place);
        if (of(level, kind).contains(number)) {
            return;
        }
        final List<Long> joined = new ArrayList<>(neighbours.size());
        for (final GridPlace neighbour : neighbours) {
            places.find(neighbour).ifPresent(joined::add);
        }
        if (kind.carriesNetwork()) {
            networks().place(level, number, joined, member);
        } else {
            of(level, kind).place(number, member, joined);
        }
    }

    /** Takes {@code place} out of the grid of {@code kind}, and forgets its number; nothing when it was not in. */
    public static void remove(final ServerLevel level, final GridKind kind, final GridPlace place) {
        final LevelGrids grids = level.getData(CoreAttachments.GRIDS);
        final OptionalLong number = grids.places().find(place);
        if (number.isPresent() && !grids.gathered(kind, place, number.getAsLong())) {
            takeOut(level, kind, Map.of(place, number.getAsLong()));
        }
    }

    /**
     * Does {@code work}, which takes many places out of the grids of {@code level}, as the cables of a structure do as
     * it leaves the place it stood in: they leave together once the work is done, so a grid works its parts out one
     * time for all of them, where a grid of many thousands of cables would do so for each. Until then the grids still
     * say what they said before.
     */
    @ApiStatus.Internal
    public static void leavingTogether(final ServerLevel level, final Runnable work) {
        final LevelGrids grids = level.getData(CoreAttachments.GRIDS);
        if (!grids.gather()) {
            work.run();
            return;
        }
        try {
            work.run();
        } finally {
            final Map<GridKind, Map<GridPlace, Long>> gone = grids.takeGathered();
            grids.stopGathering();
            gone.forEach((kind, places) -> takeOut(level, kind, places));
        }
    }

    /** Whether {@code place} is in the grid of {@code kind}. */
    public static boolean contains(final ServerLevel level, final GridKind kind, final GridPlace place) {
        final OptionalLong number = places(level).find(place);
        return number.isPresent() && of(level, kind).contains(number.getAsLong());
    }

    /** The work that shares what the grid of {@code kind} carries in {@code level}, or none for a grid that joins. */
    public static Optional<IGridMover> mover(final ServerLevel level, final GridKind kind) {
        return kind.carriesNetwork() ? Optional.empty() : level.getData(CoreAttachments.GRIDS).mover(kind);
    }

    /**
     * A number that changes whenever the lines of {@code kind} in {@code level} do: a cable laid or taken out, or one
     * that crosses or plugs into other faces than it did. What is worked out from where the lines lead is kept while
     * it stays the same ({@link GridMemo}).
     */
    @ApiStatus.Experimental
    public static long version(final ServerLevel level, final GridKind kind) {
        return of(level, kind).version() + level.getData(CoreAttachments.GRIDS).taps(kind);
    }

    /**
     * Something the wires of {@code kind} in {@code level} lead to changed though no cable came or went: the faces one
     * crosses or plugs into, or a device that passes a way on. The work that shares what they carry hears of it too.
     */
    @ApiStatus.Experimental
    public static void tapsChanged(final ServerLevel level, final GridKind kind) {
        level.getData(CoreAttachments.GRIDS).tapsChanged(kind);
        mover(level, kind).ifPresent(IGridMover::tapsChanged);
    }

    /** Hands the game's bus the ticking of every grid, once, from the Core's constructor. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(LevelTickEvent.Post.class, CoreGrids::afterTick);
    }

    /* Takes the places {@code gone}, each by its number, out of the grid of {@code kind}, and forgets their numbers. */
    private static void takeOut(final ServerLevel level, final GridKind kind, final Map<GridPlace, Long> gone) {
        if (kind.carriesNetwork()) {
            networks().removeAll(level, gone.values());
        } else {
            of(level, kind).removeAll(gone.values());
        }
        final GridPlaces places = places(level);
        gone.forEach((place, number) -> {
            // A device in several grids is one number in each: it is forgotten only when no grid still holds it.
            for (final GridKind other : GridKind.all()) {
                if (of(level, other).contains(number)) {
                    return;
                }
            }
            places.forget(place);
        });
    }

    private static INetworkGrids networks() {
        final INetworkGrids keeper = networks;
        if (keeper == null) {
            throw new IllegalStateException("no mod keeps the grids that carry networks; hand one to keepNetworksIn");
        }
        return keeper;
    }

    /* After the machines have ticked, what each grid carries moves through its wires, the grids in declared order. */
    private static void afterTick(final LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel level) {
            for (final GridKind kind : GridKind.all()) {
                mover(level, kind).ifPresent(mover -> mover.tick(level));
            }
        }
    }
}
