/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.quantum;

import dev.jstech.computers.blockentity.QuantumComputerBlockEntity;
import dev.jstech.computers.hardware.QpuSpec;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import org.jetbrains.annotations.Nullable;

/**
 * The quantum computers loaded in a level, for whoever has a problem for one (computers/docs/design/quantum.md): which
 * of a network's takes it soonest, and what each is called. Each one adds itself as it loads and takes itself away as
 * it goes, all on the server's thread.
 */
public final class QuantumNetwork {

    private final List<QuantumComputerBlockEntity> loaded = new ArrayList<>();

    private static final Map<ResourceKey<Level>, QuantumNetwork> LEVELS = new HashMap<>();
    /*
     * With this many problems before its own a computer is left alone: a planner is done with its own plan before its
     * turn came. No more than {@link QuantumJob#SHOWN}, the head of a queue they are counted in.
     */
    private static final int LONGEST_QUEUE = 3;

    private QuantumNetwork() {
    }

    /**
     * Lets every level's computers go as the server stops, once, from the mod's constructor: kept, they would hold the
     * closed world's level and registries for as long as the game runs.
     */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, event -> LEVELS.clear());
    }

    /** The quantum computers of {@code level}. */
    public static QuantumNetwork of(final ServerLevel level) {
        return LEVELS.computeIfAbsent(level.dimension(), at -> new QuantumNetwork());
    }

    /** Keeps {@code computer} as loaded. */
    public void add(final QuantumComputerBlockEntity computer) {
        // One left from a world closed before, standing where this one does, gives way to it.
        loaded.removeIf(each -> each.isRemoved() || each.getBlockPos().equals(computer.getBlockPos()));
        loaded.add(computer);
        loaded.sort(Comparator.comparingLong(each -> each.getBlockPos().asLong()));
    }

    /** Forgets {@code computer}, gone or unloaded. */
    public void remove(final QuantumComputerBlockEntity computer) {
        loaded.remove(computer);
    }

    /** The quantum computers on {@code network}, in the order they are numbered. */
    public List<QuantumComputerBlockEntity> on(final @Nullable NetworkUuid network) {
        final List<QuantumComputerBlockEntity> out = new ArrayList<>();
        for (final QuantumComputerBlockEntity each : loaded) {
            if (network != null && network.equals(each.network())) {
                out.add(each);
            }
        }
        return out;
    }

    /** The number {@code computer} has among those of its network, from 1; 1 for one on none. */
    public int numberOf(final QuantumComputerBlockEntity computer) {
        return Math.max(1, on(computer.network()).indexOf(computer) + 1);
    }

    /**
     * The quantum computer of {@code network} to hand {@code problem} to: one ready now, whose processor is big enough,
     * with the fewest problems before it and, of those alike, the shortest queue; none when every one is warm, too
     * small or too busy. A search for a wallet's key keeps no planner out, since a planner's problem goes ahead of it.
     */
    public @Nullable QuantumComputerBlockEntity takerOf(final @Nullable NetworkUuid network,
                                                        final QuantumProblem problem) {
        QuantumComputerBlockEntity best = null;
        int fewest = LONGEST_QUEUE;
        for (final QuantumComputerBlockEntity each : on(network)) {
            final QpuSpec spec = each.spec();
            if (spec == null || !each.ready() || !problem.fits(spec.logicalQubits(), spec.gateBudget())) {
                continue;
            }
            final int ahead = ahead(each, problem);
            if (ahead < fewest || best != null && ahead == fewest && each.queued() < best.queued()) {
                best = each;
                fewest = ahead;
            }
        }
        return best;
    }

    /** Whether a quantum computer of {@code network} has a processor big enough for {@code problem}, ready or not. */
    public boolean couldTake(final @Nullable NetworkUuid network, final QuantumProblem problem) {
        for (final QuantumComputerBlockEntity each : on(network)) {
            final QpuSpec spec = each.spec();
            if (spec != null && problem.fits(spec.logicalQubits(), spec.gateBudget())) {
                return true;
            }
        }
        return false;
    }

    /** The processor of the most logical qubits ready on {@code network} now, or null with none. */
    public @Nullable QpuSpec biggest(final @Nullable NetworkUuid network) {
        QpuSpec best = null;
        for (final QuantumComputerBlockEntity each : on(network)) {
            final QpuSpec spec = each.spec();
            if (spec != null && each.ready() && (best == null || spec.logicalQubits() > best.logicalQubits())) {
                best = spec;
            }
        }
        return best;
    }

    /*
     * How many problems {@code computer} works before one like {@code problem} handed to it now: everything it holds
     * for one that gives way, and for any other only the ones that do not give way either. Those stand first in its
     * queue, so the head of it that its console shows has as many of them as {@link #LONGEST_QUEUE} counts.
     */
    private static int ahead(final QuantumComputerBlockEntity computer, final QuantumProblem problem) {
        final int queued = computer.queued();
        if (queued == 0 || problem.givesWay()) {
            return queued;
        }
        int ahead = 0;
        for (final QuantumJob job : computer.jobs()) {
            ahead += job.problem().givesWay() ? 0 : 1;
        }
        return ahead;
    }
}
