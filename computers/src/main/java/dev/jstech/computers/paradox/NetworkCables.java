/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.paradox;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.AccessPointBlockEntity;
import dev.jstech.computers.operation.payload.NetworkMapPayload;
import dev.jstech.computers.operation.payload.paradox.ParadoxNetworkPayload.Run;
import dev.jstech.core.jstechseries.network.ConnectivityIndex;
import dev.jstech.core.jstechseries.network.DataLink;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * The cables of a network as runs: each from a machine, or a place where cables meet or change, to the next, with what
 * cable it is and how long. What a drawing asks which machines fall with, when one of them is cut. Worked out when it
 * is asked for, never by the tick: every block of the network's cable is looked at once.
 */
public final class NetworkCables {

    private final ConnectivityIndex index;
    private final Set<Long> places;
    /* The machines plugged into each place, by their ids. */
    private final Map<Long, List<String>> plugged = new HashMap<>();
    private final Map<Long, Integer> numbers = new HashMap<>();
    private final Set<Run> runs = new LinkedHashSet<>();
    /** What the name of a place where cables meet begins with, which no machine's id does. */
    public static final String MEETING = "+";

    private NetworkCables(final ConnectivityIndex index, final NetworkUuid network) {
        this.index = index;
        this.places = index.positionsOf(network);
    }

    /** The runs of cable of a network, between the machines its map has. */
    public static List<Run> of(final ServerLevel level, final NetworkUuid network,
                               final List<NetworkMapPayload.Node> machines) {
        final NetworkCables out = new NetworkCables(NetworkSystem.get(level).connectivity(), network);
        for (final NetworkMapPayload.Node machine : machines) {
            if (machine.pos() != NetworkMapPayload.NO_PLACE) {
                for (final long cable : out.cablesOf(level, BlockPos.of(machine.pos()))) {
                    if (out.places.contains(cable)) {
                        out.plugged.computeIfAbsent(cable, none -> new ArrayList<>()).add(machine.id());
                    }
                }
            }
        }
        out.walk();
        return List.copyOf(out.runs);
    }

    private Set<Long> cablesOf(final ServerLevel level, final BlockPos pos) {
        final BlockEntity at = Loaded.blockEntity(level, pos);
        return at instanceof AbstractComputerBlockEntity computer ? computer.networkCables(level)
                : at instanceof AccessPointBlockEntity point ? Set.copyOf(point.cables(level))
                : this.index.bridgedBy(pos.asLong());
    }

    private void walk() {
        for (final long place : this.places) {
            if (!this.stops(place)) {
                continue;
            }
            final String here = this.nameOf(place);
            final Set<Long> gone = new HashSet<>(Set.of(place));
            for (final long next : this.beside(place)) {
                this.follow(place, here, next, gone);
            }
        }
    }

    /* From a stop along one cable to the next stop, told once, by whichever end was met first. */
    private void follow(final long from, final String here, final long first, final Set<Long> gone) {
        long before = from;
        long at = first;
        int blocks = 1;
        final String link = this.linkAt(first).isEmpty() ? this.linkAt(from) : this.linkAt(first);
        while (!this.stops(at)) {
            if (!gone.add(at)) {
                return;
            }
            long next = before;
            for (final long one : this.beside(at)) {
                next = one == before ? next : one;
            }
            if (next == before) {
                return;
            }
            before = at;
            at = next;
            blocks++;
        }
        final String there = this.nameOf(at);
        if (!there.equals(here) && !this.runs.contains(new Run(there, here, link, blocks))) {
            this.runs.add(new Run(here, there, link, blocks));
        }
    }

    /* Whether a run ends here: a machine is plugged in, cables meet or end, or one cable becomes another. */
    private boolean stops(final long place) {
        final Set<Long> beside = this.beside(place);
        return beside.size() != 2 || this.plugged.containsKey(place)
                || beside.stream().anyMatch(one -> !this.linkAt(one).equals(this.linkAt(place)));
    }

    private Set<Long> beside(final long place) {
        final Set<Long> out = new LinkedHashSet<>(this.index.grid().neighbours(place));
        out.retainAll(this.places);
        return out;
    }

    /* What stands at a stop: its one machine, or a meeting place, which every machine plugged there hangs from. */
    private String nameOf(final long place) {
        final List<String> machines = this.plugged.getOrDefault(place, List.of());
        if (machines.size() == 1) {
            return machines.getFirst();
        }
        final String name = MEETING + this.numbers.computeIfAbsent(place, none -> this.numbers.size() + 1);
        machines.forEach(one -> this.runs.add(new Run(name, one, "", 0)));
        return name;
    }

    private String linkAt(final long place) {
        return this.index.linkOf(place).map(DataLink::serializedName).orElse("");
    }
}
