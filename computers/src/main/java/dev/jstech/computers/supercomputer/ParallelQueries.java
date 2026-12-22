/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.supercomputer;

import dev.jstech.computers.blockentity.HbwInterfaceBlockEntity;
import dev.jstech.computers.program.iql.query.QueryEvaluator;
import dev.jstech.computers.slurry.ISlurryWork;
import dev.jstech.computers.slurry.JobKind;
import dev.jstech.computers.slurry.Slurry;
import dev.jstech.computers.slurry.SlurryPlanner;
import dev.jstech.core.text.Text;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.Locale;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * Big IQL queries take their time (computers/docs/design/databases.md): a query that scans a million rows or more is
 * worked out at the speed of what runs it. On a network with a supercomputer it is an IQL job in Slurry's queue,
 * split across up to thirty-two of its nodes, as a massively parallel database splits it (about four seconds for
 * eighteen million rows); on a network without one, the machine that runs it scans alone (about three minutes for as
 * many on a Mainframe). Smaller queries answer at once, as they always did.
 */
public final class ParallelQueries {

    /** What a big query is: a million rows scanned, every table's together. */
    public static final long BIG = 1_000_000L;
    /** The most nodes a query is split across. */
    public static final int MOST_NODES = 32;
    /**
     * The most joined rows a query reads where a supercomputer works it: as many as make a big query, so a single
     * table can reach the parallel plan as well as many tables together.
     */
    public static final int PARALLEL_MOST_SCANNED = (int) BIG;
    /** What a query does with its answer when its job is done: the prompt that waited for it shows it. */
    public static final ISlurryWork WORK = (level, network, job) -> {
    };
    private static final int TICKS_PER_SECOND = 20;

    private ParallelQueries() {
    }

    /**
     * The most joined rows a query on {@code network} reads: a million where a supercomputer's nodes are ready to take
     * it as an IQL job, the hundred thousand the machine that runs it scans alone elsewhere.
     */
    public static int mostScanned(final ServerLevel level, @Nullable final NetworkUuid network) {
        return roomiest(level, network) != null ? PARALLEL_MOST_SCANNED : QueryEvaluator.MOST_SCANNED;
    }

    /**
     * How long a query that scanned {@code scanned} rows holds its prompt, and what it says meanwhile: nothing for a
     * small one; for a big one, an IQL job on the network's supercomputer with the most nodes free, or the time the
     * machine that runs it takes alone, reaching {@code aloneRmax} operations a second.
     *
     * @param owner the player who typed it, who sent the job
     */
    public static Timing time(final ServerLevel level, @Nullable final NetworkUuid network, final long scanned,
                              final double aloneRmax, @Nullable final UUID owner) {
        if (scanned < BIG) {
            return Timing.NONE;
        }
        final double alone = QueryCost.seconds(scanned, aloneRmax);
        final HbwInterfaceBlockEntity hub = roomiest(level, network);
        if (hub == null || network == null) {
            return new Timing(ticks(alone), aloneText(scanned, alone));
        }
        final Supercomputers.Figures figures = Supercomputers.figures(level, hub);
        final int nodes = Math.max(1, Math.min(MOST_NODES, figures.readyNodes()));
        final Slurry.Submission sent = Slurry.submit(level, network, hub, JobKind.IQL, Long.toString(scanned), nodes,
                QueryCost.work(scanned), "", owner);
        if (!sent.queued() || sent.job() == null) {
            return new Timing(ticks(alone), aloneText(scanned, alone));
        }
        final double seconds = QueryCost.seconds(scanned, Slurry.speed(figures, sent.job()));
        return new Timing(ticks(seconds), SupercomputerTexts.PARALLEL.with(Supercomputers.name(level, hub), nodes,
                sent.job().id(), SupercomputerTexts.duration(Math.round(Math.ceil(seconds)))));
    }

    /**
     * What an EXPLAIN adds for a big query on a network with a supercomputer: where it would run in parallel and how
     * long it would take there and on the Mainframe alone; empty for a small one or a network without one.
     */
    public static Text plan(final ServerLevel level, @Nullable final NetworkUuid network, final long scanned,
                            final double aloneRmax) {
        final HbwInterfaceBlockEntity hub = scanned < BIG ? null : roomiest(level, network);
        if (hub == null) {
            return Text.EMPTY;
        }
        final Supercomputers.Figures figures = Supercomputers.figures(level, hub);
        final int nodes = Math.max(1, Math.min(MOST_NODES, figures.readyNodes()));
        final double node = figures.readyNodes() == 0 ? 0.0 : figures.rpeak() / figures.readyNodes();
        final double here = QueryCost.seconds(scanned, Flops.rmax(node * nodes));
        return SupercomputerTexts.MPP_PLAN.with(Supercomputers.name(level, hub), nodes,
                SupercomputerTexts.duration(Math.round(Math.ceil(here))),
                SupercomputerTexts.duration(Math.round(QueryCost.seconds(scanned, aloneRmax))));
    }

    /* The supercomputer of {@code network} with the most ready nodes free, or null for a network with none ready. */
    @Nullable
    private static HbwInterfaceBlockEntity roomiest(final ServerLevel level, @Nullable final NetworkUuid network) {
        HbwInterfaceBlockEntity best = null;
        int most = 0;
        for (final HbwInterfaceBlockEntity hub : Supercomputers.on(level, network)) {
            final int ready = Supercomputers.figures(level, hub).readyNodes();
            final int free = SlurryPlanner.free(Slurry.jobs(level, network).stream()
                    .filter(job -> job.supercomputer().equals(hub.nodeUuid())).toList(), ready);
            if (ready > 0 && (best == null || free > most)) {
                best = hub;
                most = free;
            }
        }
        return best;
    }

    private static Text aloneText(final long scanned, final double seconds) {
        return SupercomputerTexts.ALONE.with(String.format(Locale.ROOT, "%,d", scanned),
                SupercomputerTexts.duration(Math.round(Math.ceil(seconds))));
    }

    private static int ticks(final double seconds) {
        return (int) Math.min(Integer.MAX_VALUE, Math.ceil(seconds * TICKS_PER_SECOND));
    }

    /** How long a query holds its prompt, in ticks (0 for at once), and what the prompt says meanwhile. */
    public record Timing(int ticks, Text running) {

        public static final Timing NONE = new Timing(0, Text.EMPTY);
    }
}
