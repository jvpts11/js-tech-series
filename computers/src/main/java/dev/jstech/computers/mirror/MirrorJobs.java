/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mirror;

import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.eventlog.NetworkEvents;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jetbrains.annotations.Nullable;

/**
 * What a Mirror Server is busy filling (computers/docs/design/internet.md): packages uploaded from a medium or a
 * computer, synced from another mirror, or restored from a tape, put into a repository a few at a time at the pace of
 * where they come from, each batch written into the repository's index as it lands, so a job cut short keeps what it
 * already brought. A mirror works one job at a time, the others waiting in line.
 *
 * <p>A package counts as put in only once its write held: a write that fails, the mirror's disk full, stops the job
 * where it stands, the package still waiting, and says so in the network's event log and the mirror's window.
 */
@TextHolder
public final class MirrorJobs {

    static final TextKey WRITE_FAILED = TextKey.of("jsc.mirror.job.write_failed",
            "Mirror %s stopped filling %s: %s could not be written to its disk, which may be full.");
    /* The mirrors' jobs, each queue kept by its computer's node, which no other computer shares. */
    private static final Map<NodeUuid, Deque<Job>> JOBS = new LinkedHashMap<>();
    private static final int TICKS_A_MINUTE = 1000 / 60;
    private static final int MINUTES_A_DAY = 24 * 60;
    private static final int DAY_TICKS = 24_000;

    private MirrorJobs() {
    }

    /** Hands the game's bus what this answers, once, from the mod's constructor. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, event -> tick(event.getServer()));
        NeoForge.EVENT_BUS.addListener(ServerStoppingEvent.class, event -> JOBS.clear());
    }

    /**
     * Puts {@code entries} into {@code repository} on {@code served}'s mirror, one every {@code ticksEach} ticks, after
     * whatever it is busy with; false when there is nothing to put.
     */
    public static boolean start(final MirrorServers.Served served, final MirrorRepository repository,
                                final List<MirrorIndex.Entry> entries, final MirrorChange.How how, final String from,
                                final int ticksEach) {
        return queue(new Job(served, null, repository, new ArrayList<>(entries), how, from, Math.max(1, ticksEach)));
    }

    /**
     * Copies {@code entries} of {@code repository} from {@code source}'s mirror into {@code served}'s, at the
     * network's pace, after whatever it is busy with; false when there is nothing to copy. A player's packages come
     * with their files, which are nowhere but on the mirror they were published to.
     */
    public static boolean sync(final MirrorServers.Served served, final MirrorServers.Served source,
                               final MirrorRepository repository, final List<MirrorIndex.Entry> entries,
                               final String from) {
        return queue(new Job(served, repository.kind() == MirrorRepository.Kind.PLAYER ? source : null, repository,
                new ArrayList<>(entries), MirrorChange.How.SYNCED, from, MirrorMedia.NETWORK_TICKS));
    }

    /** The job the mirror on the computer {@code node} is busy with, or the one a failed write stopped, if any. */
    public static Optional<Progress> of(final NodeUuid node) {
        final Deque<Job> queue = JOBS.get(node);
        return queue == null || queue.isEmpty() ? Optional.empty() : Optional.of(queue.getFirst().progress());
    }

    /** Stops every job of the mirror on the computer {@code node}, keeping what they brought. */
    public static void cancel(final NodeUuid node) {
        JOBS.remove(node);
    }

    /** Runs every mirror's job a tick: each takes its next package, and a mirror that stopped drops its jobs. */
    public static void tick(final MinecraftServer server) {
        final Iterator<Map.Entry<NodeUuid, Deque<Job>>> it = JOBS.entrySet().iterator();
        while (it.hasNext()) {
            final Map.Entry<NodeUuid, Deque<Job>> mirror = it.next();
            final Job job = mirror.getValue().peekFirst();
            if (job == null || !job.served().host().present()
                    || !(job.served().host().block().getLevel() instanceof ServerLevel level)
                    || job.served().host().osHost().filter(MirrorServers::serves).isEmpty()) {
                it.remove();
                continue;
            }
            if (job.stopped || ++job.waited < job.ticksEach()) {
                continue;
            }
            job.waited = 0;
            // The mirror a player's packages come from went off: what it brought stays, and the rest waits for a sync.
            if (job.source != null && (!job.source.host().present()
                    || job.source.host().osHost().filter(MirrorServers::serves).isEmpty())) {
                mirror.getValue().removeFirst();
                continue;
            }
            final MirrorIndex.Entry next = job.left().getFirst();
            if (!put(level, job, next)) {
                job.stopped = true;
                NetworkEvents.record(level, job.served().network(), EventLevel.WARN, job.served().node(),
                        job.served().hostname(), WRITE_FAILED.with(job.served().hostname(), job.repository().name(),
                                next.name()));
                continue;
            }
            job.left().removeFirst();
            job.done++;
            job.current = next;
            if (job.left().isEmpty()) {
                mirror.getValue().removeFirst();
            }
        }
    }

    /* Puts the job in its mirror's line; false when it has nothing to bring. */
    private static boolean queue(final Job job) {
        if (job.left().isEmpty()) {
            return false;
        }
        final Deque<Job> queue = JOBS.computeIfAbsent(job.served().node(), node -> new ArrayDeque<>());
        // A job a failed write stopped gives way to a new one: whoever starts one has seen it stopped.
        queue.removeIf(Job::stopped);
        queue.addLast(job);
        return true;
    }

    /*
     * Writes the job's package {@code next} into its mirror. A player's is read from the mirror it is synced from,
     * into a repository with the same Release; one taken off there since is passed over.
     */
    private static boolean put(final ServerLevel level, final Job job, final MirrorIndex.Entry next) {
        final MirrorChange change = changeOf(level, job, job.done + 1);
        final MirrorRepository repository = job.repository();
        if (job.source == null) {
            return job.served().onIt(level, shell -> MirrorDisk.add(shell, repository, List.of(next), change));
        }
        final Optional<String> packed = job.source.onIt(level, shell -> Optional.ofNullable(
                MirrorDisk.readPackage(shell, repository, next.name())));
        final MirrorDisk.Release release = job.source.onIt(level, shell -> MirrorDisk.release(shell, repository));
        return job.served().onIt(level, shell -> {
            MirrorDisk.makePlayer(shell, repository, release);
            return packed.isEmpty() || MirrorDisk.publish(shell, repository, next, packed.get(), change);
        });
    }

    /* The last change a job's batch leaves: when, how many so far, how and from where. */
    private static MirrorChange changeOf(final ServerLevel level, final Job job, final int done) {
        final long time = level.getDayTime();
        final int minutes = (int) ((time % DAY_TICKS) / TICKS_A_MINUTE + 6 * 60) % MINUTES_A_DAY;
        return new MirrorChange(time / DAY_TICKS + 1, minutes, done, job.how(), job.from());
    }

    /**
     * Where a job stands.
     *
     * @param repository what it fills
     * @param done       how many packages it has put in
     * @param total      how many it puts in all
     * @param current    the package it put in last, empty before the first
     * @param how        how they come
     * @param from       from what or where
     * @param stopped    whether a write that failed stopped it, its next package still waiting
     */
    public record Progress(MirrorRepository repository, int done, int total, String current, MirrorChange.How how,
                           String from, boolean stopped) {
    }

    private static final class Job {

        private final MirrorServers.Served served;
        /* The mirror a player's packages are copied from, null for what the index alone says. */
        @Nullable
        private final MirrorServers.Served source;
        private final MirrorRepository repository;
        private final List<MirrorIndex.Entry> left;
        private final MirrorChange.How how;
        private final String from;
        private final int ticksEach;
        private final int total;
        private int done;
        private int waited;
        private boolean stopped;
        @Nullable
        private MirrorIndex.Entry current;

        Job(final MirrorServers.Served served, @Nullable final MirrorServers.Served source,
            final MirrorRepository repository, final List<MirrorIndex.Entry> left, final MirrorChange.How how,
            final String from, final int ticksEach) {
            this.served = served;
            this.source = source;
            this.repository = repository;
            this.left = left;
            this.how = how;
            this.from = from;
            this.ticksEach = ticksEach;
            this.total = left.size();
        }

        MirrorServers.Served served() {
            return served;
        }

        MirrorRepository repository() {
            return repository;
        }

        List<MirrorIndex.Entry> left() {
            return left;
        }

        MirrorChange.How how() {
            return how;
        }

        String from() {
            return from;
        }

        int ticksEach() {
            return ticksEach;
        }

        boolean stopped() {
            return stopped;
        }

        Progress progress() {
            return new Progress(repository, done, total, current == null ? "" : current.name(), how, from, stopped);
        }
    }
}
